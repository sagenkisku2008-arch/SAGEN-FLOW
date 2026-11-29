"""Hardware, GPU, FFmpeg, and open-source Diffusers availability checks."""

from __future__ import annotations

import importlib.util
import shutil
import subprocess
from typing import Optional

from .config import Settings
from .models import ALLOWED_DURATIONS, HardwareStatusResponse, VideoResolution


def _detect_ffmpeg() -> tuple[bool, Optional[str]]:
    ffmpeg_path = shutil.which("ffmpeg")
    if not ffmpeg_path:
        return False, None
    try:
        result = subprocess.run(
            [ffmpeg_path, "-version"],
            capture_output=True,
            text=True,
            timeout=5,
            check=False,
        )
        first_line = result.stdout.splitlines()[0].strip() if result.stdout else "ffmpeg"
        return result.returncode == 0, first_line
    except OSError:
        return False, None


def _detect_torch_gpu() -> tuple[bool, Optional[str], Optional[float]]:
    if importlib.util.find_spec("torch") is None:
        return False, None, None
    import torch  # type: ignore

    if torch.cuda.is_available():
        props = torch.cuda.get_device_properties(0)
        vram_gb = round(props.total_memory / (1024**3), 2)
        return True, props.name, vram_gb
    if hasattr(torch.backends, "mps") and torch.backends.mps.is_available():
        return True, "Apple Silicon MPS", None
    return False, None, None


def _detect_diffusers() -> bool:
    return (
        importlib.util.find_spec("diffusers") is not None
        and importlib.util.find_spec("transformers") is not None
    )


def inspect_hardware(settings: Settings) -> HardwareStatusResponse:
    ffmpeg_ok, ffmpeg_ver = _detect_ffmpeg()
    gpu_ok, gpu_name, vram_gb = _detect_torch_gpu()
    diffusers_ok = _detect_diffusers()

    supported_resolutions: list[VideoResolution] = [VideoResolution.P480]
    if gpu_ok and (vram_gb is None or vram_gb >= 12.0):
        supported_resolutions.append(VideoResolution.P720)
    if gpu_ok and (vram_gb is None or vram_gb >= 20.0):
        supported_resolutions.append(VideoResolution.P1080)

    ready = ffmpeg_ok and diffusers_ok and (gpu_ok or settings.allow_cpu_inference)

    reasons: list[str] = []
    if not gpu_ok and not settings.allow_cpu_inference:
        reasons.append(
            "No CUDA/MPS GPU detected on the backend server. Open-source video diffusion requires a GPU (8GB+ VRAM)."
        )
    if not diffusers_ok:
        reasons.append(
            "Open-source Diffusers/Transformers packages are not installed in the backend Python environment."
        )
    if not ffmpeg_ok:
        reasons.append(
            "FFmpeg binary is not installed on the server PATH; FFmpeg is required to stitch multi-clip videos up to 60s."
        )

    if ready:
        accel_label = gpu_name or "CPU Fallback"
        message = f"Ready for open-source AI video generation on {accel_label}."
    else:
        message = " ".join(reasons)

    return HardwareStatusResponse(
        status="ok" if ready else "degraded",
        gpu_available=gpu_ok,
        gpu_name=gpu_name,
        vram_gb=vram_gb,
        ffmpeg_available=ffmpeg_ok,
        ffmpeg_version=ffmpeg_ver,
        diffusers_available=diffusers_ok,
        t2v_model_id=settings.t2v_model_id,
        i2v_model_id=settings.i2v_model_id,
        supported_resolutions=supported_resolutions,
        supported_durations=list(ALLOWED_DURATIONS),
        ready_for_generation=ready,
        message=message,
    )
