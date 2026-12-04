package com.textspectrum.keyboard;

import android.inputmethodservice.InputMethodService;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputConnection;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

public class TextSpectrumKeyboardService extends InputMethodService {

    private WebView webView;
    private int currentColor = 0xFF000000;

    @Override
    public View onCreateInputView() {
        webView = new WebView(this);
        // FIX 1: WRAP_CONTENT, not fixed 800 - lets Android measure the keyboard
        webView.setLayoutParams(new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        webView.setBackgroundColor(0xFF111111);
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        // OFFLINE LOCKS - keeps your privacy policy true - DO NOT REMOVE
        s.setBlockNetworkLoads(true);
        s.setBlockNetworkImage(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(false);
        // Prevent zooming issues - from Grok
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);

        webView.setWebViewClient(new WebViewClient());
        // FIX 2: Expose BOTH names, same bridge - HTML can call either Native or AndroidKeyboard
        KeyboardBridge bridge = new KeyboardBridge();
        webView.addJavascriptInterface(bridge, "Native");
        webView.addJavascriptInterface(bridge, "AndroidKeyboard");
        // Load your local file, no internet
        webView.loadUrl("file:///android_asset/TextSpectrum-Keyboard.html");
        return webView;
    }

    // This is what talks to WhatsApp, exactly like Gboard does
    public class KeyboardBridge {
        @JavascriptInterface
        public void sendKey(String text) {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.commitText(text, 1);
        }
        @JavascriptInterface
        public void deleteKey() {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.deleteSurroundingText(1, 0);
        }
        @JavascriptInterface
        public void enterKey() {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.sendKeyEvent(new android.view.KeyEvent(
                android.view.KeyEvent.ACTION_DOWN,
                android.view.KeyEvent.KEYCODE_ENTER));
        }
        @JavascriptInterface
        public void setColor(String hex) {
            try { currentColor = (int)Long.parseLong(hex.replace("#",""), 16) | 0xFF000000; } catch (Exception e) {}
        }
        // Also accept int, in case HTML sends int - does not break String version
        @JavascriptInterface
        public void setColor(int color) {
            currentColor = color;
        }
    }

    @Override
    public void onDestroy() {
        if (webView != null) {
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}