package com.codeaque.launcher;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.drawable.GradientDrawable;
import android.net.NetworkInfo;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 0.10.92: Wi-Fi picker inside The F-Zone (the Android Wi-Fi panel ignores Back under lock task).
 * Lists nearby networks with signal bars and a lock; a secured network asks for its password on an on-screen
 * keyboard that works with touch and the controller; then Connected or Wrong password. Back / B closes it.
 */
final class FZoneWifiPicker {
    static final int GOLD = 0xFFC9A86A, TEXT = 0xFFECE9E2, DIM = 0xFF9A9DA4, CARD = 0xFF1F2228;

    private final Activity a;
    private final WifiManager wm;
    private final Handler h = new Handler(Looper.getMainLooper());
    private FrameLayout overlay;      // 0.10.92: full-screen view inside FZoneActivity (a Dialog window was closed unseen)
    private LinearLayout card;
    private View passwordPanel;
    private LinearLayout list;
    private TextView status;
    private boolean registered;
    private String connectingSsid;
    private int connectingNetId = -1;
    private boolean sawConnecting;
    private final Runnable poll = () -> refresh();
    private final Runnable timeout = () -> connectTimeout();

    FZoneWifiPicker(Activity a) {
        this.a = a;
        this.wm = (WifiManager) a.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
    }

    private int dp(float v) { return Math.round(v * a.getResources().getDisplayMetrics().density); }

