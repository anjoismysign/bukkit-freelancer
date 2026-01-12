# VPS Deployment Guide (Ubuntu)

This guide explains how to move your bot from your local machine to your Google Cloud VPS running Ubuntu.

## Step 1: Install Docker on the VPS

Run these commands on your VPS to install Docker and Docker Compose:

```bash
# Update system
sudo apt-get update
sudo apt-get upgrade -y

# Install Docker
curl -fsSL https://get.docker.com -o get-docker.sh
sudo sh get-docker.sh

# Install Docker Compose
sudo apt-get install -y docker-compose-plugin

# Add your user to the docker group so you don't need 'sudo' every time:
sudo usermod -aG docker $USER
# IMPORTANT: Log out and log back in for this to take effect!
# Or run this command to apply changes now:
newgrp docker
```

## Step 2: Get the Bot onto your VPS

### Pull from Registry
This requires you to have pushed the image first

Run the bot:
```bash
docker run -d \
--name dizzy-bot \
-v $(pwd)/data:/app/data \
-e DISCORD_TOKEN=... \
-e ORCHESTRATOR_API_KEY=... \
-e UNDERLYING_API_KEY=... \
anjoismysign/dizzy-bot
```

> [!IMPORTANT]
> If you see an error like `no matching manifest for linux/amd64`, it means you built the image on your Mac (ARM64) but the VPS needs AMD64. 
> To fix this, build the image using `docker buildx` as explained in [PUBLISHING.md](file:///Users/luisbenavides-naranjo/Documents/antigravity/dizzy/PUBLISHING.md).

## Step 3: Monitoring and Troubleshooting

### View Container Status
See if the bot is running, exited, or restarting:
```bash
docker ps -a --filter name=dizzy-bot
```

### View Logs (Live)
This is the most important command to see why the bot might be failing:
```bash
docker logs -f dizzy-bot
```

### Common Issues
- **Invalid Token**: Check the logs for `LoginException`.
- **Port/Data Issues**: If you see permission errors in logs, ensure the `./data` directory exists and has write permissions.
- **Bot Crashing**: If the container keeps restarting, the logs will show the stack trace.

## Step 4: Maintenance

- **Stop the bot**: `docker stop dizzy-bot`
- **Start it again**: `docker start dizzy-bot`
- **Remove and clean**: `docker rm -f dizzy-bot`
- **Update**: `docker pull anjoismysign/dizzy-bot` and then run the `docker run` command again.
