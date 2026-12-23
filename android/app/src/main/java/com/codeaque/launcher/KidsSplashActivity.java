package com.codeaque.launcher;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.AssetFileDescriptor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Toast;

import java.io.File;

/**
 * 0.10.105 A25 kids splash: light and fast (0.10.104 base) with an endless kid-safe Roblox game bar (RobloxCatalog / RobloxFeed / RobloxIcons).
 * - Static Phoenix + dog artwork (ImageView, centerCrop). No video, no decoder, no blur.
 * - Background music is a tiny looping audio file, created only while the splash is visible and released in
 *   onPause and before any app is launched, so it never holds audio focus or a decoder when we leave.
 * - Top: endless finger-scrollable Roblox game tiles: 70+ curated games, more found online, wraps forever, icons loaded lazily into a bounded cache.
 * - Middle: three equal hero apps in one row: Grand Kid Auto V, Roblox Hoodlum Asylum, YouTube Kids.
 * - Bottom: animated PHOENIX emblem, bottom-right Sound / Wi-Fi / Bluetooth symbols.
 * Only used on the A25 (see isA25); landscape comes from the manifest.
 */
public class KidsSplashActivity extends Activity {
    static volatile boolean away;   // "full CodeAque" until the process restarts

    static final String PREF_ON = "a25KidsSplash";
    static final String PREF_MUTE = "a25SplashMute";
    static final String MUSIC = "kids/kids_music.m4a";
    static final String HOODLUM_PLACE = "105052725223649";
    static final String YT_KIDS = "com.google.android.apps.youtube.kids";

    // Design coordinates on the 1612x720 splash (equal to real px on the A25)
    static final float DW = 1612f, DH = 720f;
    static final float BAR_H = 40f, TOP_ICON = 136f, TOP_SPACING = 166f, TOP_Y = 12f, TOP_SPEED = 55f;
    static final float HERO_W = 246f, HERO_H = 184.2f, HERO_Y = 286f, HERO_GAP = 10f, HERO_X0 = 846f;
    static final float EMB_W = 440f, EMB_CX = 1175f, EMB_BOTTOM = 716f;

    // 0.10.115 Phoenix only: the six Roblox games for boys sit in a big tile row UNDER the main tiles.
    // The splash scrolls down vertically to show them (the top bar is an endless sideways strip, so they were hard to reach there).
    static final String[][] BOYS = {
            {"Blox Fruits", "2753915549"}, {"Jailbreak", "606849621"}, {"BedWars", "6872265039"},
            {"Arsenal", "286090429"}, {"Blade Ball", "13772394625"}, {"Murder Mystery 2", "142823291"}};
    static final String[] BOYS_ICON = {"kids_boy_bloxfruits", "kids_boy_jailbreak", "kids_boy_bedwars",
            "kids_boy_arsenal", "kids_boy_bladeball", "kids_boy_mm2"};
    // 0.10.116: compact 3-column x 2-row grid that fits fully on the 720-high screen when scrolled down
    // (the 0.10.115 single row of 200px tiles ran to the bottom edge and under the side navigation bar).
    static final float BOY_ICON = 150f, BOY_COL = 250f, BOY_ROW = 196f, BOY_Y = 766f, BOY_TITLE_Y = 752f;
    static final int BOY_COLS = 3;
    static final float BOY_PAGE_TOP = 738f;                                  // top of the dark backdrop of the new page
    static final float CONTENT_BOTTOM = BOY_Y + BOY_ROW + BOY_ICON + 34f + 16f;  // second row icon + label + margin

    public static boolean isA25(String model) {
        return model != null && model.trim().equalsIgnoreCase("A25");
    }

    /** 0.10.110: the Phoenix Kids splash is also the Home screen on Phoenix's iPhone clone
     *  (model "CodeAque Ruby" / "CodeAque_Ruby"), or on any kids-mode device set to the Phoenix theme / layout.
     *  F-Zone devices (K56) never get it: callers check F-Zone first. */
    public static boolean isPhoenixKids(String model, String product, boolean kidsMode, String theme, String portraitLayout) {
        if (isA25(model)) return true;
        if (isRuby(model) || isRuby(product)) return true;
        return kidsMode && ("phoenix".equalsIgnoreCase(theme) || "phoenix".equalsIgnoreCase(portraitLayout));
    }

    static boolean isRuby(String s) {
        if (s == null) return false;
        String m = s.trim().replace('_', ' ');
        return m.equalsIgnoreCase("CodeAque Ruby");
    }

    SharedPreferences prefs;
    private FrameLayout root;
    private ImageView poster;
    private MediaPlayer mp;
    private Overlay overlay;
    private IconBtn muteBtn, wifiBtn, btBtn;
    private android.widget.LinearLayout bar;
    private boolean resumed;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("codeaque", MODE_PRIVATE);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        poster = new ImageView(this);
        poster.setScaleType(ImageView.ScaleType.CENTER_CROP);
        poster.setImageResource(R.drawable.kids_splash_poster);
        root.addView(poster, new FrameLayout.LayoutParams(-1, -1));
        overlay = new Overlay(this);
        root.addView(overlay, new FrameLayout.LayoutParams(-1, -1));

