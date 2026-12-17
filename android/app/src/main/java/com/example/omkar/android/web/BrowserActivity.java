package com.example.omkar.android.web;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.*;

public class BrowserActivity extends Activity {
    private static final String HOME = "https://openlibrary.org";
    private WebView web;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setFitsSystemWindows(true);

        LinearLayout bar = new LinearLayout(this);
        final EditText address = new EditText(this);
        address.setSingleLine(true);
        address.setText(HOME);
        Button go = new Button(this);
        go.setText("Go");
        bar.addView(address, new LinearLayout.LayoutParams(0, -2, 1));
        bar.addView(go);

        final ProgressBar progress = new ProgressBar(this, null,
                android.R.attr.progressBarStyleHorizontal);

        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                address.setText(url);
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int value) {
                progress.setProgress(value);
                progress.setVisibility(value < 100 ? View.VISIBLE : View.GONE);
            }
        });

        go.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String url = address.getText().toString().trim();
                if (!url.startsWith("http")) url = "https://" + url;
                web.loadUrl(url);
            }
        });

        root.addView(bar);
        root.addView(progress);
        root.addView(web, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
        web.loadUrl(HOME);
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }
}