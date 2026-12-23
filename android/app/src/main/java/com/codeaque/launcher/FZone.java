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
    /** Kiosk: the device stays in The F-Zone (lock task; full lock when CodeAque is device owner). */
    public static final String PREF_LOCK = "fzoneLock";
    /** Branded splash before the F-Zone home. */
    public static final long SPLASH_MS = 2000;
    public static final String PREF_HOST = "fzoneHost";
    /** 0.10.89 "F-Zone device" mode: boot, Home and every return from a game show the GTA splash, then the picker.
     *  Absent = on for the KinHank K56 (Build.MODEL "K56") and off everywhere else; a parent PIN choice overrides. */
    public static final String PREF_DEVICE = "fzoneDevice";
    public static final long DEVICE_SPLASH_MS = 3000;
    public static boolean deviceMode(boolean hasPref, boolean pref, String model) {
        return hasPref ? pref : "K56".equals(model);
    }
    /** Off by default: the K56 is "just a GTA device" (two big GTA tiles). On: Cairo, Get Games, My Games. */
    public static final String PREF_EXTRAS = "fzoneExtras";

    /** 0.10.88: the picker always shows all three (GTA V Story, GTA Online, Cairo). 0.10.94: plus Hoodlum Asylum 18+. */
    public static int tileCount(boolean extras) { return PC_TILES.length; }

    /** 0.10.88 picker: button label, Sunshine app name, loading screen (true = Online art). */
    public static final String[][] PICKER = {
            {"GTA V Story", "GTA Story Mode", "story"},
            {"GTA Online", "GTA Online", "online"},
            {"Cairo", "Cairo", "online"},
            {"Hoodlum Asylum", "Hoodlum Asylum GTA IV", "hoodlum"},   // 0.10.106: airgpu Hoodlum Asylum GTA IV, no PIN
    };
    /** Assets: muted looping picker video (forward then reverse) and its own looping audio (starts 0.7 s in). */
    public static final String PICKER_AUDIO = "fzone/picker-audio.m4a";
    /** The loading screen stays up this long before Moonlight takes over. */
    public static final long LOADING_MS = 1500;
    public static boolean onlineArt(String sunshineApp) {
        for (String[] p : PICKER) if (p[1].equals(sunshineApp)) return "online".equals(p[2]);
        return false;
    }
    public static final String DEFAULT_HOST = "9b6249634f.my.airgpu.com";

    public static final String MOONLIGHT_PKG = "com.limelight";
    /** Play Store / GitHub non-root build first, then the GitHub root build. Same trampoline class in both. */
    public static final String[] MOONLIGHT_PKGS = {"com.limelight", "com.limelight.root"};
    public static final String MOONLIGHT_TRAMPOLINE = "com.limelight.ShortcutTrampoline";
    /** Moonlight's own extra names (AppView.NAME_EXTRA, Game.EXTRA_APP_NAME). */
    public static final String EXTRA_HOST_NAME = "Name";
    public static final String EXTRA_APP_NAME = "AppName";
    /** 0.10.91: ShortcutTrampoline refuses an intent without the host UUID ("Connection Error"), and only picks the app from AppId. */
    public static final String EXTRA_UUID = "UUID";
    public static final String EXTRA_APP_ID = "AppId";
    public static final String PREF_UUID = "fzoneUuid";
    public static final String DEFAULT_UUID = "03DF014B-8B9E-DF06-2082-19EDF3EA15C3";
    /** Fallback Moonlight/Sunshine app ids (from Moonlight's cached app list for this PC). */
    public static String fallbackAppId(String sunshineApp) {
        if ("Hoodlum Asylum GTA IV".equals(sunshineApp)) return "334413783";
        if ("Hoodlum Asylum 18+".equals(sunshineApp)) return "334413783";
        if ("GTA Story Mode".equals(sunshineApp)) return "654178026";
        if ("GTA Online".equals(sunshineApp)) return "654178026";
        if ("Cairo".equals(sunshineApp)) return "654178026";
        if ("Desktop".equals(sunshineApp)) return "654178026";
        return null;
    }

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

    /** Apps allowed while locked: CodeAque, Moonlight (both builds), and the installer for CodeAque's own updates. */
    public static String[] lockTaskPackages(String self) {
        return new String[]{self, "com.limelight", "com.limelight.root",
                "com.google.android.packageinstaller", "com.android.packageinstaller"};
    }

    public static String firstLine(String s) {
        if (s == null) return "";
        for (String l : s.split("\n")) { l = l.trim(); if (!l.isEmpty()) return l.length() > 120 ? l.substring(0, 120) : l; }
        return "";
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
