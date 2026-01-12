# Dizzy Discord Bot (Docker Edition)

This Discord bot is built with JDA and can be easily deployed using Docker. It includes on-the-fly plugin compilation and persistent storage for configurations and user projects.

## Prerequisites

- [Docker](https://www.docker.com/products/docker-desktop/)
- [Docker Compose](https://docs.docker.com/compose/install/)

## Setup Instructions

### Option A: Run with Docker Compose (Recommended)

1. Create a `.env` file in the root directory and add your API keys:

```env
DISCORD_TOKEN=your_discord_bot_token
ORCHESTRATOR_API_KEY=your_openai_or_openrouter_key
UNDERLYING_API_KEY=your_cerebras_or_other_key
```

2. To start the bot in headless mode (background), run:

```bash
docker-compose up -d
```

### Option B: Run with Direct Docker Command

If you prefer not to create a `.env` file, you can run the bot directly with this command (replace the values accordingly):

```bash
docker run -d \
  --name dizzy-bot \
  -v $(pwd)/data:/app/data \
  -e DISCORD_TOKEN=your_token \
  -e ORCHESTRATOR_API_KEY=your_key \
  -e UNDERLYING_API_KEY=your_key \
  dizzy-bot
```

### 3. Monitoring

You can check the logs to ensure everything is running correctly:

```bash
docker-compose logs -f
```

## Persistence and Data

All bot data is stored in the `./data` directory on your host machine. This includes:
- `configuration.yml`: Main bot configuration.
- `users/`: User-specific settings.
- `projects/`: Source code and compiled JARs for the generated plugins.

To backup your bot, simply copy the `./data` folder.

## Updating the Bot

To update to the latest version, run:

```bash
docker-compose down
docker-compose build
docker-compose up -d
```
