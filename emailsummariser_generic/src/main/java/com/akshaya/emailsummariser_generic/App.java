package com.akshaya.emailsummariser_generic;

import com.openai.errors.OpenAIException;

import io.github.cdimascio.dotenv.Dotenv;

public class App {
    public static void main(String[] args) {
        Dotenv dotenv = Dotenv.load();

        String emailContent = "Hi Ak," +

                "We're following up to check in on your progress after your first mock interview. Continued practice helps you build your interviewing skills and keep them sharp."
                + "If you’ve been meaning to try another, now’s a good time to pick it back up."
                + "With credits, you’ll get:" + "◦ More interviews acrossroles like frontend, backend, system design"
                + "◦ Feedback that builds with each attempt"
                + "Keep practicing.Small steps add up. We’re here whenever you’re ready.Always rooting for you,HackerRank Team";
        ModelProvider ollamaModel = ModelProvider.ollama(dotenv);

        try {
            System.out.println();
            System.out.println("---------------------------------");
            EmailSummariser ollamaSummary = new EmailSummariser(ollamaModel);
            ollamaSummary.summarizeEmail(emailContent);

        } catch (OpenAIException e) {
            System.out.println("Could not reach " + ollamaModel.baseUrl() +
                    ". Is the server running? (" + e.getMessage() + ")");
        } catch (Exception e) {
            System.out.println("Something went wrong with " + ollamaModel.baseUrl() +
                    ": " + e.getMessage());
        }
        ModelProvider geminiModel = ModelProvider.gemini(dotenv);
        try {
            System.out.println();
            System.out.println("---------------------------------");
            EmailSummariser geminiSummary = new EmailSummariser(geminiModel);
            geminiSummary.summarizeEmail(emailContent);
        } catch (OpenAIException e) {
            System.out.println("Could not reach " + geminiModel.baseUrl() +
                    ". Is the server running? (" + e.getMessage() + ")");
        } catch (Exception e) {
            System.out.println("Something went wrong with " + geminiModel.baseUrl() +
                    ": " + e.getMessage());
        }

    }
}