        bar = new android.widget.LinearLayout(this);
        bar.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        bar.setGravity(android.view.Gravity.CENTER_VERTICAL);
        muteBtn = new IconBtn(this, IconBtn.SOUND);
        muteBtn.setContentDescription("Sound on or off");
        muteBtn.setOnClickListener(new MuteClick(this));
        wifiBtn = new IconBtn(this, IconBtn.WIFI);
        wifiBtn.setContentDescription("Wi-Fi");
        wifiBtn.setOnClickListener(new NetClick(this, android.provider.Settings.ACTION_WIFI_SETTINGS));
        btBtn = new IconBtn(this, IconBtn.BLUETOOTH);
        btBtn.setContentDescription("Bluetooth");
        btBtn.setOnClickListener(new NetClick(this, android.provider.Settings.ACTION_BLUETOOTH_SETTINGS));
        bar.addView(muteBtn, iconLp(true));
        bar.addView(wifiBtn, iconLp(true));
        bar.addView(btBtn, iconLp(false));
        FrameLayout.LayoutParams barLp = new FrameLayout.LayoutParams(-2, -2, android.view.Gravity.BOTTOM | android.view.Gravity.END);
        barLp.rightMargin = dp(12); barLp.bottomMargin = dp(10);
        root.addView(bar, barLp);
        updateMuteChip();

