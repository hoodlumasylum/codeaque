package com.codeaque.launcher;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * 0.10.108: Start Cloud Gaming. Wakes the airgpu cloud PC through the CodeAque webhook routine.
 *
 * The public app carries NO secret. Each family device may hold a private config file
 *   <getExternalFilesDir(null)>/cloud_boot.json
 *   {"url":"https://...","secret":"...","device":"phoenix"}
 * When the file exists, a tap POSTs {"device":"&lt;device&gt;"} signed Stripe-style:
 *   X-CodeAque-Signature: t=&lt;unix_sec&gt;,v1=&lt;lowercase hex HMAC-SHA256(secret, t + "." + body)&gt;
 * When it does not exist (any generic install), the button opens the airgpu machines page instead.
 * Never logs the secret or the config contents.
 */
public final class CloudBootClient {
    private CloudBootClient() {}

    public static final String CONFIG = "cloud_boot.json";
    public static final String MACHINES_URL = "https://app.airgpu.com/machines";
    public static final String STARTING = "Starting Cloud Gaming PC... ready in ~2 mins";
    public static final long DEBOUNCE_MS = 60_000L;
    static final Charset UTF8 = Charset.forName("UTF-8");

    private static long lastAutoPing = 0L;
    private static volatile String lastResult = "";

    /** Lowercase hex HMAC-SHA256 of (t + "." + body) with the secret. Pure Java, unit-testable. */
    public static String sign(String secret, long t, String body) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(UTF8), "HmacSHA256"));
        byte[] d = mac.doFinal((t + "." + body).getBytes(UTF8));
        StringBuilder sb = new StringBuilder(d.length * 2);
        for (byte b : d) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }

    public static String signatureHeader(String secret, long t, String body) throws Exception {
        return "t=" + t + ",v1=" + sign(secret, t, body);
    }

    /** JSON body; device is restricted to safe characters so no escaping is needed. */
    public static String body(String device) {
        String d = device == null ? "" : device.replaceAll("[^A-Za-z0-9_.-]", "");
        return "{\"device\":\"" + d + "\"}";
    }

    static File configFile(Context c) {
        File dir = c.getExternalFilesDir(null);
        return dir == null ? null : new File(dir, CONFIG);
    }

    public static boolean hasConfig(Context c) {
        try { File f = configFile(c); return f != null && f.isFile() && f.length() > 0; } catch (Exception e) { return false; }
    }

    static String readAll(File f) throws Exception {
        InputStream in = new FileInputStream(f);
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            return new String(out.toByteArray(), UTF8);
        } finally { in.close(); }
    }

    /** The Start Cloud Gaming button. */
    public static void startPressed(final Context c) {
        if (!hasConfig(c)) { openMachines(c); return; }
        toast(c, STARTING);
        send(c, false);
    }

    /** Called when a cloud game tile is tapped: wake the PC if it is off while Moonlight connects. Silent, debounced. */
    public static synchronized void pingAsync(final Context c) {
        if (!hasConfig(c)) return;
        long now = android.os.SystemClock.elapsedRealtime();
        if (lastAutoPing != 0L && now - lastAutoPing < DEBOUNCE_MS) { Log.i("CloudBoot", "auto ping skipped (debounced)"); return; }
        lastAutoPing = now;
        send(c.getApplicationContext() != null ? c.getApplicationContext() : c, true);
    }

    static void openMachines(Context c) {
        try {
            c.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(MACHINES_URL)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Exception e) {
            toast(c, "Open app.airgpu.com/machines to start the cloud PC.");
        }
    }

    static void toast(final Context c, final String msg) {
        Runnable r = () -> { try { Toast.makeText(c, msg, Toast.LENGTH_LONG).show(); } catch (Exception ignored) { } };
        if (c instanceof Activity) ((Activity) c).runOnUiThread(r); else r.run();
    }

    private static void send(final Context c, final boolean quiet) {
        Thread t = new Thread(() -> {
            String res;
            try {
                File f = configFile(c);
                JSONObject cfg = new JSONObject(readAll(f));
                String url = cfg.optString("url", "").trim();
                String secret = cfg.optString("secret", "").trim();
                String device = cfg.optString("device", "").trim();
                if (!url.startsWith("https://") || secret.isEmpty()) { res = "bad config"; }
                else res = post(url, secret, body(device));
            } catch (Exception e) {
                res = "error " + e.getClass().getSimpleName();   // message could echo config text: class name only
            }
            lastResult = res;
            Log.i("CloudBoot", (quiet ? "auto" : "button") + " ping: " + res);
            if (!quiet && !res.startsWith("HTTP 2")) toast(c, "Couldn't reach the cloud start service. Try again in a moment.");
        }, "cloud-boot");
        t.setDaemon(true);
        t.start();
    }

    static String post(String url, String secret, String body) throws Exception {
        long t = System.currentTimeMillis() / 1000L;
        String sig = signatureHeader(secret, t, body);
        HttpURLConnection con = (HttpURLConnection) new URL(url).openConnection();
        try {
            con.setRequestMethod("POST");
            con.setConnectTimeout(15000);
            con.setReadTimeout(20000);
            con.setDoOutput(true);
            con.setRequestProperty("Content-Type", "application/json");
            con.setRequestProperty("X-CodeAque-Signature", sig);
            byte[] b = body.getBytes(UTF8);
            con.setFixedLengthStreamingMode(b.length);
            OutputStream os = con.getOutputStream();
            os.write(b);
            os.close();
            int code = con.getResponseCode();
            return "HTTP " + code;
        } finally { con.disconnect(); }
    }

    /** A big, easy-to-tap gold "Start Cloud Gaming" button. */
    public static android.widget.TextView makeButton(final Context c) {
        android.widget.TextView b = new android.widget.TextView(c);
        b.setText("\u25B6  Start Cloud Gaming");
        b.setTextColor(0xFF1A1206);
        b.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        b.setGravity(android.view.Gravity.CENTER);
        b.setSingleLine(true);
        float d = c.getResources().getDisplayMetrics().density;
        b.setPadding(Math.round(18 * d), Math.round(8 * d), Math.round(18 * d), Math.round(8 * d));
        android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0xFFFFD978, 0xFFF2A93B});
        g.setCornerRadius(22 * d);
        g.setStroke(Math.round(2 * d), 0xFFFFF1C8);
        b.setBackground(g);
        b.setElevation(6 * d);
        b.setClickable(true);
        b.setFocusable(true);
        b.setContentDescription("Start Cloud Gaming");
        b.setOnClickListener(new CloudBootClick(c));
        return b;
    }
}

final class CloudBootClick implements android.view.View.OnClickListener {
    private final Context c;
    CloudBootClick(Context c) { this.c = c; }
    @Override public void onClick(android.view.View v) { CloudBootClient.startPressed(c); }
}
