package com.clashconfig.gen;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class MainActivity extends Activity {
    private boolean dark;
    private EditText linkBox, resultBox;
    private LinearLayout resultCard, manualCard;
    private TextView nodeCount;
    private ScrollView scroll;
    private String generatedYaml = "";
    private boolean manualOpen = false;
    // 手动填写
    private Spinner protoSpinner;
    private EditText mName, mServer, mPort, mSecret, mExtra;

    private int bg() { return dark ? Color.rgb(13, 15, 22) : Color.rgb(244, 245, 251); }
    private int card() { return dark ? Color.rgb(27, 30, 42) : Color.WHITE; }
    private int textMain() { return dark ? Color.rgb(245, 246, 250) : Color.rgb(21, 23, 34); }
    private int textSub() { return dark ? Color.rgb(158, 164, 182) : Color.rgb(104, 110, 128); }
    private int border() { return dark ? Color.rgb(45, 50, 68) : Color.rgb(226, 229, 242); }
    private int inputBg() { return dark ? Color.rgb(20, 23, 33) : Color.rgb(248, 249, 253); }
    private int accent() { return Color.rgb(99, 102, 241); }

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        boolean systemDark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        dark = systemDark;
        getWindow().setStatusBarColor(Color.rgb(49, 46, 129));
        getWindow().setNavigationBarColor(bg());

        scroll = new ScrollView(this);
        scroll.setBackgroundColor(bg());
        scroll.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(root);

        // ===== 渐变头部 =====
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable grad = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Color.rgb(49, 46, 129), Color.rgb(99, 102, 241), Color.rgb(168, 85, 247)});
        grad.setCornerRadii(new float[]{0, 0, 0, 0, dp(30), dp(30), dp(30), dp(30)});
        header.setBackground(grad);
        header.setElevation(dp(8));
        header.setPadding(dp(24), dp(30), dp(24), dp(26));
        TextView title = tv("Clash 配置生成器", 28, Color.WHITE, true);
        header.addView(title);
        TextView sub = tv("粘贴节点链接，一键生成完整配置 · 不用手写、不用对空格", 13,
                Color.argb(225, 255, 255, 255), false);
        sub.setPadding(0, dp(5), 0, dp(14));
        header.addView(sub);
        nodeCount = tv("支持 Hysteria2 / Shadowsocks / VLESS / Trojan / VMess", 12.5f, Color.WHITE, true);
        nodeCount.setBackground(roundBg(Color.argb(48, 255, 255, 255), 999));
        nodeCount.setPadding(dp(14), dp(7), dp(14), dp(7));
        header.addView(nodeCount, new LinearLayout.LayoutParams(-2, -2));
        root.addView(header);
        animateIn(header, 0);

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(18), dp(18), dp(18), dp(36));
        root.addView(body);

        // ===== 粘贴链接卡片 =====
        LinearLayout linkCard = makeCard();
        linkCard.addView(sectionTitle("① 粘贴节点链接"));
        linkCard.addView(hint("一行一个，可一次粘贴多个。链接从机场/面板复制即可。"));
        linkBox = new EditText(this);
        linkBox.setHint("hy2://…\nss://…\nvless://…");
        linkBox.setMinLines(4);
        linkBox.setGravity(Gravity.TOP);
        styleInput(linkBox);
        linkCard.addView(linkBox, lp(0, dp(10)));
        LinearLayout row1 = hRow();
        Button pasteBtn = chipButton("📋 从剪贴板粘贴");
        pasteBtn.setOnClickListener(v -> pasteFromClipboard());
        Button clearBtn = chipButton("清空");
        clearBtn.setOnClickListener(v -> { linkBox.setText(""); toast("已清空"); });
        row1.addView(pasteBtn, weightLp(0, dp(8)));
        row1.addView(clearBtn, weightLp(0, 0));
        linkCard.addView(row1, lp(dp(12), 0));
        body.addView(linkCard);
        animateIn(linkCard, 90);

        // ===== 手动填写（可展开） =====
        LinearLayout manualWrap = makeCard();
        TextView manualTitle = sectionTitle("② 没有链接？手动填写  ▾");
        manualTitle.setOnClickListener(v -> toggleManual());
        manualWrap.addView(manualTitle);
        manualCard = new LinearLayout(this);
        manualCard.setOrientation(LinearLayout.VERTICAL);
        manualCard.setVisibility(View.GONE);
        protoSpinner = new Spinner(this);
        String[] protos = {"Hysteria2", "Shadowsocks", "VLESS", "Trojan", "VMess"};
        ArrayAdapter<String> ad = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, protos);
        protoSpinner.setAdapter(ad);
        protoSpinner.setBackground(roundStroke(inputBg(), 14));
        protoSpinner.setPadding(dp(12), dp(10), dp(12), dp(10));
        manualCard.addView(label("协议"));
        manualCard.addView(protoSpinner, lp(dp(6), 0));
        mName = manualField(manualCard, "节点名称", "例如：菲尼克斯节点");
        mServer = manualField(manualCard, "服务器 IP / 域名", "例如：1.2.3.4");
        mPort = manualField(manualCard, "端口", "例如：8443");
        mPort.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        mSecret = manualField(manualCard, "密码 / UUID", "Hysteria2、SS、Trojan 填密码；VLESS、VMess 填 UUID");
        mExtra = manualField(manualCard, "附加（可选）", "SS 填加密方式如 aes-128-gcm；其余填 SNI 域名");
        manualWrap.addView(manualCard);
        body.addView(manualWrap, lp(dp(14), 0));
        animateIn(manualWrap, 170);

        // ===== 生成按钮 =====
        Button genBtn = new Button(this);
        genBtn.setText("✨ 一键生成配置");
        genBtn.setTextSize(17);
        genBtn.setTypeface(Typeface.DEFAULT_BOLD);
        genBtn.setTextColor(Color.WHITE);
        genBtn.setAllCaps(false);
        GradientDrawable btnGrad = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{Color.rgb(79, 70, 229), Color.rgb(147, 51, 234)});
        btnGrad.setCornerRadius(dp(999));
        genBtn.setBackground(btnGrad);
        genBtn.setElevation(dp(6));
        genBtn.setPadding(0, dp(16), 0, dp(16));
        pressFeedback(genBtn);
        genBtn.setOnClickListener(v -> generate());
        body.addView(genBtn, lp(dp(18), 0));
        animateIn(genBtn, 250);

        // ===== 结果卡片（平滑展开） =====
        resultCard = makeCard();
        resultCard.setVisibility(View.GONE);
        resultCard.addView(sectionTitle("③ 生成结果"));
        resultCard.addView(hint("已含自动测速组、Meta 域名强制走代理、国内直连、fake-ip 防 DNS 泄露。"));
        resultBox = new EditText(this);
        resultBox.setMinLines(10);
        resultBox.setMaxLines(16);
        resultBox.setGravity(Gravity.TOP);
        resultBox.setTextSize(12);
        resultBox.setTypeface(Typeface.MONOSPACE);
        styleInput(resultBox);
        resultCard.addView(resultBox, lp(0, dp(10)));
        LinearLayout row2 = hRow();
        Button copyBtn = chipButton("📄 复制");
        copyBtn.setOnClickListener(v -> copyResult());
        Button saveBtn = chipButton("💾 保存文件");
        saveBtn.setOnClickListener(v -> saveFile());
        Button shareBtn = chipButton("↗ 分享");
        shareBtn.setOnClickListener(v -> shareResult());
        row2.addView(copyBtn, weightLp(0, dp(8)));
        row2.addView(saveBtn, weightLp(0, dp(8)));
        row2.addView(shareBtn, weightLp(0, 0));
        resultCard.addView(row2, lp(dp(12), 0));
        body.addView(resultCard, lp(dp(16), 0));

        TextView foot = tv("生成后导入 Clash Meta / Clash Verge 即可使用 · 配置在本机生成，不上传任何数据",
                12, textSub(), false);
        foot.setGravity(Gravity.CENTER);
        foot.setPadding(dp(8), dp(20), dp(8), 0);
        body.addView(foot);

        setContentView(scroll);
    }

    // ---------- 业务 ----------
    private void generate() {
        List<NodeParser.Node> nodes = NodeParser.parseAll(linkBox.getText().toString());
        if (manualOpen) {
            NodeParser.Node m = manualNode();
            if (m != null) nodes.add(m);
        }
        if (nodes.isEmpty()) {
            toast("没识别到节点链接，检查一下粘贴内容");
            shake(linkBox);
            return;
        }
        for (NodeParser.Node n : nodes) {
            if (n.server.isEmpty() || n.port <= 0) {
                toast("节点「" + n.name + "」服务器或端口不对");
                return;
            }
        }
        generatedYaml = YamlGen.generate(nodes);
        resultBox.setText(generatedYaml);
        nodeCount.setText("✅ 已识别 " + nodes.size() + " 个节点");
        toast("生成成功，共 " + nodes.size() + " 个节点");
        expandResult();
    }

    private NodeParser.Node manualNode() {
        String server = mServer.getText().toString().trim();
        String portS = mPort.getText().toString().trim();
        if (server.isEmpty() && portS.isEmpty()) return null;
        NodeParser.Node n = new NodeParser.Node();
        String proto = String.valueOf(protoSpinner.getSelectedItem());
        n.name = mName.getText().toString().trim();
        if (n.name.isEmpty()) n.name = "手动节点";
        n.server = server;
        n.port = NodeParser.parseInt(portS, 0);
        String secret = mSecret.getText().toString().trim();
        String extra = mExtra.getText().toString().trim();
        if ("Hysteria2".equals(proto)) {
            n.type = "hysteria2"; n.password = secret;
            if (!extra.isEmpty()) { n.params.put("sni", extra); n.params.put("insecure", "1"); }
        } else if ("Shadowsocks".equals(proto)) {
            n.type = "shadowsocks"; n.password = secret;
            n.cipher = extra.isEmpty() ? "aes-128-gcm" : extra;
        } else if ("VLESS".equals(proto)) {
            n.type = "vless"; n.uuid = secret;
            if (!extra.isEmpty()) { n.params.put("security", "tls"); n.params.put("sni", extra); }
        } else if ("Trojan".equals(proto)) {
            n.type = "trojan"; n.password = secret;
            if (!extra.isEmpty()) n.params.put("sni", extra);
        } else {
            n.type = "vmess"; n.uuid = secret; n.cipher = "auto";
            n.params.put("aid", "0"); n.params.put("net", "tcp");
            if (!extra.isEmpty()) { n.params.put("tls", "tls"); n.params.put("sni", extra); }
        }
        return n;
    }

    private void pasteFromClipboard() {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip().getItemCount() > 0) {
            CharSequence t = cm.getPrimaryClip().getItemAt(0).coerceToText(this);
            if (t != null && t.length() > 0) {
                linkBox.setText(t);
                linkBox.setSelection(linkBox.getText().length());
                toast("已粘贴");
                return;
            }
        }
        toast("剪贴板是空的");
    }

    private void copyResult() {
        if (generatedYaml.isEmpty()) { toast("先生成配置"); return; }
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("clash-config", generatedYaml));
        toast("已复制，粘到 Clash 里导入");
    }

    private void saveFile() {
        if (generatedYaml.isEmpty()) { toast("先生成配置"); return; }
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("application/octet-stream");
        i.putExtra(Intent.EXTRA_TITLE, "clash-config.yaml");
        startActivityForResult(i, 1001);
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == 1001 && res == RESULT_OK && data != null && data.getData() != null) {
            try {
                OutputStream os = getContentResolver().openOutputStream(data.getData());
                os.write(generatedYaml.getBytes(StandardCharsets.UTF_8));
                os.close();
                toast("已保存");
            } catch (Exception e) {
                toast("保存失败：" + e.getMessage());
            }
        }
    }

    private void shareResult() {
        if (generatedYaml.isEmpty()) { toast("先生成配置"); return; }
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_SUBJECT, "Clash 配置");
        i.putExtra(Intent.EXTRA_TEXT, generatedYaml);
        startActivity(Intent.createChooser(i, "分享配置"));
    }

    // ---------- 动画 ----------
    private void animateIn(View v, long delay) {
        v.setAlpha(0f);
        v.setTranslationY(dp(36));
        v.animate().alpha(1f).translationY(0f)
                .setStartDelay(delay).setDuration(520)
                .setInterpolator(new DecelerateInterpolator(1.6f)).start();
    }

    private void pressFeedback(View v) {
        v.setOnTouchListener((view, ev) -> {
            if (ev.getAction() == MotionEvent.ACTION_DOWN) {
                view.animate().scaleX(0.96f).scaleY(0.96f).setDuration(110).start();
            } else if (ev.getAction() == MotionEvent.ACTION_UP
                    || ev.getAction() == MotionEvent.ACTION_CANCEL) {
                view.animate().scaleX(1f).scaleY(1f).setDuration(220)
                        .setInterpolator(new OvershootInterpolator(2.2f)).start();
            }
            return false;
        });
    }

    private void shake(View v) {
        v.animate().translationX(dp(10)).setDuration(55).withEndAction(() ->
            v.animate().translationX(-dp(10)).setDuration(55).withEndAction(() ->
                v.animate().translationX(0).setDuration(70).start()).start()).start();
    }

    private void expandResult() {
        if (resultCard.getVisibility() == View.VISIBLE) {
            resultCard.setAlpha(0.35f);
            resultCard.animate().alpha(1f).setDuration(320).start();
            scrollToResult();
            return;
        }
        resultCard.setVisibility(View.VISIBLE);
        resultCard.measure(
                View.MeasureSpec.makeMeasureSpec(scroll.getWidth() - dp(36), View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        final int target = resultCard.getMeasuredHeight();
        resultCard.getLayoutParams().height = 0;
        resultCard.setAlpha(0f);
        resultCard.requestLayout();
        ValueAnimator anim = ValueAnimator.ofInt(0, target);
        anim.setDuration(480);
        anim.setInterpolator(new DecelerateInterpolator(1.5f));
        anim.addUpdateListener(a -> {
            resultCard.getLayoutParams().height = (int) a.getAnimatedValue();
            resultCard.setAlpha(Math.min(1f, a.getAnimatedFraction() * 1.6f));
            resultCard.requestLayout();
        });
        anim.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(android.animation.Animator animation) {
                resultCard.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;
                resultCard.requestLayout();
                scrollToResult();
            }
        });
        anim.start();
    }

    private void scrollToResult() {
        scroll.postDelayed(() -> scroll.smoothScrollTo(0,
                Math.max(0, resultCard.getTop() - dp(12))), 60);
    }

    private void toggleManual() {
        manualOpen = !manualOpen;
        if (manualOpen) {
            manualCard.setVisibility(View.VISIBLE);
            manualCard.setAlpha(0f);
            manualCard.setTranslationY(-dp(14));
            manualCard.animate().alpha(1f).translationY(0f).setDuration(340)
                    .setInterpolator(new DecelerateInterpolator(1.6f)).start();
        } else {
            manualCard.animate().alpha(0f).setDuration(200)
                    .withEndAction(() -> manualCard.setVisibility(View.GONE)).start();
        }
    }

    // ---------- UI 零件 ----------
    private int dp(float v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    private TextView tv(String s, float size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private TextView sectionTitle(String s) { return tv(s, 16, textMain(), true); }

    private TextView hint(String s) {
        TextView t = tv(s, 12.5f, textSub(), false);
        t.setPadding(0, dp(4), 0, 0);
        return t;
    }

    private TextView label(String s) {
        TextView t = tv(s, 13, textSub(), true);
        t.setPadding(0, dp(12), 0, 0);
        return t;
    }

    private LinearLayout makeCard() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bgd = roundBg(card(), 22);
        bgd.setStroke(dp(1), border());
        c.setBackground(bgd);
        c.setElevation(dp(3));
        c.setPadding(dp(18), dp(16), dp(18), dp(18));
        return c;
    }

    private void styleInput(EditText e) {
        e.setTextColor(textMain());
        e.setHintTextColor(textSub());
        e.setTextSize(14);
        e.setBackground(roundStroke(inputBg(), 16));
        e.setPadding(dp(14), dp(12), dp(14), dp(12));
    }

    private EditText manualField(LinearLayout parent, String label, String hint) {
        parent.addView(label(label));
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setSingleLine(true);
        styleInput(e);
        parent.addView(e, lp(dp(6), 0));
        return e;
    }

    private Button chipButton(String s) {
        Button b = new Button(this);
        b.setText(s);
        b.setTextSize(14);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextColor(accent());
        b.setAllCaps(false);
        GradientDrawable bgd = roundBg(dark ? Color.rgb(35, 38, 58) : Color.rgb(238, 240, 255), 999);
        bgd.setStroke(dp(1), dark ? Color.rgb(55, 60, 88) : Color.rgb(209, 213, 250));
        b.setBackground(bgd);
        b.setPadding(dp(10), dp(11), dp(10), dp(11));
        pressFeedback(b);
        return b;
    }

    private LinearLayout hRow() {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        return r;
    }

    private LinearLayout.LayoutParams lp(int top, int bottom) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = top;
        p.bottomMargin = bottom;
        return p;
    }

    private LinearLayout.LayoutParams weightLp(int top, int right) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1f);
        p.topMargin = top;
        p.rightMargin = right;
        return p;
    }

    private GradientDrawable roundBg(int color, float radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        return g;
    }

    private GradientDrawable roundStroke(int color, float radiusDp) {
        GradientDrawable g = roundBg(color, radiusDp);
        g.setStroke(dp(1), border());
        return g;
    }

    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
}
