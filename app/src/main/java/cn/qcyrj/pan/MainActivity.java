package cn.qcyrj.pan;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.DownloadManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.webkit.DownloadListener;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {
    private WebView webView;
    private static final int PERMISSION_REQUEST_CODE = 1;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main);

        webView = findViewById(R.id.webview);
        // 配置WebView
        webView.getSettings().setJavaScriptEnabled(true); // 启用JavaScript
        webView.getSettings().setDomStorageEnabled(true); // 启用DOM存储API
        webView.getSettings().setAllowFileAccess(true); // 允许访问文件
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                // 页面开始加载时的处理
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                // 页面加载完成时的处理
            }

            @Override
            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                // 处理网页加载错误
                showErrorPage();
            }
        }); // 确保链接在应用内打开
        
        // 设置下载监听器
        webView.setDownloadListener(new DownloadListener() {
            @Override
            public void onDownloadStart(String url, String userAgent, String contentDisposition, String mimeType, long contentLength) {
                if (checkPermission()) {
                    downloadFile(url, userAgent, contentDisposition, mimeType);
                } else {
                    requestPermission();
                }
            }
        });
        
        // 注册返回键回调
        OnBackPressedCallback callback = new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack();
                } else {
                    finish(); // 或者调用默认行为
                }
            }
        };
        getOnBackPressedDispatcher().addCallback(this, callback);

        webView.loadUrl("https://pan.qcyrj.cn/");
    }

    private void showErrorPage() {
        // 在WebView中显示错误信息
        String errorHtml = "<html><body style='background:#f0f0f0; display:flex; justify-content:center; align-items:center; height:100vh; margin:0;'>" +
                "<div style='text-align:center;'>" +
                "<h2 style='color:#ff6600;'>网络连接错误</h2>" +
                "<p style='color:#666;'>无法连接到服务器，请检查网络连接后</p>" +
                "<button style='padding:10px 20px; background:#007cba; color:white; border:none; border-radius:5px; cursor:pointer;' " +
                "onclick='window.location.reload()'>重新加载</button>" +
                "</div></body></html>";
        webView.loadData(errorHtml, "text/html; charset=utf-8", "UTF-8");
    }

    private boolean checkPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            int result = ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.WRITE_EXTERNAL_STORAGE);
            return result == PackageManager.PERMISSION_GRANTED;
        } else {
            return true;
        }
    }

    private void requestPermission() {
        ActivityCompat.requestPermissions(MainActivity.this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, PERMISSION_REQUEST_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(MainActivity.this, "权限获取成功", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(MainActivity.this, "权限获取失败", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void downloadFile(String url, String userAgent, String contentDisposition, String mimeType) {
        DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));

        request.setMimeType(mimeType);
        String fileName = contentDisposition.replace("inline; filename*=UTF-8''", "");
        request.setTitle(fileName);
        request.setDescription("文件下载中...");
        request.allowScanningByMediaScanner();
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
        request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName);

        DownloadManager dm = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
        dm.enqueue(request);

        Toast.makeText(getApplicationContext(), "开始下载文件...", Toast.LENGTH_SHORT).show();
    }
}