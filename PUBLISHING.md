# Publishing to a Docker Registry

To run the bot on your VPS without having the source code there (like `n8n`), you need to "Push" the image from your laptop to a registry, and then "Pull" it from your VPS.

## Option 1: Using Docker Hub (Easiest)

1. **Create an account** at [hub.docker.com](https://hub.docker.com/).
2. **Login** on your laptop:
   ```bash
   docker login
   ```
3. **Build and Tag** the image (with Multi-arch support):
   Since your Mac uses Apple Silicon (ARM64) and most VPS use Intel/AMD (AMD64), you should build for both:
   ```bash
   # Create a new builder that supports multi-arch (only need to do this once)
   docker buildx create --use

   # Build and push for both platforms (AMD64 and ARM64)
   docker buildx build --platform linux/amd64,linux/arm64 -t anjoismysign/dizzy-bot --push .
   ```

## Option 2: Using Google Artifact Registry (GCP Native)

Since you are using Google Cloud, you can use their registry:

1. **Enable the API** and create a repository in the Google Cloud Console.
2. **Configure Docker** to use gcloud:
   ```bash
   gcloud auth configure-docker us-central1-docker.pkg.dev
   ```
3. **Build, Tag and Push**:
   ```bash
   docker build -t us-central1-docker.pkg.dev/your-project-id/your-repo/dizzy-bot .
   docker push us-central1-docker.pkg.dev/your-project-id/your-repo/dizzy-bot
   ```

---

## Once Pushed...

On your VPS, you won't need the code anymore. You only need to run:

```bash
docker run -d \
  --name dizzy-bot \
  -v $(pwd)/data:/app/data \
  -e DISCORD_TOKEN=... \
  -e ORCHESTRATOR_API_KEY=... \
  -e UNDERLYING_API_KEY=... \
  anjoismysign/dizzy-bot
```
