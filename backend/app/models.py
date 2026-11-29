"""Pydantic schemas and domain constants for SAGEN AI VIDEO backend."""

from __future__ import annotations

from enum import Enum
from typing import Optional
from pydantic import BaseModel, Field


class GenerationMode(str, Enum):
    TEXT_TO_VIDEO = "text_to_video"
    IMAGE_TO_VIDEO = "image_to_video"


class VideoStyle(str, Enum):
    REALISTIC = "realistic"
    CINEMATIC = "cinematic"
    ANIME = "anime"
    CARTOON_3D = "cartoon_3d"
    FANTASY = "fantasy"
    NATURE = "nature"


class VideoResolution(str, Enum):
    P480 = "480p"
    P720 = "720p"
    P1080 = "1080p"


RESOLUTION_DIMENSIONS: dict[VideoResolution, tuple[int, int]] = {
    VideoResolution.P480: (854, 480),
    VideoResolution.P720: (1280, 720),
    VideoResolution.P1080: (1920, 1080),
}

ALLOWED_DURATIONS: tuple[int, ...] = (5, 10, 15, 30, 60)

STYLE_PROMPT_MODIFIERS: dict[VideoStyle, str] = {
    VideoStyle.REALISTIC: "photorealistic 35mm photography, natural lighting, authentic textures, lifelike motion",
    VideoStyle.CINEMATIC: "cinematic anamorphic lens, dramatic volumetric lighting, film color grading, smooth camera dolly",
    VideoStyle.ANIME: "high-budget theatrical Japanese anime, crisp cel shading, expressive dynamic lighting, fluid animation",
    VideoStyle.CARTOON_3D: "stylized 3D animated feature film, Pixar-grade subsurface scattering, soft rim lighting, expressive motion",
    VideoStyle.FANTASY: "epic dark fantasy world, bioluminescent magical atmosphere, mystical volumetric particles, sweeping aerial shot",
    VideoStyle.NATURE: "ultra-detailed wildlife and landscape cinematography, golden hour atmosphere, crisp natural motion, documentary film",
}


class JobStatus(str, Enum):
    QUEUED = "queued"
    PROCESSING = "processing"
    STITCHING = "stitching"
    COMPLETED = "completed"
    FAILED = "failed"
    UNAVAILABLE = "unavailable"


class TextToVideoRequest(BaseModel):
    prompt: str = Field(..., min_length=3, max_length=1000)
    negative_prompt: Optional[str] = Field(default=None, max_length=500)
    style: VideoStyle = VideoStyle.CINEMATIC
    duration_seconds: int = Field(default=5)
    resolution: VideoResolution = VideoResolution.P720
    seed: Optional[int] = Field(default=None, ge=0, le=2_147_483_647)


class HardwareStatusResponse(BaseModel):
    status: str
    gpu_available: bool
    gpu_name: Optional[str] = None
    vram_gb: Optional[float] = None
    ffmpeg_available: bool
    ffmpeg_version: Optional[str] = None
    diffusers_available: bool
    t2v_model_id: str
    i2v_model_id: str
    supported_resolutions: list[VideoResolution]
    supported_durations: list[int]
    ready_for_generation: bool
    message: str


class JobResponse(BaseModel):
    job_id: str
    mode: GenerationMode
    prompt: str
    negative_prompt: Optional[str] = None
    style: VideoStyle
    duration_seconds: int
    resolution: VideoResolution
    clip_count: int
    status: JobStatus
    progress: int = Field(ge=0, le=100)
    stage_label: str
    model_id: Optional[str] = None
    error_code: Optional[str] = None
    error_message: Optional[str] = None
    video_url: Optional[str] = None
    thumbnail_url: Optional[str] = None
    created_at: str
    updated_at: str


class JobListResponse(BaseModel):
    jobs: list[JobResponse]


class StyleDescriptor(BaseModel):
    id: VideoStyle
    title: str
    subtitle: str
    prompt_keywords: str
    recommended_model_license: str


class PromptSuggestion(BaseModel):
    id: str
    title: str
    prompt: str
    style: VideoStyle
    mode: GenerationMode
    recommended_duration: int
