"""Unit and API tests for SAGEN AI VIDEO FastAPI backend."""

from __future__ import annotations

import io
from pathlib import Path
from PIL import Image
from fastapi.testclient import TestClient

from app.config import Settings
from app.main import create_app


def _make_test_client(tmp_path: Path) -> TestClient:
    uploads = tmp_path / "uploads"
    outputs = tmp_path / "outputs"
    thumbs = tmp_path / "thumbnails"
    for d in (uploads, outputs, thumbs):
        d.mkdir(parents=True, exist_ok=True)
    settings = Settings(
        storage_dir=tmp_path,
        db_path=tmp_path / "test_jobs.sqlite3",
        uploads_dir=uploads,
        outputs_dir=outputs,
        thumbnails_dir=thumbs,
        t2v_model_id="Wan-AI/Wan2.1-T2V-1.3B-Diffusers",
        i2v_model_id="Wan-AI/Wan2.1-I2V-14B-480P-Diffusers",
        clip_seconds=5,
        default_fps=16,
        max_upload_bytes=5 * 1024 * 1024,
        allowed_origins=("http://localhost",),
        allow_cpu_inference=False,
    )
    return TestClient(create_app(settings))


def test_health_and_styles_endpoints(tmp_path: Path) -> None:
    client = _make_test_client(tmp_path)
    health = client.get("/api/v1/health")
    assert health.status_code == 200
    body = health.json()
    assert "gpu_available" in body
    assert "ffmpeg_available" in body
    assert body["supported_durations"] == [5, 10, 15, 30, 60]

    styles = client.get("/api/v1/styles")
    assert styles.status_code == 200
    assert len(styles.json()) == 6


def test_text_to_video_validates_duration_and_never_fakes_without_gpu(tmp_path: Path) -> None:
    client = _make_test_client(tmp_path)

    bad = client.post(
        "/api/v1/jobs/text-to-video",
        json={
            "prompt": "A neon skyline at dusk",
            "style": "cinematic",
            "duration_seconds": 99,
            "resolution": "720p",
        },
    )
    assert bad.status_code == 422

    resp = client.post(
        "/api/v1/jobs/text-to-video",
        json={
            "prompt": "A neon skyline at dusk with volumetric clouds",
            "style": "cinematic",
            "duration_seconds": 30,
            "resolution": "720p",
        },
    )
    assert resp.status_code == 202
    job_id = resp.json()["job_id"]
    assert resp.json()["clip_count"] == 6

    polled = client.get(f"/api/v1/jobs/{job_id}")
    assert polled.status_code == 200
    data = polled.json()
    # In CPU-only test environment without GPU/diffusers, backend must clearly mark unavailable (no fake video)
    if not client.get("/api/v1/health").json()["ready_for_generation"]:
        assert data["status"] == "unavailable"
        assert data["video_url"] is None
        assert data["error_message"]


def test_image_to_video_rejects_non_image_and_accepts_png(tmp_path: Path) -> None:
    client = _make_test_client(tmp_path)

    bad_upload = client.post(
        "/api/v1/jobs/image-to-video",
        files={"image": ("fake.txt", b"not an image", "text/plain")},
        data={"prompt": "Slow camera zoom", "style": "realistic", "duration_seconds": "5", "resolution": "480p"},
    )
    assert bad_upload.status_code == 400

    buf = io.BytesIO()
    Image.new("RGB", (64, 64), color=(20, 30, 60)).save(buf, format="PNG")
    good_upload = client.post(
        "/api/v1/jobs/image-to-video",
        files={"image": ("sample.png", buf.getvalue(), "image/png")},
        data={"prompt": "Slow cinematic orbit", "style": "fantasy", "duration_seconds": "15", "resolution": "480p"},
    )
    assert good_upload.status_code == 202
    assert good_upload.json()["clip_count"] == 3
