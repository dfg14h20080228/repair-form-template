package com.ylgc.repairtemplate;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private static final String PREF = "repair_config";
    private static final String KEY_URL = "form_url";
    private static final String KEY_TEL = "tel";

    private SharedPreferences sp;
    private WebView web;
    private LinearLayout root;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sp = getSharedPreferences(PREF, MODE_PRIVATE);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0F1622"));
        setContentView(root);

        String savedUrl = sp.getString(KEY_URL, "");
        if (savedUrl == null || savedUrl.trim().length() == 0) {
            showSetup("");
        } else {
            showBrowse();
        }
    }

    // ===== 配置页：填写自己的表单链接和电话 =====
    private void showSetup(String presetUrl) {
        root.removeAllViews();

        TextView title = new TextView(this);
        title.setText("配置报修入口");
        title.setTextColor(Color.WHITE);
        title.setTextSize(22);
        title.setPadding(dp(16), dp(20), dp(16), dp(6));

        TextView desc = new TextView(this);
        desc.setText("把你自己的报修表单链接和联系电话填进去，客户提交后会进入你自己的后台。");
        desc.setTextColor(Color.parseColor("#9FB2C8"));
        desc.setTextSize(13);
        desc.setLineSpacing(dp(4), 1f);
        desc.setPadding(dp(16), 0, dp(16), dp(16));

        final EditText urlInput = new EditText(this);
        urlInput.setHint("报修表单链接（https:// 开头）");
        urlInput.setTextColor(Color.WHITE);
        urlInput.setHintTextColor(Color.parseColor("#62748A"));
        urlInput.setInputType(InputType.TYPE_TEXT_VARIATION_URI);
        urlInput.setBackgroundColor(Color.parseColor("#1B2735"));
        urlInput.setPadding(dp(14), dp(12), dp(14), dp(12));
        if (presetUrl != null) urlInput.setText(presetUrl);
        LinearLayout.LayoutParams uLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        uLp.setMargins(dp(16), 0, dp(16), dp(12));
        urlInput.setLayoutParams(uLp);

        final EditText telInput = new EditText(this);
        telInput.setHint("联系电话（可留空）");
        telInput.setTextColor(Color.WHITE);
        telInput.setHintTextColor(Color.parseColor("#62748A"));
        telInput.setInputType(InputType.TYPE_CLASS_PHONE);
        telInput.setBackgroundColor(Color.parseColor("#1B2735"));
        telInput.setPadding(dp(14), dp(12), dp(14), dp(12));
        telInput.setText(sp.getString(KEY_TEL, ""));
        LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        tLp.setMargins(dp(16), 0, dp(16), dp(20));
        telInput.setLayoutParams(tLp);

        Button save = new Button(this);
        save.setText("保存并打开");
        save.setTextColor(Color.WHITE);
        save.setBackgroundColor(Color.parseColor("#2E7D32"));
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        sLp.setMargins(dp(16), 0, dp(16), dp(16));
        save.setLayoutParams(sLp);
        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String u = urlInput.getText().toString().trim();
                String t = telInput.getText().toString().trim();
                if (u.length() == 0) {
                    Toast.makeText(MainActivity.this, "请填写报修表单链接", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!u.startsWith("http://") && !u.startsWith("https://")) {
                    u = "https://" + u;
                }
                sp.edit().putString(KEY_URL, u).putString(KEY_TEL, t).apply();
                showBrowse();
            }
        });

        root.addView(title);
        root.addView(desc);
        root.addView(urlInput);
        root.addView(telInput);
        root.addView(save);
    }

    // ===== 浏览页：加载表单 + 拨号 + 设置入口 =====
    private void showBrowse() {
        root.removeAllViews();
        String savedUrl = sp.getString(KEY_URL, "");
        String savedTel = sp.getString(KEY_TEL, "");

        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(this);
        title.setText("在线报修");
        title.setTextColor(Color.WHITE);
        title.setTextSize(18);
        title.setLayoutParams(new LinearLayout.LayoutParams(0,
            ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        title.setPadding(dp(16), dp(14), 0, dp(14));

        Button setting = new Button(this);
        setting.setText("设置");
        setting.setTextSize(13);
        setting.setTextColor(Color.parseColor("#9FB2C8"));
        setting.setBackgroundColor(Color.TRANSPARENT);
        setting.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSetup(sp.getString(KEY_URL, ""));
            }
        });
        topBar.addView(title);
        topBar.addView(setting);

        web = new WebView(this);
        LinearLayout.LayoutParams webLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        web.setLayoutParams(webLp);

        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setCacheMode(android.webkit.WebSettings.LOAD_DEFAULT);
        web.getSettings().setBuiltInZoomControls(true);
        web.getSettings().setDisplayZoomControls(false);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri url = request.getUrl();
                if (url != null && "tel".equals(url.getScheme())) {
                    startActivity(new Intent(Intent.ACTION_DIAL, url));
                    return true;
                }
                return false;
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request,
                                        WebResourceError error) {
                super.onReceivedError(view, request, error);
                if (request.isForMainFrame()) {
                    Toast.makeText(MainActivity.this,
                        "页面加载失败，请检查网络或返回修改链接", Toast.LENGTH_LONG).show();
                }
            }
        });

        root.addView(topBar);
        root.addView(web);

        if (savedTel != null && savedTel.trim().length() > 0) {
            Button call = new Button(this);
            call.setText("电话联系  " + savedTel.trim());
            call.setTextSize(16);
            call.setTextColor(Color.WHITE);
            call.setBackgroundColor(Color.parseColor("#2E7D32"));
            LinearLayout.LayoutParams callLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
            callLp.setMargins(dp(16), dp(10), dp(16), dp(16));
            call.setLayoutParams(callLp);
            call.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent it = new Intent(Intent.ACTION_DIAL,
                        Uri.parse("tel:" + sp.getString(KEY_TEL, "").trim()));
                    startActivity(it);
                }
            });
            root.addView(call);
        }

        web.loadUrl(savedUrl);
    }

    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) {
            web.goBack();
            return;
        }
        super.onBackPressed();
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }
}
