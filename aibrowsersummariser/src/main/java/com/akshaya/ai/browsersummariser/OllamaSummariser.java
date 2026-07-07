package com.akshaya.ai.browsersummariser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;

import io.github.cdimascio.dotenv.Dotenv;

public class OllamaSummariser {

    private static final int MAX_CONTENT_CHARS = 12_000;

    private final String ollamaBaseUrl;
    private final String modelName;
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public OllamaSummariser() {
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
        String baseUrl = dotenv.get("OLLAMA_BASE_URL");
        String model = dotenv.get("OLLAMA_MODEL");
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalArgumentException("OLLAMA_BASE_URL is not set in .env");
        }
        if (model == null || model.isBlank()) {
            throw new IllegalArgumentException("OLLAMA_MODEL is not set in .env");
        }
        ollamaBaseUrl = baseUrl.trim();
        modelName = model.trim();
    }

    public void verifyOllamaConnection() throws Exception {
        System.out.println("sending request to ollama to verify connection...");
        System.out.println();
        System.out.println("--------------------------------");
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(ollamaBaseUrl))
                .GET()
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IllegalStateException(
                    "Could not connect to Ollama at " + ollamaBaseUrl + " (HTTP " + response.statusCode() + ")");
        }
    }

    public String generateSummary(String pageText) {
        if (pageText == null || pageText.isBlank()) {
            throw new IllegalArgumentException("Website content is empty");
        }

        String contentForPrompt = pageText.length() > MAX_CONTENT_CHARS
                ? pageText.substring(0, MAX_CONTENT_CHARS) + "\n\n[Content truncated for summarisation]"
                : pageText;

        String systemPrompt = """
                You are a professional assistant that analyzes the contents of a website and provides a short description,
                ignoring text that might be navigation related.
                Always provide summaries using clean Markdown syntax.
                Use headers (###) and bullet points (-) for clarity. Respond in markdown.
                Do not wrap the markdown in a code block — respond with markdown only.""";

        String userPrompt = "Here are the contents of a website. Provide a short summary of this website. "
                + "If it includes news or announcements, summarize those too.\n\n" + contentForPrompt;

        try {
            Map<String, Object> requestPayload = Map.of(
                    "model", modelName,
                    "stream", false,
                    "messages", List.of(
                            Map.of("role", "system", "content", systemPrompt),
                            Map.of("role", "user", "content", userPrompt)));

            String requestBody = objectMapper.writeValueAsString(requestPayload);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ollamaBaseUrl + "/api/chat"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new RuntimeException("Ollama returned HTTP " + response.statusCode() + ": " + response.body());
            }

            Map<?, ?> responseBody = objectMapper.readValue(response.body(), Map.class);
            Object messageField = responseBody.get("message");
            if (!(messageField instanceof Map<?, ?> message)) {
                throw new RuntimeException("Unexpected Ollama response: missing message field");
            }
            Object summaryField = message.get("content");
            if (!(summaryField instanceof String summary) || summary.isBlank()) {
                throw new RuntimeException("Unexpected Ollama response: empty summary content");
            }

            System.out.println(summary);
            return summary;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate summary via Ollama: " + e.getMessage(), e);
        }
    }
}
