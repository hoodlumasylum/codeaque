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
        setContentView(build());
        handleInstall(getIntent());
    }

    @Override protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        handleInstall(i);
    }

    @Override protected void onResume() {
        super.onResume();
        immersive();
        refreshAptoide();
        loadMyGames();
    }

    @Override public void onWindowFocusChanged(boolean has) {
        super.onWindowFocusChanged(has);
        if (has) immersive();
    }

    @Override public void onBackPressed() {
        // In boot mode the F-Zone is home, so Back stays here.
        if (!prefs.getBoolean(FZone.PREF_BOOT, false)) super.onBackPressed();
    }

    private void immersive() {
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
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

    private View build() {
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
        int h = Math.max(dp(170), (int) (getResources().getDisplayMetrics().heightPixels * 0.42f));
        LinearLayout.LayoutParams bigLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, h);
        bigLp.topMargin = dp(22);
        View first = null;
        for (int i = 0; i < FZone.PC_TILES.length; i++) {
            String[] t = FZone.PC_TILES[i];
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.BOTTOM | Gravity.START);
            card.setPadding(dp(24), dp(20), dp(24), dp(22));
            focusable(card, 22);
            TextView glyph = text(i == 2 ? "\u25b3" : "\u25cb", 40, GOLD, true);
            LinearLayout.LayoutParams gl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, 0, 1);
            card.addView(glyph, gl);
            card.addView(text(t[0], 26, TEXT, true));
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

    private TextView header(String s) {
        TextView t = text(s.toUpperCase(Locale.ROOT), 12, DIM, false);
        t.setLetterSpacing(0.25f);
        t.setPadding(dp(4), dp(26), 0, dp(10));
        return t;
    }

    // ---------- PC streaming ----------
    private void stream(String sunshineApp) {
        if (!installed(FZone.MOONLIGHT_PKG)) {
            Toast.makeText(this, "Moonlight isn't installed yet.", Toast.LENGTH_LONG).show();
            try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + FZone.MOONLIGHT_PKG)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); }
            catch (Exception ignored) { }
            return;
        }
        String host = prefs.getString(FZone.PREF_HOST, FZone.DEFAULT_HOST);
        Intent i = new Intent(Intent.ACTION_MAIN)
                .setClassName(FZone.MOONLIGHT_PKG, FZone.MOONLIGHT_TRAMPOLINE)
                .putExtra(FZone.EXTRA_HOST_NAME, host)
                .putExtra(FZone.EXTRA_APP_NAME, sunshineApp)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try { startActivity(i); }
        catch (Exception e) { Toast.makeText(this, "Moonlight could not start " + sunshineApp + ": " + e.getMessage(), Toast.LENGTH_LONG).show(); }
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
    private void menu() {
        boolean boot = prefs.getBoolean(FZone.PREF_BOOT, false);
        String host = prefs.getString(FZone.PREF_HOST, FZone.DEFAULT_HOST);
        String[] items = {
                "Open full CodeAque",
                (boot ? "Start in The F-Zone: ON (tap to turn off)" : "Start in The F-Zone: OFF (tap to turn on)"),
                "PC name: " + host,
                "Open Moonlight (pairing)"};
        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("The F-Zone")
                .setItems(items, (d, w) -> {
                    if (w == 0) leave();
                    else if (w == 1) setBoot(!boot);
                    else if (w == 2) editHost(host);
                    else if (w == 3) {
                        Intent i = getPackageManager().getLaunchIntentForPackage(FZone.MOONLIGHT_PKG);
                        if (i != null) startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                        else Toast.makeText(this, "Moonlight isn't installed.", Toast.LENGTH_SHORT).show();
                    }
                }).show();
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
        startActivity(new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        finish();
    }

    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BUTTON_SELECT) { event.startTracking(); return true; }
        return super.onKeyDown(keyCode, event);
    }

    @Override public boolean onKeyLongPress(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BUTTON_SELECT) { menu(); return true; }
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
