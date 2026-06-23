package com.aistudyplanner.app.ai;

import com.aistudyplanner.app.ai.openai.OpenAiApi;
import com.aistudyplanner.app.ai.openai.OpenAiClient;
import com.aistudyplanner.app.ai.openai.OpenAiModels;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Response;

public class AiNotesSummarizer {

    public interface SummarizeCallback {
        void onResult(SummarizeResult result);
        void onError(String message);
    }

    public static class SummarizeResult {
        public final String summary;
        public final List<String> bulletPoints;
        public final List<String> keyPoints;

        public SummarizeResult(String summary, List<String> bulletPoints, List<String> keyPoints) {
            this.summary = summary;
            this.bulletPoints = bulletPoints;
            this.keyPoints = keyPoints;
        }
    }

    private static final String SYSTEM_PROMPT =
            "You are an AI study assistant. Analyze the provided notes and produce:\n" +
            "1. A concise summary (2-3 sentences)\n" +
            "2. 5-8 bullet points covering the main ideas\n" +
            "3. 3-5 key points (most critical takeaways)\n\n" +
            "Format your response exactly as:\n" +
            "SUMMARY:\n<summary text>\n\n" +
            "BULLETS:\n- point 1\n- point 2\n...\n\n" +
            "KEYPOINTS:\n- key 1\n- key 2\n...";

    public static String DEFAULT_API_KEY = "";

    public static void summarize(String apiKey, String content, SummarizeCallback callback) {
        String key = (apiKey == null || apiKey.isEmpty()) ? DEFAULT_API_KEY : apiKey;
        if (key.isEmpty()) {
            callback.onError("OpenAI API key not configured. Set it in Settings.");
            return;
        }
        if (content == null || content.trim().isEmpty()) {
            callback.onError("No content to summarize.");
            return;
        }

        new Thread(() -> {
            try {
                OpenAiApi api = OpenAiClient.getApi();

                List<OpenAiModels.Message> messages = new ArrayList<>();
                messages.add(new OpenAiModels.Message("system", SYSTEM_PROMPT));
                messages.add(new OpenAiModels.Message("user",
                        "Please summarize the following notes:\n\n" + content));

                OpenAiModels.ChatRequest request = new OpenAiModels.ChatRequest(
                        "gpt-3.5-turbo", messages, 0.3, 1000
                );

                Response<OpenAiModels.ChatResponse> response = api.createChatCompletion(
                        "Bearer " + key, "application/json", request
                ).execute();

                if (response.isSuccessful() && response.body() != null) {
                    OpenAiModels.ChatResponse body = response.body();
                    if (body.error != null) {
                        callback.onError("API Error: " + body.error.message);
                        return;
                    }
                    if (body.choices != null && !body.choices.isEmpty()) {
                        String text = body.choices.get(0).message.content;
                        callback.onResult(parseResult(text));
                    } else {
                        callback.onError("No response from AI");
                    }
                } else {
                    String err = response.errorBody() != null
                            ? response.errorBody().string() : "Unknown error";
                    callback.onError("API Error (" + response.code() + "): " + err);
                }
            } catch (Exception e) {
                callback.onError("Network error: " + e.getMessage());
            }
        }).start();
    }

    private static SummarizeResult parseResult(String text) {
        String summary = "";
        List<String> bullets = new ArrayList<>();
        List<String> keyPoints = new ArrayList<>();

        String[] sections = text.split("(?=SUMMARY:|BULLETS:|KEYPOINTS:)");
        for (String section : sections) {
            section = section.trim();
            if (section.startsWith("SUMMARY:")) {
                summary = section.replace("SUMMARY:", "").trim();
            } else if (section.startsWith("BULLETS:")) {
                String[] lines = section.replace("BULLETS:", "").trim().split("\n");
                for (String line : lines) {
                    String l = line.replaceAll("^[-*•]\\s*", "").trim();
                    if (!l.isEmpty()) bullets.add(l);
                }
            } else if (section.startsWith("KEYPOINTS:")) {
                String[] lines = section.replace("KEYPOINTS:", "").trim().split("\n");
                for (String line : lines) {
                    String l = line.replaceAll("^[-*•]\\s*", "").trim();
                    if (!l.isEmpty()) keyPoints.add(l);
                }
            }
        }

        if (summary.isEmpty() && bullets.isEmpty() && keyPoints.isEmpty()) {
            String[] lines = text.split("\n");
            StringBuilder sb = new StringBuilder();
            List<String> allPoints = new ArrayList<>();
            for (String line : lines) {
                String l = line.trim();
                if (l.startsWith("-") || l.startsWith("*") || l.startsWith("•")) {
                    allPoints.add(l.replaceAll("^[-*•]\\s*", "").trim());
                } else if (!l.isEmpty()) {
                    if (sb.length() > 0) sb.append(" ");
                    sb.append(l);
                }
            }
            summary = sb.toString();
            bullets = allPoints.size() > 5 ? allPoints.subList(0, 5) : allPoints;
            keyPoints = allPoints.size() > 3 ? allPoints.subList(0, 3) : allPoints;
        }

        return new SummarizeResult(summary, bullets, keyPoints);
    }
}
