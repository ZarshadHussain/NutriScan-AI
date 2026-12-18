package com.example.nutriscan;
import com.example.nutriscan.BuildConfig;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Base64;
import okhttp3.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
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

    public static void askText(String prompt, TextCallback cb) {
        new Thread(() -> {
            try {
                JSONArray parts = new JSONArray().put(new JSONObject().put("text", prompt));
                JSONObject body = new JSONObject().put("contents",
                        new JSONArray().put(new JSONObject().put("parts", parts)));

                Request request = new Request.Builder()
                        .url(URL)
                        .addHeader("x-goog-api-key", BuildConfig.GEMINI_API_KEY)
                        .post(RequestBody.create(body.toString(), MediaType.parse("application/json")))
                        .build();

                try (Response response = client.newCall(request).execute()) {
                    String resp = response.body() != null ? response.body().string() : "";
                    if (!response.isSuccessful()) {
                        cb.onError("API error " + response.code() + ": " + resp);
                        return;
                    }
                    String text = new JSONObject(resp)
                            .getJSONArray("candidates").getJSONObject(0)
                            .getJSONObject("content").getJSONArray("parts")
                            .getJSONObject(0).getString("text");
                    cb.onSuccess(text.trim());
                }
            } catch (Exception e) {
                cb.onError(e.getMessage() == null ? "Unknown error" : e.getMessage());
            }
        }).start();

    }
    public static void analyzeText(String description, Callback cb) {
        String prompt = "You are a nutrition expert. The user described food or a nutrition label: \""
                + description + "\". Respond with ONLY a JSON object in exactly this format: "
                + "{\"foodName\":\"...\",\"servingSize\":\"...\",\"calories\":number,\"protein\":number,"
                + "\"carbs\":number,\"fats\":number,\"advice\":\"one short healthy-eating tip\"}. "
                + "Protein, carbs and fats in grams.";
        askText(prompt, new TextCallback() {
            @Override
            public void onSuccess(String text) {
                try {
                    String t = text.replace("```json", "").replace("```", "").trim();
                    cb.onSuccess(new JSONObject(t));
                } catch (Exception e) {
                    cb.onError("Could not understand AI reply");
                }
            }

            @Override
            public void onError(String message) { cb.onError(message); }
        });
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

    public static void analyze(Context ctx, Uri uri, Callback cb) {
        new Thread(() -> {
            try {
                String base64 = encodeImage(ctx, uri);

                JSONObject inline = new JSONObject()
                        .put("mime_type", "image/jpeg")
                        .put("data", base64);
                JSONArray parts = new JSONArray()
                        .put(new JSONObject().put("text", PROMPT))
                        .put(new JSONObject().put("inline_data", inline));
                JSONObject body = new JSONObject()
                        .put("contents", new JSONArray().put(new JSONObject().put("parts", parts)))
                        .put("generationConfig", new JSONObject().put("response_mime_type", "application/json"));

                Request request = new Request.Builder()
                        .url(URL)
                        .addHeader("x-goog-api-key", BuildConfig.GEMINI_API_KEY)
                        .post(RequestBody.create(body.toString(), MediaType.parse("application/json")))
                        .build();

                try (Response response = client.newCall(request).execute()) {
                    String resp = response.body() != null ? response.body().string() : "";
                    if (!response.isSuccessful()) {
                        cb.onError("API error " + response.code() + ": " + resp);
                        return;
                    }
                    String text = new JSONObject(resp)
                            .getJSONArray("candidates").getJSONObject(0)
                            .getJSONObject("content").getJSONArray("parts")
                            .getJSONObject(0).getString("text");
                    cb.onSuccess(new JSONObject(text.trim()));
                }
            } catch (Exception e) {
                cb.onError(e.getMessage() == null ? "Unknown error" : e.getMessage());
            }
        }).start();
    }

    private static String encodeImage(Context ctx, Uri uri) throws IOException {
        InputStream in = ctx.getContentResolver().openInputStream(uri);
        Bitmap bmp = BitmapFactory.decodeStream(in);
        if (in != null) in.close();

        int max = 1024;
        float scale = Math.min(1f, (float) max / Math.max(bmp.getWidth(), bmp.getHeight()));
        Bitmap small = Bitmap.createScaledBitmap(bmp,
                Math.round(bmp.getWidth() * scale), Math.round(bmp.getHeight() * scale), true);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        small.compress(Bitmap.CompressFormat.JPEG, 85, out);
        return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
    }
}