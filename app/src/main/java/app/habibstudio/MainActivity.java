package app.habibstudio;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.content.Intent;
import android.widget.Toast;
import android.net.Uri;
import androidx.core.content.FileProvider;
import org.json.JSONObject;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private WebView web;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setAllowFileAccess(true);
        web.getSettings().setAllowContentAccess(true);
        web.setWebViewClient(new WebViewClient());
        web.setWebChromeClient(new WebChromeClient());
        web.addJavascriptInterface(new Bridge(), "HabibNative");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }
    private class Bridge {
        @JavascriptInterface public void shareText(String title, String text) {
            runOnUiThread(() -> {
                Intent i = new Intent(Intent.ACTION_SEND);
                i.setType("text/plain"); i.putExtra(Intent.EXTRA_SUBJECT, title); i.putExtra(Intent.EXTRA_TEXT, text);
                startActivity(Intent.createChooser(i, "اشتراک‌گذاری خروجی"));
            });
        }
        @JavascriptInterface public String appVersion() { return "2.1.0"; }
        @JavascriptInterface public void exportGameProject(String projectName, String filesJson) {
            runOnUiThread(() -> {
                try {
                    String safe = projectName.replaceAll("[^A-Za-z0-9._-]", "_");
                    if (safe.isEmpty()) safe = "HabibGame";
                    JSONObject files = new JSONObject(filesJson);
                    File dir = new File(getCacheDir(), "exports");
                    if (!dir.exists()) dir.mkdirs();
                    File zipFile = new File(dir, safe + "-Godot-Project.zip");
                    try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipFile))) {
                        java.util.Iterator<String> keys = files.keys();
                        while (keys.hasNext()) {
                            String path = keys.next();
                            String safePath = path.replace("\\", "/");
                            if (safePath.startsWith("/") || safePath.contains("../")) continue;
                            zos.putNextEntry(new ZipEntry(safePath));
                            zos.write(files.getString(path).getBytes(StandardCharsets.UTF_8));
                            zos.closeEntry();
                        }
                    }
                    Uri uri = FileProvider.getUriForFile(MainActivity.this, getPackageName() + ".provider", zipFile);
                    Intent share = new Intent(Intent.ACTION_SEND);
                    share.setType("application/zip");
                    share.putExtra(Intent.EXTRA_STREAM, uri);
                    share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    startActivity(Intent.createChooser(share, "ذخیره یا ارسال پروژه Godot"));
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "ساخت ZIP پروژه ناموفق بود: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        }
        @JavascriptInterface public void saveBackup(String filename, String content) {
            try {
                File dir = new File(getExternalFilesDir(null), "Backups");
                if (!dir.exists()) dir.mkdirs();
                String safe = filename.replaceAll("[^A-Za-z0-9._-]", "_");
                File f = new File(dir, safe);
                try (FileOutputStream out = new FileOutputStream(f)) { out.write(content.getBytes(StandardCharsets.UTF_8)); }
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "پشتیبان ذخیره شد: " + f.getAbsolutePath(), Toast.LENGTH_LONG).show());
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "ذخیره پشتیبان ناموفق بود", Toast.LENGTH_LONG).show());
            }
        }
    }
    @Override public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack(); else super.onBackPressed();
    }
}