        setContentView(root);
        immersive();
        root.addOnLayoutChangeListener(new RootLayout(this));
    }

    private android.widget.LinearLayout.LayoutParams iconLp(boolean gap) {
        android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(dp(40), dp(40));
        if (gap) lp.rightMargin = dp(10);
        return lp;
    }

    private int dp(float v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    // ---------- layout ----------
    float scale() { return root.getHeight() / DH; }
    float X(float dx) { return (root.getWidth() - DW * scale()) / 2f + dx * scale(); }
    float Y(float dy) { return dy * scale(); }

    void layoutVideo() {
        int w = root.getWidth(), h = root.getHeight();
        if (w == 0 || h == 0) return;
        int barBottom = Math.round(10f * h / DH);
        int isz = Math.round(BAR_H * h / DH);
        FrameLayout.LayoutParams bl = (FrameLayout.LayoutParams) bar.getLayoutParams();
        if (bl.bottomMargin != barBottom) { bl.bottomMargin = barBottom; bar.setLayoutParams(bl); }
        int gap = Math.round(10f * h / DH);
        IconBtn[] icons = {muteBtn, wifiBtn, btBtn};
        for (int k = 0; k < icons.length; k++) {
            android.widget.LinearLayout.LayoutParams il = (android.widget.LinearLayout.LayoutParams) icons[k].getLayoutParams();
            if (il.width != isz || il.rightMargin != (k < 2 ? gap : 0)) {
                il.width = isz; il.height = isz; il.rightMargin = k < 2 ? gap : 0;
                icons[k].setLayoutParams(il);
            }
        }
        overlay.invalidate();
    }

    // ---------- background music (only while visible; released on pause and before any launch) ----------
    private void startMusic() {
        if (mp != null || !resumed || prefs.getBoolean(PREF_MUTE, false)) return;
        MediaPlayer p = null;
        try {
            p = new MediaPlayer();
            AssetFileDescriptor fd = getAssets().openFd(MUSIC);
            p.setDataSource(fd.getFileDescriptor(), fd.getStartOffset(), fd.getLength());
            fd.close();
            p.setLooping(true);
            p.setVolume(0.8f, 0.8f);
            p.prepare();
            p.start();
            mp = p;
        } catch (Exception e) {
            android.util.Log.i("KidsSplash", "music failed " + e);
            try { if (p != null) p.release(); } catch (Exception ignored) { }
            mp = null;
        }
    }

    void releaseAudio() {
        MediaPlayer p = mp;
        mp = null;
        if (p == null) return;
        try { p.stop(); } catch (Exception ignored) { }
        try { p.release(); } catch (Exception ignored) { }
    }

    void setMute(boolean mute) {
        prefs.edit().putBoolean(PREF_MUTE, mute).apply();
        if (mute) releaseAudio(); else startMusic();
        updateMuteChip();
    }

    private void updateMuteChip() { muteBtn.setMuted(prefs.getBoolean(PREF_MUTE, false)); }

    @Override protected void onResume() {
        super.onResume();
        resumed = true;
        immersive();
        startMusic();
        overlay.resume();
    }

    @Override protected void onPause() {
        super.onPause();
        resumed = false;
        releaseAudio();
        overlay.pause();
    }

    @Override protected void onDestroy() {
        releaseAudio();
        super.onDestroy();
    }

    @Override public void onWindowFocusChanged(boolean has) {
        super.onWindowFocusChanged(has);
        if (has) immersive();
    }

    @Override public void onBackPressed() { /* splash is home: stay */ }

    private void immersive() {
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        if (Build.VERSION.SDK_INT >= 28) {
            WindowManager.LayoutParams lp = getWindow().getAttributes();
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setAttributes(lp);
        }
    }

    // ---------- launches (audio is released first every time) ----------
    private void unpin() {
        releaseAudio();
        try { stopLockTask(); } catch (Exception ignored) { }
    }

    /** 0.10.107 Phoenix A25: Grand Kid Auto V tile streams Sunshine "Neo Cairo GTA V" on Phoenix's own airgpu. No PIN. */
    static final String PHOENIX_HOST = "5f25d37fcf.my.airgpu.com";
    static final String PHOENIX_UUID = "96E25CD2-160A-3001-8B17-4F82AD2B4A7D";
    static final String PHOENIX_APP = "Neo Cairo GTA V";
    /** Sunshine app id = abs(CRC32(name)) when the app has no custom image. */
    static final String PHOENIX_APP_ID = "345503368";

    /** PLAY: Moonlight straight into Sunshine "Neo Cairo GTA V" on Phoenix's airgpu (0.10.107). */
    private boolean cairoWaiting;
    void launchCairo() {
        if (cairoWaiting) return;   // 0.10.109: already waiting for the cloud PC
        String ml = null;
        for (String p : FZone.MOONLIGHT_PKGS) try { getPackageManager().getPackageInfo(p, 0); ml = p; break; } catch (Exception ignored) { }
        if (ml == null) { Toast.makeText(this, "Moonlight isn't installed yet.", Toast.LENGTH_LONG).show(); return; }
        // 0.10.109: the tile wakes Phoenix's cloud PC if it is off and opens Moonlight once it answers;
        // if the PC is already on, Moonlight opens straight away.
        cairoWaiting = true;
        if (!CloudBootClient.whenReady(this, PHOENIX_HOST, () -> resumed, this::startCairoStream, () -> cairoWaiting = false)) cairoWaiting = false;
    }

    void startCairoStream() {
        cairoWaiting = false;
        String ml = null;
        for (String p : FZone.MOONLIGHT_PKGS) try { getPackageManager().getPackageInfo(p, 0); ml = p; break; } catch (Exception ignored) { }
        if (ml == null) { Toast.makeText(this, "Moonlight isn't installed yet.", Toast.LENGTH_LONG).show(); return; }
        String app = PHOENIX_APP;
        Intent i = new Intent(Intent.ACTION_MAIN)
                .setClassName(ml, FZone.MOONLIGHT_TRAMPOLINE)
                .putExtra(FZone.EXTRA_HOST_NAME, PHOENIX_HOST)
                .putExtra(FZone.EXTRA_APP_NAME, app)
                .putExtra(FZone.EXTRA_UUID, PHOENIX_UUID)
                .putExtra(FZone.EXTRA_APP_ID, PHOENIX_APP_ID)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        android.util.Log.i("KidsSplash", "stream host=" + PHOENIX_HOST + " uuid=" + PHOENIX_UUID + " appId=" + PHOENIX_APP_ID + " app=" + app);
        unpin();
        try { startActivity(i); }
        catch (Exception e) { Toast.makeText(this, "Moonlight could not start: " + e.getMessage(), Toast.LENGTH_LONG).show(); }
    }

    void openRoblox(String placeId) {
        unpin();
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("roblox://placeId=" + placeId))
                    .setPackage("com.roblox.client").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Exception e) {
            try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.roblox.com/games/" + placeId + "/")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); }
            catch (Exception e2) { Toast.makeText(this, "Roblox isn't installed.", Toast.LENGTH_SHORT).show(); }
        }
    }

    /** YouTube Kids: launcher intent, then explicit MAIN/LAUNCHER, then Play Store, then youtubekids.com. */
    void openYoutubeKids() {
        unpin();
        PackageManager pm = getPackageManager();
        Intent li = pm.getLaunchIntentForPackage(YT_KIDS);
        if (li == null) {
            Intent m = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(YT_KIDS);
            ResolveInfo ri = pm.resolveActivity(m, 0);
            if (ri != null && ri.activityInfo != null) {
                li = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                        .setClassName(ri.activityInfo.packageName, ri.activityInfo.name);
            }
        }
        if (li != null) {
            li.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
            try { startActivity(li); return; } catch (Exception e) { android.util.Log.i("KidsSplash", "YT Kids launch failed " + e); }
        }
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + YT_KIDS)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Exception e) {
            try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtubekids.com")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); }
            catch (Exception e2) { Toast.makeText(this, "Couldn't open YouTube Kids.", Toast.LENGTH_SHORT).show(); }
        }
    }

    void openNet(String action) {
        unpin();
        try { startActivity(new Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); }
        catch (Exception e) { Toast.makeText(this, "Couldn't open settings.", Toast.LENGTH_SHORT).show(); }
    }

    // ---------- drawn overlay ----------
    static final class Overlay extends View {
        final KidsSplashActivity a;
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        final Paint bandPaint = new Paint();
        final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint tilePaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        Bitmap logo, haLogo, ytLogo, emblem, emblemGlow;
        Bitmap[] pinned;              // bundled game tiles, pre-rendered once per screen scale (0 ms)
        Bitmap phTile;                // styled "loading" tile shared by every game whose icon is still on its way
        final TileRenderer uiRenderer = new TileRenderer();
        RobloxIcons loader;           // lazy thumbnails + bounded LruCache for everything else
        File cacheDir;
        float tilesScale = -1f;
        int lastN = 0, lastBase = Integer.MIN_VALUE;
        int bandH = -1;
        int glowOffX, glowOffY;
        float offsetTop = 0f;
        long lastNs = 0, startNs = 0, resumeNs = 0;
        boolean running, touching, dragging, inBand;
        float downX, downY, lastX, flingV;
        android.view.VelocityTracker vt;
        final int slop;
        final RectF logoRect = new RectF(), haRect = new RectF(), ytRect = new RectF();
        final RectF er = new RectF(), gr = new RectF();
        final RectF[] tileRect = new RectF[24];
        final int[] tileIdx = new int[24];
        int tileCount = 0;

        Overlay(KidsSplashActivity host) {
            super(host);
            a = host;
            slop = ViewConfiguration.get(host).getScaledTouchSlop();
            logo = BitmapFactory.decodeResource(getResources(), R.drawable.kids_play_logo);
            haLogo = BitmapFactory.decodeResource(getResources(), R.drawable.kids_ha_logo);
            ytLogo = BitmapFactory.decodeResource(getResources(), R.drawable.kids_yt_hero);
            emblem = BitmapFactory.decodeResource(getResources(), R.drawable.kids_phoenix_emblem);
            Paint bp = new Paint();
            bp.setMaskFilter(new android.graphics.BlurMaskFilter(14f, android.graphics.BlurMaskFilter.Blur.NORMAL));
            int[] off = new int[2];
            Bitmap ex = emblem.extractAlpha(bp, off);
            emblemGlow = Bitmap.createBitmap(ex.getWidth(), ex.getHeight(), Bitmap.Config.ARGB_8888);
            Paint gp = new Paint();
            gp.setColor(0xFFFFB02E);
            new Canvas(emblemGlow).drawBitmap(ex, 0, 0, gp);
            ex.recycle();
            glowOffX = off[0]; glowOffY = off[1];
            cacheDir = host.getCacheDir();
            RobloxCatalog.loadCache(new File(cacheDir, "roblox_live.txt"));
            loader = new RobloxIcons(this, cacheDir);
            RobloxFeed.request(cacheDir);
            for (int i = 0; i < tileRect.length; i++) tileRect[i] = new RectF();
            labelPaint.setColor(Color.WHITE);
            labelPaint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            labelPaint.setShadowLayer(4f, 0f, 2f, 0xFF000000);
            labelPaint.setTextAlign(Paint.Align.CENTER);
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setColor(0xFFF1CE7A);
            setClickable(true);
        }

        void resume() { loader.resumeLoading(); running = true; lastNs = 0; if (startNs == 0) startNs = System.nanoTime(); postInvalidateOnAnimation(); }
        void pause() { running = false; trim(); }

        /** Bundled tiles + the loading tile, drawn once per screen scale. */
        private void buildTiles(float s) {
            if (pinned != null && tilesScale == s) return;
            tilesScale = s;
            loader.scale = s;
            loader.lru.evictAll();
            if (phTile != null) phTile.recycle();
            phTile = uiRenderer.render(null, null, s);
            if (pinned == null) pinned = new Bitmap[RobloxCatalog.BUNDLED];
            for (int i = 0; i < pinned.length; i++) {
                if (pinned[i] != null) pinned[i].recycle();
                int id = getResources().getIdentifier(String.format(java.util.Locale.ROOT, "kids_top_%02d", i), "drawable", a.getPackageName());
                Bitmap ic = BitmapFactory.decodeResource(getResources(), id);
                pinned[i] = uiRenderer.render(ic, RobloxCatalog.name(i), s);
                ic.recycle();
            }
        }

        /** Leaving the splash: drop every non-bundled tile and stop loading; they come back from disk in a flash. */
        void trim() {
            loader.stop();
            loader.lru.evictAll();
        }

        @Override protected void onDraw(Canvas c) {
            int w = getWidth(), h = getHeight();
            if (w == 0 || h == 0) return;
            float s = a.scale();
            buildTiles(s);

            long now = System.nanoTime();
            float dt = lastNs == 0 ? 0f : Math.min(0.1f, (now - lastNs) / 1e9f);
            lastNs = now;
            if (!touching) {
                if (flingV != 0f) {
                    offsetTop += flingV * dt;
                    flingV *= (float) Math.exp(-2.5 * dt);
                    if (Math.abs(flingV) < 8f) flingV = 0f;
                } else if (now >= resumeNs) offsetTop += TOP_SPEED * dt;
            }
            float tsec = (now - startNs) / 1e9f;
            float pulse = 1f + 0.028f * (float) (0.5 - 0.5 * Math.cos(2 * Math.PI * tsec / 2.0));

            updateVScroll(dt, s, h);
            int saved = c.save();
            c.translate(0f, -scrollY);

            drawMarquee(c, s, w, h);

            // three matching hero apps in one aligned row, right of the dog
            float lw = HERO_W * s * pulse, lh = HERO_H * s * pulse;
            float lcy = a.Y(HERO_Y + HERO_H / 2f);
            float c0 = a.X(HERO_X0 + HERO_W / 2f), step = (HERO_W + HERO_GAP) * s;
            logoRect.set(c0 - lw / 2f, lcy - lh / 2f, c0 + lw / 2f, lcy + lh / 2f);
            c.drawBitmap(logo, null, logoRect, p);
            haRect.set(c0 + step - lw / 2f, lcy - lh / 2f, c0 + step + lw / 2f, lcy + lh / 2f);
            c.drawBitmap(haLogo, null, haRect, p);
            ytRect.set(c0 + 2 * step - lw / 2f, lcy - lh / 2f, c0 + 2 * step + lw / 2f, lcy + lh / 2f);
            c.drawBitmap(ytLogo, null, ytRect, p);

            // animated PHOENIX emblem at the bottom: breathing scale, gentle bob, golden glow shimmer
            float bw = EMB_W * s * (1.005f + 0.035f * (float) Math.sin(2 * Math.PI * tsec / 3.0));
            float bh = bw * emblem.getHeight() / emblem.getWidth();
            float bob = 4f * a.getResources().getDisplayMetrics().density * (float) Math.sin(2 * Math.PI * tsec / 2.6);
            float bcx = a.X(EMB_CX), bbot = a.Y(EMB_BOTTOM) - 8f * s;
            er.set(bcx - bw / 2f, bbot - bh + bob, bcx + bw / 2f, bbot + bob);
            float gsx = er.width() / emblem.getWidth(), gsy = er.height() / emblem.getHeight();
            gr.set(er.left + glowOffX * gsx, er.top + glowOffY * gsy,
                    er.left + (glowOffX + emblemGlow.getWidth()) * gsx, er.top + (glowOffY + emblemGlow.getHeight()) * gsy);
            p.setAlpha(Math.round(255 * (0.30f + 0.40f * (0.5f + 0.5f * (float) Math.sin(2 * Math.PI * tsec / 1.7 + 1.0)))));
            c.drawBitmap(emblemGlow, null, gr, p);
            p.setAlpha(255);
            c.drawBitmap(emblem, null, er, p);

            drawBoys(c, s);
            if (scrollY < 2f * s) drawScrollHint(c, s, w, tsec);

            c.restoreToCount(saved);

            if (running) postInvalidateOnAnimation();
        }

        // ---------- 0.10.115 vertical scroll + Roblox-for-boys row under the main tiles ----------
        float scrollY = 0f, vFling = 0f;
        boolean vDragging;
        float lastY;
        Bitmap[] boyIcons;
        final RectF[] boyRect = new RectF[BOYS.length];
        final Paint panelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Paint boyTitle = new Paint(Paint.ANTI_ALIAS_FLAG);
        final RectF pr = new RectF();

        float maxScroll(float s, int h) { return Math.max(0f, CONTENT_BOTTOM * s - h); }

        void updateVScroll(float dt, float s, int h) {
            float max = maxScroll(s, h);
            if (!touching && vFling != 0f) {
                scrollY += vFling * dt;
                vFling *= (float) Math.exp(-3.0 * dt);
                if (Math.abs(vFling) < 10f) vFling = 0f;
            }
            if (scrollY < 0f) { scrollY = 0f; vFling = 0f; }
            if (scrollY > max) { scrollY = max; vFling = 0f; }
        }

        void scrollByPx(float dyPx, float s) {
            scrollY -= dyPx;
            float max = maxScroll(s, getHeight());
            if (scrollY < 0f) scrollY = 0f;
            if (scrollY > max) scrollY = max;
        }

        private void drawBoys(Canvas c, float s) {
            if (boyIcons == null) {
                boyIcons = new Bitmap[BOYS.length];
                for (int i = 0; i < BOYS.length; i++) {
                    int id = getResources().getIdentifier(BOYS_ICON[i], "drawable", a.getPackageName());
                    boyIcons[i] = id != 0 ? BitmapFactory.decodeResource(getResources(), id) : null;
                    boyRect[i] = new RectF();
                }
                boyTitle.setColor(0xFFFFE7B0);
                boyTitle.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
                boyTitle.setTextAlign(Paint.Align.CENTER);
                boyTitle.setShadowLayer(5f, 0f, 2f, 0xFF000000);
            }
            float top = DH * s;                       // the new page starts right under the first screen
            float bottom = CONTENT_BOTTOM * s;
            if (top - scrollY > getHeight() || bottom - scrollY < 0f) {
                // still lay out hit rects even when off screen? no: clear them so nothing invisible can be tapped
            }
            // dark glass panel behind the row so the tiles read clearly over the artwork
            float rowW = (BOY_COLS - 1) * BOY_COL + BOY_ICON;
            float x0 = a.X(DW / 2f - rowW / 2f);
            // full-width dark backdrop for the new page so the artwork does not fight the tiles
            pr.set(-10f, BOY_PAGE_TOP * s, getWidth() + 10f, (DH + CONTENT_BOTTOM) * s);
            panelPaint.setShader(new LinearGradient(0, BOY_PAGE_TOP * s, 0, (BOY_PAGE_TOP + 60f) * s, 0x00120A22, 0xE6120A22, Shader.TileMode.CLAMP));
            c.drawRect(pr, panelPaint);
            panelPaint.setShader(null);
            pr.set(x0 - 30f * s, (BOY_TITLE_Y - 36f) * s, x0 + rowW * s + 30f * s, (CONTENT_BOTTOM - 8f) * s);
            panelPaint.setColor(0x99120A22);
            c.drawRoundRect(pr, 30f * s, 30f * s, panelPaint);
            borderPaint.setStrokeWidth(3f * s);
            c.drawRoundRect(pr, 36f * s, 36f * s, borderPaint);

            boyTitle.setTextSize(30f * s);
            boyTitle.setLetterSpacing(0.12f);
            c.drawText("MORE ROBLOX GAMES", a.X(DW / 2f), BOY_TITLE_Y * s, boyTitle);
            boyTitle.setLetterSpacing(0f);

            float r = 24f * s;
            for (int i = 0; i < BOYS.length; i++) {
                float ix = x0 + (i % BOY_COLS) * BOY_COL * s;
                float iy = (BOY_Y + (i / BOY_COLS) * BOY_ROW) * s;
                RectF rr = boyRect[i];
                rr.set(ix, iy, ix + BOY_ICON * s, iy + BOY_ICON * s);
                Bitmap ic = boyIcons[i];
                if (ic != null) {
                    BitmapShader sh = new BitmapShader(ic, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
                    android.graphics.Matrix m = new android.graphics.Matrix();
                    m.setScale(rr.width() / ic.getWidth(), rr.height() / ic.getHeight());
                    m.postTranslate(rr.left, rr.top);
                    sh.setLocalMatrix(m);
                    tilePaint.setShader(sh);
                    c.drawRoundRect(rr, r, r, tilePaint);
                    tilePaint.setShader(null);
                } else {
                    tilePaint.setColor(0xFF2A1B4A);
                    c.drawRoundRect(rr, r, r, tilePaint);
                }
                borderPaint.setStrokeWidth(4f * s);
                c.drawRoundRect(rr, r, r, borderPaint);
                // include the title under the icon in the tap target
                rr.bottom = iy + (BOY_ICON + 40f) * s;
                rr.offset(0f, -scrollY);             // hit rects are in screen coordinates
                labelPaint.setTextSize(25f * s);
                c.drawText(BOYS[i][0], ix + BOY_ICON * s / 2f, iy + (BOY_ICON + 32f) * s, labelPaint);
            }
        }

        private void drawScrollHint(Canvas c, float s, int w, float tsec) {
            float bob = 5f * s * (float) Math.sin(2 * Math.PI * tsec / 1.4);
            float cx = a.X(DW / 2f), cy = (DH - 26f) * s + bob;
            borderPaint.setStrokeWidth(5f * s);
            borderPaint.setStrokeCap(Paint.Cap.ROUND);
            android.graphics.Path path = new android.graphics.Path();
            path.moveTo(cx - 22f * s, cy - 9f * s);
            path.lineTo(cx, cy + 9f * s);
            path.lineTo(cx + 22f * s, cy - 9f * s);
            c.drawPath(path, borderPaint);
            borderPaint.setStrokeCap(Paint.Cap.BUTT);
        }

        private void drawMarquee(Canvas c, float s, int w, int h) {
            int bh = Math.round(185f * s);
            if (bandH != bh) {
                bandH = bh;
                bandPaint.setShader(new LinearGradient(0, 0, 0, bh, 0x80000000, 0x00000000, Shader.TileMode.CLAMP));
            }
            c.drawRect(0, 0, w, bh, bandPaint);

            // Virtual endless strip: slot k shows game (k mod n). New live games only join the loop while the seam is off screen.
            int total = RobloxCatalog.size();
            if (lastN == 0) lastN = total;
            float pos = offsetTop / TOP_SPACING;
            int base = (int) Math.floor(pos);
            float frac = pos - base;
            if (total != lastN) {
                int b0 = Math.floorMod(base, lastN);
                if (b0 >= 1 && b0 + 15 < lastN) {
                    lastN = total;
                    offsetTop = (b0 + frac) * TOP_SPACING;
                    pos = offsetTop / TOP_SPACING; base = (int) Math.floor(pos); frac = pos - base;
                }
            } else if (Math.abs(offsetTop) > 400000f) {
                offsetTop = (Math.floorMod(base, lastN) + frac) * TOP_SPACING;
                pos = offsetTop / TOP_SPACING; base = (int) Math.floor(pos); frac = pos - base;
            }
            final int n = lastN;
            float shift = frac * TOP_SPACING;
            float ty = TOP_Y * s - 2f * s;
            float pad = (TOP_SPACING - TOP_ICON) / 2f * s;
            int first = Math.floorMod(base, n);
            if (base != lastBase) {
                lastBase = base;
                loader.center = Math.floorMod(base + 5, n);
                if (first > n - 30) RobloxFeed.request(cacheDir);      // nearing the end of what we know: find more games
            }
            tileCount = 0;
            int lastJ = 0;
            for (int j = -1; tileCount < tileRect.length; j++) {
                float x0 = a.X(j * TOP_SPACING - shift);
                if (x0 > w) break;
                lastJ = j;
                if (x0 + TOP_SPACING * s < 0) continue;
                int idx = Math.floorMod(base + j, n);
                Bitmap t = idx < pinned.length ? pinned[idx] : loader.lru.get(idx);
                if (t != null) {
                    c.drawBitmap(t, x0, ty, p);
                } else {
                    c.drawBitmap(phTile, x0, ty, p);
                    uiRenderer.title(c, RobloxCatalog.name(idx), x0 + TOP_SPACING * s / 2f, ty + (2f + TOP_ICON + 25f) * s, s);
                    loader.want(idx);
                }
                RectF tr = tileRect[tileCount];
                tr.set(x0 + pad, TOP_Y * s, x0 + TOP_SPACING * s - pad, (TOP_Y + TOP_ICON + 30f) * s);
                tileIdx[tileCount] = idx;
                tileCount++;
            }
            // get the next few icons ready just beyond both edges while the bar moves
            for (int j = -6; j <= -2; j++) prefetch(Math.floorMod(base + j, n));
            for (int j = lastJ + 1; j <= lastJ + 8; j++) prefetch(Math.floorMod(base + j, n));
        }

        private void prefetch(int idx) {
            if (idx >= pinned.length && loader.lru.get(idx) == null) loader.want(idx);
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            float s = a.scale();
            int act = e.getActionMasked();
            if (act == MotionEvent.ACTION_DOWN) {
                downX = lastX = e.getX(); downY = lastY = e.getY();
                dragging = false; vDragging = false; touching = true; flingV = 0f; vFling = 0f;
                inBand = downY < 185f * s;
                if (vt != null) vt.recycle();
                vt = android.view.VelocityTracker.obtain();
                vt.addMovement(e);
                return true;
            }
            if (vt != null) vt.addMovement(e);
            if (act == MotionEvent.ACTION_MOVE) {
                float mdx = e.getX() - downX, mdy = e.getY() - downY;
                if (!dragging && !vDragging && Math.abs(mdy) > slop && Math.abs(mdy) > Math.abs(mdx)) vDragging = true;
                if (vDragging) {
                    scrollByPx(e.getY() - lastY, s);
                } else if (inBand) {
                    if (!dragging && Math.abs(mdx) > slop) dragging = true;
                    if (dragging) offsetTop -= (e.getX() - lastX) / s;
                }
                lastX = e.getX();
                lastY = e.getY();
                return true;
            }
            if (act == MotionEvent.ACTION_CANCEL) {
                touching = false; resumeNs = System.nanoTime() + 2000000000L;
                if (vt != null) { vt.recycle(); vt = null; }
                return true;
            }
            if (act != MotionEvent.ACTION_UP) return true;
            touching = false;
            resumeNs = System.nanoTime() + 2000000000L;
            float x = e.getX(), y = e.getY();
            if (vDragging || (!dragging && Math.abs(y - downY) > slop && Math.abs(y - downY) > Math.abs(x - downX))) {
                if (!vDragging) scrollByPx(y - downY, s);
                if (vDragging && vt != null) {
                    vt.computeCurrentVelocity(1000);
                    vFling = Math.max(-4000f, Math.min(4000f, -vt.getYVelocity()));
                }
                if (vt != null) { vt.recycle(); vt = null; }
                return true;
            }
            // a swipe on the tile strip whose MOVE events were dropped (e.g. adb input swipe) still scrolls, never taps
            if (inBand && !dragging && Math.abs(x - downX) > slop) {
                offsetTop -= (x - lastX) / s;
                if (vt != null) { vt.recycle(); vt = null; }
                return true;
            }
            if (inBand && dragging) {
                if (vt != null) {
                    vt.computeCurrentVelocity(1000);
                    flingV = Math.max(-3000f, Math.min(3000f, -vt.getXVelocity() / s));
                }
                if (vt != null) { vt.recycle(); vt = null; }
                return true;
            }
            if (vt != null) { vt.recycle(); vt = null; }
            // taps: the Roblox-for-boys tiles under the main tiles (hit rects already shifted by the scroll)
            if (scrollY > 0f) {
                for (int i = 0; i < boyRect.length; i++) {
                    if (boyRect[i] != null && boyRect[i].contains(x, y)) { a.openRoblox(BOYS[i][1]); return true; }
                }
            }
            // taps: hero cards (card and its PLAY pill are one target) - never blocked by drag logic
            float cy = y + scrollY;   // hero rects are in unscrolled content coordinates
            if (ytRect.contains(x, cy)) { a.openYoutubeKids(); return true; }
            if (haRect.contains(x, cy)) { a.openRoblox(HOODLUM_PLACE); return true; }
            if (logoRect.contains(x, cy)) { a.launchCairo(); return true; }
            for (int i = tileCount - 1; i >= 0; i--) {
                if (tileRect[i].contains(x, cy)) { a.openRoblox(RobloxCatalog.place(tileIdx[i])); return true; }
            }
            return true;
        }
    }
}

