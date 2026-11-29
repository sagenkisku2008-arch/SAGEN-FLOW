"""FastAPI server for SAGEN AI VIDEO open-source video generation backend."""

from __future__ import annotations

import io
import re
import uuid
from pathlib import Path
from typing import Optional

from fastapi import BackgroundTasks, FastAPI, File, Form, HTTPException, UploadFile
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import FileResponse
from PIL import Image, UnidentifiedImageError

from .config import Settings, load_settings
from .hardware import inspect_hardware
from .job_store import JobStore
from .models import (
    ALLOWED_DURATIONS,
    GenerationMode,
    HardwareStatusResponse,
    JobListResponse,
    JobResponse,
    PromptSuggestion,
    STYLE_PROMPT_MODIFIERS,
    StyleDescriptor,
    TextToVideoRequest,
    VideoResolution,
    VideoStyle,
)
from .video_engine import OpenSourceVideoEngine, calculate_clip_count

JOB_ID_PATTERN = re.compile(r"^[a-f0-9]{12,36}$")

STYLE_CATALOG: list[StyleDescriptor] = [
    StyleDescriptor(
        id=VideoStyle.REALISTIC,
        title="Realistic",
        subtitle="True-to-life 35mm physics, natural textures & daylight",
        prompt_keywords=STYLE_PROMPT_MODIFIERS[VideoStyle.REALISTIC],
        recommended_model_license="Apache-2.0 (Wan2.1 / CogVideoX)",
    ),
    StyleDescriptor(
        id=VideoStyle.CINEMATIC,
        title="Cinematic",
        subtitle="Anamorphic lens flares, moody film grading & dolly sweeps",
        prompt_keywords=STYLE_PROMPT_MODIFIERS[VideoStyle.CINEMATIC],
        recommended_model_license="Apache-2.0 (Wan2.1 / CogVideoX)",
    ),
    StyleDescriptor(
        id=VideoStyle.ANIME,
        title="Anime",
        subtitle="Theatrical cel-shaded animation with expressive aura lighting",
        prompt_keywords=STYLE_PROMPT_MODIFIERS[VideoStyle.ANIME],
        recommended_model_license="Apache-2.0 (Wan2.1 / AnimateDiff)",
    ),
    StyleDescriptor(
        id=VideoStyle.CARTOON_3D,
        title="3D Cartoon",
        subtitle="Stylized feature-film 3D shading and vibrant character motion",
        prompt_keywords=STYLE_PROMPT_MODIFIERS[VideoStyle.CARTOON_3D],
        recommended_model_license="Apache-2.0 (Wan2.1 / CogVideoX)",
    ),
    StyleDescriptor(
        id=VideoStyle.FANTASY,
        title="Fantasy",
        subtitle="Bioluminescent worlds, celestial architecture & glowing embers",
        prompt_keywords=STYLE_PROMPT_MODIFIERS[VideoStyle.FANTASY],
        recommended_model_license="Apache-2.0 (Wan2.1 / CogVideoX)",
    ),
    StyleDescriptor(
        id=VideoStyle.NATURE,
        title="Nature",
        subtitle="Documentary aerial landscapes, auroras & serene wildlife motion",
        prompt_keywords=STYLE_PROMPT_MODIFIERS[VideoStyle.NATURE],
        recommended_model_license="Apache-2.0 (Wan2.1 / CogVideoX)",
    ),
]

PROMPT_SUGGESTIONS: list[PromptSuggestion] = [
    PromptSuggestion(
        id="sug_cyber_rain",
        title="Neo-Tokyo Rain Drive",
        prompt="A sleek futuristic coupe glides through a rain-drenched neon metropolis at midnight, violet and electric blue reflections shimmering across wet asphalt, slow tracking drone shot",
        style=VideoStyle.CINEMATIC,
        mode=GenerationMode.TEXT_TO_VIDEO,
        recommended_duration=10,
    ),
    PromptSuggestion(
        id="sug_aurora_fjord",
        title="Glacial Aurora Fjord",
        prompt="Emerald and violet aurora borealis ribbons rippling over snow-dusted jagged fjord peaks reflected in a glassy black arctic lake, smooth time-lapse aerial glide",
        style=VideoStyle.NATURE,
        mode=GenerationMode.TEXT_TO_VIDEO,
        recommended_duration=15,
    ),
    PromptSuggestion(
        id="sug_anime_citadel",
        title="Starlight Observatory",
        prompt="A young stargazer stands atop a floating celestial observatory above glowing indigo clouds as luminous meteor trails arc across a crescent moon sky",
        style=VideoStyle.ANIME,
        mode=GenerationMode.TEXT_TO_VIDEO,
        recommended_duration=10,
    ),
    PromptSuggestion(
        id="sug_crystal_falls",
        title="Bioluminescent Canyon",
        prompt="Luminous sapphire waterfalls cascading between towering glowing amethyst crystal spires in an enchanted twilight canyon with drifting golden fireflies",
        style=VideoStyle.FANTASY,
        mode=GenerationMode.TEXT_TO_VIDEO,
        recommended_duration=15,
    ),
    PromptSuggestion(
        id="sug_3d_bot",
        title="Curious Studio Robot",
        prompt="A small friendly matte-navy robot with glowing cyan eyes explores a cozy futuristic workshop, floating holographic blueprints spinning gently in warm rim light",
        style=VideoStyle.CARTOON_3D,
        mode=GenerationMode.TEXT_TO_VIDEO,
        recommended_duration=5,
    ),
    PromptSuggestion(
        id="sug_real_espresso",
        title="Golden Hour Espresso",
        prompt="Slow-motion close-up of velvety espresso pouring into a clear glass cup on a dark slate counter, delicate steam curling through warm morning window sunbeams",
        style=VideoStyle.REALISTIC,
        mode=GenerationMode.TEXT_TO_VIDEO,
        recommended_duration=5,
    ),
    PromptSuggestion(
        id="sug_i2v_orbit",
        title="Slow Cinematic Orbit",
        prompt="Smooth slow camera orbit around the subject with subtle atmospheric depth, gentle breeze motion, and cinematic rim lighting",
        style=VideoStyle.CINEMATIC,
        mode=GenerationMode.IMAGE_TO_VIDEO,
        recommended_duration=5,
    ),
    PromptSuggestion(
        id="sug_i2v_alive",
        title="Living Landscape Breeze",
        prompt="Gentle wind moving through foliage, softly drifting volumetric clouds overhead, shimmering natural light reflections across the scene",
        style=VideoStyle.NATURE,
        mode=GenerationMode.IMAGE_TO_VIDEO,
        recommended_duration=10,
    ),
]


