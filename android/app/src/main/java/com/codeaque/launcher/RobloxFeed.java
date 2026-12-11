package com.codeaque.launcher;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * 0.10.105 live Roblox game finder (background thread, public no-login endpoints).
 * First run: explore-api get-sorts (Roblox's own Top Trending / Up-and-Coming / Fun with Friends lists).
 * Later runs (when the bar nears its end): omni-search for kid-friendly keywords, page by page.
 * Only games Roblox rates "Minimal" maturity with minimum age 0, not sponsored, with a clean name, are kept.
 * Everything is optional: offline just means the bar loops the games it already has.
 */
final class RobloxFeed implements Runnable {
    static final String UA = "Mozilla/5.0 (Linux; Android 12) CodeAqueKids/0.10.105";
    static final String[] KEYWORDS = {
        "obby", "tycoon", "simulator", "pet", "roleplay", "family", "school", "horse", "cars", "racing", "fashion", "cooking",
        "restaurant", "minigames", "party games", "build a boat", "fishing", "farm", "garden", "zoo", "dragon", "unicorn",
        "kitty", "puppy", "theme park", "water park", "soccer", "golf", "basketball", "skate", "dance", "hide and seek",
        "parkour", "ice cream", "candy", "bubble gum", "slime", "mining", "paper planes", "train", "island", "camping",
        "hotel", "mall", "bakery", "cafe", "rainbow", "friends", "tower defense", "bike", "speed run", "animals"
    };

    private static final Object LOCK = new Object();
    private static boolean busy, sortsDone;
    private static long nextOkMs;
    private static int kwIdx;
    private static final HashMap<String, String> tokens = new HashMap<String, String>();
    private static final HashMap<String, Integer> pages = new HashMap<String, Integer>();
    private static final String SESSION = UUID.randomUUID().toString();

    private final File cacheDir;
    private RobloxFeed(File cacheDir) { this.cacheDir = cacheDir; }

    /** Cheap to call every frame: starts at most one background fetch, at most every few seconds. */
    static void request(File cacheDir) {
        synchronized (LOCK) {
            if (busy || System.currentTimeMillis() < nextOkMs) return;
            busy = true;
        }
        Thread t = new Thread(new RobloxFeed(cacheDir), "rbx-feed");
        t.setDaemon(true);
        t.start();
    }

    @Override public void run() {
        long delay = 30000;
        try {
            ArrayList<String> n = new ArrayList<String>(), p = new ArrayList<String>();
            if (!sortsDone) {
                String j = http("https://apis.roblox.com/explore-api/v1/get-sorts?sessionId=" + SESSION + "&device=phone&country=all");
                JSONArray sorts = new JSONObject(j).getJSONArray("sorts");
                for (int i = 0; i < sorts.length(); i++) {
                    JSONArray g = sorts.getJSONObject(i).optJSONArray("games");
                    if (g != null) collect(g, n, p);
                }
                sortsDone = true;
            } else {
                String kw = KEYWORDS[kwIdx % KEYWORDS.length];
                String url = "https://apis.roblox.com/search-api/omni-search?searchQuery=" + URLEncoder.encode(kw, "UTF-8")
                        + "&sessionId=" + SESSION + "&pageType=all";
                String tok = tokens.get(kw);
                if (tok != null) url += "&pageToken=" + URLEncoder.encode(tok, "UTF-8");
                JSONObject o = new JSONObject(http(url));
                JSONArray res = o.optJSONArray("searchResults");
                if (res != null) {
                    for (int i = 0; i < res.length(); i++) {
                        JSONObject grp = res.getJSONObject(i);
                        if (!"Game".equals(grp.optString("contentGroupType"))) continue;
                        JSONArray c = grp.optJSONArray("contents");
                        if (c != null) collect(c, n, p);
                    }
                }
                String next = o.optString("nextPageToken", "");
                Integer pgs = pages.get(kw);
                int pg = pgs == null ? 1 : pgs + 1;
                pages.put(kw, pg);
                if (next.length() == 0 || pg >= 3) { kwIdx++; tokens.remove(kw); pages.remove(kw); } else tokens.put(kw, next);
            }
            int added = RobloxCatalog.add(n, p);
            if (added > 0) RobloxCatalog.saveCache(new File(cacheDir, "roblox_live.txt"));
            delay = added > 0 ? 3000 : 6000;
            android.util.Log.i("KidsSplash", "roblox feed +" + added + " (" + RobloxCatalog.size() + " total)");
        } catch (Exception e) {
            android.util.Log.i("KidsSplash", "roblox feed failed " + e);
        } finally {
            synchronized (LOCK) { busy = false; nextOkMs = System.currentTimeMillis() + delay; }
        }
    }

    private static void collect(JSONArray games, ArrayList<String> n, ArrayList<String> p) {
        for (int i = 0; i < games.length(); i++) {
            JSONObject g = games.optJSONObject(i);
            if (g == null) continue;
            if (g.optBoolean("isSponsored", false)) continue;
            if (!"minimal".equals(g.optString("contentMaturity"))) continue;
            if (g.optInt("minimumAge", 99) != 0) continue;
            long place = g.optLong("rootPlaceId", 0);
            if (place <= 0) continue;
            long up = g.optLong("totalUpVotes", 0), down = g.optLong("totalDownVotes", 0);
            if (up + down >= 200 && up * 100 < (up + down) * 65) continue;   // skip poorly rated games
            String name = RobloxCatalog.clean(g.optString("name"));
            if (!RobloxCatalog.safeName(name)) continue;
            n.add(name); p.add(Long.toString(place));
        }
    }

    // ---------- tiny HTTP helpers (short timeouts, size-capped) ----------
    static String http(String url) throws Exception {
        return new String(httpBytes(url, 2000000), "UTF-8");
    }

    static byte[] httpBytes(String url, int cap) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(6000);
        c.setReadTimeout(9000);
        c.setRequestProperty("User-Agent", UA);
        c.setRequestProperty("Accept", "application/json,image/png,*/*");
        try {
            if (c.getResponseCode() != 200) throw new java.io.IOException("HTTP " + c.getResponseCode());
            InputStream in = c.getInputStream();
            ByteArrayOutputStream out = new ByteArrayOutputStream(16384);
            byte[] buf = new byte[8192];
            int r;
            while ((r = in.read(buf)) > 0) {
                out.write(buf, 0, r);
                if (out.size() > cap) throw new java.io.IOException("too big");
            }
            in.close();
            return out.toByteArray();
        } finally {
            c.disconnect();
        }
    }
}
