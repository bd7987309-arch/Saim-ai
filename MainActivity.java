package com.bilalai.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.text.InputType;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private EditText keyInput, messageInput;
    private LinearLayout chatArea;
    private Button sendButton;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final String model = "gemini-3.5-flash-lite";

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().setStatusBarColor(Color.rgb(15, 23, 42));
        getWindow().setNavigationBarColor(Color.rgb(15, 23, 42));

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(16), dp(16), dp(16), dp(12));
        page.setBackgroundColor(Color.rgb(241, 245, 249));

        TextView title = new TextView(this);
        title.setText("🤖  Bilal AI");
        title.setTextSize(26);
        title.setTextColor(Color.rgb(15, 23, 42));
        title.setGravity(Gravity.CENTER_VERTICAL);
        title.setPadding(0, dp(4), 0, dp(10));
        title.setTypeface(null, 1);
        page.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("آپ کا ذاتی AI اسسٹنٹ");
        subtitle.setTextSize(15);
        subtitle.setTextColor(Color.DKGRAY);
        page.addView(subtitle);

        keyInput = new EditText(this);
        keyInput.setSingleLine(true);
        keyInput.setHint("اپنی Gemini API key یہاں درج کریں");
        keyInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        keyInput.setText(getPreferences(0).getString("api_key", ""));
        page.addView(keyInput, new LinearLayout.LayoutParams(-1, dp(52)));

        Button saveKey = new Button(this);
        saveKey.setText("API Key محفوظ کریں");
        page.addView(saveKey);
        saveKey.setOnClickListener(v -> {
            getPreferences(0).edit().putString("api_key", keyInput.getText().toString().trim()).apply();
            Toast.makeText(this, "Key اس فون میں محفوظ ہو گئی", Toast.LENGTH_SHORT).show();
        });

        ScrollView scroll = new ScrollView(this);
        chatArea = new LinearLayout(this);
        chatArea.setOrientation(LinearLayout.VERTICAL);
        chatArea.setPadding(0, dp(10), 0, dp(10));
        scroll.addView(chatArea);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(-1, 0, 1);
        scrollParams.setMargins(0, dp(8), 0, dp(8));
        page.addView(scroll, scrollParams);

        addBubble("السلام علیکم! میں Bilal AI ہوں۔ مجھ سے اردو یا انگلش میں سوال پوچھیں۔", false);

        LinearLayout composer = new LinearLayout(this);
        composer.setOrientation(LinearLayout.HORIZONTAL);
        messageInput = new EditText(this);
        messageInput.setHint("اپنا سوال لکھیں...");
        messageInput.setMinLines(1);
        messageInput.setMaxLines(4);
        composer.addView(messageInput, new LinearLayout.LayoutParams(0, -2, 1));
        sendButton = new Button(this);
        sendButton.setText("بھیجیں");
        composer.addView(sendButton);
        page.addView(composer);

        setContentView(page);
        sendButton.setOnClickListener(v -> sendMessage());
    }

    private void sendMessage() {
        String prompt = messageInput.getText().toString().trim();
        String apiKey = keyInput.getText().toString().trim();
        if (prompt.isEmpty()) return;
        if (apiKey.isEmpty()) {
            Toast.makeText(this, "پہلے Gemini API key درج کریں", Toast.LENGTH_LONG).show();
            return;
        }
        messageInput.setText("");
        addBubble(prompt, true);
        sendButton.setEnabled(false);
        addBubble("جواب تیار ہو رہا ہے…", false);

        executor.execute(() -> {
            String answer;
            try {
                answer = askGemini(apiKey, prompt);
            } catch (Exception e) {
                answer = "معذرت، جواب حاصل نہیں ہو سکا۔ اپنی API key اور انٹرنیٹ چیک کریں۔ تفصیل: " + e.getMessage();
            }
            final String result = answer;
            runOnUiThread(() -> {
                // Remove the temporary loading bubble.
                if (chatArea.getChildCount() > 0) chatArea.removeViewAt(chatArea.getChildCount() - 1);
                addBubble(result, false);
                sendButton.setEnabled(true);
            });
        });
    }

    private String askGemini(String key, String prompt) throws Exception {
        URL url = new URL("https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent?key=" + key);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setConnectTimeout(20000);
        conn.setReadTimeout(45000);
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");

        JSONObject part = new JSONObject();
        part.put("text", "You are Bilal AI, a helpful assistant. Reply in the language used by the user, especially Urdu when they write Urdu. Be clear and friendly.\n\nUser: " + prompt);
        JSONObject content = new JSONObject();
        content.put("parts", new JSONArray().put(part));
        JSONObject body = new JSONObject();
        body.put("contents", new JSONArray().put(content));

        try (OutputStream os = conn.getOutputStream()) {
            os.write(body.toString().getBytes(StandardCharsets.UTF_8));
        }
        int status = conn.getResponseCode();
        InputStream stream = status >= 200 && status < 300 ? conn.getInputStream() : conn.getErrorStream();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int n;
        while ((n = stream.read(buffer)) != -1) out.write(buffer, 0, n);
        String response = new String(out.toByteArray(), StandardCharsets.UTF_8);
        conn.disconnect();
        if (status < 200 || status >= 300) throw new Exception("API error " + status + ": " + response);
        JSONObject json = new JSONObject(response);
        return json.getJSONArray("candidates").getJSONObject(0)
                .getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text");
    }

    private void addBubble(String text, boolean user) {
        TextView bubble = new TextView(this);
        bubble.setText(text);
        bubble.setTextSize(16);
        bubble.setTextColor(user ? Color.WHITE : Color.rgb(15, 23, 42));
        bubble.setPadding(dp(13), dp(11), dp(13), dp(11));
        bubble.setBackgroundColor(user ? Color.rgb(37, 99, 235) : Color.WHITE);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, dp(5), 0, dp(5));
        chatArea.addView(bubble, params);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
