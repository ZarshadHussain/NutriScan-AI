package com.example.nutriscan;

import org.json.JSONObject;

public class GeminiHelper {

    public interface Callback {
        void onSuccess(JSONObject result);
        void onError(String message);
    }

    public interface TextCallback {
        void onSuccess(String text);
        void onError(String message);
    }
}