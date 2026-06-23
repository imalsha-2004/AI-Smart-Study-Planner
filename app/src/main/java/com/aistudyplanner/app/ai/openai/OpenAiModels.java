package com.aistudyplanner.app.ai.openai;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class OpenAiModels {

    public static class ChatRequest {
        @SerializedName("model") public String model;
        @SerializedName("messages") public List<Message> messages;
        @SerializedName("temperature") public double temperature;
        @SerializedName("max_tokens") public int maxTokens;

        public ChatRequest(String model, List<Message> messages, double temperature, int maxTokens) {
            this.model = model;
            this.messages = messages;
            this.temperature = temperature;
            this.maxTokens = maxTokens;
        }
    }

    public static class Message {
        @SerializedName("role") public String role;
        @SerializedName("content") public String content;

        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }
    }

    public static class ChatResponse {
        @SerializedName("id") public String id;
        @SerializedName("object") public String object;
        @SerializedName("created") public long created;
        @SerializedName("model") public String model;
        @SerializedName("choices") public List<Choice> choices;
        @SerializedName("usage") public Usage usage;
        @SerializedName("error") public ApiError error;
    }

    public static class Choice {
        @SerializedName("index") public int index;
        @SerializedName("message") public Message message;
        @SerializedName("finish_reason") public String finishReason;
    }

    public static class Usage {
        @SerializedName("prompt_tokens") public int promptTokens;
        @SerializedName("completion_tokens") public int completionTokens;
        @SerializedName("total_tokens") public int totalTokens;
    }

    public static class ApiError {
        @SerializedName("message") public String message;
        @SerializedName("type") public String type;
        @SerializedName("code") public String code;
    }
}
