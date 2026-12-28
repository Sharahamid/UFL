package com.tripndeal.uflentry;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/** Shows the entry form (assets/index.html) and sends entries to the Google Sheet. */
public class MainActivity extends Activity {
    private WebView web;
    private final Handler main = new Handler(Looper.getMainLooper());

    @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setTextZoom(100);                       // keep text compact even with large phone fonts
        web.setWebViewClient(new WebViewClient());
        web.addJavascriptInterface(new Bridge(), "Android");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }

    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack(); else super.onBackPressed();
    }

    private void reply(final String callbackId, final String json) {
        main.post(() -> web.evaluateJavascript(
                "window.__reply(" + JSONObject.quote(callbackId) + "," + JSONObject.quote(json) + ")", null));
    }

    private static String readAll(InputStream in) throws Exception {
        BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        StringBuilder b = new StringBuilder(); String line;
        while ((line = r.readLine()) != null) b.append(line).append('\n');
        r.close(); return b.toString();
    }

    /** GET that follows redirects (Google Apps Script answers through a redirect). */
    private static String httpGet(String url) throws Exception {
        for (int i = 0; i < 5; i++) {
            HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
            c.setInstanceFollowRedirects(false);
            c.setConnectTimeout(20000); c.setReadTimeout(30000);
            int code = c.getResponseCode();
            if (code >= 300 && code < 400) { url = c.getHeaderField("Location"); c.disconnect(); continue; }
            InputStream in = code >= 400 ? c.getErrorStream() : c.getInputStream();
            String body = in == null ? "" : readAll(in); c.disconnect(); return body;
        }
        throw new Exception("Too many redirects");
    }

    private static String httpPost(String url, String body) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setInstanceFollowRedirects(false);
        c.setConnectTimeout(20000); c.setReadTimeout(45000);
        c.setRequestMethod("POST"); c.setDoOutput(true);
        c.setRequestProperty("Content-Type", "text/plain; charset=utf-8");
        OutputStream o = c.getOutputStream(); o.write(body.getBytes(StandardCharsets.UTF_8)); o.close();
        int code = c.getResponseCode();
        if (code >= 300 && code < 400) { String loc = c.getHeaderField("Location"); c.disconnect(); return httpGet(loc); }
        InputStream in = code >= 400 ? c.getErrorStream() : c.getInputStream();
        String res = in == null ? "" : readAll(in); c.disconnect(); return res;
    }

    private class Bridge {
        @JavascriptInterface
        public void get(final String callbackId, final String url) {
            new Thread(() -> {
                try { reply(callbackId, httpGet(url)); }
                catch (Exception e) { reply(callbackId, "{\"ok\":false,\"error\":\"No connection. Check the internet and try again.\"}"); }
            }).start();
        }

        @JavascriptInterface
        public void post(final String callbackId, final String url, final String body) {
            new Thread(() -> {
                try { reply(callbackId, httpPost(url, body)); }
                catch (Exception e) { reply(callbackId, "{\"ok\":false,\"error\":\"No connection. Check the internet and try again.\"}"); }
            }).start();
        }
    }
}
