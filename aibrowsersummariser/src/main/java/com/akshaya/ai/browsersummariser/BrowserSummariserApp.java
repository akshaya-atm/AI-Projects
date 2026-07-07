package com.akshaya.ai.browsersummariser;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class BrowserSummariserApp {

    public static void main(String[] args) throws Exception {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        while (true) {
            try {   
        String websiteUrl = readUrl(reader);
        if (websiteUrl == null) {
            break;
        }
        String provider = readProvider(reader);

        WebScraper webScraper = new WebScraper();
        String pageText = webScraper.extractPageText(websiteUrl);

        switch (provider) {
            case "gemini" -> {
                GeminiSummariser geminiSummariser = new GeminiSummariser();
                geminiSummariser.initializeClient();
                geminiSummariser.generateSummary(pageText);
            }
            case "ollama" -> {
                OllamaSummariser ollamaSummariser = new OllamaSummariser();
                ollamaSummariser.verifyOllamaConnection();
                ollamaSummariser.generateSummary(pageText);
            }
            default -> throw new IllegalArgumentException(
                    "Unknown provider: " + provider + ". Use 'ollama' or 'gemini'.");
        }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            System.out.println("Please try again.");
        }
    }
    }

    private static String readUrl(BufferedReader reader) throws IOException {
        String url;
        do {
            System.out.println();
            System.out.println("--------------------------------");
            System.out.print("Enter a website URL to summarize(or 'exit' to quit): ");
            url = reader.readLine();
            if (url != null && (url.trim().equalsIgnoreCase("exit") || url.trim().equalsIgnoreCase("quit"))) {
                return null;
            }
        } while (url == null || url.isBlank());
        return url.trim();
    }

    private static String readProvider(BufferedReader reader) throws IOException {
        while (true) {
            System.out.println("Choose a provider:");
            System.out.println("1. Gemini");
            System.out.println("2. Ollama");
            System.out.print("Enter choice (1 or 2): ");
            String choice = reader.readLine();

            if (choice == null) {
                continue;
            }
            switch (choice.trim()) {
                case "1" -> { return "gemini"; }
                case "2" -> { return "ollama"; }
                default -> System.out.println("Invalid choice, please enter 1 or 2.");
            }
        }
    }
}