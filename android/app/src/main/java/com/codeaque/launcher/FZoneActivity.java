package com.codeaque.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * 0.10.87 The F-Zone: a calm adult section for Frances, laid out like Kids mode.
 * Three big PC tiles (Moonlight straight into a Sunshine app on Code's rig), Get Games
 * (Aptoide search), and the games she installs herself. No screen time, no PIN.
 * Code's way back: hold the small gear (top right) for the F-Zone menu.
 */
public class FZoneActivity extends Activity {
    /** "Open full CodeAque" until the next restart of CodeAque (process). */
    static volatile boolean away;

    static final int BG = 0xFF0D0E11, CARD = 0xFF17191E, CARD_HI = 0xFF1F2228,
            LINE = 0xFF2A2D34, TEXT = 0xFFECE9E2, DIM = 0xFF8C8F96, GOLD = 0xFFC9A86A;
    static final String ACTION_INSTALLED = "com.codeaque.launcher.FZONE_INSTALLED";
    static final String ACTION_LOCK = "com.codeaque.launcher.FZONE_LOCK";

    private SharedPreferences prefs;
    private LinearLayout myGamesBox;
    private TextView aptoideTitle, aptoideSub;
    private ProgressBar aptoideBar;
    private EditText search;
    private final List<ResolveInfo> myGames = new ArrayList<>();
    private volatile boolean aptoideBusy;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("codeaque", MODE_PRIVATE);
        immersive();
        View home = extras() ? build() : picker();
        boolean installer = getIntent() != null && ACTION_INSTALLED.equals(getIntent().getAction());
        if (!extras()) { setContentView(home); if (deviceMode() && !installer) showSplash(); }   // 0.10.88 picker; 0.10.89 GTA splash first in device mode
        else if (b == null && !installer) {
            // 0.10.87: ~2 s branded splash (dark, gold wordmark), then straight into the F-Zone home.
            FrameLayout stack = new FrameLayout(this);
            stack.addView(home);
            View splash = splash();
            stack.addView(splash);
            setContentView(stack);
            splash.postDelayed(() -> splash.animate().alpha(0f).setDuration(350)
                    .withEndAction(() -> stack.removeView(splash)).start(), FZone.SPLASH_MS);
        } else setContentView(home);
        handleInstall(getIntent());
        if (getIntent() != null && ACTION_LOCK.equals(getIntent().getAction())) { setIntent(new Intent()); setLock(true); }
    }

    @Override protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        if (!extras() && deviceMode() && (i == null || i.getAction() == null)) showSplash();   // 0.10.89: every Home press
        handleInstall(i);
        if (i != null && ACTION_LOCK.equals(i.getAction())) setLock(true);
    }

    @Override protected void onResume() {
        super.onResume();
        immersive();
        applyKiosk();
        refreshAptoide();
        if (myGamesBox != null) loadMyGames();
        boolean backFromGame = launching;
        if (backFromGame && !extras() && deviceMode()) showSplash();   // 0.10.89: every return from a game
        if (loading != null) loading.setVisibility(View.GONE);
        launching = false;
        playMedia();
        startGlow();
        uiH.removeCallbacks(wifiPoll); updateWifi(); uiH.postDelayed(wifiPoll, 3000);
        lookupMoonlight();
    }

    @Override protected void onPause() {
        super.onPause();
        uiH.removeCallbacks(wifiPoll);
        if (briHold) briStop();
        pauseMedia();
        stopGlow();
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        try { if (ap != null) ap.release(); } catch (Exception ignored) { }
        try { if (vp != null) vp.release(); } catch (Exception ignored) { }
        ap = null; vp = null;
    }

    // ---------- 0.10.88 game picker over Code's looping video ----------
    private android.media.MediaPlayer ap;
    private android.media.MediaPlayer vp;                 // 0.10.93 looping muted picker background video
    private android.view.TextureView pickerTv;
    private ImageView poster, loading;
    private final List<FZoneGlowTile> tiles = new ArrayList<>();
    private android.animation.ValueAnimator glowClock;
    private android.media.SoundPool clickPool;
    private int clickId;

    /** Shared clock for the tiles' gold sweep and glow pulse: 30 fps, ~6 s per lap. */
    private void startGlow() {
        if (tiles.isEmpty() || (glowClock != null && glowClock.isStarted())) return;
        glowClock = android.animation.ValueAnimator.ofFloat(0f, 1f);
        glowClock.setDuration(6000);
        glowClock.setRepeatCount(android.animation.ValueAnimator.INFINITE);
        glowClock.setInterpolator(new android.view.animation.LinearInterpolator());
        final long[] last = {0};
        glowClock.addUpdateListener(a -> {
            long now = android.os.SystemClock.uptimeMillis();
            if (now - last[0] < 33) return;
            last[0] = now;
            float ph = (Float) a.getAnimatedValue();
            float pulse = (float) (0.5 - 0.5 * Math.cos(ph * 2 * Math.PI * 2));   // two soft pulses per lap
            for (int i = 0; i < tiles.size(); i++) tiles.get(i).tick((ph + i * 0.33f) % 1f, pulse);
        });
        glowClock.start();
    }

    private void stopGlow() {
        if (glowClock != null) { glowClock.cancel(); glowClock = null; }
    }

    /** Tap feel: short click sound and a light haptic tick. */
    private void feedback(View v) {
        try { v.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY); } catch (Exception ignored) { }
        try {
            if (clickPool == null) {
                clickPool = new android.media.SoundPool.Builder().setMaxStreams(2).build();
                clickId = clickPool.load(getAssets().openFd("hhselect.wav"), 1);
            }
            clickPool.play(clickId, 0.8f, 0.8f, 1, 0, 1f);
        } catch (Exception ignored) { }
    }
    private boolean launching;
    private android.app.Dialog pinDialog;   // 0.10.92: open PIN keypad, closed by Back / B
    static volatile String lastState = "";   // for adb checks: "playing", "paused", "launch:<app>"

    // ---------- 0.10.89 F-Zone device mode: GTA splash (about 3 s, with the picker audio) before the picker ----------
    private FrameLayout pickerRoot;
    private View splashLayer;
    private long lastSplash;
    private boolean deviceMode() {
        return FZone.deviceMode(prefs.contains(FZone.PREF_DEVICE), prefs.getBoolean(FZone.PREF_DEVICE, false), Build.MODEL);
    }
    private android.media.MediaPlayer splashMp;
    private final Runnable splashSafety = () -> endSplash();

    /** 0.10.90: Code's splash video (10 s, with its own sound), full screen, aspect kept (black letterbox if needed).
     *  Skip with a tap or A / B / Start. Picker music is paused while it plays. */
    private void showSplash() {
        android.util.Log.i("FZone", "showSplash pickerRoot=" + (pickerRoot != null));
        if (pickerRoot == null) return;
        long now = android.os.SystemClock.uptimeMillis();
        if (splashLayer != null && now - lastSplash < 1500) return;   // one splash per entry, not two
        lastSplash = now;
        if (splashLayer != null) endSplash();
        final FrameLayout layer = new FrameLayout(this);
        layer.setBackgroundColor(0xFF000000);
        layer.setClickable(true);
        layer.setFocusable(true);
        layer.setOnClickListener(v -> endSplash());
        layer.setOnKeyListener((v, keyCode, ev) -> {
            if (isSkipKey(keyCode)) { if (ev.getAction() == KeyEvent.ACTION_DOWN) endSplash(); return true; }
            return false;
        });
        final android.view.TextureView tv = new android.view.TextureView(this);
        tv.setOpaque(false);
        layer.addView(tv, new FrameLayout.LayoutParams(-1, -1));
        pickerRoot.addView(layer, new FrameLayout.LayoutParams(-1, -1));
        splashLayer = layer;
        pauseMedia();
        tv.setSurfaceTextureListener(new FZoneSplashSurface(this, layer));
        layer.post(layer::requestFocus);
        layer.removeCallbacks(splashSafety);
        layer.postDelayed(splashSafety, 13000);   // safety: never stay on the splash if the video fails
    }

    void splashPrepared(android.view.View layer, android.media.MediaPlayer mp) {
        android.util.Log.i("FZone", "splash prepared, current=" + (splashLayer == layer) + " launching=" + launching);
        if (splashLayer == layer && !launching) try { mp.start(); } catch (Exception ignored) { }
    }

    void splashSurfaceReady(android.view.View layer, android.graphics.SurfaceTexture st, int w, int h) {
        if (splashLayer != layer) return;
        int vw = 1280, vh = 720;
        try {
            android.media.MediaMetadataRetriever mr = new android.media.MediaMetadataRetriever();
            android.content.res.AssetFileDescriptor afd = getAssets().openFd("fzone/fzone-splash.mp4");
            mr.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength()); afd.close();
            vw = Integer.parseInt(mr.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH));
            vh = Integer.parseInt(mr.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT));
            mr.release();
        } catch (Exception ignored) { }
        // 0.10.91: fill the screen (centre-crop), no black bars
        float s = Math.max(w / (float) vw, h / (float) vh);
        // find the TextureView holding this texture
        android.view.ViewGroup g = (android.view.ViewGroup) layer;
        for (int i = 0; i < g.getChildCount(); i++) {
            android.view.View c = g.getChildAt(i);
            if (c instanceof android.view.TextureView) {
                android.graphics.Matrix m = new android.graphics.Matrix();
                m.setScale(vw * s / w, vh * s / h);
                m.postTranslate((w - vw * s) / 2f, (h - vh * s) / 2f);
                ((android.view.TextureView) c).setTransform(m);
            }
        }
        try {
            android.media.MediaPlayer mp = new android.media.MediaPlayer();
            mp.setAudioAttributes(new android.media.AudioAttributes.Builder()
                    .setUsage(android.media.AudioAttributes.USAGE_MEDIA)
                    .setContentType(android.media.AudioAttributes.CONTENT_TYPE_MOVIE).build());
            android.content.res.AssetFileDescriptor fd = getAssets().openFd("fzone/fzone-splash.mp4");
            mp.setDataSource(fd.getFileDescriptor(), fd.getStartOffset(), fd.getLength()); fd.close();
            mp.setSurface(new android.view.Surface(st));
            mp.setLooping(false);
            mp.setOnCompletionListener(new FZoneSplashDone(this));
            mp.setOnErrorListener(new FZoneSplashError(this));
            mp.setOnPreparedListener(new FZoneSplashPrepared(this, layer));
            mp.prepareAsync();
            splashMp = mp;
        } catch (Exception e) { android.util.Log.i("FZone", "splash start failed: " + e); endSplash(); }
    }

    static boolean isSkipKey(int keyCode) {
        return keyCode == KeyEvent.KEYCODE_BUTTON_A || keyCode == KeyEvent.KEYCODE_BUTTON_B
                || keyCode == KeyEvent.KEYCODE_BUTTON_START || keyCode == KeyEvent.KEYCODE_DPAD_CENTER
                || keyCode == KeyEvent.KEYCODE_ENTER;
    }

    void endSplash() {
        android.util.Log.i("FZone", "endSplash layer=" + (splashLayer != null));
        final View layer = splashLayer;
        splashLayer = null;
        try { if (splashMp != null) { splashMp.setOnCompletionListener(null); splashMp.release(); } } catch (Exception ignored) { }
        splashMp = null;
        if (layer == null) return;
        layer.removeCallbacks(splashSafety);
        layer.animate().alpha(0f).setDuration(300).withEndAction(() -> {
            if (layer.getParent() == pickerRoot) pickerRoot.removeView(layer);
            if (!launching) playMedia();
            if (!tiles.isEmpty()) tiles.get(0).requestFocus();
        }).start();
    }

    private View picker() {
        FrameLayout root = new FrameLayout(this);
        pickerRoot = root;
        root.setBackgroundColor(0xFF000000);
        // 0.10.92: Code's new design as a static full-screen centre-crop background (edge to edge, no looping video).
        poster = new ImageView(this);
        poster.setScaleType(ImageView.ScaleType.CENTER_CROP);
        poster.setImageResource(R.drawable.fzone_picker_bg);
        root.addView(poster, new FrameLayout.LayoutParams(-1, -1));
        // 0.10.93: Code's animated design (the splash video) loops muted behind the tiles, full-screen centre-crop.
        // The static poster underneath shows until the first video frame and if the video can't play.
        pickerTv = new android.view.TextureView(this);
        pickerTv.setOpaque(false);
        root.addView(pickerTv, new FrameLayout.LayoutParams(-1, -1));
        pickerTv.setSurfaceTextureListener(new FZonePickerSurface(this));

        View shade = new View(this);
        shade.setBackground(new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP, new int[]{0xE6000000, 0x99000000, 0x00000000}));
        FrameLayout.LayoutParams sl = new FrameLayout.LayoutParams(-1, (int) (getResources().getDisplayMetrics().heightPixels * 0.42f), Gravity.BOTTOM);
        root.addView(shade, sl);

        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        View first = null;
        int[] icons = {R.drawable.fzone_icon_story, R.drawable.fzone_icon_online, R.drawable.fzone_icon_cairo,
                R.drawable.fzone_icon_hoodlum18};   // 0.10.94: logo-only crop of hoodlum18_boxart.png (no baked-in 18+ badge)
        tiles.clear();
        for (int i = 0; i < FZone.PICKER.length; i++) {
            String[] p = FZone.PICKER[i];
            // 0.10.122 K56 (Frances): Cairo -> "GTA 5 Neo Cairo", Hoodlum Asylum -> "GTA 4 Neo Cairo" (labels only).
            String tileLabel = "K56".equals(Build.MODEL) && "Cairo".equals(p[0]) ? "GTA 5 Neo Cairo"
                    : "K56".equals(Build.MODEL) && "Hoodlum Asylum".equals(p[0]) ? "GTA 4 Neo Cairo" : p[0];
            FZoneGlowTile btn = new FZoneGlowTile(this, icons[i], tileLabel);
            btn.setContentDescription(p[0]);
            final String app = p[1];
            // 0.10.106: PIN removed on all F-Zone tiles per Code's request
            btn.setOnClickListener(v -> { feedback(v); launch(app); });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1);
            if (i > 0) lp.leftMargin = dp(14);
            row.addView(btn, lp);
            tiles.add(btn);
            if (first == null) first = btn;
        }
        // 0.10.90: "GTA 6" coming-soon tile. Focusable like the others; selecting it only shows a message.
        FZoneGlowTile soon = new FZoneGlowTile(this, "GTA 6", "GTA 6", true);
        soon.setContentDescription("GTA 6, coming soon");
        soon.setAgeBadge(true);
        soon.setOnClickListener(v -> { feedback(v); Toast.makeText(this, "GTA 6 is coming soon.", Toast.LENGTH_SHORT).show(); });
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1);
        slp.leftMargin = dp(14);
        row.addView(soon, slp);
        tiles.add(soon);
        // 0.10.94: five smaller tiles in a centred row about 60% of the screen wide, sitting under the GTA logo
        // in the background (the logo ends around 68% of the height) instead of covering the left side.
        int screenW = getResources().getDisplayMetrics().widthPixels;
        int screenH = getResources().getDisplayMetrics().heightPixels;
        int tileH = Math.round(screenH * 0.26f);
        FrameLayout.LayoutParams rl = new FrameLayout.LayoutParams(Math.round(screenW * 0.60f), Math.max(dp(110), tileH),
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        rl.bottomMargin = dp(12);
        root.addView(row, rl);

        if ("K56".equals(Build.MODEL)) addK56GameRows(root, screenW, screenH, row);   // 0.10.111/112: K56 only (Frances): local PSP + Roblox tiles above the GTA tiles

        addTopBar(root);

        loading = new ImageView(this);
        topFit(loading);
        loading.setBackgroundColor(Color.TRANSPARENT);   // the backdrop fills any side bars
        loading.setClickable(true);
        loading.setVisibility(View.GONE);
        root.addView(loading, new FrameLayout.LayoutParams(-1, -1));
        if (first != null) { final View f = first; f.post(f::requestFocus); }
        surfaceReady();   // 0.10.92: start the looping picker audio (no picker video any more)
        return root;
    }

    // ---------- 0.10.91 top-right: Wi-Fi chip (network + signal), settings gear, and an offline banner ----------
    private TextView wifiChip, offlineBanner;
    private final Runnable wifiPoll = () -> wifiTick();
    private void wifiTick() { updateWifi(); uiH.postDelayed(wifiPoll, 3000); }

    private void addTopBar(FrameLayout root) {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        wifiChip = text("Wi-Fi", 13, 0xCCFFFFFF, false);
        wifiChip.setPadding(dp(14), dp(8), dp(14), dp(8));
        wifiChip.setFocusable(true);
        wifiChip.setClickable(true);
        wifiChip.setContentDescription("Wi-Fi");
        wifiChip.setBackground(chipBg(false));
        wifiChip.setOnFocusChangeListener((x, f) -> x.setBackground(chipBg(f)));
        wifiChip.setOnClickListener(v -> { feedback(v); openWifi(); });
        bar.addView(wifiChip);
        // 0.10.95: Bluetooth button between the Wi-Fi chip and the gear. One press (touch or D-pad + A) opens
        // Android's Bluetooth settings to pair/connect headphones, speakers or controllers. Blue icon = Bluetooth on.
        btBtn = new ImageView(this);
        btBtn.setImageResource(R.drawable.ic_bt);
        btBtn.setScaleType(ImageView.ScaleType.FIT_CENTER);
        btBtn.setPadding(dp(12), dp(8), dp(12), dp(8));
        btBtn.setFocusable(true);
        btBtn.setClickable(true);
        btBtn.setContentDescription("Bluetooth");
        btBtn.setBackground(chipBg(false));
        btBtn.setOnFocusChangeListener((x, f) -> x.setBackground(chipBg(f)));
        btBtn.setOnClickListener(v -> { feedback(v); openBluetooth(); });
        LinearLayout.LayoutParams btp = new LinearLayout.LayoutParams(dp(46), dp(36));
        btp.leftMargin = dp(8);
        bar.addView(btBtn, btp);
        TextView gear = text("\u2699", 18, 0xAAFFFFFF, false);
        gear.setPadding(dp(14), dp(8), dp(14), dp(8));
        gear.setFocusable(true);
        gear.setClickable(true);
        gear.setContentDescription("Settings");
        gear.setBackground(chipBg(false));
        gear.setOnFocusChangeListener((x, f) -> x.setBackground(chipBg(f)));
        gear.setOnClickListener(v -> { feedback(v); smallMenu(); });
        gear.setOnLongClickListener(v -> { menu(); return true; });   // Code's hidden menu
        LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(-2, -2);
        gp.leftMargin = dp(8);
        bar.addView(gear, gp);
        FrameLayout.LayoutParams bl = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.END);
        bl.topMargin = dp(8); bl.rightMargin = dp(10);
        root.addView(bar, bl);

        offlineBanner = text("No WiFi \u2013 tap to connect", 15, 0xFFFFE7B0, false);
        offlineBanner.setGravity(Gravity.CENTER);
        offlineBanner.setPadding(dp(22), dp(10), dp(22), dp(10));
        offlineBanner.setBackground(box(0xE60D0E11, GOLD, dp(18)));
        offlineBanner.setFocusable(true);
        offlineBanner.setClickable(true);
        offlineBanner.setVisibility(View.GONE);
        offlineBanner.setOnClickListener(v -> { feedback(v); openWifi(); });
        FrameLayout.LayoutParams ol = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        ol.topMargin = dp(12);
        root.addView(offlineBanner, ol);
        updateWifi();
    }

    // ---------- 0.10.95 Bluetooth button (top-right bar) ----------
    private ImageView btBtn;

    /** Opens Android's Bluetooth settings. Screen pinning (no device owner) blocks other apps, so unpin first
     *  (same as the Moonlight stream); onResume pins again when he comes back. Full lock allows Settings. */
    private void openBluetooth() {
        if (!owner() && inLockTask()) { try { stopLockTask(); } catch (Exception ignored) { } }
        try { startActivity(new Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS)); return; }
        catch (Exception ignored) { }
        try { startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS)); }
        catch (Exception e) { Toast.makeText(this, "Bluetooth settings couldn't open", Toast.LENGTH_SHORT).show(); }
    }

    /** Blue icon when Bluetooth is on, dim white when off. Only reads the on/off state (no scanning, no prompt). */
    private void updateBluetooth() {
        if (btBtn == null) return;
        boolean on = false;
        try {
            android.bluetooth.BluetoothAdapter ba = android.bluetooth.BluetoothAdapter.getDefaultAdapter();
            on = ba != null && ba.isEnabled();
        } catch (Exception ignored) { }
        btBtn.setColorFilter(on ? 0xFF4FA3FF : 0xAAFFFFFF);
        btBtn.setContentDescription(on ? "Bluetooth on" : "Bluetooth off");
    }

    private GradientDrawable chipBg(boolean focused) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(focused ? 0xCC3A3020 : 0x66000000);
        g.setCornerRadius(dp(16));
        g.setStroke(dp(focused ? 2 : 1), focused ? 0xFFFFE7B0 : 0x44FFFFFF);
        return g;
    }

    /** Wi-Fi state: -1 offline, otherwise signal level 0..4 on Wi-Fi (5 = connected over something else). */
    private void updateWifi() {
        if (wifiChip == null) return;
        boolean online = false, onWifi = false;
        try {
            android.net.ConnectivityManager cm = (android.net.ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
            android.net.Network n = cm.getActiveNetwork();
            android.net.NetworkCapabilities nc = n == null ? null : cm.getNetworkCapabilities(n);
            online = nc != null && nc.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET);
            onWifi = nc != null && nc.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI);
        } catch (Exception ignored) { }
        updateBluetooth();   // 0.10.95: same 3 s poll as the Wi-Fi chip
        String label = "Wi-Fi";
        if (online) {
            String ssid = null; int lvl = -1;
            try {
                android.net.wifi.WifiManager wm = (android.net.wifi.WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
                android.net.wifi.WifiInfo wi = wm.getConnectionInfo();
                if (wi != null && onWifi) {
                    ssid = wi.getSSID();
                    if (ssid != null) { ssid = ssid.replace("\"", ""); if (ssid.contains("unknown ssid")) ssid = null; }
                    lvl = android.net.wifi.WifiManager.calculateSignalLevel(wi.getRssi(), 5);
                }
            } catch (Exception ignored) { }
            String bars = lvl < 0 ? "" : ("\u2582\u2584\u2586\u2588".substring(0, Math.max(1, Math.min(4, lvl)))) + "  ";
            label = bars + (ssid != null ? ssid : (onWifi ? "Wi-Fi connected" : "Online"));
        } else label = "Wi-Fi  \u00b7  not connected";
        wifiChip.setText(label);
        wifiChip.setContentDescription("Wi-Fi: " + label);
        offlineBanner.setVisibility(online ? View.GONE : View.VISIBLE);
    }

    /** Wi-Fi quick panel (Android 10+), else the Wi-Fi settings page. Screen pinning blocks other apps, so release it first;
     *  onResume pins again when she is back. */
    private FZoneWifiPicker wifiPicker;
    private void openWifi() {
        if (wifiPicker == null) wifiPicker = new FZoneWifiPicker(this);
        wifiPicker.show();
    }

    private void smallMenu() {
        final String[] items = {"Change 18+ PIN", "Wi-Fi"};
        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("Settings")
                .setItems(items, (d, which) -> { if (which == 0) changePin(); else openWifi(); })
                .setNegativeButton("Close", null)
                .show();
    }

    // ---------- 0.10.91 screen brightness: hold the volume keys while F-Zone is in front ----------
    static final String PREF_BRIGHTNESS = "fzoneBrightness";
    private final android.os.Handler uiH = new android.os.Handler(android.os.Looper.getMainLooper());
    private float briLevel = 0.5f;
    private int briDir;
    private boolean briHold;
    private long briStarted;
    private TextView briOverlay;
    private final Runnable briTick = () -> briStep();
    private final Runnable briHide = () -> briFade();

    static float clampBri(float v) { return v < 0.02f ? 0.02f : (v > 1f ? 1f : v); }

    private boolean canWriteSystem() {
        try { return Build.VERSION.SDK_INT < 23 || android.provider.Settings.System.canWrite(this); }
        catch (Exception e) { return false; }
    }

    private float readBrightness() {
        try {
            int v = android.provider.Settings.System.getInt(getContentResolver(), android.provider.Settings.System.SCREEN_BRIGHTNESS);
            return clampBri(v / 255f);
        } catch (Exception e) {
            int saved = prefs.getInt(PREF_BRIGHTNESS, -1);
            return saved >= 0 ? clampBri(saved / 255f) : 0.5f;
        }
    }

    /** System brightness (all apps) when WRITE_SETTINGS is granted; otherwise only this window. Never throws. */
    private void applyBrightness(float level, boolean remember) {
        level = clampBri(level);
        int v = Math.max(1, Math.round(level * 255f));
        boolean system = false;
        if (canWriteSystem()) {
            try {
                android.content.ContentResolver cr = getContentResolver();
                android.provider.Settings.System.putInt(cr, android.provider.Settings.System.SCREEN_BRIGHTNESS_MODE,
                        android.provider.Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL);
                system = android.provider.Settings.System.putInt(cr, android.provider.Settings.System.SCREEN_BRIGHTNESS, v);
            } catch (Exception ignored) { system = false; }
        }
        try {
            android.view.WindowManager.LayoutParams lp = getWindow().getAttributes();
            lp.screenBrightness = system ? android.view.WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE : level;
            getWindow().setAttributes(lp);
        } catch (Exception ignored) { }
        if (remember) prefs.edit().putInt(PREF_BRIGHTNESS, v).apply();
        android.util.Log.i("FZone", "brightness " + v + " system=" + system);
    }

    private void briStart(int dir) {
        if (briHold) return;
        briHold = true; briDir = dir; briStarted = android.os.SystemClock.uptimeMillis();
        briLevel = readBrightness();
        uiH.removeCallbacks(briHide);
        briStep();
    }

    private void briStep() {
        if (!briHold) return;
        briLevel = clampBri(briLevel + briDir * 0.012f);
        applyBrightness(briLevel, false);
        showBriOverlay();
        if (android.os.SystemClock.uptimeMillis() - briStarted > 8000) { briStop(); return; }   // safety if a key-up is lost
        uiH.postDelayed(briTick, 30);
    }

    private void briStop() {
        if (!briHold) return;
        briHold = false;
        uiH.removeCallbacks(briTick);
        applyBrightness(briLevel, true);
        uiH.removeCallbacks(briHide);
        uiH.postDelayed(briHide, 1500);
    }

    private void showBriOverlay() {
        if (pickerRoot == null) return;
        if (briOverlay == null) {
            briOverlay = text("", 20, 0xFFFFE7B0, false);
            briOverlay.setGravity(Gravity.CENTER);
            briOverlay.setPadding(dp(22), dp(12), dp(22), dp(12));
            briOverlay.setBackground(box(0xCC0D0E11, GOLD, dp(18)));
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
            lp.topMargin = dp(36);
            pickerRoot.addView(briOverlay, lp);
        }
        briOverlay.setText("\u2600  " + Math.round(briLevel * 100f) + "%");
        briOverlay.animate().cancel();
        briOverlay.setAlpha(1f);
        briOverlay.setVisibility(View.VISIBLE);
        briOverlay.bringToFront();
    }

    private void briFade() {
        if (briOverlay == null) return;
        briOverlay.animate().alpha(0f).setDuration(350).start();
    }

    private static boolean isVolumeKey(int k) { return k == KeyEvent.KEYCODE_VOLUME_UP || k == KeyEvent.KEYCODE_VOLUME_DOWN; }

    @Override public boolean onKeyUp(int keyCode, KeyEvent ev) {
        if (isVolumeKey(keyCode)) {
            if (briHold) { briStop(); return true; }
            if (!ev.isCanceled()) {
                try {
                    ((android.media.AudioManager) getSystemService(AUDIO_SERVICE)).adjustStreamVolume(android.media.AudioManager.STREAM_MUSIC,
                            keyCode == KeyEvent.KEYCODE_VOLUME_UP ? android.media.AudioManager.ADJUST_RAISE : android.media.AudioManager.ADJUST_LOWER,
                            android.media.AudioManager.FLAG_SHOW_UI);
                } catch (Exception ignored) { }
            }
            return true;
        }
        return super.onKeyUp(keyCode, ev);
    }

    /** 0.10.93: start the looping, muted background video (the splash video file, already bundled). */
    void pickerSurfaceReady(android.graphics.SurfaceTexture st) {
        try { if (vp != null) vp.release(); } catch (Exception ignored) { }
        vp = null;
        try {
            android.media.MediaPlayer mp = new android.media.MediaPlayer();
            android.content.res.AssetFileDescriptor fd = getAssets().openFd("fzone/fzone-splash.mp4");
            mp.setDataSource(fd.getFileDescriptor(), fd.getStartOffset(), fd.getLength()); fd.close();
            mp.setSurface(new android.view.Surface(st));
            mp.setVolume(0f, 0f);
            mp.setLooping(true);
            mp.setOnPreparedListener(new FZonePickerPrepared(this));
            mp.setOnErrorListener(new FZonePickerError(this));
            mp.prepareAsync();
            vp = mp;
        } catch (Exception e) { android.util.Log.i("FZone", "picker video failed: " + e); vp = null; }
    }

    void pickerVideoPrepared(android.media.MediaPlayer mp) {
        if (mp != vp) return;
        fitPickerVideo();
        if (!launching && resumed && splashLayer == null) try { mp.start(); } catch (Exception ignored) { }
    }

    void pickerVideoFailed() {
        try { if (vp != null) vp.release(); } catch (Exception ignored) { }
        vp = null;   // the static poster stays visible
    }

    /** Centre-crop the 16:9 video so it fills the screen edge to edge (same as the splash). */
    private void fitPickerVideo() {
        if (pickerTv == null || pickerTv.getWidth() == 0) return;
        int vw = 1280, vh = 720;
        try { if (vp != null && vp.getVideoWidth() > 0) { vw = vp.getVideoWidth(); vh = vp.getVideoHeight(); } } catch (Exception ignored) { }
        float w = pickerTv.getWidth(), h = pickerTv.getHeight();
        // 0.10.93: the first ~3.4 s of the video has a thin black strip on the left (6 px) and top (4 px).
        // Zoom in slightly from the bottom-right anchor so those strips fall outside the screen; the right/bottom crop is ~1.5%.
        final float cropL = 10f, cropT = 7f;   // video pixels, with margin
        float s = Math.max(w / (vw - cropL), h / (vh - cropT));
        android.graphics.Matrix m = new android.graphics.Matrix();
        m.setScale(vw * s / w, vh * s / h);
        m.postTranslate(w - vw * s, h - vh * s);   // anchor bottom-right
        pickerTv.setTransform(m);
    }

    /** 0.10.92: the picker background is a static image; only the looping picker audio starts here. */
    void surfaceReady() {
        try {
            android.content.res.AssetFileDescriptor fd = getAssets().openFd(FZone.PICKER_AUDIO);
            ap = new android.media.MediaPlayer();
            ap.setAudioAttributes(new android.media.AudioAttributes.Builder()
                    .setUsage(android.media.AudioAttributes.USAGE_MEDIA)
                    .setContentType(android.media.AudioAttributes.CONTENT_TYPE_MUSIC).build());
            ap.setDataSource(fd.getFileDescriptor(), fd.getStartOffset(), fd.getLength()); fd.close();
            ap.setLooping(true);
            ap.setOnPreparedListener(mp -> { if (!launching && hasWindowFocusOrResumed()) { mp.start(); lastState = "playing"; } });
            ap.prepareAsync();
        } catch (Exception e) { ap = null; }
    }

    private boolean resumed;
    private boolean hasWindowFocusOrResumed() { return resumed; }

    private void playMedia() {
        resumed = true;
        try { if (ap != null && !ap.isPlaying()) { ap.start(); lastState = "playing"; } } catch (Exception ignored) { }
        try { if (vp != null && splashLayer == null && !vp.isPlaying()) vp.start(); } catch (Exception ignored) { }
        android.util.Log.i("FZone", "resume picker audioPlaying=" + (ap != null && ap.isPlaying()));
    }

    private void pauseMedia() {
        resumed = false;
        try { if (ap != null && ap.isPlaying()) ap.pause(); } catch (Exception ignored) { }
        try { if (vp != null && vp.isPlaying()) vp.pause(); } catch (Exception ignored) { }
        if (!lastState.startsWith("launch")) lastState = "paused";
    }

    // ---------- 0.10.91 age lock: PIN is created on the device (enter + confirm), then asked on every 18+ launch ----------
    private void askAgePin(final String app) {
        final Runnable go = () -> launch(app);
        if (prefs.getString(FZonePinReceiver.PREF_HASH, null) == null) createPin(go);
        else verifyPin("18+  \u00b7  " + app, go);
    }

    private void createPin(final Runnable done) {
        final String[] first = {null};
        keypad("Create a 4-digit PIN", "Choose a PIN for the 18+ games", pin -> {
            if (first[0] == null) { first[0] = pin; return ">Enter it again to confirm"; }
            if (!first[0].equals(pin)) { first[0] = null; return "!The two PINs didn't match. Start again.|Choose a PIN for the 18+ games"; }
            prefs.edit().putString(FZonePinReceiver.PREF_HASH, LockPin.newHash(pin)).putInt("fzoneAgeWrong", 0).remove("fzoneAgeWaitUntil").commit();
            Toast.makeText(this, "PIN saved.", Toast.LENGTH_SHORT).show();
            if (done != null) uiH.post(done);
            return null;
        });
    }

    private void verifyPin(String title, final Runnable ok) {
        final String stored = prefs.getString(FZonePinReceiver.PREF_HASH, null);
        if (stored == null) { createPin(ok); return; }
        long wait0 = prefs.getLong("fzoneAgeWaitUntil", 0) - System.currentTimeMillis();
        if (wait0 > 0) { Toast.makeText(this, "Too many tries. Please wait " + ((wait0 + 999) / 1000) + " s.", Toast.LENGTH_LONG).show(); return; }
        keypad(title, "Enter the 4-digit PIN", pin -> {
            long w = prefs.getLong("fzoneAgeWaitUntil", 0) - System.currentTimeMillis();
            if (w > 0) return "Too many tries. Please wait " + ((w + 999) / 1000) + " s.";
            if (LockPin.check(pin, stored)) {
                prefs.edit().putInt("fzoneAgeWrong", 0).remove("fzoneAgeWaitUntil").apply();
                if (ok != null) uiH.post(ok);
                return null;
            }
            int wrong = prefs.getInt("fzoneAgeWrong", 0) + 1;
            android.content.SharedPreferences.Editor ed = prefs.edit().putInt("fzoneAgeWrong", wrong);
            if (wrong >= 5) ed.putLong("fzoneAgeWaitUntil", System.currentTimeMillis() + 30_000L).putInt("fzoneAgeWrong", 0);
            ed.apply();
            return wrong >= 5 ? "That PIN isn't right. Please wait 30 s." : "That PIN isn't right. Try again.";
        });
    }

    private void changePin() {
        if (prefs.getString(FZonePinReceiver.PREF_HASH, null) == null) { createPin(null); return; }
        verifyPin("Change PIN", () -> createPin(null));
    }

    /** On-screen keypad (d-pad + A, or touch). onDone gets the 4 digits and returns: null = close; ">text" = new prompt;
     *  "!error|prompt" = show error then prompt; any other text = show as an error, clear the digits. */
    private void keypad(String title, String prompt, final java.util.function.Function<String, String> onDone) {
        final StringBuilder entered = new StringBuilder();
        final String[] cur = {prompt};
        final android.widget.LinearLayout box = new android.widget.LinearLayout(this);
        box.setOrientation(android.widget.LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        int pad = dp(18);
        box.setPadding(pad, dp(8), pad, pad);
        final TextView dots = new TextView(this);
        dots.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 34);
        dots.setTextColor(0xFFFFE7B0);
        dots.setGravity(Gravity.CENTER);
        dots.setLetterSpacing(0.4f);
        final TextView msg = new TextView(this);
        msg.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 15);
        msg.setTextColor(0xFFECE9E2);
        msg.setGravity(Gravity.CENTER);
        msg.setText(prompt);
        box.addView(dots);
        box.addView(msg);
        final android.app.AlertDialog[] dlg = new android.app.AlertDialog[1];
        final Runnable refresh = () -> {
            StringBuilder b = new StringBuilder();
            for (int k = 0; k < 4; k++) b.append(k < entered.length() ? "\u25cf " : "\u25cb ");
            dots.setText(b.toString().trim());
        };
        refresh.run();
        final java.util.function.IntConsumer press = d -> {
            if (d < 0) { if (entered.length() > 0) entered.deleteCharAt(entered.length() - 1); refresh.run(); return; }
            if (entered.length() >= 4) return;
            entered.append(d);
            refresh.run();
            if (entered.length() < 4) return;
            String r = onDone.apply(entered.toString());
            if (r == null) { if (dlg[0] != null) dlg[0].dismiss(); return; }
            entered.setLength(0);
            if (r.startsWith(">")) { cur[0] = r.substring(1); msg.setText(cur[0]); dots.postDelayed(refresh, 250); return; }
            String err = r, next = null;
            if (r.startsWith("!")) { int bar = r.indexOf('|'); err = r.substring(1, bar); next = r.substring(bar + 1); }
            if (next != null) cur[0] = next;
            msg.setText(err);
            dots.postDelayed(refresh, 600);
            final String back = cur[0];
            msg.postDelayed(() -> msg.setText(back), 2200);
        };
        android.widget.GridLayout grid = new android.widget.GridLayout(this);
        grid.setColumnCount(3);
        String[] keys = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "\u232b", "0", "\u2715"};
        Button firstKey = null;
        for (String k : keys) {
            Button b = new Button(this);
            b.setText(k);
            b.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 22);
            b.setTextColor(0xFFECE9E2);
            b.setAllCaps(false);
            b.setFocusable(true);
            android.graphics.drawable.StateListDrawable bg = new android.graphics.drawable.StateListDrawable();
            GradientDrawable foc = new GradientDrawable(); foc.setColor(0xFF3A3020); foc.setCornerRadius(dp(12)); foc.setStroke(dp(2), 0xFFFFE7B0);
            GradientDrawable nor = new GradientDrawable(); nor.setColor(0xFF1F2228); nor.setCornerRadius(dp(12)); nor.setStroke(dp(1), 0x66C9A86A);
            bg.addState(new int[]{android.R.attr.state_focused}, foc);
            bg.addState(new int[]{}, nor);
            b.setBackground(bg);
            b.setContentDescription("\u232b".equals(k) ? "delete" : ("\u2715".equals(k) ? "cancel" : k));
            android.widget.GridLayout.LayoutParams gp = new android.widget.GridLayout.LayoutParams();
            gp.width = dp(84); gp.height = dp(56);
            gp.setMargins(dp(5), dp(5), dp(5), dp(5));
            if ("\u232b".equals(k)) b.setOnClickListener(v -> press.accept(-1));
            else if ("\u2715".equals(k)) b.setOnClickListener(v -> { if (dlg[0] != null) dlg[0].dismiss(); });
            else { final int d = Integer.parseInt(k); b.setOnClickListener(v -> press.accept(d)); }
            grid.addView(b, gp);
            if (firstKey == null) firstKey = b;
        }
        android.widget.LinearLayout.LayoutParams gl = new android.widget.LinearLayout.LayoutParams(-2, -2);
        gl.topMargin = dp(8);
        box.addView(grid, gl);
        dlg[0] = new android.app.AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(title)
                .setView(box)
                .create();
        dlg[0].setOnKeyListener((d, keyCode, ev) -> {
            if (ev.getAction() != KeyEvent.ACTION_DOWN) return false;
            int n = -1;
            if (keyCode >= KeyEvent.KEYCODE_0 && keyCode <= KeyEvent.KEYCODE_9) n = keyCode - KeyEvent.KEYCODE_0;
            else if (keyCode >= KeyEvent.KEYCODE_NUMPAD_0 && keyCode <= KeyEvent.KEYCODE_NUMPAD_9) n = keyCode - KeyEvent.KEYCODE_NUMPAD_0;
            if (n >= 0) { press.accept(n); return true; }
            if (keyCode == KeyEvent.KEYCODE_DEL) { press.accept(-1); return true; }
            // 0.10.92: Back / controller B closes the PIN dialog without saving anything
            if (keyCode == KeyEvent.KEYCODE_BACK || keyCode == KeyEvent.KEYCODE_BUTTON_B || keyCode == KeyEvent.KEYCODE_ESCAPE) {
                if (dlg[0] != null) dlg[0].dismiss();
                return true;
            }
            return false;
        });
        dlg[0].setCancelable(true);
        pinDialog = dlg[0];
        dlg[0].setOnDismissListener(dd -> { if (pinDialog == dd) pinDialog = null; });
        dlg[0].show();
        if (firstKey != null) { final Button fk = firstKey; fk.post(fk::requestFocus); }
    }

    private void launch(String app) {
        if (launching) return;
        launching = true;
        pauseMedia();
        lastState = "launch:" + app;
        android.util.Log.i("FZone", "launch " + app + " audioPlaying=" + (ap != null && ap.isPlaying()));
        loading.setImageResource(FZone.onlineArt(app) ? R.drawable.fzone_loading_online : R.drawable.fzone_loading_story);
        loading.setAlpha(0f);
        loading.setVisibility(View.VISIBLE);
        loading.animate().alpha(1f).setDuration(200).start();
        loading.postDelayed(() -> stream(app), FZone.LOADING_MS);
    }

    @Override public void onWindowFocusChanged(boolean has) {
        super.onWindowFocusChanged(has);
        if (has) immersive();
    }


    @Override public void onBackPressed() {
        // 0.10.92: an open PIN dialog closes on Back (nothing saved); the picker itself still treats Back as "stay here" in boot mode.
        if (closePinDialog()) return;
        if (wifiPicker != null && wifiPicker.onBack()) return;   // 0.10.92: password panel first, then the Wi-Fi picker
        // In boot mode the F-Zone is home, so Back stays here.
        if (!prefs.getBoolean(FZone.PREF_BOOT, false)) super.onBackPressed();
    }

    private boolean closePinDialog() {
        android.app.Dialog d = pinDialog;
        if (d == null || !d.isShowing()) return false;
        d.dismiss();
        return true;
    }

    private void immersive() {
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= 28) {
            android.view.WindowManager.LayoutParams lp = getWindow().getAttributes();
            lp.layoutInDisplayCutoutMode = android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setAttributes(lp);
        }
        if (Build.VERSION.SDK_INT >= 30) {
            try { getWindow().setDecorFitsSystemWindows(false); } catch (Exception ignored) { }
        }
    }


    /** Top-aligned "fit": the whole picture is shown, centred sideways, touching the top. */
    static void topFit(ImageView iv) { topFit(iv, 1f); }

    static void topFit(ImageView iv, final float artScale) {
        iv.setScaleType(ImageView.ScaleType.MATRIX);
        Runnable r = () -> {
            Drawable d = iv.getDrawable();
            if (d == null || iv.getWidth() == 0) return;
            float dw = d.getIntrinsicWidth(), dh = d.getIntrinsicHeight();
            float s = Math.min(iv.getWidth() / dw, iv.getHeight() / dh) * artScale;   // 0.10.90
            android.graphics.Matrix m = new android.graphics.Matrix();
            m.setScale(s, s);
            m.postTranslate((iv.getWidth() - dw * s) / 2f, 0f);
            iv.setImageMatrix(m);
        };
        iv.addOnLayoutChangeListener((v, a1, b1, c1, d1, a2, b2, c2, d2) -> r.run());
        iv.post(r);
    }

    private int dp(float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()));
    }

    private GradientDrawable box(int fill, int stroke, float radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(radius));
        if (stroke != 0) g.setStroke(dp(1.5f), stroke);
        return g;
    }

    private TextView text(String s, float sp, int color, boolean light) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        t.setTypeface(Typeface.create(light ? "sans-serif-light" : "sans-serif", Typeface.NORMAL));
        return t;
    }

    /** Focus (D-pad / handheld buttons) and touch both show a thin gold line. */
    private void focusable(View v, float radius) {
        v.setFocusable(true);
        v.setClickable(true);
        v.setBackground(box(CARD, LINE, radius));
        v.setOnFocusChangeListener((x, f) -> x.setBackground(box(f ? CARD_HI : CARD, f ? GOLD : LINE, radius)));
    }


    // ---------- 0.10.111 K56: local PSP game tiles (PPSSPP) and Roblox games for boys ----------
    static final String[][] K56_ROBLOX = {
            {"Blox Fruits", "2753915549"}, {"Jailbreak", "606849621"}, {"BedWars", "6872265039"},
            {"Arsenal", "286090429"}, {"Blade Ball", "13772394625"}, {"Murder Mystery 2", "142823291"}};
    static final String[][] K56_PSP = {
            {"Tomb Raider", "tomb raider|lara croft|tombraider"},
            {"Harry Potter", "harry potter|potter"},
            {"Assassin's Creed", "assassin|creed"}};

    private void addK56GameRows(FrameLayout root, int screenW, int screenH, LinearLayout gtaRow) {
        // 0.10.112: one centred row of local games (PSP tiles that exist on the device, then the Roblox games)
        // sits ABOVE the GTA cloud tiles; the GTA row is made shorter and stays at the bottom.
        int gtaH = Math.round(screenH * 0.19f);
        FrameLayout.LayoutParams gp = (FrameLayout.LayoutParams) gtaRow.getLayoutParams();
        gp.height = Math.max(dp(90), gtaH);
        gtaRow.setLayoutParams(gp);

        LinearLayout band = new LinearLayout(this);
        band.setOrientation(LinearLayout.HORIZONTAL);
        band.setGravity(Gravity.CENTER);
        int th = Math.round(screenH * 0.27f);
        int tw = Math.round(screenW * 0.092f);

        java.util.List<java.io.File> found = k56PspFiles();
        int shown = 0;
        for (String[] g : K56_PSP) {
            java.io.File f = null;
            for (java.io.File c : found) {
                String n = c.getName().toLowerCase(Locale.ROOT);
                for (String k : g[1].split("\\|")) if (n.contains(k)) { f = c; break; }
                if (f != null) break;
            }
            if (f == null) continue;
            final String path = f.getAbsolutePath();
            // 0.10.121 K56: real game cover art on the PSP tiles.
            FZoneGlowTile t = new FZoneGlowTile(this, k56Cover(g[0]), g[0]);   // 0.10.122: game title instead of "PSP"
            t.setAlpha(1f);
            t.setContentDescription("PSP " + g[0]);
            t.setOnClickListener(v -> { feedback(v); openK56Psp(path); });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Math.round(tw * 1.25f), th);
            if (band.getChildCount() > 0) lp.leftMargin = dp(8);
            band.addView(t, lp);
            tiles.add(t);
            shown++;
        }
        // 0.10.117: the six Roblox-for-boys tiles were removed from the K56 home at Code's request.
        // 0.10.113: Marvel Rivals on GeForce NOW, in the same row above the GTA tiles (K56 only).
        FZoneGlowTile mr = new FZoneGlowTile(this, R.drawable.k56_cover_mr, "Marvel Rivals");   // 0.10.122: game title
        mr.setAlpha(1f);
        mr.setContentDescription("Marvel Rivals on GeForce NOW");
        mr.setOnClickListener(v -> { feedback(v); openK56Rivals(); });
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(Math.round(tw * 1.25f), th);
        mlp.leftMargin = dp(8);
        band.addView(mr, mlp);
        tiles.add(mr);
        // 0.10.118 K56 only: three free-to-play GeForce NOW adventure games next to Marvel Rivals (Code's choice).
        for (String[] g : K56_GFN) {
            final String url = Catalog.gfnGame(g[1]);
            FZoneGlowTile gt = new FZoneGlowTile(this, k56Cover(g[0]), g[0]);   // 0.10.122: game title
            gt.setAlpha(1f);
            gt.setContentDescription(g[0] + " on GeForce NOW");
            gt.setOnClickListener(v -> { feedback(v); openK56Gfn(url); });
            LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(Math.round(tw * 1.25f), th);
            glp.leftMargin = dp(8);
            band.addView(gt, glp);
            tiles.add(gt);
        }

        FrameLayout.LayoutParams bl = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        bl.bottomMargin = Math.max(dp(90), gtaH) + dp(22);
        root.addView(band, bl);
        android.util.Log.i("FZone", "k56 psp tiles " + shown + " of " + found.size() + " files");
    }

    private TextView k56Header(String s) {
        TextView t = text(s, 12, 0xFFFFE7B0, true);
        t.setLetterSpacing(0.14f);
        t.setShadowLayer(4, 0, 2, Color.BLACK);
        return t;
    }

    private java.util.List<java.io.File> k56PspFiles() {
        java.util.List<java.io.File> roots = new ArrayList<>();
        roots.add(new java.io.File("/sdcard"));
        roots.add(android.os.Environment.getExternalStorageDirectory());
        try { return PspScan.scan(roots); } catch (Exception e) { return new ArrayList<>(); }
    }

    private void leaveK56Lock() {
        if (!owner() && inLockTask()) { try { stopLockTask(); } catch (Exception ignored) { } }
    }

    private void openK56Roblox(String place) {
        leaveK56Lock();
        launching = true;   // returning home shows the splash again, like coming back from a cloud game
        pauseMedia();
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("roblox://placeId=" + place))
                    .setPackage("com.roblox.client").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Exception e) {
            try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.roblox.com/games/" + place + "/")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); }
            catch (Exception e2) { launching = false; Toast.makeText(this, "Roblox isn't installed.", Toast.LENGTH_SHORT).show(); }
        }
    }

    private void openK56Psp(String path) {
        String pkg = null;
        for (String p : new String[]{"org.ppsspp.ppsspp", "org.ppsspp.ppssppgold"})
            if (getPackageManager().getLaunchIntentForPackage(p) != null) { pkg = p; break; }
        if (pkg == null) { Toast.makeText(this, "PPSSPP isn't installed.", Toast.LENGTH_SHORT).show(); return; }
        leaveK56Lock();
        launching = true;
        pauseMedia();
        android.os.StrictMode.VmPolicy old = android.os.StrictMode.getVmPolicy();
        try {
            android.os.StrictMode.setVmPolicy(new android.os.StrictMode.VmPolicy.Builder().build());
            startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(Uri.fromFile(new java.io.File(path)), "*/*")
                    .setPackage(pkg).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION));
        } catch (Exception e) {
            android.util.Log.i("FZone", "ppsspp open failed " + e);
            try { startActivity(getPackageManager().getLaunchIntentForPackage(pkg)); } catch (Exception ignored) { launching = false; }
        } finally { android.os.StrictMode.setVmPolicy(old); }
    }

    static final String[][] K56_GFN = {
            {"Where Winds Meet", "ee378cd0-f9ac-4b62-b622-4646d9f88e63"},
            {"Genshin Impact", "64cc9e92-6ad6-49b9-a335-8a579ba7b434"},
            {"Wuthering Waves", "891174c3-61a5-4b20-a3a1-adc85985708e"}};

    // 0.10.121 K56: cover art for the PSP and GeForce NOW tiles.
    private static int k56Cover(String name) {
        if ("Tomb Raider".equals(name)) return R.drawable.k56_cover_tomb;
        if ("Harry Potter".equals(name)) return R.drawable.k56_cover_hp;
        if ("Assassin's Creed".equals(name)) return R.drawable.k56_cover_ac;
        if ("Where Winds Meet".equals(name)) return R.drawable.k56_cover_wwm;
        if ("Genshin Impact".equals(name)) return R.drawable.k56_cover_gi;
        if ("Wuthering Waves".equals(name)) return R.drawable.k56_cover_wuwa;
        return R.drawable.k56_cover_mr;
    }

    private void openK56Rivals() { openK56Gfn(Catalog.RIVALS_GFN); }

    private void openK56Gfn(String url) {
        leaveK56Lock();
        launching = true;
        pauseMedia();
        if (getPackageManager().getLaunchIntentForPackage("com.nvidia.geforcenow") != null) {
            try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)).setPackage("com.nvidia.geforcenow").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); return; }
            catch (Exception ignored) { }
        }
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)).setPackage("com.android.chrome").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); return; }
        catch (Exception ignored) { }
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); }
        catch (Exception e) { launching = false; Toast.makeText(this, "No browser to open GeForce NOW.", Toast.LENGTH_SHORT).show(); }
    }

    private boolean extras() { return prefs.getBoolean(FZone.PREF_EXTRAS, false); }

    private View build() {
        boolean extras = extras();
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(BG);
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(28);
        col.setPadding(pad, dp(20), pad, dp(24));
        sv.addView(col);
        root.addView(sv);

        // Top bar: title, search, gear (hold).
        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = text("THE F-ZONE", 22, TEXT, true);
        title.setLetterSpacing(0.35f);
        top.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        search = new EditText(this);
        search.setHint("Search your games");
        search.setHintTextColor(DIM);
        search.setTextColor(TEXT);
        search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        search.setSingleLine(true);
        search.setBackground(box(CARD, LINE, 20));
        search.setPadding(dp(16), dp(8), dp(16), dp(8));
        search.addTextChangedListener(new FZoneSearchWatch(this::showMyGames));
        top.addView(search, new LinearLayout.LayoutParams(dp(260), ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView gear = text("\u2699", 20, DIM, false);
        gear.setPadding(dp(18), dp(6), dp(6), dp(6));
        gear.setFocusable(true);
        gear.setOnClickListener(v -> Toast.makeText(this, "Hold for F-Zone settings", Toast.LENGTH_SHORT).show());
        gear.setOnLongClickListener(v -> { menu(); return true; });
        top.addView(gear);
        col.addView(top);

        // Three big PC tiles.
        LinearLayout big = new LinearLayout(this);
        int h = Math.max(dp(170), (int) (getResources().getDisplayMetrics().heightPixels * (extras ? 0.42f : 0.66f)));
        LinearLayout.LayoutParams bigLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, h);
        bigLp.topMargin = dp(22);
        View first = null;
        int tiles = FZone.tileCount(extras);
        for (int i = 0; i < tiles; i++) {
            String[] t = FZone.PC_TILES[i];
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.BOTTOM | Gravity.START);
            card.setPadding(dp(24), dp(20), dp(24), dp(22));
            focusable(card, 22);
            TextView glyph = text(i == 2 ? "\u25b3" : "\u25cb", extras ? 40 : 56, GOLD, true);
            LinearLayout.LayoutParams gl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, 0, 1);
            card.addView(glyph, gl);
            card.addView(text(t[0], extras ? 26 : 34, TEXT, true));
            TextView sub = text(t[1], 13, DIM, false);
            sub.setPadding(0, dp(4), 0, 0);
            card.addView(sub);
            final String app = t[2];
            card.setOnClickListener(v -> stream(app));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1);
            if (i > 0) lp.leftMargin = dp(18);
            big.addView(card, lp);
            if (first == null) first = card;
        }
        col.addView(big, bigLp);

        if (!extras) {   // 0.10.87: "just a GTA device" - two big GTA tiles only
            search.setVisibility(View.GONE);
            if (first != null) { final View f = first; f.post(f::requestFocus); }
            return root;
        }
        // Get Games: Aptoide (one-click install) + searches.
        col.addView(header("Get Games"));
        HorizontalScrollView hs = new HorizontalScrollView(this);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(this);
        hs.addView(row);
        LinearLayout apt = new LinearLayout(this);
        apt.setOrientation(LinearLayout.VERTICAL);
        apt.setGravity(Gravity.CENTER_VERTICAL);
        apt.setPadding(dp(20), dp(12), dp(20), dp(12));
        focusable(apt, 16);
        aptoideTitle = text("Get Aptoide", 17, TEXT, false);
        aptoideSub = text("One tap to install", 12, DIM, false);
        aptoideBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        aptoideBar.setMax(100);
        aptoideBar.setVisibility(View.GONE);
        apt.addView(aptoideTitle);
        apt.addView(aptoideSub);
        apt.addView(aptoideBar, new LinearLayout.LayoutParams(dp(150), dp(6)));
        apt.setOnClickListener(v -> aptoideTap());
        row.addView(apt, new LinearLayout.LayoutParams(dp(200), dp(78)));
        for (String g : FZone.GET_GAMES) {
            LinearLayout c = new LinearLayout(this);
            c.setOrientation(LinearLayout.VERTICAL);
            c.setGravity(Gravity.CENTER_VERTICAL);
            c.setPadding(dp(20), dp(12), dp(20), dp(12));
            focusable(c, 16);
            c.addView(text(g, 17, TEXT, false));
            c.addView(text("Search in Aptoide", 12, DIM, false));
            c.setOnClickListener(v -> aptoideSearch(g));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(200), dp(78));
            lp.leftMargin = dp(14);
            row.addView(c, lp);
        }
        col.addView(hs);

        // Her own games.
        col.addView(header("My Games"));
        myGamesBox = new LinearLayout(this);
        myGamesBox.setOrientation(LinearLayout.VERTICAL);
        col.addView(myGamesBox);

        if (first != null) { final View f = first; f.post(f::requestFocus); }
        return root;
    }

    private View splash() {
        LinearLayout v = new LinearLayout(this);
        v.setOrientation(LinearLayout.VERTICAL);
        v.setGravity(Gravity.CENTER);
        v.setBackgroundColor(BG);
        v.setClickable(true);   // taps wait for the splash to finish
        TextView word = text("F-ZONE", 54, GOLD, true);
        word.setLetterSpacing(0.45f);
        v.addView(word);
        View line = new View(this);
        line.setBackgroundColor(GOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(72), dp(1.5f));
        lp.topMargin = dp(18);
        v.addView(line, lp);
        TextView by = text("CODEAQUE", 11, DIM, false);
        by.setLetterSpacing(0.5f);
        by.setPadding(0, dp(14), 0, 0);
        v.addView(by);
        word.setAlpha(0f);
        word.animate().alpha(1f).setDuration(600).start();
        return v;
    }

    private TextView header(String s) {
        TextView t = text(s.toUpperCase(Locale.ROOT), 12, DIM, false);
        t.setLetterSpacing(0.25f);
        t.setPadding(dp(4), dp(26), 0, dp(10));
        return t;
    }

    // ---------- 0.10.91 find the paired PC's UUID and the app ids in Moonlight's own data (needs root; fallbacks otherwise) ----------
    private volatile boolean lookedUp;
    private void lookupMoonlight() {
        if (lookedUp) return;
        lookedUp = true;
        final String host = prefs.getString(FZone.PREF_HOST, FZone.DEFAULT_HOST);
        new Thread(() -> {
            try {
                java.io.File db = new java.io.File(getCacheDir(), "c4.db");
                String r = suRun("cat /data/data/com.limelight/databases/computers4.db > " + db.getAbsolutePath() + " && chmod 666 " + db.getAbsolutePath());
                if (r == null || !db.exists() || db.length() == 0) return;
                String uuid = null;
                android.database.sqlite.SQLiteDatabase sq = android.database.sqlite.SQLiteDatabase.openDatabase(db.getAbsolutePath(), null, android.database.sqlite.SQLiteDatabase.OPEN_READONLY);
                try (android.database.Cursor c = sq.rawQuery("select UUID from Computers where ComputerName=? and ServerCert is not null limit 1", new String[]{host})) {
                    if (c.moveToFirst()) uuid = c.getString(0);
                } finally { sq.close(); }
                if (uuid == null || !uuid.matches("[0-9A-Fa-f-]{36}")) return;
                android.content.SharedPreferences.Editor ed = prefs.edit().putString(FZone.PREF_UUID, uuid);
                java.io.File al = new java.io.File(getCacheDir(), "applist.xml");
                suRun("cat /data/data/com.limelight/cache/applist/" + uuid + " > " + al.getAbsolutePath() + " && chmod 666 " + al.getAbsolutePath());
                if (al.exists() && al.length() > 0) {
                    byte[] raw = new byte[(int) al.length()];
                    try (java.io.FileInputStream in = new java.io.FileInputStream(al)) { int off = 0, n; while (off < raw.length && (n = in.read(raw, off, raw.length - off)) > 0) off += n; }
                    java.util.regex.Matcher m = java.util.regex.Pattern.compile("<AppTitle>([^<]*)</AppTitle><ID>(\\d+)</ID>").matcher(new String(raw, "UTF-8"));
                    while (m.find()) ed.putString("fzoneAppId:" + m.group(1), m.group(2));
                }
                ed.apply();
                db.delete(); al.delete();
                android.util.Log.i("FZone", "moonlight lookup uuid=" + uuid);
            } catch (Exception e) { android.util.Log.i("FZone", "moonlight lookup failed: " + e); }
        }).start();
    }

    // ---------- PC streaming ----------
    private void stream(final String sunshineApp) {
        // 0.10.109: tapping a tile wakes the cloud PC if it is off and opens Moonlight once it answers;
        // if the PC is already on, Moonlight opens straight away.
        CloudBootClient.whenReady(this, prefs.getString(FZone.PREF_HOST, FZone.DEFAULT_HOST),
                () -> resumed, () -> streamNow(sunshineApp), this::backToPicker);
    }

    private void streamNow(String sunshineApp) {
        String ml = null;
        for (String p : FZone.MOONLIGHT_PKGS) if (installed(p)) { ml = p; break; }
        if (ml == null) {
            Toast.makeText(this, "Moonlight isn't installed yet.", Toast.LENGTH_LONG).show();
            try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + FZone.MOONLIGHT_PKG)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); }
            catch (Exception e) { backToPicker(); }
            return;
        }
        String host = prefs.getString(FZone.PREF_HOST, FZone.DEFAULT_HOST);
        Intent i = new Intent(Intent.ACTION_MAIN)
                .setClassName(ml, FZone.MOONLIGHT_TRAMPOLINE)
                .putExtra(FZone.EXTRA_HOST_NAME, host)
                .putExtra(FZone.EXTRA_APP_NAME, sunshineApp)
                .putExtra(FZone.EXTRA_UUID, prefs.getString(FZone.PREF_UUID, FZone.DEFAULT_UUID))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        String appId = prefs.getString("fzoneAppId:" + sunshineApp, FZone.fallbackAppId(sunshineApp));
        if (appId != null) i.putExtra(FZone.EXTRA_APP_ID, appId);
        android.util.Log.i("FZone", "stream host=" + host + " uuid=" + prefs.getString(FZone.PREF_UUID, FZone.DEFAULT_UUID) + " appId=" + appId + " app=" + sunshineApp);
        // Screen pinning (no device owner) blocks opening another app, so unpin for the stream;
        // Home brings her straight back here and onResume pins again. Full lock (device owner) allows Moonlight.
        if (!owner() && inLockTask()) { try { stopLockTask(); } catch (Exception ignored) { } }
        try { startActivity(i); }
        catch (Exception e) { Toast.makeText(this, "Moonlight could not start " + sunshineApp + ": " + e.getMessage(), Toast.LENGTH_LONG).show(); backToPicker(); }
    }

    /** Moonlight didn't open: hide the loading screen and play the picker again. */
    private void backToPicker() {
        if (loading != null) loading.setVisibility(View.GONE);
        launching = false;
        if (resumed) playMedia();
    }

    // ---------- Aptoide ----------
    private boolean installed(String pkg) {
        try { getPackageManager().getPackageInfo(pkg, 0); return true; }
        catch (PackageManager.NameNotFoundException e) { return false; }
    }

    private void refreshAptoide() {
        if (aptoideTitle == null || aptoideBusy) return;
        boolean have = installed(FZone.APTOIDE_PKG);
        aptoideTitle.setText(have ? "Aptoide" : "Get Aptoide");
        aptoideSub.setText(have ? "Open the store" : "One tap to install");
        aptoideBar.setVisibility(View.GONE);
    }

    private void aptoideTap() {
        if (installed(FZone.APTOIDE_PKG)) {
            Intent i = getPackageManager().getLaunchIntentForPackage(FZone.APTOIDE_PKG);
            if (i != null) startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            return;
        }
        if (aptoideBusy) return;
        aptoideBusy = true;
        aptoideTitle.setText("Getting Aptoide\u2026");
        aptoideSub.setText("Downloading 0%");
        aptoideBar.setProgress(0);
        aptoideBar.setVisibility(View.VISIBLE);
        new Thread(this::installAptoide, "fzone-aptoide").start();
    }

    private void aptoideSearch(String game) {
        if (!installed(FZone.APTOIDE_PKG)) {
            Toast.makeText(this, "Getting Aptoide first. Tap " + game + " again when it's done.", Toast.LENGTH_LONG).show();
            aptoideTap();
            return;
        }
        Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(FZone.aptoideSearchUri(game)))
                .setPackage(FZone.APTOIDE_PKG).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try { startActivity(i); }
        catch (Exception e) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://search?q=" + FZone.urlEncode(game)))
                        .setPackage(FZone.APTOIDE_PKG).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            } catch (Exception e2) { aptoideTap(); }
        }
    }

    private void ui(Runnable r) { runOnUiThread(r); }

    private void installAptoide() {
        java.io.File f = new java.io.File(getExternalCacheDir() != null ? getExternalCacheDir() : getCacheDir(), "aptoide.apk");
        try {
            String meta = readUrl(FZone.APTOIDE_META);
            String[] pm = FZone.parseMeta(meta);
            if (pm == null) throw new java.io.IOException("Aptoide's download info could not be read");
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            java.net.HttpURLConnection c = (java.net.HttpURLConnection) new java.net.URL(pm[0]).openConnection();
            c.setConnectTimeout(15000); c.setReadTimeout(30000);
            long total = c.getContentLengthLong(), done = 0; int last = -1;
            try (java.io.InputStream in = c.getInputStream(); java.io.FileOutputStream out = new java.io.FileOutputStream(f)) {
                byte[] buf = new byte[65536]; int n;
                while ((n = in.read(buf)) > 0) {
                    out.write(buf, 0, n); md.update(buf, 0, n); done += n;
                    int p = total > 0 ? (int) (done * 100 / total) : 0;
                    if (p != last) { last = p; final int pp = p; ui(() -> { aptoideBar.setProgress(pp); aptoideSub.setText("Downloading " + pp + "%"); }); }
                }
            }
            StringBuilder hex = new StringBuilder(); for (byte x : md.digest()) hex.append(String.format("%02x", x));
            if (!hex.toString().equals(pm[1])) { f.delete(); throw new java.io.IOException("the download didn't match its checksum"); }
            ui(() -> aptoideSub.setText("Installing\u2026"));
            if (rootInstall(f)) {
                f.delete();
                aptoideBusy = false;
                ui(() -> { refreshAptoide(); Toast.makeText(this, "Aptoide is installed.", Toast.LENGTH_SHORT).show(); });
                return;
            }
            sessionInstall(f);   // Android shows its one install prompt
        } catch (Exception e) {
            aptoideBusy = false;
            ui(() -> { refreshAptoide(); Toast.makeText(this, "Aptoide couldn't be installed: " + e.getMessage() + ". Check the Wi-Fi and tap again.", Toast.LENGTH_LONG).show(); });
        }
    }

    private static String readUrl(String u) throws java.io.IOException {
        java.net.HttpURLConnection c = (java.net.HttpURLConnection) new java.net.URL(u).openConnection();
        c.setConnectTimeout(15000); c.setReadTimeout(15000);
        try (java.io.InputStream in = c.getInputStream()) {
            java.io.ByteArrayOutputStream o = new java.io.ByteArrayOutputStream();
            byte[] b = new byte[8192]; int n; while ((n = in.read(b)) > 0) o.write(b, 0, n);
            return o.toString("UTF-8");
        }
    }

    /** Silent install with the K56's own su (non-Magisk). The APK is streamed in, so pm needs no file access. */
    private boolean rootInstall(java.io.File f) {
        String cmd = "cat " + SuRun.singleQuote(f.getAbsolutePath()) + " | pm install -r -S " + f.length();
        for (String bin : new String[]{"/system/xbin/su", "/system/bin/su", "su"}) {
            if (bin.startsWith("/") && !new java.io.File(bin).exists()) continue;
            try {
                Process p = new ProcessBuilder(bin).redirectErrorStream(true).start();
                try (java.io.OutputStream o = p.getOutputStream()) { o.write((cmd + " 2>&1\nexit\n").getBytes("UTF-8")); }
                StringBuilder out = new StringBuilder();
                Thread rd = new Thread(() -> {
                    try (java.io.BufferedReader r = new java.io.BufferedReader(new java.io.InputStreamReader(p.getInputStream()))) {
                        String l; while ((l = r.readLine()) != null) out.append(l).append('\n');
                    } catch (Exception ignored) { }
                });
                rd.start();
                boolean ended = Build.VERSION.SDK_INT >= 26 ? p.waitFor(120, java.util.concurrent.TimeUnit.SECONDS) : p.waitFor() >= 0;
                if (!ended) { p.destroy(); continue; }
                rd.join(2000);
                if (out.toString().contains("Success") && installed(FZone.APTOIDE_PKG)) return true;
            } catch (Exception ignored) { }
        }
        return false;
    }

    private void sessionInstall(java.io.File f) throws Exception {
        android.content.pm.PackageInstaller pi = getPackageManager().getPackageInstaller();
        android.content.pm.PackageInstaller.SessionParams sp = new android.content.pm.PackageInstaller.SessionParams(
                android.content.pm.PackageInstaller.SessionParams.MODE_FULL_INSTALL);
        sp.setAppPackageName(FZone.APTOIDE_PKG);
        int id = pi.createSession(sp);
        try (android.content.pm.PackageInstaller.Session s = pi.openSession(id)) {
            try (java.io.InputStream in = new java.io.FileInputStream(f); java.io.OutputStream out = s.openWrite("aptoide", 0, f.length())) {
                byte[] b = new byte[65536]; int n; while ((n = in.read(b)) > 0) out.write(b, 0, n); s.fsync(out);
            }
            Intent done = new Intent(this, FZoneActivity.class).setAction(ACTION_INSTALLED);
            int fl = Build.VERSION.SDK_INT >= 31 ? 0x02000000 /* FLAG_MUTABLE */ : 0;
            android.app.PendingIntent pend = android.app.PendingIntent.getActivity(this, 7, done, android.app.PendingIntent.FLAG_UPDATE_CURRENT | fl);
            s.commit(pend.getIntentSender());
        }
        f.delete();
    }

    private void handleInstall(Intent i) {
        if (i == null || !ACTION_INSTALLED.equals(i.getAction())) return;
        int st = i.getIntExtra(android.content.pm.PackageInstaller.EXTRA_STATUS, -999);
        if (st == android.content.pm.PackageInstaller.STATUS_PENDING_USER_ACTION) {
            Intent confirm = i.getParcelableExtra(Intent.EXTRA_INTENT);
            if (confirm != null) {
                try { startActivity(confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); }
                catch (Exception e) { Toast.makeText(this, "The installer could not be opened: " + e.getMessage(), Toast.LENGTH_LONG).show(); }
            }
            return;
        }
        aptoideBusy = false;
        if (st == android.content.pm.PackageInstaller.STATUS_SUCCESS) Toast.makeText(this, "Aptoide is installed.", Toast.LENGTH_SHORT).show();
        else Toast.makeText(this, "Aptoide wasn't installed: " + i.getStringExtra(android.content.pm.PackageInstaller.EXTRA_STATUS_MESSAGE)
                + ". If Android asks, allow CodeAque to install apps, then tap Get Aptoide again.", Toast.LENGTH_LONG).show();
        refreshAptoide();
        setIntent(new Intent());
    }

    // ---------- Her games ----------
    private void loadMyGames() {
        new Thread(() -> {
            PackageManager pm = getPackageManager();
            Intent q = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> all = pm.queryIntentActivities(q, 0);
            List<ResolveInfo> games = new ArrayList<>();
            java.util.HashSet<String> seen = new java.util.HashSet<>();
            for (ResolveInfo r : all) {
                ApplicationInfo ai = r.activityInfo.applicationInfo;
                if (FZone.hiddenFromMyGames(ai.packageName) || !seen.add(ai.packageName)) continue;
                boolean game = (ai.flags & ApplicationInfo.FLAG_IS_GAME) != 0
                        || (Build.VERSION.SDK_INT >= 26 && ai.category == ApplicationInfo.CATEGORY_GAME);
                if (game) games.add(r);
            }
            Collections.sort(games, (a, b) -> String.valueOf(a.loadLabel(pm)).compareToIgnoreCase(String.valueOf(b.loadLabel(pm))));
            ui(() -> { myGames.clear(); myGames.addAll(games); showMyGames(); });
        }, "fzone-games").start();
    }

    private void showMyGames() {
        if (myGamesBox == null) return;
        myGamesBox.removeAllViews();
        PackageManager pm = getPackageManager();
        String f = search == null ? "" : search.getText().toString().trim().toLowerCase(Locale.ROOT);
        List<ResolveInfo> shown = new ArrayList<>();
        for (ResolveInfo r : myGames)
            if (f.isEmpty() || String.valueOf(r.loadLabel(pm)).toLowerCase(Locale.ROOT).contains(f)) shown.add(r);
        if (shown.isEmpty()) {
            TextView t = text(myGames.isEmpty() ? "Games you install show up here." : "No games match \u201c" + f + "\u201d.", 14, DIM, false);
            t.setPadding(dp(4), dp(6), 0, dp(10));
            myGamesBox.addView(t);
            return;
        }
        int per = 6;
        LinearLayout row = null;
        for (int i = 0; i < shown.size(); i++) {
            if (i % per == 0) {
                row = new LinearLayout(this);
                LinearLayout.LayoutParams rl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(132));
                rl.bottomMargin = dp(14);
                myGamesBox.addView(row, rl);
            }
            ResolveInfo r = shown.get(i);
            LinearLayout c = new LinearLayout(this);
            c.setOrientation(LinearLayout.VERTICAL);
            c.setGravity(Gravity.CENTER);
            c.setPadding(dp(8), dp(10), dp(8), dp(8));
            focusable(c, 16);
            ImageView iv = new ImageView(this);
            Drawable d = r.loadIcon(pm);
            iv.setImageDrawable(d);
            c.addView(iv, new LinearLayout.LayoutParams(dp(64), dp(64)));
            TextView name = text(String.valueOf(r.loadLabel(pm)), 13, TEXT, false);
            name.setSingleLine(true);
            name.setEllipsize(android.text.TextUtils.TruncateAt.END);
            name.setGravity(Gravity.CENTER);
            name.setPadding(0, dp(8), 0, 0);
            c.addView(name, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            final String pkg = r.activityInfo.packageName, cls = r.activityInfo.name;
            c.setOnClickListener(v -> {
                try { startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                        .setClassName(pkg, cls).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)); }
                catch (Exception e) { Toast.makeText(this, "Couldn't open it: " + e.getMessage(), Toast.LENGTH_SHORT).show(); }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1);
            if (i % per > 0) lp.leftMargin = dp(14);
            row.addView(c, lp);
        }
        int pad = per - (shown.size() % per);
        if (pad < per && row != null)
            for (int k = 0; k < pad; k++) {
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1);
                lp.leftMargin = dp(14);
                row.addView(new View(this), lp);
            }
    }

    // ---------- Code's menu (hold the gear) ----------
    /** Code's hidden exit: hold the gear (or Select), then the parent PIN. */
    private void menu() {
        String stored = prefs.getString("lockPin", null);
        if (stored == null) { codeMenu(); return; }   // no PIN made yet on this device
        long wait = prefs.getLong("lockWaitUntil", 0) - System.currentTimeMillis();
        if (wait > 0) { Toast.makeText(this, "Try again in " + ((wait + 999) / 1000) + " s.", Toast.LENGTH_SHORT).show(); return; }
        EditText e = new EditText(this);
        e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        e.setHint("PIN");
        AlertDialog dlg = new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("The F-Zone")
                .setView(e)
                .setPositiveButton("OK", (d, w) -> {
                    if (LockPin.check(e.getText().toString().trim(), stored)) {
                        prefs.edit().putInt("lockWrong", 0).apply();
                        codeMenu();
                    } else {
                        int wrong = prefs.getInt("lockWrong", 0) + 1;
                        prefs.edit().putInt("lockWrong", wrong).putLong("lockWaitUntil", System.currentTimeMillis() + LockPin.backoff(wrong)).apply();
                        Toast.makeText(this, "Wrong PIN.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null).create();
        dlg.show();
    }

    private void codeMenu() {
        boolean boot = prefs.getBoolean(FZone.PREF_BOOT, false);
        boolean lock = prefs.getBoolean(FZone.PREF_LOCK, false);
        String host = prefs.getString(FZone.PREF_HOST, FZone.DEFAULT_HOST);
        String[] items = {
                "Open full CodeAque (unlocks until restart)",
                (lock ? "Lock device to The F-Zone: ON" : "Lock device to The F-Zone: OFF"),
                (boot ? "Start in The F-Zone: ON" : "Start in The F-Zone: OFF"),
                "PC name: " + host,
                "Open Moonlight (pairing)",
                (deviceMode() ? "F-Zone device mode (splash on boot): ON" : "F-Zone device mode (splash on boot): OFF")};
        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("The F-Zone (Code)")
                .setItems(items, (d, w) -> {
                    if (w == 0) leave();
                    else if (w == 1) setLock(!lock);
                    else if (w == 2) setBoot(!boot);
                    else if (w == 3) editHost(host);
                    else if (w == 5) setDeviceMode(!deviceMode());
                    else if (w == 4) {
                        unlockKiosk();   // Moonlight's own menus during pairing
                        Intent i = null;
                        for (String p : FZone.MOONLIGHT_PKGS) if (i == null) i = getPackageManager().getLaunchIntentForPackage(p);
                        if (i != null) startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                        else Toast.makeText(this, "Moonlight isn't installed.", Toast.LENGTH_SHORT).show();
                    }
                }).show();
    }

    // ---------- Kiosk: the K56 stays in The F-Zone ----------
    private android.app.admin.DevicePolicyManager dpm() { return (android.app.admin.DevicePolicyManager) getSystemService(DEVICE_POLICY_SERVICE); }
    private android.content.ComponentName admin() {
        android.content.ComponentName a = new android.content.ComponentName(this, AdminReceiver.class);
        android.content.ComponentName b = new android.content.ComponentName(this, CodeAqueAdmin.class);
        try { if (dpm().isAdminActive(b) && !dpm().isAdminActive(a)) return b; } catch (Exception ignored) { }
        return a;
    }
    private boolean owner() { try { return dpm().isDeviceOwnerApp(getPackageName()); } catch (Exception e) { return false; } }
    private boolean kioskWanted() { return prefs.getBoolean(FZone.PREF_LOCK, false) && !away; }

    private void setLock(boolean on) {
        prefs.edit().putBoolean(FZone.PREF_LOCK, on).apply();
        if (on) {
            prefs.edit().putBoolean(FZone.PREF_BOOT, true).apply();
            Toast.makeText(this, "Locking to The F-Zone\u2026", Toast.LENGTH_SHORT).show();
            new Thread(() -> {
                String why = rootSetup();
                ui(() -> { applyKiosk(); if (why != null) Toast.makeText(this, why, Toast.LENGTH_LONG).show(); });
            }, "fzone-lock").start();
        } else {
            unlockKiosk();
            Toast.makeText(this, "The F-Zone lock is off.", Toast.LENGTH_SHORT).show();
        }
    }

    /** With root: CodeAque becomes the Home app and (if Android allows it) the device owner for a full lock.
     *  Returns a short note when the full lock isn't possible, else null. */
    private String rootSetup() {
        String home = getPackageName() + "/.MainActivity";
        suRun("cmd package set-home-activity " + home);
        if (owner()) return null;
        String out = suRun("dpm set-device-owner " + getPackageName() + "/.AdminReceiver");
        if (owner()) return null;
        if (out == null) return "No root answer, so The F-Zone uses screen pinning (Back + Recents held together can still unpin).";
        if (out.contains("account")) return "Android won't allow the full lock while a Google account is signed in on this device, so The F-Zone uses screen pinning.";
        return "The full lock couldn't be set (" + FZone.firstLine(out) + "), so The F-Zone uses screen pinning.";
    }

    private void applyKiosk() {
        if (!kioskWanted()) return;
        if (owner()) {
            try {
                android.app.admin.DevicePolicyManager d = dpm(); android.content.ComponentName a = admin();
                java.util.Set<String> allow = new java.util.TreeSet<>(java.util.Arrays.asList(FZone.lockTaskPackages(getPackageName())));
                allow.add("com.android.settings");   // 0.10.91: the Wi-Fi panel
                try {
                    String ime = android.provider.Settings.Secure.getString(getContentResolver(), android.provider.Settings.Secure.DEFAULT_INPUT_METHOD);
                    if (ime != null && ime.contains("/")) allow.add(ime.substring(0, ime.indexOf('/')));
                } catch (Exception ignored) { }
                // 0.10.118 K56 only: the PSP tiles open PPSSPP and the GeForce NOW tiles open Chrome; without these
                // the full lock refused both launches (Lock Task Mode violation), so the taps did nothing.
                if ("K56".equals(Build.MODEL)) {
                    allow.add("org.ppsspp.ppsspp"); allow.add("org.ppsspp.ppssppgold");
                    allow.add("com.android.chrome"); allow.add("com.nvidia.geforcenow");
                    allow.add("com.google.android.gms");   // 0.10.121: Google sign-in for GeForce NOW in Chrome
                }
                d.setLockTaskPackages(a, allow.toArray(new String[0]));
                if (Build.VERSION.SDK_INT >= 28) d.setLockTaskFeatures(a, android.app.admin.DevicePolicyManager.LOCK_TASK_FEATURE_GLOBAL_ACTIONS);
                android.content.IntentFilter hf = new android.content.IntentFilter(Intent.ACTION_MAIN);
                hf.addCategory(Intent.CATEGORY_HOME); hf.addCategory(Intent.CATEGORY_DEFAULT);
                d.addPersistentPreferredActivity(a, hf, new android.content.ComponentName(this, MainActivity.class));
                d.setStatusBarDisabled(a, true);   // no pull-down
                d.setKeyguardDisabled(a, false);
                if (deviceMode()) d.clearUserRestriction(a, android.os.UserManager.DISALLOW_INSTALL_APPS);   // 0.10.89: never in F-Zone mode
            } catch (Exception e) { Toast.makeText(this, "Full lock problem: " + e.getMessage(), Toast.LENGTH_LONG).show(); }
        }
        if (!inLockTask()) {
            try { startLockTask(); } catch (Exception ignored) { }
        }
    }

    private void unlockKiosk() {
        try { if (inLockTask()) stopLockTask(); } catch (Exception ignored) { }
        if (owner()) {
            try { dpm().setStatusBarDisabled(admin(), false); } catch (Exception ignored) { }
        }
    }

    private boolean inLockTask() {
        try {
            android.app.ActivityManager am = (android.app.ActivityManager) getSystemService(ACTIVITY_SERVICE);
            return am.getLockTaskModeState() != android.app.ActivityManager.LOCK_TASK_MODE_NONE;
        } catch (Exception e) { return false; }
    }

    /** One root command through the K56's own su (stdin form first, like SuRun). Output, or null without root. */
    private String suRun(String cmd) {
        for (String bin : new String[]{"/system/xbin/su", "/system/bin/su", "su"}) {
            if (bin.startsWith("/") && !new java.io.File(bin).exists()) continue;
            try {
                Process p = new ProcessBuilder(bin).redirectErrorStream(true).start();
                try (java.io.OutputStream o = p.getOutputStream()) { o.write((cmd + " 2>&1\nexit\n").getBytes("UTF-8")); }
                StringBuilder out = new StringBuilder();
                Thread rd = new Thread(() -> {
                    try (java.io.BufferedReader r = new java.io.BufferedReader(new java.io.InputStreamReader(p.getInputStream()))) {
                        String l; while ((l = r.readLine()) != null) out.append(l).append('\n');
                    } catch (Exception ignored) { }
                });
                rd.start();
                boolean ended = Build.VERSION.SDK_INT >= 26 ? p.waitFor(60, java.util.concurrent.TimeUnit.SECONDS) : p.waitFor() >= 0;
                if (!ended) { p.destroy(); continue; }
                rd.join(2000);
                return out.toString();
            } catch (Exception ignored) { }
        }
        return null;
    }

    /** Parent PIN only (this menu sits behind it). On: boot/Home/return show the GTA splash, locked, no Kids home. */
    private void setDeviceMode(boolean on) {
        android.content.SharedPreferences.Editor ed = prefs.edit().putBoolean(FZone.PREF_DEVICE, on);
        if (on) ed.putBoolean(FZone.PREF_BOOT, true).putBoolean(FZone.PREF_LOCK, true).putBoolean("kidsMode", false).putBoolean("alwaysKids", false);
        else ed.putBoolean(FZone.PREF_BOOT, false).putBoolean(FZone.PREF_LOCK, false);
        ed.apply();
        if (on) {
            Toast.makeText(this, "F-Zone device mode is on.", Toast.LENGTH_SHORT).show();
            applyKiosk();
        } else {
            unlockKiosk();
            Toast.makeText(this, "F-Zone device mode is off. CodeAque starts on its normal home again.", Toast.LENGTH_LONG).show();
        }
    }

    private void setBoot(boolean on) {
        prefs.edit().putBoolean(FZone.PREF_BOOT, on).apply();
        Toast.makeText(this, on ? "CodeAque now starts in The F-Zone (Home also comes back here)."
                : "CodeAque starts on its normal home again.", Toast.LENGTH_LONG).show();
    }

    private void editHost(String host) {
        EditText e = new EditText(this);
        e.setText(host);
        e.setSingleLine(true);
        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("PC name in Moonlight")
                .setView(e)
                .setPositiveButton("Save", (d, w) -> {
                    String v = e.getText().toString().trim();
                    prefs.edit().putString(FZone.PREF_HOST, v.isEmpty() ? FZone.DEFAULT_HOST : v).apply();
                })
                .setNegativeButton("Cancel", null).show();
    }

    private void leave() {
        away = true;
        unlockKiosk();
        startActivity(new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        finish();
    }

    @Override public boolean dispatchKeyEvent(KeyEvent event) {
        // 0.10.92: Back / controller B while the Wi-Fi picker is open: close the password panel first, then the picker.
        // Caught here (before any focused key/button) so it works on every Back source.
        int k = event.getKeyCode();
        if ((k == KeyEvent.KEYCODE_BACK || k == KeyEvent.KEYCODE_BUTTON_B) && wifiPicker != null && wifiPicker.isShowing()) {
            // Back under lock task arrives as a canceled ACTION_UP, so don't require !isCanceled().
            if (event.getAction() == KeyEvent.ACTION_UP) {
                android.util.Log.i("FZone", "wifi picker back key=" + k + " canceled=" + event.isCanceled());
                wifiPicker.onBack();
            }
            return true;
        }
        return super.dispatchKeyEvent(event);
    }

    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        // 0.10.92: controller B closes the Wi-Fi picker (password panel first) and returns to the F-Zone picker
        if (keyCode == KeyEvent.KEYCODE_BUTTON_B && wifiPicker != null && wifiPicker.isShowing()) {
            if (event.getRepeatCount() == 0) wifiPicker.onBack();
            return true;
        }
        if (splashLayer != null && isSkipKey(keyCode)) { endSplash(); return true; }   // 0.10.90 skip splash
        if (keyCode == KeyEvent.KEYCODE_BUTTON_SELECT) { event.startTracking(); return true; }
        if (isVolumeKey(keyCode)) { if (event.getRepeatCount() == 0) event.startTracking(); return true; }   // 0.10.91: short press = volume, hold = brightness
        return super.onKeyDown(keyCode, event);
    }

    @Override public boolean onKeyLongPress(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BUTTON_SELECT) { menu(); return true; }
        if (isVolumeKey(keyCode)) { briStart(keyCode == KeyEvent.KEYCODE_VOLUME_UP ? 1 : -1); return true; }
        return super.onKeyLongPress(keyCode, event);
    }
}

/** Top-level (not inner) like KidsSearchWatch: d8 34 fails on an inner TextWatcher class here. */
final class FZoneSearchWatch implements TextWatcher {
    private final Runnable changed;
    FZoneSearchWatch(Runnable changed) { this.changed = changed; }
    @Override public void beforeTextChanged(CharSequence s, int a, int c, int d) { }
    @Override public void onTextChanged(CharSequence s, int a, int c, int d) { }
    @Override public void afterTextChanged(Editable e) { changed.run(); }
}

/** 0.10.90 splash video surface (top-level: d8 34 fails on anonymous listener classes here). */
final class FZoneSplashSurface implements android.view.TextureView.SurfaceTextureListener {
    private final FZoneActivity a; private final android.view.View layer;
    FZoneSplashSurface(FZoneActivity a, android.view.View layer) { this.a = a; this.layer = layer; }
    @Override public void onSurfaceTextureAvailable(android.graphics.SurfaceTexture st, int w, int h) { a.splashSurfaceReady(layer, st, w, h); }
    @Override public void onSurfaceTextureSizeChanged(android.graphics.SurfaceTexture st, int w, int h) { }
    @Override public boolean onSurfaceTextureDestroyed(android.graphics.SurfaceTexture st) { return true; }
    @Override public void onSurfaceTextureUpdated(android.graphics.SurfaceTexture st) { }
}

final class FZoneSplashDone implements android.media.MediaPlayer.OnCompletionListener {
    private final FZoneActivity a; FZoneSplashDone(FZoneActivity a) { this.a = a; }
    @Override public void onCompletion(android.media.MediaPlayer mp) { a.endSplash(); }
}
final class FZoneSplashError implements android.media.MediaPlayer.OnErrorListener {
    private final FZoneActivity a; FZoneSplashError(FZoneActivity a) { this.a = a; }
    @Override public boolean onError(android.media.MediaPlayer mp, int what, int extra) { android.util.Log.i("FZone", "splash error " + what + "/" + extra); a.endSplash(); return true; }
}
final class FZoneSplashPrepared implements android.media.MediaPlayer.OnPreparedListener {
    private final FZoneActivity a; private final android.view.View layer;
    FZoneSplashPrepared(FZoneActivity a, android.view.View layer) { this.a = a; this.layer = layer; }
    @Override public void onPrepared(android.media.MediaPlayer mp) { a.splashPrepared(layer, mp); }
}

/** 0.10.93 picker background video surface (top-level: d8 34 fails on anonymous listener classes here). */
final class FZonePickerSurface implements android.view.TextureView.SurfaceTextureListener {
    private final FZoneActivity a;
    FZonePickerSurface(FZoneActivity a) { this.a = a; }
    @Override public void onSurfaceTextureAvailable(android.graphics.SurfaceTexture st, int w, int h) { a.pickerSurfaceReady(st); }
    @Override public void onSurfaceTextureSizeChanged(android.graphics.SurfaceTexture st, int w, int h) { }
    @Override public boolean onSurfaceTextureDestroyed(android.graphics.SurfaceTexture st) { return true; }
    @Override public void onSurfaceTextureUpdated(android.graphics.SurfaceTexture st) { }
}

final class FZonePickerPrepared implements android.media.MediaPlayer.OnPreparedListener {
    private final FZoneActivity a;
    FZonePickerPrepared(FZoneActivity a) { this.a = a; }
    @Override public void onPrepared(android.media.MediaPlayer mp) { a.pickerVideoPrepared(mp); }
}

final class FZonePickerError implements android.media.MediaPlayer.OnErrorListener {
    private final FZoneActivity a;
    FZonePickerError(FZoneActivity a) { this.a = a; }
    @Override public boolean onError(android.media.MediaPlayer mp, int what, int extra) { a.pickerVideoFailed(); return true; }
}
