package com.akshaya.emailsummariser_generic;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.chat.completions.ChatCompletion;
import com.openai.models.chat.completions.ChatCompletionCreateParams;


public class EmailSummariser {
    public final OpenAIClient openAIClient;
    public final String modelName;

    public EmailSummariser(ModelProvider provider) {
        this.openAIClient = OpenAIOkHttpClient.builder()
                .baseUrl(provider.baseUrl())
                .apiKey(provider.apiKey())
                .build();

        this.modelName = provider.modelName();
    }
    public void summarizeEmail(String content){
        ChatCompletionCreateParams param = ChatCompletionCreateParams.builder()
                                            .model(modelName)   
                                            .addSystemMessage("You are an assistant that summarizes emails concisely, capturing the key action items and main points.")
                                            .addUserMessage(content)
                                            .build();
        ChatCompletion completion = openAIClient.chat().completions().create(param);
        System.out.println(completion.choices().get(0).message().content().orElse("Zero Response from the LLM"));
    }
}
