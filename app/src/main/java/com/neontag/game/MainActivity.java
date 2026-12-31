package com.neontag.game;

import android.app.*;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebView;
import java.io.*;
import java.net.*;
import org.json.JSONObject;

public class MainActivity extends Activity {
  private WebView web;

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    web = new WebView(this);
    web.getSettings().setJavaScriptEnabled(true);
    web.getSettings().setDomStorageEnabled(true);
    web.getSettings().setMediaPlaybackRequiresUserGesture(false);
    web.loadUrl("file:///android_asset/index.html");
    setContentView(web);
    web.requestFocus();
    new Thread(this::checkForUpdate).start();
  }

  private void checkForUpdate() {
    try {
      HttpURLConnection c = (HttpURLConnection) new URL(
          "https://api.github.com/repos/" + BuildConfig.REPO + "/releases/latest").openConnection();
      c.setConnectTimeout(8000);
      c.setReadTimeout(8000);
      StringBuilder s = new StringBuilder();
      try (BufferedReader r = new BufferedReader(new InputStreamReader(c.getInputStream()))) {
        String line;
        while ((line = r.readLine()) != null) s.append(line);
      }
      int latest = Integer.parseInt(new JSONObject(s.toString()).getString("tag_name").substring(1));
      if (latest > BuildConfig.VERSION_CODE) runOnUiThread(() -> prompt(latest));
    } catch (Exception ignored) { } // offline: just play
  }

  private void prompt(int latest) {
    if (isFinishing()) return;
    new AlertDialog.Builder(this)
        .setTitle("Update available")
        .setMessage("Version 1." + latest + " is ready. Download it, then open the file to install.")
        .setPositiveButton("Download", (d, w) -> startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(
            "https://github.com/" + BuildConfig.REPO + "/releases/latest/download/NeonTag.apk"))))
        .setNegativeButton("Later", null)
        .show();
  }

  @Override public void onWindowFocusChanged(boolean f) {
    super.onWindowFocusChanged(f);
    if (f) getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION);
  }
  @Override protected void onPause() { super.onPause(); web.onPause(); }
  @Override protected void onResume() { super.onResume(); web.onResume(); }
}