def _validate_job_id(job_id: str) -> str:
    if not JOB_ID_PATTERN.match(job_id):
        raise HTTPException(status_code=400, detail="Invalid job identifier format.")
    return job_id


def _confined_file(path_str: Optional[str], base_dir: Path) -> Path:
    if not path_str:
        raise HTTPException(status_code=404, detail="Requested media asset is not available yet.")
    resolved = Path(path_str).resolve()
    base = base_dir.resolve()
    if resolved != base and base not in resolved.parents:
        raise HTTPException(status_code=403, detail="Access outside media storage is forbidden.")
    if not resolved.exists() or not resolved.is_file():
        raise HTTPException(status_code=404, detail="Media file not found on server.")
    return resolved


def create_app(custom_settings: Optional[Settings] = None) -> FastAPI:
    settings = custom_settings or load_settings()
    store = JobStore(settings.db_path)
    engine = OpenSourceVideoEngine(settings, store)

    app = FastAPI(
        title="SAGEN AI VIDEO API",
        version="1.0.0",
        description="Open-source AI Text-to-Video & Image-to-Video generation backend powered by Diffusers and FFmpeg.",
    )

    app.add_middleware(
        CORSMiddleware,
        allow_origins=list(settings.allowed_origins),
        allow_credentials=False,
        allow_methods=["GET", "POST", "DELETE"],
        allow_headers=["Content-Type", "Accept"],
    )

    @app.get("/api/v1/health", response_model=HardwareStatusResponse)
    def get_health() -> HardwareStatusResponse:
        return inspect_hardware(settings)

    @app.get("/api/v1/styles", response_model=list[StyleDescriptor])
    def get_styles() -> list[StyleDescriptor]:
        return STYLE_CATALOG

    @app.get("/api/v1/prompts/suggestions", response_model=list[PromptSuggestion])
    def get_prompt_suggestions(
        style: Optional[VideoStyle] = None,
        mode: Optional[GenerationMode] = None,
    ) -> list[PromptSuggestion]:
        items = PROMPT_SUGGESTIONS
        if style is not None:
            items = [item for item in items if item.style == style]
        if mode is not None:
            items = [item for item in items if item.mode == mode]
        return items

    @app.post("/api/v1/jobs/text-to-video", response_model=JobResponse, status_code=202)
    def create_text_to_video_job(
        payload: TextToVideoRequest,
        background_tasks: BackgroundTasks,
    ) -> JobResponse:
        if payload.duration_seconds not in ALLOWED_DURATIONS:
            raise HTTPException(
                status_code=422,
                detail=f"Duration must be one of {ALLOWED_DURATIONS} seconds.",
            )

        job_id = uuid.uuid4().hex
        clip_count = calculate_clip_count(payload.duration_seconds, settings.clip_seconds)
        job = store.create_job(
            job_id=job_id,
            mode=GenerationMode.TEXT_TO_VIDEO,
            prompt=payload.prompt.strip(),
            negative_prompt=payload.negative_prompt,
            style=payload.style,
            duration_seconds=payload.duration_seconds,
            resolution=payload.resolution,
            clip_count=clip_count,
            model_id=settings.t2v_model_id,
        )

        background_tasks.add_task(
            engine.process_job,
            job_id=job_id,
            mode=GenerationMode.TEXT_TO_VIDEO,
            prompt=payload.prompt,
            negative_prompt=payload.negative_prompt,
            style=payload.style,
            duration_seconds=payload.duration_seconds,
            resolution=payload.resolution,
            source_image_path=None,
            seed=payload.seed,
        )
        return job

    @app.post("/api/v1/jobs/image-to-video", response_model=JobResponse, status_code=202)
    async def create_image_to_video_job(
        background_tasks: BackgroundTasks,
        image: UploadFile = File(...),
        prompt: str = Form(...),
        negative_prompt: Optional[str] = Form(default=None),
        style: VideoStyle = Form(default=VideoStyle.CINEMATIC),
        duration_seconds: int = Form(default=5),
        resolution: VideoResolution = Form(default=VideoResolution.P720),
    ) -> JobResponse:
        cleaned_prompt = prompt.strip()
        if len(cleaned_prompt) < 3 or len(cleaned_prompt) > 1000:
            raise HTTPException(status_code=422, detail="Prompt must be between 3 and 1000 characters.")
        if duration_seconds not in ALLOWED_DURATIONS:
            raise HTTPException(
                status_code=422,
                detail=f"Duration must be one of {ALLOWED_DURATIONS} seconds.",
            )

        raw_bytes = await image.read(settings.max_upload_bytes + 1)
        if len(raw_bytes) == 0:
            raise HTTPException(status_code=400, detail="Uploaded image file is empty.")
        if len(raw_bytes) > settings.max_upload_bytes:
            raise HTTPException(status_code=413, detail="Image exceeds maximum allowed upload size.")

        try:
            with Image.open(io.BytesIO(raw_bytes)) as parsed:
                parsed.verify()
            with Image.open(io.BytesIO(raw_bytes)) as img:
                rgb_img = img.convert("RGB")
                job_id = uuid.uuid4().hex
                safe_upload_path = (settings.uploads_dir / f"{job_id}.png").resolve()
                rgb_img.save(safe_upload_path, format="PNG")
        except (UnidentifiedImageError, OSError) as exc:
            raise HTTPException(status_code=400, detail="Uploaded file is not a valid image.") from exc

        clip_count = calculate_clip_count(duration_seconds, settings.clip_seconds)
        job = store.create_job(
            job_id=job_id,
            mode=GenerationMode.IMAGE_TO_VIDEO,
            prompt=cleaned_prompt,
            negative_prompt=negative_prompt,
            style=style,
            duration_seconds=duration_seconds,
            resolution=resolution,
            clip_count=clip_count,
            model_id=settings.i2v_model_id,
            source_image_path=str(safe_upload_path),
        )

        background_tasks.add_task(
            engine.process_job,
            job_id=job_id,
            mode=GenerationMode.IMAGE_TO_VIDEO,
            prompt=cleaned_prompt,
            negative_prompt=negative_prompt,
            style=style,
            duration_seconds=duration_seconds,
            resolution=resolution,
            source_image_path=safe_upload_path,
            seed=None,
        )
        return job

    @app.get("/api/v1/jobs", response_model=JobListResponse)
    def list_jobs(limit: int = 50) -> JobListResponse:
        return JobListResponse(jobs=store.list_jobs(limit=limit))

    @app.get("/api/v1/jobs/{job_id}", response_model=JobResponse)
    def get_job(job_id: str) -> JobResponse:
        _validate_job_id(job_id)
        job = store.get_job(job_id)
        if not job:
            raise HTTPException(status_code=404, detail="Job not found.")
        return job

    @app.delete("/api/v1/jobs/{job_id}")
    def delete_job(job_id: str) -> dict[str, str]:
        _validate_job_id(job_id)
        paths = store.get_job_paths(job_id)
        if paths is None:
            raise HTTPException(status_code=404, detail="Job not found.")
        for key in ("source_image_path", "output_video_path", "thumbnail_path"):
            raw = paths.get(key)
            if raw:
                resolved = Path(raw).resolve()
                if settings.storage_dir.resolve() in resolved.parents:
                    resolved.unlink(missing_ok=True)
        store.delete_job(job_id)
        return {"status": "deleted", "job_id": job_id}

    @app.get("/api/v1/jobs/{job_id}/video")
    def download_video(job_id: str) -> FileResponse:
        _validate_job_id(job_id)
        paths = store.get_job_paths(job_id)
        if paths is None:
            raise HTTPException(status_code=404, detail="Job not found.")
        video_file = _confined_file(paths.get("output_video_path"), settings.outputs_dir)
        return FileResponse(
            path=video_file,
            media_type="video/mp4",
            filename=f"sagen_ai_{job_id[:8]}.mp4",
        )

    @app.get("/api/v1/jobs/{job_id}/thumbnail")
    def get_thumbnail(job_id: str) -> FileResponse:
        _validate_job_id(job_id)
        paths = store.get_job_paths(job_id)
        if paths is None:
            raise HTTPException(status_code=404, detail="Job not found.")
        thumb_file = _confined_file(paths.get("thumbnail_path"), settings.thumbnails_dir)
        return FileResponse(path=thumb_file, media_type="image/jpeg")

    return app


app = create_app()
