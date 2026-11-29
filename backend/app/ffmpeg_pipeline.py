"""FFmpeg video stitching, scaling, and thumbnail extraction pipeline."""

from __future__ import annotations

import shutil
import subprocess
from pathlib import Path

from .models import RESOLUTION_DIMENSIONS, VideoResolution


class FFmpegError(RuntimeError):
    """Raised when FFmpeg is unavailable or fails to encode/stitch clips."""


def _ensure_confined(path: Path, base_dir: Path) -> Path:
    resolved = path.resolve()
    base = base_dir.resolve()
    if resolved != base and base not in resolved.parents:
        raise ValueError(f"Path escapes storage confinement: {path}")
    return resolved


def stitch_clips_to_mp4(
    clip_paths: list[Path],
    output_path: Path,
    resolution: VideoResolution,
    target_duration_seconds: int,
    storage_root: Path,
) -> Path:
    """Concatenate generated short clips and encode an Android-compatible H.264 MP4."""
    ffmpeg_bin = shutil.which("ffmpeg")
    if not ffmpeg_bin:
        raise FFmpegError("FFmpeg is not installed on the server PATH.")
    if not clip_paths:
        raise FFmpegError("No video clips were provided to stitch.")

    safe_output = _ensure_confined(output_path, storage_root)
    safe_clips = [_ensure_confined(p, storage_root) for p in clip_paths]
    width, height = RESOLUTION_DIMENSIONS[resolution]

    concat_manifest = safe_output.parent / f"{safe_output.stem}_concat.txt"
    _ensure_confined(concat_manifest, storage_root)
    manifest_lines = [f"file '{clip.as_posix()}'" for clip in safe_clips]
    concat_manifest.write_text("\n".join(manifest_lines), encoding="utf-8")

    # Scale with aspect ratio preservation and dark obsidian letterbox padding
    vf_filter = (
        f"scale={width}:{height}:force_original_aspect_ratio=decrease,"
        f"pad={width}:{height}:(ow-iw)/2:(oh-ih)/2:color=#070912,format=yuv420p"
    )

    cmd = [
        ffmpeg_bin,
        "-y",
        "-f",
        "concat",
        "-safe",
        "0",
        "-i",
        str(concat_manifest),
        "-t",
        str(target_duration_seconds),
        "-vf",
        vf_filter,
        "-c:v",
        "libx264",
        "-preset",
        "medium",
        "-crf",
        "20",
        "-movflags",
        "+faststart",
        "-an",
        str(safe_output),
    ]

    try:
        proc = subprocess.run(cmd, capture_output=True, text=True, check=False, timeout=600)
        if proc.returncode != 0:
            raise FFmpegError(f"FFmpeg stitch failed: {proc.stderr.strip()[-400:]}")
    finally:
        concat_manifest.unlink(missing_ok=True)

    return safe_output


def extract_thumbnail(video_path: Path, thumbnail_path: Path, storage_root: Path) -> Path:
    """Extract a representative JPEG preview frame from a rendered MP4."""
    ffmpeg_bin = shutil.which("ffmpeg")
    if not ffmpeg_bin:
        raise FFmpegError("FFmpeg is not installed on the server PATH.")

    safe_video = _ensure_confined(video_path, storage_root)
    safe_thumb = _ensure_confined(thumbnail_path, storage_root)

    cmd = [
        ffmpeg_bin,
        "-y",
        "-ss",
        "00:00:00.500",
        "-i",
        str(safe_video),
        "-vframes",
        "1",
        "-q:v",
        "3",
        str(safe_thumb),
    ]
    proc = subprocess.run(cmd, capture_output=True, text=True, check=False, timeout=60)
    if proc.returncode != 0:
        raise FFmpegError(f"FFmpeg thumbnail extraction failed: {proc.stderr.strip()[-300:]}")
    return safe_thumb
