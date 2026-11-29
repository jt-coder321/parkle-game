package com.jtcoder.parkle;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

// Parkle runs the game from GitHub Pages, so every new version published there reaches the app
// by itself. The site's service worker keeps a copy for playing offline.
public class MainActivity extends Activity {
    static final String HOME = "https://jt-coder321.github.io/parkle-game/";
    WebView web;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        s.setTextZoom(100);
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                if (u.toString().startsWith(HOME)) return false;
                try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (Exception e) { }
                return true;
            }
            @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) v.loadUrl("file:///android_asset/offline.html");
            }
        });
        setContentView(web);
        if (b != null) web.restoreState(b); else web.loadUrl(HOME);
    }

    @Override protected void onSaveInstanceState(Bundle out) { super.onSaveInstanceState(out); web.saveState(out); }
    // tell the game it went to the background so it pauses and goes quiet, even on phones where
    // the page does not get its own visibility event from the WebView
    void tellGame(boolean away) {
        try { web.evaluateJavascript("window.parklePause&&window.parklePause(" + away + ")", null); } catch (Exception e) { }
    }
    @Override protected void onPause() { tellGame(true); super.onPause(); web.onPause(); }
    @Override protected void onResume() { super.onResume(); web.onResume(); tellGame(false); }
    @Override public void onBackPressed() { moveTaskToBack(true); }
}
