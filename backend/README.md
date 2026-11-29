# SAGEN AI VIDEO — Open-Source FastAPI Backend

Open-source Text-to-Video and Image-to-Video render backend powered by **FastAPI**, **Hugging Face Diffusers** (Apache-2.0 models such as `Wan-AI/Wan2.1-T2V-1.3B-Diffusers` / `THUDM/CogVideoX-2b`), and **FFmpeg** clip stitching (supporting 5s, 10s, 15s, 30s, and 60s videos at 480p, 720p, and 1080p).

Zero paid AI APIs or proprietary endpoints are used. If a GPU, open-source model, or FFmpeg is unavailable, the backend explicitly reports `unavailable` with a diagnostic message instead of fabricating fake videos.

## Quick Start

1. Install **FFmpeg** on your host (`apt install ffmpeg` or `brew install ffmpeg`).
2. Create a virtual environment and install dependencies:

```bash
cd backend
python3 -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
```

3. Launch the FastAPI server:

```bash
uvicorn app.main:app --host 0.0.0.0 --port 8000
```

4. Connect from the **Sagen AI Video** Android app:
   - On Android Emulator, the default URL `http://10.0.2.2:8000` points directly to your host machine's `localhost:8000`.
   - On a physical Android device over Wi-Fi, open **Settings -> Backend API URL** and enter `http://<YOUR_LAN_IP>:8000`.

## Environment Variables

- `SAGEN_T2V_MODEL_ID`: Hugging Face Diffusers open-source Text-to-Video model ID (default: `Wan-AI/Wan2.1-T2V-1.3B-Diffusers`).
- `SAGEN_I2V_MODEL_ID`: Hugging Face Diffusers open-source Image-to-Video model ID (default: `Wan-AI/Wan2.1-I2V-14B-480P-Diffusers`).
- `SAGEN_STORAGE_DIR`: Directory for SQLite job store, uploads, thumbnails, and rendered MP4s (default: `./sagen_data`).
- `SAGEN_ALLOWED_ORIGINS`: Comma-separated CORS origins.