// Named listener classes (anonymous inner classes made this d8 build crash with an internal error).
final class MuteClick implements View.OnClickListener {
    private final KidsSplashActivity a;
    MuteClick(KidsSplashActivity a) { this.a = a; }
    @Override public void onClick(View v) { a.setMute(!a.prefs.getBoolean(KidsSplashActivity.PREF_MUTE, false)); }
}
final class NetClick implements View.OnClickListener {
    private final KidsSplashActivity a; private final String action;
    NetClick(KidsSplashActivity a, String action) { this.a = a; this.action = action; }
    @Override public void onClick(View v) { a.openNet(action); }
}
final class RootLayout implements View.OnLayoutChangeListener {
    private final KidsSplashActivity a;
    RootLayout(KidsSplashActivity a) { this.a = a; }
    @Override public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) { a.layoutVideo(); }
}

/** 0.10.103: crisp vector icon button (no text): sound, Wi-Fi, Bluetooth in warm gold on a soft translucent disc. */
final class IconBtn extends View {
    static final int SOUND = 0, WIFI = 1, BLUETOOTH = 2;
    private final int kind;
    private boolean muted;
    private final Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final android.graphics.Path path = new android.graphics.Path();
    private final RectF oval = new RectF();

    IconBtn(android.content.Context c, int kind) {
        super(c);
        this.kind = kind;
        setClickable(true);
        bg.setColor(0x66140E1A);
        ring.setStyle(Paint.Style.STROKE); ring.setColor(0xAAFFDF8E);
        ink.setStyle(Paint.Style.STROKE); ink.setColor(0xFFFFE9B8);
        ink.setStrokeCap(Paint.Cap.ROUND); ink.setStrokeJoin(Paint.Join.ROUND);
        fill.setStyle(Paint.Style.FILL); fill.setColor(0xFFFFE9B8);
    }

