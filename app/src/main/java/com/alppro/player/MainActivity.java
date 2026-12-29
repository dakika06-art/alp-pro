package com.alppro.player;

import android.app.Activity;
import android.os.Bundle;
import android.net.Uri;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.widget.Toast;

import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.common.PlaybackException;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

public class MainActivity extends Activity {

    private WebView webView;
    private ExoPlayer player;
    private PlayerView playerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        setContentView(webView);

        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setMixedContentMode(
            WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        );

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(
                WebView view, WebResourceRequest request
            ) {
                Uri uri = request.getUrl();

                if ("alppro".equals(uri.getScheme())) {
                    if (request.isForMainFrame()
                        && "play".equals(uri.getHost())) {
                        String url = uri.getQueryParameter("url");

                        if (url != null) {
                            openPlayer(url);
                        }
                    }
                    return true;
                }

                return false;
            }
        });

        webView.loadUrl(
            "https://dakika06-art.github.io/alp-pro/"
        );
    }

    private void openPlayer(String url) {
        Uri uri = Uri.parse(url);

        if (!"https".equalsIgnoreCase(uri.getScheme())
            && !"http".equalsIgnoreCase(uri.getScheme())) {
            return;
        }

        closePlayer();

        playerView = new PlayerView(this);
        player = new ExoPlayer.Builder(this).build();

        playerView.setPlayer(player);
        playerView.setUseController(true);
        setContentView(playerView);

        player.addListener(new Player.Listener() {
            @Override
            public void onPlayerError(
                PlaybackException error
            ) {
                Toast.makeText(
                    MainActivity.this,
                    "Yayin acilamadi.",
                    Toast.LENGTH_LONG
                ).show();
            }
        });

        player.setMediaItem(MediaItem.fromUri(uri));
        player.prepare();
        player.play();
    }

    private void closePlayer() {
        if (playerView != null) {
            playerView.setPlayer(null);
            playerView = null;
        }

        if (player != null) {
            player.release();
            player = null;
        }
    }

    @Override
    public void onBackPressed() {
        if (player != null) {
            closePlayer();
            setContentView(webView);
        } else if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();

        if (player != null) {
            closePlayer();
            setContentView(webView);
        }
    }

    @Override
    protected void onDestroy() {
        closePlayer();
        super.onDestroy();
    }
}