    private GradientDrawable box(int fill, int stroke, float r, boolean focused) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(focused ? 0xFF3A3020 : fill);
        g.setCornerRadius(dp(r));
        g.setStroke(dp(focused ? 2 : 1), focused ? 0xFFFFE7B0 : stroke);
        return g;
    }

    private TextView text(String s, float sp, int color) {
        TextView t = new TextView(a);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        return t;
    }

    boolean isShowing() { return overlay != null && overlay.getParent() != null; }

    private boolean passwordShowing() { return passwordPanel != null && passwordPanel.getParent() != null; }

    /** Back / B: closes the password panel first, then the picker. Returns true if it handled the key. */
    boolean onBack() {
        if (passwordShowing()) { hidePassword(); return true; }
        if (isShowing()) { close(); return true; }
        return false;
    }

    void close() {
        if (overlay != null && overlay.getParent() instanceof ViewGroup) ((ViewGroup) overlay.getParent()).removeView(overlay);
        overlay = null;
        passwordPanel = null;
        stop();
    }

    private void hidePassword() {
        if (passwordPanel != null && passwordPanel.getParent() instanceof ViewGroup) ((ViewGroup) passwordPanel.getParent()).removeView(passwordPanel);
        passwordPanel = null;
        if (card != null) { card.setVisibility(View.VISIBLE); card.post(card::requestFocus); }
    }

    void show() {
        if (isShowing()) return;
        LinearLayout root = new LinearLayout(a);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(18);
        root.setPadding(pad, dp(6), pad, dp(10));
        status = text("", 14, DIM);
        status.setPadding(0, 0, 0, dp(6));
        root.addView(status);
        ScrollView sv = new ScrollView(a);
        list = new LinearLayout(a);
        list.setOrientation(LinearLayout.VERTICAL);
        sv.addView(list, new ScrollView.LayoutParams(-1, -2));
        LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(dp(640), dp(300));
        root.addView(sv, sl);
        TextView title = text("Wi-Fi", 20, TEXT);
        title.setPadding(0, 0, 0, dp(4));
        root.addView(title, 0);
        Button close = new Button(a);
        close.setText("Close");
        styleButton(close);
        close.setOnClickListener(v -> close());
        LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(dp(160), dp(48));
        cl.gravity = Gravity.END;
        cl.topMargin = dp(8);
        root.addView(close, cl);

        card = root;
        root.setBackground(box(0xFF14161B, GOLD, 16, false));
        root.setPadding(pad, dp(12), pad, dp(10));
        root.setClickable(true);
        overlay = new FrameLayout(a);
        overlay.setBackgroundColor(0xB3000000);
        overlay.setClickable(true);   // swallow touches meant for the tiles underneath
        overlay.setFocusableInTouchMode(true);
        overlay.addView(root, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        ViewGroup host = (ViewGroup) a.findViewById(android.R.id.content);
        host.addView(overlay, new ViewGroup.LayoutParams(-1, -1));
        overlay.bringToFront();
        android.util.Log.i("FZone", "wifi picker shown (in-layout)");
        try {
            a.registerReceiver(receiver, new IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION));
            a.registerReceiver(receiver, new IntentFilter(WifiManager.NETWORK_STATE_CHANGED_ACTION));
            a.registerReceiver(receiver, new IntentFilter(WifiManager.SUPPLICANT_STATE_CHANGED_ACTION));
            registered = true;
        } catch (Exception ignored) { }
        try { if (!wm.isWifiEnabled()) wm.setWifiEnabled(true); } catch (Exception ignored) { }
        scan();
        refresh();
        h.postDelayed(poll, 4000);
    }

    static boolean isBack(int k) { return k == KeyEvent.KEYCODE_BACK || k == KeyEvent.KEYCODE_BUTTON_B || k == KeyEvent.KEYCODE_ESCAPE; }

    private void stop() {
        h.removeCallbacks(poll);
        h.removeCallbacks(timeout);
        if (registered) { try { a.unregisterReceiver(receiver); } catch (Exception ignored) { } }
        registered = false;
    }

    private final BroadcastReceiver receiver = new FZoneWifiReceiver(this);
    void onWifiEvent(Intent i) {
        if (i == null) return;
        if (WifiManager.SUPPLICANT_STATE_CHANGED_ACTION.equals(i.getAction())) {
            int err = i.getIntExtra(WifiManager.EXTRA_SUPPLICANT_ERROR, -1);
            if (err == WifiManager.ERROR_AUTHENTICATING && connectingSsid != null) { finishConnect(false, "Wrong password"); return; }
        }
        if (WifiManager.NETWORK_STATE_CHANGED_ACTION.equals(i.getAction())) {
            NetworkInfo ni = i.getParcelableExtra(WifiManager.EXTRA_NETWORK_INFO);
            if (ni != null && connectingSsid != null) {
                NetworkInfo.DetailedState st = ni.getDetailedState();
                if (st == NetworkInfo.DetailedState.CONNECTING || st == NetworkInfo.DetailedState.AUTHENTICATING
                        || st == NetworkInfo.DetailedState.OBTAINING_IPADDR) sawConnecting = true;
                if (st == NetworkInfo.DetailedState.CONNECTED && connectingSsid.equals(currentSsid())) { finishConnect(true, "Connected to " + connectingSsid); return; }
            }
        }
        refresh();
    }

    private void scan() { try { wm.startScan(); } catch (Exception ignored) { } }

    private String currentSsid() {
        try {
            String s = wm.getConnectionInfo().getSSID();
            if (s == null) return null;
            s = s.replace("\"", "");
            return s.contains("unknown ssid") ? null : s;
        } catch (Exception e) { return null; }
    }

    private void refresh() {
        if (!isShowing() || list == null) return;
        h.removeCallbacks(poll);
        h.postDelayed(poll, 5000);
        String cur = currentSsid();
        if (connectingSsid == null) status.setText(cur != null ? "Connected to " + cur : (wm.isWifiEnabled() ? "Not connected" : "Wi-Fi is off"));
        Map<String, ScanResult> best = new HashMap<>();
        try {
            for (ScanResult r : wm.getScanResults()) {
                if (r.SSID == null || r.SSID.isEmpty()) continue;
                ScanResult o = best.get(r.SSID);
                if (o == null || r.level > o.level) best.put(r.SSID, r);
            }
        } catch (Exception ignored) { }
        List<ScanResult> nets = new ArrayList<>(best.values());
        Collections.sort(nets, (x, y) -> {
            boolean cx = x.SSID.equals(cur), cy = y.SSID.equals(cur);
            if (cx != cy) return cx ? -1 : 1;
            return y.level - x.level;
        });
        View focused = overlay != null ? overlay.findFocus() : null;
        String keep = focused != null && focused.getTag() instanceof String ? (String) focused.getTag() : null;
        list.removeAllViews();
        View toFocus = null;
        for (ScanResult r : nets) {
            View row = row(r, r.SSID.equals(cur));
            list.addView(row, new LinearLayout.LayoutParams(-1, dp(58)));
            if (toFocus == null || r.SSID.equals(keep)) toFocus = row;
        }
        if (nets.isEmpty()) list.addView(text("Looking for networks\u2026", 15, DIM));
        if (toFocus != null && (keep != null || focused == null)) { final View f = toFocus; f.post(f::requestFocus); }
    }

    static boolean secured(ScanResult r) {
        String c = r.capabilities == null ? "" : r.capabilities;
        return c.contains("WEP") || c.contains("PSK") || c.contains("EAP") || c.contains("SAE");
    }

    static String bars(int level) {
        int n = WifiManager.calculateSignalLevel(level, 5);
        String all = "\u2582\u2584\u2586\u2588";
        return all.substring(0, Math.max(1, Math.min(4, n)));
    }

    private View row(ScanResult r, boolean connected) {
        LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), 0, dp(16), 0);
        row.setTag(r.SSID);
        row.setFocusable(true);
        row.setClickable(true);
        row.setBackground(box(CARD, 0x55C9A86A, 12, false));
        row.setOnFocusChangeListener((v, f) -> v.setBackground(box(CARD, 0x55C9A86A, 12, f)));
        TextView sig = text(bars(r.level), 18, GOLD);
        sig.setWidth(dp(56));
        row.addView(sig);
        TextView name = text(r.SSID, 18, TEXT);
        LinearLayout.LayoutParams nl = new LinearLayout.LayoutParams(0, -2, 1);
        row.addView(name, nl);
        if (connected) row.addView(text("Connected", 14, 0xFF8FE39A));
        if (secured(r)) { TextView lk = text("Locked", 13, DIM); lk.setPadding(dp(10), 0, 0, 0); row.addView(lk); }
        final ScanResult rr = r;
        row.setOnClickListener(v -> pick(rr, connected));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(58));
        lp.bottomMargin = dp(6);
        row.setLayoutParams(lp);
        return row;
    }

    private void styleButton(Button b) {
        b.setAllCaps(false);
        b.setTextColor(TEXT);
        b.setFocusable(true);
        android.graphics.drawable.StateListDrawable bg = new android.graphics.drawable.StateListDrawable();
        bg.addState(new int[]{android.R.attr.state_focused}, box(CARD, GOLD, 12, true));
        bg.addState(new int[]{}, box(CARD, 0x66C9A86A, 12, false));
        b.setBackground(bg);
    }

    private void pick(ScanResult r, boolean connected) {
        if (connected) { status.setText("Connected to " + r.SSID); return; }
        if (!secured(r)) { connect(r, null); return; }
        askPassword(r);
    }

    // ---------- password keyboard ----------
    private void askPassword(final ScanResult r) {
        final StringBuilder pw = new StringBuilder();
        final boolean[] show = {false};
        LinearLayout root = new LinearLayout(a);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(14);
        root.setPadding(pad, dp(4), pad, dp(8));
        final TextView field = text("", 20, 0xFFFFE7B0);
        field.setGravity(Gravity.CENTER);
        field.setPadding(dp(10), dp(8), dp(10), dp(8));
        field.setBackground(box(0xFF0D0E11, GOLD, 10, false));
        root.addView(field, new LinearLayout.LayoutParams(-1, -2));
        final TextView msg = text("Enter the Wi-Fi password", 13, DIM);
        msg.setGravity(Gravity.CENTER);
        root.addView(msg);
        final Runnable draw = () -> {
            if (pw.length() == 0) { field.setText(""); return; }
            if (show[0]) field.setText(pw.toString());
            else { StringBuilder b = new StringBuilder(); for (int i = 0; i < pw.length(); i++) b.append('\u25cf'); field.setText(b.toString()); }
        };
        final boolean[] caps = {false};
        final LinearLayout keys = new LinearLayout(a);
        keys.setOrientation(LinearLayout.VERTICAL);
        root.addView(keys);
        final String[][] rows = {
                {"1", "2", "3", "4", "5", "6", "7", "8", "9", "0"},
                {"q", "w", "e", "r", "t", "y", "u", "i", "o", "p"},
                {"a", "s", "d", "f", "g", "h", "j", "k", "l", "-"},
                {"z", "x", "c", "v", "b", "n", "m", "_", ".", "@"},
                {"Shift", "!", "#", "$", "%", "&", "*", "Space", "\u232b"},
        };
        final List<Button> letters = new ArrayList<>();
        Button first = null;
        for (String[] rr : rows) {
            LinearLayout line = new LinearLayout(a);
            line.setGravity(Gravity.CENTER);
            for (String k : rr) {
                Button b = new Button(a);
                b.setText(k);
                b.setTextSize(16);
                b.setPadding(0, 0, 0, 0);
                b.setMinWidth(0);
                b.setMinimumWidth(0);
                styleButton(b);
                LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(dp(k.length() > 1 ? 86 : 48), dp(44));
                bp.setMargins(dp(3), dp(3), dp(3), dp(3));
                line.addView(b, bp);
                if (k.length() == 1 && Character.isLetter(k.charAt(0))) letters.add(b);
                if ("Shift".equals(k)) b.setOnClickListener(v -> {
                    caps[0] = !caps[0];
                    for (Button lb : letters) { String t = lb.getText().toString(); lb.setText(caps[0] ? t.toUpperCase() : t.toLowerCase()); }
                });
                else if ("Space".equals(k)) b.setOnClickListener(v -> { pw.append(' '); draw.run(); });
                else if ("\u232b".equals(k)) b.setOnClickListener(v -> { if (pw.length() > 0) pw.deleteCharAt(pw.length() - 1); draw.run(); });
                else b.setOnClickListener(v -> { pw.append(b.getText().toString()); draw.run(); });
                if (first == null && "q".equals(k)) first = b;
            }
            keys.addView(line);
        }
        LinearLayout actions = new LinearLayout(a);
        actions.setGravity(Gravity.END);
        Button showBtn = new Button(a);
        showBtn.setText("Show");
        styleButton(showBtn);
        showBtn.setOnClickListener(v -> { show[0] = !show[0]; showBtn.setText(show[0] ? "Hide" : "Show"); draw.run(); });
        Button cancel = new Button(a);
        cancel.setText("Cancel");
        styleButton(cancel);
        Button go = new Button(a);
        go.setText("Connect");
        styleButton(go);
        for (Button b : new Button[]{showBtn, cancel, go}) {
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(dp(120), dp(46));
            bp.setMargins(dp(4), dp(6), dp(4), 0);
            actions.addView(b, bp);
        }
        root.addView(actions);

        // 0.10.92: password keyboard as a panel inside the same in-layout overlay (no Dialog window)
        TextView ptitle = text("Wi-Fi  \u00b7  " + r.SSID, 18, TEXT);
        ptitle.setGravity(Gravity.CENTER);
        ptitle.setPadding(0, 0, 0, dp(4));
        root.addView(ptitle, 0);
        root.setBackground(box(0xFF14161B, GOLD, 16, false));
        root.setClickable(true);
        passwordPanel = root;
        cancel.setOnClickListener(v -> hidePassword());
        go.setOnClickListener(v -> {
            if (pw.length() < 8 && (r.capabilities.contains("PSK") || r.capabilities.contains("SAE"))) { msg.setText("A Wi-Fi password is at least 8 characters."); return; }
            hidePassword();
            connect(r, pw.toString());
        });
        if (card != null) card.setVisibility(View.INVISIBLE);
        overlay.addView(root, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        if (first != null) { final Button f = first; f.post(f::requestFocus); }
    }

    // ---------- connect ----------
    @SuppressWarnings("deprecation")
    private void connect(ScanResult r, String password) {
        connectingSsid = r.SSID;
        sawConnecting = false;
        status.setText("Connecting to " + r.SSID + "\u2026");
        int netId = -1;
        try {
            WifiConfiguration c = new WifiConfiguration();
            c.SSID = "\"" + r.SSID + "\"";
            if (password == null) c.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.NONE);
            else if (r.capabilities.contains("WEP")) { c.wepKeys[0] = "\"" + password + "\""; c.wepTxKeyIndex = 0; c.allowedKeyManagement.set(WifiConfiguration.KeyMgmt.NONE); }
            else c.preSharedKey = "\"" + password + "\"";
            netId = wm.addNetwork(c);
            if (netId != -1) {
                wm.disconnect();
                wm.enableNetwork(netId, true);
                wm.reconnect();
            }
        } catch (Exception e) { android.util.Log.i("FZone", "wifi connect: " + e); }
        connectingNetId = netId;
        android.util.Log.i("FZone", "wifi connect ssid=" + r.SSID + " netId=" + netId + " owner=" + owner());
        if (netId == -1) { finishConnect(false, "Couldn't connect to " + r.SSID); return; }
        h.removeCallbacks(timeout);
        h.postDelayed(timeout, 25000);
    }

    private boolean owner() {
        try {
            android.app.admin.DevicePolicyManager d = (android.app.admin.DevicePolicyManager) a.getSystemService(Context.DEVICE_POLICY_SERVICE);
            return d.isDeviceOwnerApp(a.getPackageName());
        } catch (Exception e) { return false; }
    }

    private void connectTimeout() {
        if (connectingSsid == null) return;
        boolean ok = connectingSsid.equals(currentSsid());
        finishConnect(ok, ok ? "Connected to " + connectingSsid : (sawConnecting ? "Wrong password" : "Couldn't connect to " + connectingSsid));
    }

    @SuppressWarnings("deprecation")
    private void finishConnect(boolean ok, String message) {
        h.removeCallbacks(timeout);
        if (!ok && connectingNetId != -1) {
            // forget only the network we just added, so a wrong password doesn't keep retrying
            try { wm.removeNetwork(connectingNetId); wm.saveConfiguration(); } catch (Exception ignored) { }
        }
        connectingSsid = null;
        connectingNetId = -1;
        if (status != null) status.setText(message);
        refresh();
    }
}

/** Top-level receiver (d8 34 fails on anonymous listener classes here). */
final class FZoneWifiReceiver extends BroadcastReceiver {
    private final FZoneWifiPicker p;
    FZoneWifiReceiver(FZoneWifiPicker p) { this.p = p; }
    @Override public void onReceive(Context c, Intent i) { p.onWifiEvent(i); }
}

/** Small drawn padlock (no emoji font needed). */
final class LockIcon extends View {
    private final android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
    LockIcon(Context c) { super(c); }
    @Override protected void onDraw(android.graphics.Canvas c) {
        float w = getWidth(), h = getHeight();
        p.setColor(0xFFBFC2C8);
        p.setStyle(android.graphics.Paint.Style.STROKE);
        p.setStrokeWidth(w * 0.12f);
        c.drawArc(new android.graphics.RectF(w * 0.25f, h * 0.08f, w * 0.75f, h * 0.62f), 180, 180, false, p);
        p.setStyle(android.graphics.Paint.Style.FILL);
        c.drawRoundRect(new android.graphics.RectF(w * 0.1f, h * 0.42f, w * 0.9f, h * 0.95f), w * 0.12f, w * 0.12f, p);
    }
}