    void setMuted(boolean m) { muted = m; invalidate(); }

    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight(), u = Math.min(w, h);
        float cx = w / 2f, cy = h / 2f;
        ring.setStrokeWidth(u * 0.04f);
        c.drawCircle(cx, cy, u / 2f - ring.getStrokeWidth(), bg);
        c.drawCircle(cx, cy, u / 2f - ring.getStrokeWidth(), ring);
        ink.setStrokeWidth(u * 0.075f);
        ink.setAlpha(kind == SOUND && muted ? 150 : 255);
        fill.setAlpha(kind == SOUND && muted ? 150 : 255);
        if (kind == WIFI) {
            float bx = cx, by = cy + u * 0.20f;
            for (int k = 1; k <= 3; k++) {
                float r = u * 0.15f * k;
                oval.set(bx - r, by - r, bx + r, by + r);
                c.drawArc(oval, 225f, 90f, false, ink);
            }
            c.drawCircle(bx, by, u * 0.055f, fill);
        } else if (kind == BLUETOOTH) {
            float a = u * 0.17f, b = u * 0.30f;
            path.reset();
            path.moveTo(cx - a, cy - b * 0.55f);
            path.lineTo(cx + a, cy + b * 0.55f);
            path.lineTo(cx, cy + b);
            path.lineTo(cx, cy - b);
            path.lineTo(cx + a, cy - b * 0.55f);
            path.lineTo(cx - a, cy + b * 0.55f);
            c.drawPath(path, ink);
        } else {
            float x0 = cx - u * 0.22f;
            path.reset();
            path.moveTo(x0, cy - u * 0.09f);
            path.lineTo(x0 + u * 0.10f, cy - u * 0.09f);
            path.lineTo(x0 + u * 0.26f, cy - u * 0.22f);
            path.lineTo(x0 + u * 0.26f, cy + u * 0.22f);
            path.lineTo(x0 + u * 0.10f, cy + u * 0.09f);
            path.lineTo(x0, cy + u * 0.09f);
            path.close();
            c.drawPath(path, fill);
            if (!muted) {
                for (int k = 1; k <= 2; k++) {
                    float r = u * 0.10f * k + u * 0.04f;
                    oval.set(x0 + u * 0.26f - r + u * 0.02f, cy - r, x0 + u * 0.26f + r + u * 0.02f, cy + r);
                    c.drawArc(oval, -45f, 90f, false, ink);
                }
            } else {
                Paint sl = new Paint(ink);
                sl.setColor(0xFFFF8A7A); sl.setAlpha(255);
                c.drawLine(cx - u * 0.24f, cy - u * 0.26f, cx + u * 0.30f, cy + u * 0.26f, sl);
            }
        }
    }
}
