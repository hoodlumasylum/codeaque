package com.codeaque.launcher;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;

/**
 * 0.10.105 kid-safe Roblox game catalog for the Kids splash top bar.
 * A curated list (real Place IDs, all rated "Minimal" maturity by Roblox when checked) that is only ever appended to:
 * live games found online are added after it, de-duplicated by Place ID, and remembered in a small cache file so the
 * list is still long when offline. The first BUNDLED entries have icons shipped inside the app (they draw at 0 ms).
 */
final class RobloxCatalog {
    private RobloxCatalog() { }

    static final int BUNDLED = 12;
    static final int MAX = 700;

    static final String[] NAMES = {
        "Hoodlum Asylum", "Brookhaven", "Adopt Me!", "Grow a Garden", "Tower of Hell", "Bee Swarm",
        "Natural Disaster", "Pet Simulator 99", "Pizza Place", "Bloxburg", "MeepCity", "Fisch",
        "Dress To Impress", "Royale High", "Livetopia", "Berry Avenue", "Build A Boat", "Theme Park Tycoon 2",
        "Restaurant Tycoon 2", "Epic Minigames", "Speed Run 4", "Hide and Seek Extreme", "Super Golf", "Flood Escape 2",
        "Sonic Speed Sim", "Vehicle Legends", "Driving Empire", "Car Dealership Tycoon", "Mega Easy Obby", "Mega Obby Fun",
        "Obby Creator", "The Floor Is Lava", "Super Bomb Survival", "Lumber Tycoon 2", "Retail Tycoon 2", "Mining Simulator 2",
        "Bubble Gum Sim", "Fishing Simulator", "Islands", "Pet Simulator X", "Toilet Tower Defense", "Tap Simulator",
        "Obby on a Bike", "Legends of Speed", "Tower Defense Sim", "Backpacking", "Cart Ride Delivery", "Eat the Ice Cream",
        "Dance Your Blox Off", "Steal An Egg", "Dig to Earth's Core", "Ultimate Easy Obby", "Cook Burgers", "Skate Park",
        "Mall Tycoon", "Zoo Tycoon", "My School Tycoon", "Horse Life", "Wild Horse Islands", "Horse World",
        "Dragon Adventures", "Fashion Famous", "Ice Cream Van Sim", "Get A Puppy!", "Shovel the Snow", "Ragdoll Soccer",
        "Basketball Legends", "Street Soccer Pro", "Golf Frenzy", "The Lanes Bowling", "WaterWorld WaterPark", "Paper Planes",
        "Roller Training", "Steal a Brainrot",
        "Blox Fruits", "Jailbreak", "BedWars", "Arsenal", "Blade Ball", "Murder Mystery 2"   // 0.10.111: more games for boys
    };

    static final String[] PLACES = {
        "105052725223649", "4924922222", "920587237", "126884695634066", "1962086868", "1537690962",
        "189707", "8737899170", "192800", "185655149", "370731277", "16732694052",
        "15101393044", "735030788", "6737970321", "8481844229", "537413528", "69184822",
        "3398014311", "277751860", "183364845", "205224386", "4468711919", "738339342",
        "9049840490", "4566572536", "3351674303", "1554960397", "3587619225", "16518256559",
        "2913303231", "815405518", "164051105", "13822889", "5865858426", "9551640993",
        "85896571713843", "2866967438", "4872321990", "6284583030", "13775256536", "72858262610964",
        "14184086618", "3101667897", "3260590327", "1997193809", "11454403177", "122457853396363",
        "529077492", "107778070777162", "81440632616906", "10760024537", "2971329387", "4850718823",
        "5736409216", "1128650291", "7591156407", "15696848933", "6989310863", "1185902301",
        "3475397644", "559159830", "2970570231", "127056225986787", "74196052197018", "106931373443671",
        "14259168147", "119242658671952", "8755324823", "1333478699", "106153947616190", "94877808062580",
        "125415045928192", "109983668079237",
        "2753915549", "606849621", "6872265039", "286090429", "13772394625", "142823291"
    };

    private static final ArrayList<String> names = new ArrayList<String>();
    private static final ArrayList<String> places = new ArrayList<String>();
    private static final HashSet<String> known = new HashSet<String>();
    private static boolean cacheLoaded;

    static {
        for (int i = 0; i < NAMES.length; i++) { names.add(NAMES[i]); places.add(PLACES[i]); known.add(PLACES[i]); }
    }

    static synchronized int size() { return names.size(); }
    static synchronized String name(int i) { return names.get(i); }
    static synchronized String place(int i) { return places.get(i); }

    /** Append new games (skips ones already listed). Returns how many were really added. */
    static synchronized int add(List<String> n, List<String> p) {
        int added = 0;
        for (int i = 0; i < p.size() && names.size() < MAX; i++) {
            String id = p.get(i);
            if (known.contains(id)) continue;
            known.add(id);
            names.add(n.get(i));
            places.add(id);
            added++;
        }
        return added;
    }

