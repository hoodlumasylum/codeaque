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
 * When it does not exist (any generic install), nothing is sent and games launch as before.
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

    /** Called when a cloud game tile is tapped: wake the PC if it is off while Moonlight connects. Silent, debounced. */
    public static synchronized void pingAsync(final Context c) {
        if (!hasConfig(c)) return;
        long now = android.os.SystemClock.elapsedRealtime();
        if (lastAutoPing != 0L && now - lastAutoPing < DEBOUNCE_MS) { Log.i("CloudBoot", "auto ping skipped (debounced)"); return; }
        lastAutoPing = now;
        send(c.getApplicationContext() != null ? c.getApplicationContext() : c, true);
    }

    @SuppressWarnings("unused")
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

    // ---------------- 0.10.109: tile tap wakes the cloud PC and launches once it is ready ----------------

    /** Sunshine's HTTP port; open whenever the cloud PC is up and streaming is possible. */
    public static final int SUNSHINE_PORT = 47989;
    public static final int PROBE_TIMEOUT_MS = 1500;
    public static final long WAIT_MAX_MS = 5 * 60_000L;
    public static final long POLL_MS = 3000L;
    public static final String READY = "Cloud PC ready, starting your game...";
    public static final String GAVE_UP = "The cloud PC is taking longer than usual. Tap the game again in a moment.";

    public interface Check { boolean ok(); }

    private static volatile boolean waiting = false;

    /** True if a TCP connection to host:port succeeds within timeoutMs. */
    public static boolean reachable(String host, int port, int timeoutMs) {
        java.net.Socket s = new java.net.Socket();
        try {
            s.connect(new java.net.InetSocketAddress(host, port), timeoutMs);
            return true;
        } catch (Exception e) {
            return false;
        } finally { try { s.close(); } catch (Exception ignored) { } }
    }

    /**
     * Called when a cloud game tile is tapped.
     *  - PC answers: launch runs at once on the UI thread (one short probe, normally well under a second).
     *  - PC is off/booting and this device has cloud_boot.json: the signed wake-up webhook is sent (debounced),
     *    a "Starting Cloud Gaming PC" message shows, and launch runs as soon as the PC answers (checked every 3 s,
     *    up to 5 min). If the screen was left meanwhile, launch is skipped and cancelled runs.
     *  - PC does not answer within 5 min: cancelled runs and a message shows.
     *  - No cloud_boot.json (generic install, nothing can wake the PC): launch runs exactly as before 0.10.108.
     */
    /** Returns false if another tile tap is already waiting for the cloud PC (this tap is ignored). */
    public static boolean whenReady(final Activity a, final String host, final Check stillWanted,
                                 final Runnable launch, final Runnable cancelled) {
        if (!hasConfig(a) || host == null || host.trim().isEmpty()) { launch.run(); return true; }
        synchronized (CloudBootClient.class) {
            if (waiting) { Log.i("CloudBoot", "tile tap ignored: already waiting for the cloud PC"); return false; }
            waiting = true;
        }
        final String h = host.trim();
        Thread t = new Thread(() -> {
            try {
                if (reachable(h, SUNSHINE_PORT, PROBE_TIMEOUT_MS)) {
                    Log.i("CloudBoot", "tile tap: cloud PC is on, launching now");
                    ui(a, stillWanted, launch, cancelled);
                    return;
                }
                Log.i("CloudBoot", "tile tap: cloud PC offline, sending wake-up");
                pingAsync(a);
                toast(a, STARTING);
                long start = android.os.SystemClock.elapsedRealtime();
                while (android.os.SystemClock.elapsedRealtime() - start < WAIT_MAX_MS) {
                    try { Thread.sleep(POLL_MS); } catch (InterruptedException e) { break; }
                    if (reachable(h, SUNSHINE_PORT, PROBE_TIMEOUT_MS)) {
                        Log.i("CloudBoot", "cloud PC answered after " + ((android.os.SystemClock.elapsedRealtime() - start) / 1000) + " s, launching");
                        // Sunshine's ports can open a moment before a stream can start; give it a few seconds.
                        try { Thread.sleep(4000); } catch (InterruptedException ignored) { }
                        toast(a, READY);
                        ui(a, stillWanted, launch, cancelled);
                        return;
                    }
                }
                Log.i("CloudBoot", "cloud PC did not answer within 5 min");
                toast(a, GAVE_UP);
                ui(a, () -> false, launch, cancelled);
            } finally {
                waiting = false;
            }
        }, "cloud-ready");
        t.setDaemon(true);
        t.start();
        return true;
    }

    static void ui(final Activity a, final Check stillWanted, final Runnable launch, final Runnable cancelled) {
        a.runOnUiThread(() -> {
            boolean want;
            try { want = !a.isFinishing() && stillWanted.ok(); } catch (Exception e) { want = false; }
            try { if (want) launch.run(); else if (cancelled != null) cancelled.run(); }
            catch (Exception e) { Log.i("CloudBoot", "launch failed: " + e.getClass().getSimpleName()); }
        });
    }
}
