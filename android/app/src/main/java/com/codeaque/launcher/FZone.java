package com.codeaque.launcher;

/**
 * 0.10.87: The F-Zone. Pure settings and intent helpers (no Android UI), so the
 * plain-Java catalogue checks can test them.
 *
 * The F-Zone is a calm, grown-up section laid out like Kids mode: three big PC
 * stream tiles (Moonlight straight into a Sunshine app on the rig), a Get Games
 * row (Aptoide search, she picks), and the games she installs herself.
 * No screen-time limits and no PIN.
 */
public final class FZone {
    private FZone() {}

    public static final String PREF_BOOT = "fzoneBoot";
    public static final String PREF_HOST = "fzoneHost";
    public static final String DEFAULT_HOST = "DESKTOP-HHDDPSC";

    public static final String MOONLIGHT_PKG = "com.limelight";
    public static final String MOONLIGHT_TRAMPOLINE = "com.limelight.ShortcutTrampoline";
    /** Moonlight's own extra names (AppView.NAME_EXTRA, Game.EXTRA_APP_NAME). */
    public static final String EXTRA_HOST_NAME = "Name";
    public static final String EXTRA_APP_NAME = "AppName";

    public static final String APTOIDE_PKG = "cm.aptoide.pt";
    /** Aptoide's public app-info service; the official "aptoide-web" store is what aptoide.com serves. */
    public static final String APTOIDE_META =
            "https://ws75.aptoide.com/api/7/app/getMeta?package_name=cm.aptoide.pt&store_name=aptoide-web";

    /** The three big tiles: label, small line under it, Sunshine app name on the rig. */
    public static final String[][] PC_TILES = {
            {"GTA Story Mode", "Original story \u00b7 original missions", "GTA Story Mode"},
            {"GTA Online", "Straight into GTA Online", "GTA Online"},
            {"Cairo", "Cairo 2099 \u00b7 Hoodlum Asylum", "Cairo"},
    };

    /** Get Games: each button opens an Aptoide search for the name; she chooses from the results. */
    public static final String[] GET_GAMES = {"Tomb Raider", "GTA", "Assassin's Creed"};

    /** Apps never listed as "her games" (the launcher itself, Moonlight, the store). */
    public static boolean hiddenFromMyGames(String pkg) {
        if (pkg == null) return true;
        return pkg.equals(MOONLIGHT_PKG) || pkg.startsWith("com.limelight")
                || pkg.equals(APTOIDE_PKG) || pkg.startsWith("com.codeaque.");
    }

    /** aptoide://cm.aptoide.pt/deeplink?name=search&keyword=... (Aptoide's own search deep link). */
    public static String aptoideSearchUri(String query) {
        return "aptoide://cm.aptoide.pt/deeplink?name=search&keyword=" + urlEncode(query);
    }

    static String urlEncode(String s) {
        StringBuilder b = new StringBuilder();
        byte[] bytes = s.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        for (byte x : bytes) {
            int c = x & 0xff;
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '-' || c == '_' || c == '.' || c == '~')
                b.append((char) c);
            else b.append('%').append(String.format("%02X", c));
        }
        return b.toString();
    }

    /** Boot straight into the F-Zone unless Code chose "Open full CodeAque" since the last restart. */
    public static boolean shouldRedirect(boolean bootOn, boolean awayThisSession) {
        return bootOn && !awayThisSession;
    }

    /** Pull "path" and "md5sum" out of Aptoide's getMeta JSON without a JSON library (plain-Java testable). */
    public static String[] parseMeta(String json) {
        if (json == null) return null;
        String path = field(json, "\"path\"");
        String md5 = field(json, "\"md5sum\"");
        if (path == null || md5 == null) return null;
        path = path.replace("\\/", "/");
        if (!path.startsWith("https://")) return null;
        return new String[]{path, md5.toLowerCase(java.util.Locale.ROOT)};
    }

    private static String field(String json, String key) {
        int i = json.indexOf(key);
        if (i < 0) return null;
        int c = json.indexOf(':', i + key.length());
        int q1 = json.indexOf('"', c + 1);
        int q2 = json.indexOf('"', q1 + 1);
        if (c < 0 || q1 < 0 || q2 < 0) return null;
        return json.substring(q1 + 1, q2);
    }
}