    // ---------- tiny cache of live-found games ----------
    static synchronized void loadCache(File f) {
        if (cacheLoaded) return;
        cacheLoaded = true;
        BufferedReader r = null;
        try {
            r = new BufferedReader(new InputStreamReader(new FileInputStream(f), "UTF-8"));
            String line;
            ArrayList<String> n = new ArrayList<String>(), p = new ArrayList<String>();
            while ((line = r.readLine()) != null) {
                int t = line.indexOf('\t');
                if (t <= 0 || t >= line.length() - 1) continue;
                String id = line.substring(0, t), nm = line.substring(t + 1);
                if (!id.matches("\\d{3,20}") || !safeName(nm)) continue;
                p.add(id); n.add(nm);
            }
            add(n, p);
        } catch (Exception ignored) {
        } finally {
            try { if (r != null) r.close(); } catch (Exception ignored) { }
        }
    }

    static void saveCache(File f) {
        StringBuilder sb = new StringBuilder();
        synchronized (RobloxCatalog.class) {
            for (int i = NAMES.length; i < names.size(); i++) sb.append(places.get(i)).append('\t').append(names.get(i)).append('\n');
        }
        File tmp = new File(f.getPath() + ".tmp");
        FileOutputStream o = null;
        try {
            o = new FileOutputStream(tmp);
            o.write(sb.toString().getBytes("UTF-8"));
            o.close(); o = null;
            if (!tmp.renameTo(f)) { f.delete(); tmp.renameTo(f); }
        } catch (Exception ignored) {
            try { if (o != null) o.close(); } catch (Exception ignored2) { }
        }
    }

    // ---------- names ----------
    /** Drop [event tags], emoji and odd symbols so the title fits under a tile. */
    static String clean(String raw) {
        if (raw == null) return "";
        String s = raw.replaceAll("\\[[^\\]]*\\]", " ").replaceAll("\\([^)]*\\)", " ");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch < 0x250 && (Character.isLetterOrDigit(ch) || " .,!?'&:-+".indexOf(ch) >= 0)) sb.append(ch);
            else if (ch == '’') sb.append('\'');
            else sb.append(' ');
        }
        String out = sb.toString().replaceAll("\\s+", " ").trim();
        if (out.length() > 30) out = out.substring(0, 30).trim();
        return out;
    }

    private static final String[] BANNED = {
        "horror", "blood", "bloody", "gun", "guns", "murder", "murderer", "mystery", "kill", "killer", "killers", "gore", "scary",
        "scare", "zombie", "zombies", "shoot", "shooter", "war", "warfare", "weapon", "weapons", "sword", "swords", "nsfw",
        "dating", "date", "casino", "gamble", "gambling", "bet", "betting", "mafia", "gang", "gangster", "crime", "criminal",
        "backrooms", "granny", "nightmare", "haunted", "ghost", "demon", "evil", "creepy", "dead", "death", "die", "fnaf",
        "freddy", "slender", "impostor", "imposter", "sus", "rizz", "skibidi", "18+", "17+", "13+", "dark", "doors",
        "escape", "prison", "jail", "battle", "battlegrounds", "fight", "fighting", "boxing", "assassin", "ninja", "hunt", "hunter"
    };

    /** Word fragments that are never allowed anywhere in a live-found title. */
    private static final String[] STEMS = {
        "kill", "murder", "crash", "lethal", "kidnap", "knife", "burn", "destr", "troll", "mm2", "ffa", "blood", "gore",
        "weapon", "shoot", "explo", "nuke", "realistic", "liminal", "survive", "survival", "streamer", "slay", "stab",
        "poison", "toxic", "drug", "weed", "smok", "vape", "beer", "drunk", "alcohol", "bully", "abuse", "suicid",
        "torture", "hostage", "bandit", "outlaw", "soldier", "army", "military", "anime", "sandbox", "ragdoll", "bomb",
        "thief", "cheat", "nights", "steal", "sneaky", "flood", "execut", "grave", "corpse", "skeleton", "creep", "terror", "fear", "panic", "chase", "monster", "alien invasion"
    };

    static boolean safeName(String name) {
        if (name == null || name.length() < 2) return false;
        String low = name.toLowerCase(Locale.ROOT);
        if (low.contains("18+") || low.contains("17+") || low.contains("13+")) return false;
        for (int i = 0; i < STEMS.length; i++) if (low.contains(STEMS[i])) return false;
        String[] words = low.split("[^a-z0-9+]+");
        for (int i = 0; i < words.length; i++) {
            for (int b = 0; b < BANNED.length; b++) if (BANNED[b].equals(words[i])) return false;
        }
        return true;
    }
}
