package com.notblox.android;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

/**
 * NotBlox WebView shell.
 *
 * Honest scope: this APK does not contain the game server or an offline copy
 * of the game. It opens the official playable pages at
 * https://www.notblox.online/play/test (and the other modes linked inside
 * the site, e.g. /play/obby). Loading the official origin matters: the
 * production game server only accepts WebSocket upgrades whose Origin is
 * https://www.notblox.online, so a self-hosted copy of the front-end would
 * be rejected by that server.
 *
 * Touch controls come from the upstream front-end itself
 * (front/components/GameHud.tsx renders, below the lg breakpoint, a left
 * joystick wired to InputManager.handleJoystickMove/Stop and a round Jump
 * button that sets inputState.s on touchstart and clears it on touchend;
 * front/game/ecs/system/OrbitCameraFollowSystem.ts uses camera-controls
 * with two/three-finger TOUCH_DOLLY). This shell only keeps the viewport
 * phone-sized, prevents browser pinch-zoom from stealing the gesture, and
 * makes the Jump button a little larger. Keyboard/mouse input is untouched.
 */
public class MainActivity extends Activity {

    private static final String START_URL = "https://www.notblox.online/play/test";
    private static final String OFFICIAL_HOST = "www.notblox.online";

    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        hideSystemUi();

        webView = new WebView(this);
        webView.setLayoutParams(new android.view.ViewGroup.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                android.view.ViewGroup.LayoutParams.MATCH_PARENT));

        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setDatabaseEnabled(true);
        webView.getSettings().setAllowFileAccess(false);
        webView.getSettings().setAllowContentAccess(false);
        webView.getSettings().setMediaPlaybackRequiresUserGesture(false);
        webView.getSettings().setLoadsImagesAutomatically(true);
        webView.getSettings().setUseWideViewPort(true);
        webView.getSettings().setLoadWithOverviewMode(true);
        // The game's own canvas handles pinch (camera zoom); don't let the
        // WebView browser zoom steal two-finger gestures.
        webView.getSettings().setSupportZoom(false);
        webView.getSettings().setBuiltInZoomControls(false);
        webView.getSettings().setDisplayZoomControls(false);
        webView.getSettings().setTextZoom(100);

        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String host = uri.getHost();
                if (host != null && host.equals(OFFICIAL_HOST) && "https".equals(uri.getScheme())) {
                    return false; // stay inside the WebView on the official site
                }
                // Anything else (Discord etc.) goes to the browser/external app.
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, uri));
                } catch (Exception ignored) {
                    // No handler available; nothing useful to do.
                }
                return true;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                hideSystemUi();
                injectTouchHelpers(view);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request,
                                        WebResourceError error) {
                super.onReceivedError(view, request, error);
                if (request.isForMainFrame()) {
                    Toast.makeText(MainActivity.this,
                            "Sem conexão com o servidor do NotBlox. Verifique a internet e tente de novo.",
                            Toast.LENGTH_LONG).show();
                }
            }
        });

        setContentView(webView);
        webView.loadUrl(START_URL);
    }

    private void injectTouchHelpers(WebView view) {
        // Defensive only: the official page already ships a viewport meta and
        // its own mobile controls. We (1) guarantee touch-action:none on the
        // canvas so one-finger drags rotate the camera instead of scrolling
        // the page, and (2) enlarge the upstream Jump button a bit for thumbs.
        String js =
            "(function(){" +
            "  var c=document.querySelector('canvas');" +
            "  if(c){c.style.touchAction='none';}" +
            "  var btns=document.querySelectorAll('button');" +
            "  for(var i=0;i<btns.length;i++){" +
            "    if(btns[i].textContent && btns[i].textContent.trim()==='Jump'){" +
            "      btns[i].style.width='112px';btns[i].style.height='112px';" +
            "      btns[i].style.fontSize='18px';" +
            "    }" +
            "  }" +
            "})();";
        view.evaluateJavascript(js, null);
    }

    private void hideSystemUi() {
        View decor = getWindow().getDecorView();
        decor.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            hideSystemUi();
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
        }
        super.onDestroy();
    }
}
