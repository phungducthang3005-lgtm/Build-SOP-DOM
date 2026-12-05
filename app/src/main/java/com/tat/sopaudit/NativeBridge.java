package com.tat.sopaudit;

import android.content.Context;
import android.webkit.JavascriptInterface;

public class NativeBridge {
    private final HttpEngine http;
    NativeBridge(Context ctx) { http = new HttpEngine(ctx); }
    @JavascriptInterface public String request(String json) { return http.request(json); }
    @JavascriptInterface public String version() { return "1.0.0"; }
    @JavascriptInterface public void clearSession() { http.clear(); }
}
