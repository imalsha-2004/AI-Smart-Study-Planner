package com.aistudyplanner.app.ai.openai;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface OpenAiApi {

    @POST("v1/chat/completions")
    Call<OpenAiModels.ChatResponse> createChatCompletion(
            @Header("Authorization") String bearerToken,
            @Header("Content-Type") String contentType,
            @Body OpenAiModels.ChatRequest request
    );
}
