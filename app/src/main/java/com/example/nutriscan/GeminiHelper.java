package com.example.nutriscan;

import okhttp3.*;
import org.json.JSONObject;
import java.util.concurrent.TimeUnit;

public class GeminiHelper {

    public interface Callback {
        void onSuccess(JSONObject result);
        void onError(String message);
    }

    public interface TextCallback {
        void onSuccess(String text);
        void onError(String message);
    }

    private static final String MODEL = "gemini-3.5-flash-lite";
    private static final String URL =
            "https://generativelanguage.googleapis.com/v1beta/models/" + MODEL + ":generateContent";

    private static final String PROMPT =
            "You are a nutrition expert. Look at this food photo and respond with ONLY a JSON object, "
                    + "no extra text, in exactly this format: "
                    + "{\"foodName\":\"...\",\"servingSize\":\"...\",\"calories\":number,\"protein\":number,"
                    + "\"carbs\":number,\"fats\":number,\"advice\":\"one short healthy-eating tip\"}. "
                    + "Values for protein, carbs and fats are in grams. If the photo has no food, respond with "
                    + "{\"foodName\":\"Not food\",\"servingSize\":\"-\",\"calories\":0,\"protein\":0,\"carbs\":0,"
                    + "\"fats\":0,\"advice\":\"No food found in this photo\"}.";

    private static final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build();
}