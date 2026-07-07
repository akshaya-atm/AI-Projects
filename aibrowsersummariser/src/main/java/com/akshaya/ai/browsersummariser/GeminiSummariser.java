package com.akshaya.ai.browsersummariser;

import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;

import io.github.cdimascio.dotenv.Dotenv;

public class GeminiSummariser {

    private static final int MAX_CONTENT_CHARS = 12_000;
    private static final String DEFAULT_MODEL = "gemini-2.5-flash-lite";

    private final String modelName;
    private String apiKey;
    private Client client;

    public GeminiSummariser() {
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
        modelName = envOrDefault(dotenv, "GEMINI_MODEL", DEFAULT_MODEL);
    }

    public void initializeClient() {
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
        apiKey = dotenv.get("GEMINI_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalArgumentException("GEMINI_API_KEY is not set");
        }
        client = Client.builder().apiKey(apiKey.trim()).build();
    }

    public String generateSummary(String pageText) {
        System.out.println("sending request to gemini to generate summary...");
        System.out.println();
        System.out.println("--------------------------------");
       

        if (client == null) {
            throw new IllegalStateException("Gemini client is not initialized. Call initializeClient() first.");
        }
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

        Content systemInstruction = Content.builder()
                .role("system")
                .parts(Part.builder().text(systemPrompt).build())
                .build();

        GenerateContentConfig config = GenerateContentConfig.builder()
                .systemInstruction(systemInstruction)
                .build();

        GenerateContentResponse response = client.models.generateContent(modelName, userPrompt, config);
        String summary = response.text();
        if (summary == null || summary.isBlank()) {
            throw new RuntimeException("Gemini returned an empty summary");
        }

        System.out.println(summary);
        return summary;
    }

    private static String envOrDefault(Dotenv dotenv, String key, String defaultValue) {
        String value = dotenv.get(key);
        return value == null || value.isBlank() ? defaultValue : value.trim();
    }
}
