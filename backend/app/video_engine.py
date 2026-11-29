"""Open-source AI video generation engine (Diffusers + FFmpeg clip chaining)."""

from __future__ import annotations

import math
from pathlib import Path
from typing import Optional

from .config import Settings
from .ffmpeg_pipeline import FFmpegError, extract_thumbnail, stitch_clips_to_mp4
from .hardware import inspect_hardware
from .job_store import JobStore
from .models import (
    GenerationMode,
    JobStatus,
    RESOLUTION_DIMENSIONS,
    STYLE_PROMPT_MODIFIERS,
    VideoResolution,
    VideoStyle,
)


def calculate_clip_count(duration_seconds: int, clip_seconds: int = 5) -> int:
    return max(1, math.ceil(duration_seconds / max(1, clip_seconds)))


class OpenSourceVideoEngine:
    """Runs Apache-2.0 / MIT-compatible Diffusers video pipelines and stitches clips via FFmpeg.

    Never fabricates or fakes videos when GPU, Diffusers, or FFmpeg are unavailable.
    """

    def __init__(self, settings: Settings, store: JobStore) -> None:
        self._settings = settings
        self._store = store
        self._t2v_pipeline = None
        self._i2v_pipeline = None

    def _build_styled_prompt(self, prompt: str, style: VideoStyle) -> str:
        modifier = STYLE_PROMPT_MODIFIERS[style]
        return f"{prompt.strip()}, {modifier}"

    def _load_t2v_pipeline(self):
        if self._t2v_pipeline is not None:
            return self._t2v_pipeline
        import torch  # type: ignore
        from diffusers import DiffusionPipeline  # type: ignore

        device = "cuda" if torch.cuda.is_available() else ("mps" if torch.backends.mps.is_available() else "cpu")
        dtype = torch.bfloat16 if device == "cuda" else torch.float32
        pipe = DiffusionPipeline.from_pretrained(self._settings.t2v_model_id, torch_dtype=dtype)
        if device == "cuda":
            pipe.enable_model_cpu_offload()
        else:
            pipe.to(device)
        self._t2v_pipeline = pipe
        return pipe

    def _load_i2v_pipeline(self):
        if self._i2v_pipeline is not None:
            return self._i2v_pipeline
        import torch  # type: ignore
        from diffusers import DiffusionPipeline  # type: ignore

        device = "cuda" if torch.cuda.is_available() else ("mps" if torch.backends.mps.is_available() else "cpu")
        dtype = torch.bfloat16 if device == "cuda" else torch.float32
        pipe = DiffusionPipeline.from_pretrained(self._settings.i2v_model_id, torch_dtype=dtype)
        if device == "cuda":
            pipe.enable_model_cpu_offload()
        else:
            pipe.to(device)
        self._i2v_pipeline = pipe
        return pipe

    def process_job(
        self,
        job_id: str,
        mode: GenerationMode,
        prompt: str,
        negative_prompt: Optional[str],
        style: VideoStyle,
        duration_seconds: int,
        resolution: VideoResolution,
        source_image_path: Optional[Path] = None,
        seed: Optional[int] = None,
    ) -> None:
        hw = inspect_hardware(self._settings)
        if not hw.ffmpeg_available:
            self._store.update_job(
                job_id,
                status=JobStatus.UNAVAILABLE,
                progress=0,
                stage_label="FFmpeg unavailable",
                error_code="FFMPEG_UNAVAILABLE",
                error_message="FFmpeg is not installed on the server. Install FFmpeg to encode and stitch clips up to 60 seconds.",
            )
            return

        if not hw.diffusers_available:
            self._store.update_job(
                job_id,
                status=JobStatus.UNAVAILABLE,
                progress=0,
                stage_label="Open-source AI packages missing",
                error_code="MODEL_UNAVAILABLE",
                error_message="PyTorch/Diffusers packages are not installed on this server. No fake video was generated.",
            )
            return

        if not hw.gpu_available and not self._settings.allow_cpu_inference:
            self._store.update_job(
                job_id,
                status=JobStatus.UNAVAILABLE,
                progress=0,
                stage_label="GPU acceleration unavailable",
                error_code="GPU_UNAVAILABLE",
                error_message=hw.message,
            )
            return

        if resolution not in hw.supported_resolutions:
            self._store.update_job(
                job_id,
                status=JobStatus.UNAVAILABLE,
                progress=0,
                stage_label="Resolution exceeds GPU VRAM",
                error_code="RESOLUTION_UNSUPPORTED",
                error_message=(
                    f"Requested {resolution.value} exceeds detected GPU capacity "
                    f"({hw.vram_gb or 'unknown'} GB VRAM). Supported: "
                    f"{', '.join(r.value for r in hw.supported_resolutions)}."
                ),
            )
            return

        clip_count = calculate_clip_count(duration_seconds, self._settings.clip_seconds)
        styled_prompt = self._build_styled_prompt(prompt, style)
        neg_prompt = (
            negative_prompt.strip()
            if negative_prompt and negative_prompt.strip()
            else "blurry, watermark, distorted anatomy, low quality, flickering artifacts"
        )

        clip_paths: list[Path] = []
        work_dir = self._settings.outputs_dir / f"work_{job_id}"
        work_dir.mkdir(parents=True, exist_ok=True)

        try:
            import torch  # type: ignore
            from PIL import Image  # type: ignore
            from diffusers.utils import export_to_video  # type: ignore

            self._store.update_job(
                job_id,
                status=JobStatus.PROCESSING,
                progress=5,
                stage_label="Loading open-source diffusion model",
            )

            width, height = RESOLUTION_DIMENSIONS[resolution]
            # Keep diffusion latent dimensions multiples of 16; FFmpeg performs exact final scaling
            gen_width = max(480, (min(width, 1280) // 16) * 16)
            gen_height = max(272, (min(height, 720) // 16) * 16)
            frames_per_clip = max(17, self._settings.clip_seconds * self._settings.default_fps + 1)

            conditioning_image = None
            if mode == GenerationMode.IMAGE_TO_VIDEO:
                if source_image_path is None or not source_image_path.exists():
                    raise FileNotFoundError("Uploaded source image could not be found.")
                conditioning_image = Image.open(source_image_path).convert("RGB").resize((gen_width, gen_height))

            generator = torch.Generator()
            if seed is not None:
                generator = generator.manual_seed(seed)

            for idx in range(clip_count):
                clip_num = idx + 1
                base_progress = 10 + int((idx / clip_count) * 72)
                self._store.update_job(
                    job_id,
                    status=JobStatus.PROCESSING,
                    progress=base_progress,
                    stage_label=f"Generating clip {clip_num} of {clip_count}",
                )

                if conditioning_image is not None:
                    pipe = self._load_i2v_pipeline()
                    result = pipe(
                        image=conditioning_image,
                        prompt=styled_prompt,
                        negative_prompt=neg_prompt,
                        num_frames=frames_per_clip,
                        height=gen_height,
                        width=gen_width,
                        generator=generator,
                    )
                else:
                    pipe = self._load_t2v_pipeline()
                    result = pipe(
                        prompt=styled_prompt,
                        negative_prompt=neg_prompt,
                        num_frames=frames_per_clip,
                        height=gen_height,
                        width=gen_width,
                        generator=generator,
                    )

                frames = result.frames[0]
                clip_file = work_dir / f"clip_{clip_num:02d}.mp4"
                export_to_video(frames, str(clip_file), fps=self._settings.default_fps)
                clip_paths.append(clip_file)

                # Chain subsequent clips using the final frame of the previous clip
                if clip_num < clip_count and len(frames) > 0:
                    last_frame = frames[-1]
                    conditioning_image = (
                        last_frame
                        if isinstance(last_frame, Image.Image)
                        else Image.fromarray(last_frame).convert("RGB")
                    )

            self._store.update_job(
                job_id,
                status=JobStatus.STITCHING,
                progress=86,
                stage_label=f"Stitching {clip_count} clip(s) with FFmpeg to {resolution.value}",
            )

            final_video = self._settings.outputs_dir / f"{job_id}.mp4"
            stitch_clips_to_mp4(
                clip_paths=clip_paths,
                output_path=final_video,
                resolution=resolution,
                target_duration_seconds=duration_seconds,
                storage_root=self._settings.storage_dir,
            )

            self._store.update_job(
                job_id,
                status=JobStatus.STITCHING,
                progress=95,
                stage_label="Extracting video preview thumbnail",
            )
            thumb_file = self._settings.thumbnails_dir / f"{job_id}.jpg"
            extract_thumbnail(final_video, thumb_file, self._settings.storage_dir)

            self._store.update_job(
                job_id,
                status=JobStatus.COMPLETED,
                progress=100,
                stage_label="Video ready",
                output_video_path=str(final_video),
                thumbnail_path=str(thumb_file),
            )
        except FFmpegError as exc:
            self._store.update_job(
                job_id,
                status=JobStatus.FAILED,
                stage_label="FFmpeg encoding error",
                error_code="FFMPEG_FAILED",
                error_message=str(exc),
            )
        except Exception as exc:  # noqa: BLE001
            self._store.update_job(
                job_id,
                status=JobStatus.UNAVAILABLE if "from_pretrained" in str(exc) else JobStatus.FAILED,
                stage_label="Generation halted",
                error_code="MODEL_EXECUTION_ERROR",
                error_message=(
                    f"Open-source video model failed to execute: {exc}. "
                    "Ensure weights are accessible and GPU memory is sufficient. No fake video was generated."
                ),
            )
        finally:
            for clip in clip_paths:
                clip.unlink(missing_ok=True)
            if work_dir.exists():
                for leftover in work_dir.iterdir():
                    leftover.unlink(missing_ok=True)
                work_dir.rmdir()
