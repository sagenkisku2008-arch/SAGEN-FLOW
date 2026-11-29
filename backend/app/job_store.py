"""SQLite-backed job persistence for SAGEN AI VIDEO backend."""

from __future__ import annotations

import sqlite3
from datetime import datetime, timezone
from pathlib import Path
from typing import Optional

from .models import (
    GenerationMode,
    JobResponse,
    JobStatus,
    VideoResolution,
    VideoStyle,
)


def _utc_now_iso() -> str:
    return datetime.now(timezone.utc).isoformat()


class JobStore:
    def __init__(self, db_path: Path) -> None:
        self._db_path = db_path
        self._init_schema()

    def _connect(self) -> sqlite3.Connection:
        conn = sqlite3.connect(self._db_path, check_same_thread=False)
        conn.row_factory = sqlite3.Row
        return conn

    def _init_schema(self) -> None:
        with self._connect() as conn:
            conn.execute(
                """
                CREATE TABLE IF NOT EXISTS jobs (
                    job_id TEXT PRIMARY KEY,
                    mode TEXT NOT NULL,
                    prompt TEXT NOT NULL,
                    negative_prompt TEXT,
                    style TEXT NOT NULL,
                    duration_seconds INTEGER NOT NULL,
                    resolution TEXT NOT NULL,
                    clip_count INTEGER NOT NULL,
                    status TEXT NOT NULL,
                    progress INTEGER NOT NULL,
                    stage_label TEXT NOT NULL,
                    model_id TEXT,
                    error_code TEXT,
                    error_message TEXT,
                    source_image_path TEXT,
                    output_video_path TEXT,
                    thumbnail_path TEXT,
                    created_at TEXT NOT NULL,
                    updated_at TEXT NOT NULL
                )
                """
            )
            conn.commit()

    def create_job(
        self,
        job_id: str,
        mode: GenerationMode,
        prompt: str,
        negative_prompt: Optional[str],
        style: VideoStyle,
        duration_seconds: int,
        resolution: VideoResolution,
        clip_count: int,
        model_id: Optional[str],
        source_image_path: Optional[str] = None,
    ) -> JobResponse:
        now = _utc_now_iso()
        with self._connect() as conn:
            conn.execute(
                """
                INSERT INTO jobs (
                    job_id, mode, prompt, negative_prompt, style, duration_seconds,
                    resolution, clip_count, status, progress, stage_label, model_id,
                    source_image_path, created_at, updated_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                (
                    job_id,
                    mode.value,
                    prompt,
                    negative_prompt,
                    style.value,
                    duration_seconds,
                    resolution.value,
                    clip_count,
                    JobStatus.QUEUED.value,
                    0,
                    "Queued for open-source inference",
                    model_id,
                    source_image_path,
                    now,
                    now,
                ),
            )
            conn.commit()
        return self.get_job(job_id)  # type: ignore[return-value]

    def update_job(
        self,
        job_id: str,
        *,
        status: Optional[JobStatus] = None,
        progress: Optional[int] = None,
        stage_label: Optional[str] = None,
        error_code: Optional[str] = None,
        error_message: Optional[str] = None,
        output_video_path: Optional[str] = None,
        thumbnail_path: Optional[str] = None,
    ) -> Optional[JobResponse]:
        fields: list[str] = ["updated_at = ?"]
        values: list[object] = [_utc_now_iso()]

        if status is not None:
            fields.append("status = ?")
            values.append(status.value)
        if progress is not None:
            fields.append("progress = ?")
            values.append(max(0, min(100, progress)))
        if stage_label is not None:
            fields.append("stage_label = ?")
            values.append(stage_label)
        if error_code is not None:
            fields.append("error_code = ?")
            values.append(error_code)
        if error_message is not None:
            fields.append("error_message = ?")
            values.append(error_message)
        if output_video_path is not None:
            fields.append("output_video_path = ?")
            values.append(output_video_path)
        if thumbnail_path is not None:
            fields.append("thumbnail_path = ?")
            values.append(thumbnail_path)

        values.append(job_id)
        with self._connect() as conn:
            conn.execute(f"UPDATE jobs SET {', '.join(fields)} WHERE job_id = ?", values)
            conn.commit()
        return self.get_job(job_id)

    def get_job(self, job_id: str) -> Optional[JobResponse]:
        with self._connect() as conn:
            row = conn.execute("SELECT * FROM jobs WHERE job_id = ?", (job_id,)).fetchone()
        return self._row_to_response(row) if row else None

    def get_job_paths(self, job_id: str) -> Optional[dict[str, Optional[str]]]:
        with self._connect() as conn:
            row = conn.execute(
                "SELECT source_image_path, output_video_path, thumbnail_path FROM jobs WHERE job_id = ?",
                (job_id,),
            ).fetchone()
        if not row:
            return None
        return {
            "source_image_path": row["source_image_path"],
            "output_video_path": row["output_video_path"],
            "thumbnail_path": row["thumbnail_path"],
        }

    def list_jobs(self, limit: int = 100) -> list[JobResponse]:
        with self._connect() as conn:
            rows = conn.execute(
                "SELECT * FROM jobs ORDER BY created_at DESC LIMIT ?",
                (max(1, min(limit, 500)),),
            ).fetchall()
        return [self._row_to_response(row) for row in rows]

    def delete_job(self, job_id: str) -> bool:
        with self._connect() as conn:
            cursor = conn.execute("DELETE FROM jobs WHERE job_id = ?", (job_id,))
            conn.commit()
            return cursor.rowcount > 0

    @staticmethod
    def _row_to_response(row: sqlite3.Row) -> JobResponse:
        job_id = row["job_id"]
        has_video = bool(row["output_video_path"])
        has_thumb = bool(row["thumbnail_path"])
        return JobResponse(
            job_id=job_id,
            mode=GenerationMode(row["mode"]),
            prompt=row["prompt"],
            negative_prompt=row["negative_prompt"],
            style=VideoStyle(row["style"]),
            duration_seconds=int(row["duration_seconds"]),
            resolution=VideoResolution(row["resolution"]),
            clip_count=int(row["clip_count"]),
            status=JobStatus(row["status"]),
            progress=int(row["progress"]),
            stage_label=row["stage_label"],
            model_id=row["model_id"],
            error_code=row["error_code"],
            error_message=row["error_message"],
            video_url=f"/api/v1/jobs/{job_id}/video" if has_video else None,
            thumbnail_url=f"/api/v1/jobs/{job_id}/thumbnail" if has_thumb else None,
            created_at=row["created_at"],
            updated_at=row["updated_at"],
        )
