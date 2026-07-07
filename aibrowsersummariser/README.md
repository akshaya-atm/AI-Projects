# AI Browser Summariser

A simple Java command-line tool that reads a webpage and gives you an AI-generated summary of it — either using a **local Ollama model** (free, private, runs on your machine) or the **Gemini API** (cloud-hosted, needs an API key).

## How it works

1. You paste in a website URL.
2. [Jsoup](https://jsoup.org/) scrapes the page and strips out navigation, scripts, and other non-content clutter.
3. You pick a provider — Ollama or Gemini.
4. The cleaned page text is sent to the model with a system prompt (defines the assistant's role) and a user prompt (the actual page content), and it prints back a markdown summary.

## Requirements

- Java 21+
- Maven
- One of:
  - [Ollama](https://ollama.com) installed and running locally, with a model pulled (e.g. `ollama pull gemma3`)
  - A [Gemini API key](https://aistudio.google.com/apikey)

## Setup

1. Clone the repo and move into it:
   ```
   git clone <your-repo-url>
   cd aibrowsersummariser
   ```

2. Copy the example environment file and fill in your own values:
   ```
   cp .env.example .env
   ```
   Then edit `.env`:
   ```
   OLLAMA_BASE_URL=http://localhost:11434
   OLLAMA_MODEL=gemma3:latest

   GEMINI_API_KEY=your-actual-key-here
   GEMINI_MODEL=gemini-2.5-flash-lite
   ```
   > `.env` is gitignored — never commit your real API key.

3. If using Ollama, make sure it's running:
   ```
   ollama serve
   ```

## Running it

```
mvn compile exec:java
```

You'll be prompted like this:

```
Enter a website URL to summarize (or 'exit' to quit): https://example.com
Choose a provider:
1. Gemini
2. Ollama
Enter choice (1 or 2): 2
```

The summary prints straight to the console. It keeps looping so you can summarize another page — type `exit` or `quit` to stop.

## Project structure

```
src/main/java/com/akshaya/ai/browsersummariser/
├── BrowserSummariserApp.java   # entry point, handles user input and the menu loop
├── WebScraper.java             # scrapes and cleans page text with Jsoup
├── OllamaSummariser.java       # sends prompts to a local Ollama model
└── GeminiSummariser.java       # sends prompts to the Gemini API
```

## Notes

- Page content is truncated to ~12,000 characters before being sent to the model, to keep requests reasonably sized.
