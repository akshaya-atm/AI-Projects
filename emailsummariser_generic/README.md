# Email Summariser (Generic)

A small Java application that summarises email content using LLMs, with pluggable backends. It talks to any **OpenAI-compatible chat completions API**, so it currently supports two providers out of the box:

- **Ollama** — for running local, open-source models
- **Gemini** — via Google's OpenAI-compatible endpoint

The goal of the "generic" design is that the same `EmailSummariser` class works against any provider, as long as `ModelProvider` gives it a base URL, model name, and API key.

## How it works

- **`ModelProvider`** — a record holding `modelName`, `baseUrl`, and `apiKey`. It has factory methods (`ModelProvider.ollama(dotenv)`, `ModelProvider.gemini(dotenv)`) that read the relevant values out of a `Dotenv` instance.
- **`EmailSummariser`** — wraps an `OpenAIClient` (via `openai-java`) configured with the provider's base URL and key, and exposes `summarizeEmail(String content)`, which sends the email as a user message with a system prompt instructing the model to summarise concisely and capture action items.
- **`App`** — the entry point. It loads environment variables via `Dotenv`, builds both an Ollama and a Gemini `ModelProvider`, and runs the same sample email through each, printing both summaries so you can compare outputs side by side.

## Requirements

- Java 25 (see `maven.compiler.release` in `pom.xml`)
- Maven
- One or both of:
  - [Ollama](https://ollama.com) running locally with a pulled model
  - A Gemini API key with access to the OpenAI-compatible endpoint

## Setup

1. Clone the repo and move into the project directory:
   ```bash
   git clone <your-repo-url>
   cd emailsummariser_generic
   ```

2. Copy the example environment file and fill in your own values:
   ```bash
   cp .env.example .env
   ```

3. Edit `.env` with your actual configuration:
   ```env
   # Gemini
   GEMINI_BASE_URL="https://generativelanguage.googleapis.com/v1beta/openai/"
   GEMINI_MODEL_NAME="gemini-2.0-flash"
   GEMINI_API_KEY="your-gemini-api-key"

   # Ollama
   OLLAMA_BASE_URL=http://localhost:11434/v1
   OLLAMA_MODEL_NAME="llama3"
   OLLAMA_API_KEY="ollama"
   ```
   > `OLLAMA_API_KEY` can be any non-empty placeholder string — Ollama doesn't validate it, but the OpenAI client requires the field to be set.

4. If using Ollama, make sure it's running and the model is pulled:
   ```bash
   ollama pull llama3
   ollama serve
   ```

## Running

Build and run with Maven:

```bash
mvn compile exec:java -Dexec.mainClass="com.akshaya.emailsummariser_generic.App"
```

Or run `App.java` directly from your IDE (VS Code / IntelliJ).

The app will print two summaries of the same sample email — one from Ollama, one from Gemini — so you can compare quality and speed across providers. If a provider isn't reachable or misconfigured, the app catches the error and prints a helpful message instead of crashing.

## Project structure

```
emailsummariser_generic/
├── pom.xml
├── .env.example
├── .env                # not committed — your local secrets
└── src/main/java/com/akshaya/emailsummariser_generic/
    ├── App.java             # entry point, demo runner
    ├── EmailSummariser.java # core summarisation logic
    └── ModelProvider.java   # provider config (Ollama / Gemini)
```

