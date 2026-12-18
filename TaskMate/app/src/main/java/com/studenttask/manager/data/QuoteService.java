package com.studenttask.manager.data;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** REST API integration: GET https://dummyjson.com/quotes/random */
public final class QuoteService {
    public interface Callback { void onResult(String text); }

    private static final String ENDPOINT = "https://dummyjson.com/quotes/random";
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();

    private QuoteService() { }

    public static void fetch(Callback callback) {
        Handler main = new Handler(Looper.getMainLooper());
        IO.execute(() -> {
            String result = null;
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL(ENDPOINT).openConnection();
                conn.setConnectTimeout(8000);
                conn.setReadTimeout(8000);
                if (conn.getResponseCode() == 200) {
                    StringBuilder body = new StringBuilder();
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                            conn.getInputStream(), StandardCharsets.UTF_8))) {
                        String line;
                        while ((line = reader.readLine()) != null) body.append(line);
                    }
                    JSONObject json = new JSONObject(body.toString());
                    result = "“" + json.getString("quote") + "”\n— "
                            + json.getString("author");
                }
            } catch (Exception ignored) {
                // No internet or bad response: the caller shows a fallback line.
            } finally {
                if (conn != null) conn.disconnect();
            }
            String text = result;
            main.post(() -> callback.onResult(text));
        });
    }
}
