package com.codeaque.launcher;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.LruCache;
import android.view.View;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * 0.10.105 lazy Roblox game thumbnails for the top bar (everything after the bundled icons).
 * One background thread, only alive while icons are wanted. Real 256x256 icons come from thumbnails.roblox.com in batches
 * of up to 20, are cached as PNG files in cacheDir/roblox_icons/<placeId>.png, and the finished tiles live in a small
 * LruCache (entry-count bounded) so memory never grows no matter how far the bar scrolls.
 */
final class RobloxIcons {
    static final int LRU_TILES = 32;
    static final int BATCH = 20;
    static final int WINDOW = 18;      // only load icons within this many games of what is on screen
    static final int KEEP_FILES = 320;

    final File dir;
    final View view;
    final LruCache<Integer, Bitmap> lru = new LruCache<Integer, Bitmap>(LRU_TILES);
    final TileRenderer renderer = new TileRenderer();
    final LinkedHashSet<Integer> wanted = new LinkedHashSet<Integer>();
    final HashMap<Integer, Long> failUntil = new HashMap<Integer, Long>();
    volatile int center;
    volatile float scale = 1f;
    volatile boolean stopped;
    private boolean running, pruned;

    RobloxIcons(View view, File cacheDir) {
        this.view = view;
        this.dir = new File(cacheDir, "roblox_icons");
        dir.mkdirs();
    }

    /** UI thread: ask for a tile (cheap if it is already known or queued). */
    void want(int idx) {
        if (idx < RobloxCatalog.BUNDLED || stopped) return;
        synchronized (this) {
            if (wanted.contains(idx)) return;
            Long f = failUntil.get(idx);
            if (f != null && f > System.currentTimeMillis()) return;
            wanted.add(idx);
            if (!running) {
                running = true;
                Thread t = new Thread(new IconWork(this), "rbx-icons");
                t.setDaemon(true);
                t.start();
            }
        }
    }

    void stop() {
        stopped = true;
        synchronized (this) { wanted.clear(); }
    }

    void resumeLoading() { stopped = false; }

    /** Worker: next batch of wanted, still-near-screen games; null means nothing left (and marks the worker finished). */
    synchronized ArrayList<Integer> take() {
        ArrayList<Integer> out = new ArrayList<Integer>();
        int n = RobloxCatalog.size(), c = center;
        Iterator<Integer> it = wanted.iterator();
        while (it.hasNext() && out.size() < BATCH) {
            int idx = it.next();
            it.remove();
            int d = Math.floorMod(idx - c, n);
            if (Math.min(d, n - d) > WINDOW) continue;     // scrolled far away already
            if (lru.get(idx) != null) continue;
            out.add(idx);
        }
        if (out.isEmpty() && wanted.isEmpty()) { running = false; return null; }
        return out;
    }

    synchronized void forceIdle() { running = false; }

    synchronized void fail(int idx, long ms) { failUntil.put(idx, System.currentTimeMillis() + ms); }

    void prune() {
        if (pruned) return;
        pruned = true;
        File[] fs = dir.listFiles();
        if (fs == null || fs.length <= KEEP_FILES) return;
        int drop = fs.length - (KEEP_FILES * 3 / 4);
        for (int d = 0; d < drop; d++) {       // delete the oldest files (no Comparator: this d8 build chokes on bridge methods)
            int oldest = -1;
            for (int i = 0; i < fs.length; i++) {
                if (fs[i] == null) continue;
                if (oldest < 0 || fs[i].lastModified() < fs[oldest].lastModified()) oldest = i;
            }
            if (oldest < 0) break;
            fs[oldest].delete();
            fs[oldest] = null;
        }
    }

    /** Render a decoded icon into a tile and publish it. */
    void publish(int idx, Bitmap icon) {
        Bitmap t = renderer.render(icon, RobloxCatalog.name(idx), scale);
        icon.recycle();
        lru.put(idx, t);
        view.postInvalidate();
    }

    void loadBatch(ArrayList<Integer> batch) {
        ArrayList<Integer> net = new ArrayList<Integer>();
        for (int i = 0; i < batch.size(); i++) {
            int idx = batch.get(i);
            File f = new File(dir, RobloxCatalog.place(idx) + ".png");
            Bitmap b = f.length() > 0 ? BitmapFactory.decodeFile(f.getPath()) : null;
            if (b != null) { f.setLastModified(System.currentTimeMillis()); publish(idx, b); }
            else { if (f.exists()) f.delete(); net.add(idx); }
        }
        if (net.isEmpty()) return;
        try {
            StringBuilder ids = new StringBuilder();
            for (int i = 0; i < net.size(); i++) { if (i > 0) ids.append(','); ids.append(RobloxCatalog.place(net.get(i))); }
            String j = RobloxFeed.http("https://thumbnails.roblox.com/v1/places/gameicons?placeIds=" + ids
                    + "&returnPolicy=PlaceHolder&size=256x256&format=Png&isCircular=false");
            JSONArray data = new JSONObject(j).getJSONArray("data");
            HashMap<String, String> urls = new HashMap<String, String>();
            for (int i = 0; i < data.length(); i++) {
                JSONObject o = data.getJSONObject(i);
                String u = o.optString("imageUrl", "");
                if ("Completed".equals(o.optString("state")) && u.startsWith("https://")) urls.put(Long.toString(o.optLong("targetId")), u);
            }
            for (int i = 0; i < net.size(); i++) {
                int idx = net.get(i);
                if (stopped) return;
                String place = RobloxCatalog.place(idx);
                String u = urls.get(place);
                if (u == null) { fail(idx, 20000); continue; }
                try {
                    byte[] png = RobloxFeed.httpBytes(u, 600000);
                    Bitmap b = BitmapFactory.decodeByteArray(png, 0, png.length);
                    if (b == null) { fail(idx, 30000); continue; }
                    FileOutputStream fo = new FileOutputStream(new File(dir, place + ".png"));
                    try { fo.write(png); } finally { fo.close(); }
                    publish(idx, b);
                } catch (Exception e) { fail(idx, 15000); }
            }
        } catch (Exception e) {
            for (int i = 0; i < net.size(); i++) fail(net.get(i), 15000);   // offline: keep the styled placeholders, retry later
        }
    }
}

final class IconWork implements Runnable {
    private final RobloxIcons ic;
    IconWork(RobloxIcons ic) { this.ic = ic; }
    @Override public void run() {
        try {
            ic.prune();
            ArrayList<Integer> b;
            while ((b = ic.take()) != null) {
                if (b.isEmpty()) continue;
                ic.loadBatch(b);
            }
        } catch (Throwable t) {
            android.util.Log.i("KidsSplash", "icon worker " + t);
            synchronized (ic) { ic.wanted.clear(); }
            ic.forceIdle();
        }
    }
}
