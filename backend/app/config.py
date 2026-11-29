"""Configuration for SAGEN AI VIDEO FastAPI backend."""

from __future__ import annotations

import os
from dataclasses import dataclass
from pathlib import Path


@dataclass(frozen=True)
class Settings:
    storage_dir: Path
    db_path: Path
    uploads_dir: Path
    outputs_dir: Path
    thumbnails_dir: Path
    # Open-source Apache-2.0 / MIT-compatible Hugging Face Diffusers models
    t2v_model_id: str
    i2v_model_id: str
    clip_seconds: int
    default_fps: int
    max_upload_bytes: int
    allowed_origins: tuple[str, ...]
    allow_cpu_inference: bool


def load_settings() -> Settings:
    base_dir = Path(os.getenv("SAGEN_STORAGE_DIR", "./sagen_data")).resolve()
    uploads_dir = base_dir / "uploads"
    outputs_dir = base_dir / "outputs"
    thumbnails_dir = base_dir / "thumbnails"
    for directory in (base_dir, uploads_dir, outputs_dir, thumbnails_dir):
        directory.mkdir(parents=True, exist_ok=True)

    raw_origins = os.getenv("SAGEN_ALLOWED_ORIGINS", "http://localhost,http://127.0.0.1")
    origins = tuple(origin.strip() for origin in raw_origins.split(",") if origin.strip())

    return Settings(
        storage_dir=base_dir,
        db_path=base_dir / "jobs.sqlite3",
        uploads_dir=uploads_dir,
        outputs_dir=outputs_dir,
        thumbnails_dir=thumbnails_dir,
        # Wan2.1-T2V-1.3B-Diffusers (Apache-2.0) & CogVideoX-2b / Wan2.1-I2V (Apache-2.0)
        t2v_model_id=os.getenv("SAGEN_T2V_MODEL_ID", "Wan-AI/Wan2.1-T2V-1.3B-Diffusers"),
        i2v_model_id=os.getenv("SAGEN_I2V_MODEL_ID", "Wan-AI/Wan2.1-I2V-14B-480P-Diffusers"),
        clip_seconds=int(os.getenv("SAGEN_CLIP_SECONDS", "5")),
        default_fps=int(os.getenv("SAGEN_DEFAULT_FPS", "16")),
        max_upload_bytes=int(os.getenv("SAGEN_MAX_UPLOAD_MB", "15")) * 1024 * 1024,
        allowed_origins=origins,
        allow_cpu_inference=os.getenv("SAGEN_ALLOW_CPU_INFERENCE", "false").lower() == "true",
    )
