package com.ghost.guardian.parent;

import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.appcompat.app.AppCompatActivity;

import com.ghost.guardian.R;

public class ParentDashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parent_dashboard);

        WebView webView = findViewById(R.id.parentWebView);
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);

        webView.setWebViewClient(new WebViewClient());
        
        // In a real scenario, this would be your hosted dashboard URL
        // For local testing, it could be the Ngrok URL
        webView.loadUrl("https://your-parent-dashboard.vercel.app");
    }
}
