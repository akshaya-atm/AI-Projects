package com.akshaya.emailsummariser_generic;
import io.github.cdimascio.dotenv.Dotenv;

public record ModelProvider(String modelName, String baseUrl, String apiKey) {

    public static ModelProvider ollama(Dotenv dotenv) {
        return new ModelProvider(
                dotenv.get("OLLAMA_MODEL_NAME"),
                dotenv.get("OLLAMA_BASE_URL"),
                dotenv.get("OLLAMA_API_KEY")
        );
    }

    public static ModelProvider gemini(Dotenv dotenv) {
        return new ModelProvider(
                dotenv.get("GEMINI_MODEL_NAME"),
                dotenv.get("GEMINI_BASE_URL"),
                dotenv.get("GEMINI_API_KEY")
        );
    }
}