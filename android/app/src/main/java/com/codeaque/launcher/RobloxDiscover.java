package com.codeaque.launcher;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Public, unauthenticated Roblox discovery.
 *  The home explore feed is only a few pages of sorts. After those cursors end, the same
 *  session keeps going through omni-search page tokens (and, for a category, get-sort-content
 *  then that category's search). Kids / Kids 12+ still filter on contentMaturity.
 *  No login and no API keys. Plain Java so checks can run on a PC. */
public final class RobloxDiscover {
    private RobloxDiscover() { }

    public static final String EXPLORE_SORTS = "https://apis.roblox.com/explore-api/v1/get-sorts";
    public static final String EXPLORE_CONTENT = "https://apis.roblox.com/explore-api/v1/get-sort-content";
    public static final String OMNI_SEARCH = "https://apis.roblox.com/search-api/omni-search";
    public static final String CACHE_NAME = "roblox-discover.json";
    public static final String GUIDELINES = "https://apis.roblox.com/experience-guidelines-api/experience-guidelines/get-age-recommendation";
    /** A successful page can be followed quickly; errors and 429s wait longer. */
    public static final int PAGE_WAIT_MS = 280;

    /** Broad public searches. Each one has its own Scroll page token, so the row keeps
     *  growing after Roblox's finite explore home runs out. */
    public static final String[] SEARCH_SEEDS = {
            "a", "e", "i", "o", "s", "m", "t", "c", "b", "r",
            "obby", "simulator", "tycoon", "roleplay", "racing", "adventure", "puzzle", "survival"
    };

    /** Category chips on the Roblox row. id is a public explore sortId (empty = the whole feed). */
    public static final class Chip {
        public final String id, label, query;
        public Chip(String id, String label, String query) {
            this.id = id == null ? "" : id;
            this.label = label == null ? "" : label;
            this.query = query == null ? "" : query;
        }
    }
    public static final Chip[] CHIPS = {
            new Chip("", "All", ""),
            new Chip("top-trending", "Trending", "game"),
            new Chip("top-playing-now", "Popular", "game"),
            new Chip("up-and-coming", "New", "new"),
            new Chip("fun-with-friends", "Friends", "friends"),
            new Chip("trending-in-adventure", "Adventure", "adventure"),
            new Chip("trending-in-obby-and-platformer", "Obby", "obby"),
            new Chip("trending-in-rpg", "RPG", "rpg"),
            new Chip("trending-in-shooter", "Shooter", "shooter"),
            new Chip("trending-in-sports-and-racing", "Racing", "racing"),
            new Chip("trending-in-puzzle", "Puzzle", "puzzle"),
            new Chip("trending-in-survival", "Survival", "survival"),
            new Chip("learning-and-explore", "Learning", "learning")
    };

    public static String[] chipLabels() {
        String[] a = new String[CHIPS.length];
        for (int i = 0; i < CHIPS.length; i++) a[i] = CHIPS[i].label;
        return a;
    }

    public static int chipIndex(String id) {
        if (id == null) id = "";
        for (int i = 0; i < CHIPS.length; i++) if (CHIPS[i].id.equals(id)) return i;
        return 0;
    }

    public static String queryForSort(String sortId) {
        if (sortId == null) return "";
        for (Chip c : CHIPS) if (c.id.equals(sortId)) return c.query;
        return "";
    }

    /** Int constants (not a Java enum) so the older D8 dexer can compile this class. */
    public static final class Profile {
        private Profile() { }
        public static final int ALL = 0, KIDS = 1, KIDS_12 = 2;
        public static int kids(String id) { return "kids12".equals(id) ? KIDS_12 : KIDS; }
        public static boolean isKids(int p) { return p != ALL; }
    }

    public static final class Band {
        private Band() { }
        public static final int UNKNOWN = 0, MINIMAL = 1, MILD = 2, TEEN = 3, ADULT = 4;
    }

    /** One explore (or cache) row, with the public age rating when Roblox sent it. */
    public static final class Game {
        public final String placeId, title, universeId, contentMaturity, ageRecommendation;
        public final int minimumAge; // -1 if Roblox did not send one
        public Game(String title, String placeId, String universeId, String contentMaturity, String ageRecommendation, int minimumAge) {
            this.title = title;
            this.placeId = placeId;
            this.universeId = universeId == null ? "" : universeId;
            this.contentMaturity = contentMaturity == null ? "" : contentMaturity;
            this.ageRecommendation = ageRecommendation == null ? "" : ageRecommendation;
            this.minimumAge = minimumAge;
        }
        public Catalog.Item item() { return Catalog.robloxPlace(title, placeId); }
        public Game withRating(String maturity, String rec, int minAge) {
            return new Game(title, placeId, universeId, maturity, rec, minAge);
        }
    }

    public static final class Page {
        public final List<Catalog.Item> items;
        public final List<Game> games;
        public final String nextToken;
        public Page(List<Game> games, String nextToken) {
            this.games = games != null ? games : new ArrayList<Game>();
            this.items = itemsOf(this.games);
            this.nextToken = nextToken != null ? nextToken : "";
        }
        public boolean isEmpty() { return items.isEmpty(); }
    }

    static List<Catalog.Item> itemsOf(List<Game> games) {
        List<Catalog.Item> out = new ArrayList<>();
        if (games == null) return out;
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (Game g : games) {
            if (g == null || g.placeId == null || g.placeId.isEmpty() || !seen.add(g.placeId)) continue;
            out.add(g.item());
        }
        return out;
    }

    static String norm(String s) { return s == null ? "" : s.trim().toLowerCase(java.util.Locale.ROOT); }

    public static int band(Game g) {
        return g == null ? Band.UNKNOWN : band(g.contentMaturity, g.ageRecommendation, g.minimumAge);
    }

    public static int band(String maturity, String rec, int minAge) {
        String m = norm(maturity), r = norm(rec);
        if (m.contains("restricted") || m.contains("mature") || m.contains("17") || r.contains("17+")
                || r.contains("18+") || r.contains("restricted") || minAge >= 17)
            return Band.ADULT;
        if (m.equals("minimal") || r.contains("minimal") || r.contains("all ages") || r.contains("everyone"))
            return Band.MINIMAL;
        if (m.equals("mild") || r.contains("mild"))
            return Band.MILD;
        if (m.equals("moderate") || m.equals("medium") || r.contains("moderate") || r.contains("12+")
                || r.contains("13+") || (minAge >= 12 && minAge < 17))
            return Band.TEEN;
        return Band.UNKNOWN;
    }

    public static boolean allowed(int p, Game g) {
        if (g == null) return false;
        if (p == Profile.ALL) return true;
        int b = band(g);
        if (p == Profile.KIDS) return b == Band.MINIMAL;
        if (p == Profile.KIDS_12) return b == Band.MINIMAL || b == Band.MILD || b == Band.TEEN;
        return false;
    }

    /** Games allowed for this profile, deduped. Kids never receives unrated, 17+, sponsored or paid rows. */
    public static List<Game> keep(List<Game> games, int p) {
        List<Game> out = new ArrayList<>();
        if (games == null) return out;
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (Game g : games) {
            if (g == null || g.placeId == null || g.placeId.isEmpty()) continue;
            if (p != Profile.ALL && !allowed(p, g)) continue;
            if (!seen.add(g.placeId)) continue;
            out.add(g);
        }
        return out;
    }

    public static List<Catalog.Item> filter(List<Game> games, int p) {
        return itemsOf(keep(games, p));
    }

    public static List<Game> cap(List<Game> games, int max) {
        List<Game> out = new ArrayList<>();
        if (games == null || max <= 0) return out;
        for (int i = 0; i < games.size() && out.size() < max; i++) {
            Game g = games.get(i);
            if (g != null) out.add(g);
        }
        return out;
    }

    public static boolean hasUsableRatings(List<Game> games) {
        if (games == null) return false;
        for (Game g : games) if (band(g) != Band.UNKNOWN) return true;
        return false;
    }

    public static List<Game> mergeGames(List<Game> have, List<Game> more) {
        List<Game> out = new ArrayList<>();
        java.util.Set<String> seen = new java.util.HashSet<>();
        if (have != null) for (Game g : have) {
            if (g == null || g.placeId == null || g.placeId.isEmpty() || !seen.add(g.placeId)) continue;
            out.add(g);
        }
        if (more != null) for (Game g : more) {
            if (g == null || g.placeId == null || g.placeId.isEmpty() || !seen.add(g.placeId)) continue;
            out.add(g);
        }
        return out;
    }

    public static String newSession() { return UUID.randomUUID().toString(); }

    public static String exploreUrl(String sessionId, String pageToken) {
        String sid = sessionId == null || sessionId.isEmpty() ? newSession() : sessionId;
        String url = EXPLORE_SORTS + "?sessionId=" + enc(sid);
        if (pageToken != null && !pageToken.isEmpty()) url += "&sortsPageToken=" + enc(pageToken);
        return url;
    }

    public static String contentUrl(String sessionId, String sortId, String pageToken) {
        String sid = sessionId == null || sessionId.isEmpty() ? newSession() : sessionId;
        String url = EXPLORE_CONTENT + "?sessionId=" + enc(sid) + "&sortId=" + enc(sortId == null ? "" : sortId);
        if (pageToken != null && !pageToken.isEmpty()) url += "&pageToken=" + enc(pageToken);
        return url;
    }

    public static String searchUrl(String sessionId, String query, String pageToken) {
        String sid = sessionId == null || sessionId.isEmpty() ? newSession() : sessionId;
        String q = query == null ? "" : query;
        String url = OMNI_SEARCH + "?searchQuery=" + enc(q) + "&sessionId=" + enc(sid) + "&pageType=Game";
        if (pageToken != null && !pageToken.isEmpty()) url += "&pageToken=" + enc(pageToken);
        return url;
    }

    /** Where the next page comes from. Immutable so a late reply cannot rewind a newer session. */
    public static final class Feed {
        public final String sessionId, sortsToken, sortId, query, searchToken, contentToken, note;
        public final boolean sortsOpen, userSearch, contentOpen, open;
        public final int seed, waitMs, emptyStreak;

        public Feed(String sessionId, String sortsToken, boolean sortsOpen, String sortId, String query,
                    boolean userSearch, String searchToken, int seed, boolean contentOpen, String contentToken,
                    boolean open, int waitMs, String note, int emptyStreak) {
            this.sessionId = sessionId == null ? "" : sessionId;
            this.sortsToken = sortsToken == null ? "" : sortsToken;
            this.sortsOpen = sortsOpen;
            this.sortId = sortId == null ? "" : sortId;
            this.query = query == null ? "" : query;
            this.userSearch = userSearch;
            this.searchToken = searchToken == null ? "" : searchToken;
            this.seed = seed;
            this.contentOpen = contentOpen;
            this.contentToken = contentToken == null ? "" : contentToken;
            this.open = open;
            this.waitMs = waitMs;
            this.note = note == null ? "" : note;
            this.emptyStreak = emptyStreak;
        }

        public boolean hasMore() { return open; }

        Feed with(String sortsToken, boolean sortsOpen, String searchToken, int seed, boolean contentOpen,
                  String contentToken, boolean open, int waitMs, String note, int emptyStreak) {
            return new Feed(sessionId, sortsToken, sortsOpen, sortId, query, userSearch, searchToken, seed,
                    contentOpen, contentToken, open, waitMs, note, emptyStreak);
        }

        Feed waiting(int waitMs, String note) {
            return with(sortsToken, sortsOpen, searchToken, seed, contentOpen, contentToken, open, waitMs, note, emptyStreak);
        }

        Feed closed() {
            return with(sortsToken, false, searchToken, seed, false, contentToken, false, 0, "", 0);
        }

        /** Explore sorts are finished. Keep scrolling through the search seeds. */
        Feed toSeeds() {
            return with("", false, "", 0, false, "", true, PAGE_WAIT_MS, "", 0);
        }

        Feed toQuerySearch() {
            return with("", false, "", seed, false, "", true, PAGE_WAIT_MS, "", 0);
        }

        Feed nextSeed() {
            return with("", false, "", seed + 1, false, "", true, PAGE_WAIT_MS, "", 0);
        }
    }

    public static Feed begin(String sessionId) {
        String sid = sessionId == null || sessionId.isEmpty() ? newSession() : sessionId;
        return new Feed(sid, "", true, "", "", false, "", 0, false, "", true, 0, "", 0);
    }

    public static Feed beginCategory(String sessionId, String sortId) {
        String sid = sessionId == null || sessionId.isEmpty() ? newSession() : sessionId;
        String id = sortId == null ? "" : sortId;
        if (id.isEmpty()) return begin(sid);
        return new Feed(sid, "", false, id, queryForSort(id), false, "", 0, true, "", true, 0, "", 0);
    }

    public static Feed beginSearch(String sessionId, String query) {
        String sid = sessionId == null || sessionId.isEmpty() ? newSession() : sessionId;
        String q = query == null ? "" : query.trim();
        if (q.isEmpty()) return begin(sid);
        return new Feed(sid, "", false, "", q, true, "", 0, false, "", true, 0, "", 0);
    }

    public static String nextUrl(Feed f) {
        if (f == null || !f.open) return "";
        if (f.sortsOpen) return exploreUrl(f.sessionId, f.sortsToken);
        if (f.contentOpen) return contentUrl(f.sessionId, f.sortId, f.contentToken);
        String q = f.query.isEmpty()
                ? SEARCH_SEEDS[Math.max(0, Math.min(f.seed, SEARCH_SEEDS.length - 1))]
                : f.query;
        return searchUrl(f.sessionId, q, f.searchToken);
    }

    public static final class Step {
        public final Feed feed;
        public final Page page;
        public final int http;
        public Step(Feed feed, Page page, int http) {
            this.feed = feed;
            this.page = page != null ? page : new Page(new ArrayList<Game>(), "");
            this.http = http;
        }
    }

    public static final class Reply {
        public final int code;
        public final String body;
        public final long retryAfterMs;
        public Reply(int code, String body, long retryAfterMs) {
            this.code = code;
            this.body = body == null ? "" : body;
            this.retryAfterMs = retryAfterMs;
        }
    }

    /** Apply one HTTP result. 429 and network errors keep the same cursor so the next try repeats it. */
    public static Step interpret(Feed feed, int http, String body, long retryAfterMs) {
        if (feed == null) feed = begin(newSession());
        Page empty = new Page(new ArrayList<Game>(), "");
        if (!feed.open) return new Step(feed, empty, http);
        if (http == 429 || http == 503) {
            int wait = retryAfterMs > 0 ? (int) Math.min(30_000L, retryAfterMs) : growWait(feed.waitMs);
            return new Step(feed.waiting(wait, "Roblox is busy. Your games are still here."), empty, http);
        }
        if (http == 0 || http >= 500) {
            return new Step(feed.waiting(Math.max(2500, feed.waitMs), "Couldn't load more games. Scroll to try again."), empty, http);
        }
        if (http != 200 || body == null || body.isEmpty()) {
            return new Step(advancePast(feed).waiting(800, ""), empty, http);
        }
        Page page = parsePage(body);
        return new Step(consume(feed, page), page, 200);
    }

    public static Step fetch(Feed feed) {
        if (feed == null || !feed.open) return interpret(feed, 0, "", 0);
        Reply r = httpGet(nextUrl(feed));
        return interpret(feed, r.code, r.body, r.retryAfterMs);
    }

    static int growWait(int prev) {
        int base = prev <= 0 ? 2000 : prev * 2;
        if (base < 2000) base = 2000;
        if (base > 30_000) base = 30_000;
        return base;
    }

    static String phaseToken(Feed f) {
        if (f.sortsOpen) return f.sortsToken;
        if (f.contentOpen) return f.contentToken;
        return f.searchToken;
    }

    static Feed consume(Feed f, Page page) {
        String token = page == null || page.nextToken == null ? "" : page.nextToken;
        boolean any = page != null && page.games != null && !page.games.isEmpty();
        int streak = any ? 0 : f.emptyStreak + 1;
        boolean stuck = !token.isEmpty() && token.equals(phaseToken(f));
        boolean end = token.isEmpty() || stuck || streak >= 2;
        if (!end) {
            if (f.sortsOpen) return f.with(token, true, f.searchToken, f.seed, false, "", true, PAGE_WAIT_MS, "", streak);
            if (f.contentOpen) return f.with("", false, f.searchToken, f.seed, true, token, true, PAGE_WAIT_MS, "", streak);
            return f.with("", false, token, f.seed, false, "", true, PAGE_WAIT_MS, "", streak);
        }
        return advancePast(f);
    }

    static Feed advancePast(Feed f) {
        if (f.userSearch) return f.closed();
        if (f.sortsOpen) return f.toSeeds();
        if (f.contentOpen) {
            if (!f.query.isEmpty()) return f.toQuerySearch();
            if (f.sortId.isEmpty()) return f.toSeeds();
            return f.closed();
        }
        if (f.query.isEmpty() && f.seed + 1 < SEARCH_SEEDS.length) return f.nextSeed();
        return f.closed();
    }

    public static Reply httpGet(String url) {
        if (url == null || url.isEmpty()) return new Reply(0, "", 0);
        java.net.HttpURLConnection c = null;
        try {
            c = (java.net.HttpURLConnection) new java.net.URL(url).openConnection();
            c.setConnectTimeout(8000);
            c.setReadTimeout(12000);
            c.setInstanceFollowRedirects(true);
            c.setRequestProperty("User-Agent", StoreArt.UA);
            c.setRequestProperty("Accept", "application/json");
            int code = c.getResponseCode();
            long retry = retryAfterMs(c.getHeaderField("Retry-After"));
            java.io.InputStream in = code >= 400 ? c.getErrorStream() : c.getInputStream();
            return new Reply(code, readLimited(in, 2_000_000), retry);
        } catch (Exception e) {
            return new Reply(0, "", 0);
        } finally {
            if (c != null) c.disconnect();
        }
    }

    static long retryAfterMs(String header) {
        if (header == null) return 0;
        try {
            long sec = Long.parseLong(header.trim());
            if (sec < 0) return 0;
            if (sec > 60) sec = 60;
            return sec * 1000L;
        } catch (NumberFormatException e) { return 0; }
    }

    static String readLimited(java.io.InputStream in, int max) throws java.io.IOException {
        if (in == null) return "";
        try (java.io.InputStream raw = in) {
            java.io.ByteArrayOutputStream o = new java.io.ByteArrayOutputStream();
            byte[] b = new byte[8192];
            int n;
            while ((n = raw.read(b)) > 0) {
                o.write(b, 0, n);
                if (o.size() > max) throw new java.io.IOException("too big");
            }
            return o.toString("UTF-8");
        }
    }

    static String enc(String s) {
        try { return java.net.URLEncoder.encode(s, "UTF-8"); }
        catch (Exception e) { return s; }
    }

    public static List<Catalog.Item> fallback() {
        List<Catalog.Item> out = new ArrayList<>();
        for (Catalog.Item i : Catalog.ROBLOX_ITEMS) out.add(i);
        return out;
    }

    /** Parse a get-sorts (or games-only) JSON body. Sponsored rows and paid-access sorts are skipped. */
    public static Page parsePage(String json) {
        if (json == null || json.isEmpty()) return new Page(new ArrayList<Game>(), "");
        Object root = Json.read(json);
        if (!(root instanceof Map)) return new Page(new ArrayList<Game>(), "");
        Map<?, ?> data = (Map<?, ?>) root;
        String token = str(data.get("nextSortsPageToken"));
        if (token.isEmpty()) token = str(data.get("nextPageToken"));
        List<Game> out = new ArrayList<>();
        java.util.Set<String> seen = new java.util.HashSet<>();
        Object results = data.get("searchResults");
        if (results instanceof List) {
            String searchToken = str(data.get("nextPageToken"));
            for (Object g : (List<?>) results) {
                if (!(g instanceof Map)) continue;
                Map<?, ?> group = (Map<?, ?>) g;
                String kind = str(group.get("contentGroupType"));
                if (!kind.isEmpty() && !kind.equalsIgnoreCase("Game") && !kind.equalsIgnoreCase("Games")) continue;
                Object contents = group.get("contents");
                if (contents == null) contents = group.get("games");
                addGames(out, seen, contents);
            }
            return new Page(out, searchToken);
        }
        Object sorts = data.get("sorts");
        if (sorts instanceof List) {
            for (Object s : (List<?>) sorts) {
                if (!(s instanceof Map)) continue;
                Map<?, ?> sort = (Map<?, ?>) s;
                String type = str(sort.get("contentType"));
                if (!type.isEmpty() && !type.equals("Games") && !type.equals("Game")) continue;
                String sortId = str(sort.get("sortId")).toLowerCase(java.util.Locale.ROOT);
                if (sortId.contains("paid-access") || sortId.contains("paidaccess")) continue;
                Object games = sort.get("games");
                if (!(games instanceof List)) games = sort.get("content");
                addGames(out, seen, games);
            }
        } else if (data.get("games") instanceof List) {
            addGames(out, seen, data.get("games"));
        }
        return new Page(out, token);
    }

    static void addGames(List<Game> out, java.util.Set<String> seen, Object games) {
        if (!(games instanceof List)) return;
        for (Object g : (List<?>) games) {
            if (!(g instanceof Map)) continue;
            Map<?, ?> game = (Map<?, ?>) g;
            if (truthy(game.get("isSponsored"))) continue;
            if (truthy(game.get("isPaidAccess")) || truthy(game.get("paidAccess"))) continue;
            Object price = game.get("price");
            if (price instanceof Number && ((Number) price).doubleValue() > 0) continue;
            String place = digits(str(first(game, "rootPlaceId", "placeId", "rootPlaceID")));
            if (place.isEmpty() || !seen.add(place)) continue;
            String title = str(first(game, "name", "title")).trim();
            if (title.isEmpty()) continue;
            String uni = digits(str(first(game, "universeId", "universeID", "id")));
            String mat = str(first(game, "contentMaturity", "content_maturity"));
            String rec = str(first(game, "ageRecommendationDisplayName", "ageRecommendation", "displayNameWithHeaderShort"));
            int minAge = intOr(first(game, "minimumAge", "minimum_age"), -1);
            out.add(new Game(title, place, uni, mat, rec, minAge));
        }
    }

    static int intOr(Object v, int fallback) {
        if (v == null) return fallback;
        if (v instanceof Number) return ((Number) v).intValue();
        try { return Integer.parseInt(str(v).trim()); } catch (Exception e) { return fallback; }
    }

    public static List<Catalog.Item> merge(List<Catalog.Item> have, List<Catalog.Item> more) {
        List<Catalog.Item> out = new ArrayList<>();
        java.util.Set<String> seen = new java.util.HashSet<>();
        if (have != null) {
            for (Catalog.Item i : have) {
                String id = Catalog.robloxPlaceId(i);
                if (id == null || !seen.add(id)) continue;
                out.add(i);
            }
        }
        if (more != null) {
            for (Catalog.Item i : more) {
                String id = Catalog.robloxPlaceId(i);
                if (id == null || !seen.add(id)) continue;
                out.add(i);
            }
        }
        return out;
    }

    public static Page fetchPage(String sessionId, String pageToken) {
        return fetchPage(sessionId, pageToken, false);
    }

    public static Page fetchPage(String sessionId, String pageToken, boolean lookupRatings) {
        try {
            String body = StoreArt.get(exploreUrl(sessionId, pageToken), 2_000_000);
            Page page = parsePage(body);
            if (lookupRatings) page = fillRatings(page);
            return page;
        } catch (Exception e) {
            return new Page(new ArrayList<Game>(), "");
        }
    }

    /** If the explore page had no ratings, look each universe up on the public guidelines API. */
    public static Page fillRatings(Page page) {
        if (page == null || page.games.isEmpty() || hasUsableRatings(page.games)) return page;
        List<Game> out = new ArrayList<>();
        int tried = 0, ok = 0;
        for (Game g : page.games) {
            if (band(g) != Band.UNKNOWN || g.universeId.isEmpty() || tried >= 30) { out.add(g); continue; }
            tried++;
            try {
                String body = postJson(GUIDELINES, "{\"universeId\":" + g.universeId + "}", 200_000);
                Game rated = applyGuidelines(g, body);
                if (band(rated) != Band.UNKNOWN) ok++;
                out.add(rated);
            } catch (Exception e) { out.add(g); }
        }
        if (ok == 0) return page; // leave unchanged so the caller can fall back to the official list
        return new Page(out, page.nextToken);
    }

    public static Game applyGuidelines(Game g, String json) {
        if (g == null || json == null || json.isEmpty()) return g;
        Object root = Json.read(json);
        if (!(root instanceof Map)) return g;
        Map<?, ?> rec = mapPath((Map<?, ?>) root, "ageRecommendationDetails", "summary", "ageRecommendation");
        if (rec == null) rec = mapPath((Map<?, ?>) root, "ageRecommendationDetails", "ageRecommendation");
        if (rec == null) return g;
        String mat = str(first(rec, "contentMaturity", "content_maturity"));
        String name = str(first(rec, "displayNameWithHeaderShort", "displayName", "ageRecommendationDisplayName"));
        int minAge = intOr(first(rec, "minimumAge", "minimum_age"), -1);
        if (mat.isEmpty() && name.isEmpty() && minAge < 0) return g;
        return g.withRating(mat, name, minAge);
    }

    static Map<?, ?> mapPath(Map<?, ?> m, String... keys) {
        Object cur = m;
        for (String k : keys) {
            if (!(cur instanceof Map)) return null;
            cur = ((Map<?, ?>) cur).get(k);
        }
        return cur instanceof Map ? (Map<?, ?>) cur : null;
    }

    static String postJson(String url, String body, long max) throws Exception {
        java.net.HttpURLConnection c = (java.net.HttpURLConnection) new java.net.URL(url).openConnection();
        c.setConnectTimeout(8000); c.setReadTimeout(12000);
        c.setRequestMethod("POST");
        c.setDoOutput(true);
        c.setRequestProperty("User-Agent", StoreArt.UA);
        c.setRequestProperty("Accept", "application/json");
        c.setRequestProperty("Content-Type", "application/json");
        byte[] raw = body.getBytes(StandardCharsets.UTF_8);
        c.setRequestProperty("Content-Length", Integer.toString(raw.length));
        try {
            try (java.io.OutputStream os = c.getOutputStream()) { os.write(raw); }
            int code = c.getResponseCode();
            java.io.InputStream in = code >= 400 ? c.getErrorStream() : c.getInputStream();
            if (code != 200 || in == null) throw new java.io.IOException("HTTP " + code);
            java.io.ByteArrayOutputStream o = new java.io.ByteArrayOutputStream();
            byte[] b = new byte[4096]; int n; long t = 0;
            while ((n = in.read(b)) > 0) { o.write(b, 0, n); t += n; if (t > max) throw new java.io.IOException("too big"); }
            return o.toString("UTF-8");
        } finally { c.disconnect(); }
    }

    public static List<Catalog.Item> loadCache(File file) {
        if (file == null || !file.isFile()) return new ArrayList<>();
        try {
            byte[] raw = java.nio.file.Files.readAllBytes(file.toPath());
            if (raw.length < 8 || raw.length > 2_000_000) return new ArrayList<>();
            Object root = Json.read(new String(raw, StandardCharsets.UTF_8));
            if (!(root instanceof Map)) return new ArrayList<>();
            Object items = ((Map<?, ?>) root).get("items");
            if (!(items instanceof List)) return new ArrayList<>();
            return itemsOf(gamesFromCache(items));
        } catch (Exception e) { return new ArrayList<>(); }
    }

    public static List<Game> loadGames(File file) {
        if (file == null || !file.isFile()) return new ArrayList<>();
        try {
            byte[] raw = java.nio.file.Files.readAllBytes(file.toPath());
            if (raw.length < 8 || raw.length > 2_000_000) return new ArrayList<>();
            Object root = Json.read(new String(raw, StandardCharsets.UTF_8));
            if (!(root instanceof Map)) return new ArrayList<>();
            Object items = ((Map<?, ?>) root).get("items");
            if (!(items instanceof List)) return new ArrayList<>();
            return gamesFromCache(items);
        } catch (Exception e) { return new ArrayList<>(); }
    }

    static List<Game> gamesFromCache(Object items) {
        List<Game> out = new ArrayList<>();
        if (!(items instanceof List)) return out;
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (Object it : (List<?>) items) {
            if (!(it instanceof Map)) continue;
            Map<?, ?> m = (Map<?, ?>) it;
            String place = digits(str(first(m, "placeId", "place_id", "id")));
            String title = str(first(m, "title", "name")).trim();
            if (place.isEmpty() || title.isEmpty() || !seen.add(place)) continue;
            String uni = digits(str(first(m, "universeId", "universe_id")));
            String mat = str(first(m, "contentMaturity", "content_maturity"));
            String rec = str(first(m, "ageRecommendation", "ageRecommendationDisplayName"));
            int minAge = intOr(first(m, "minimumAge", "minimum_age"), -1);
            out.add(new Game(title, place, uni, mat, rec, minAge));
        }
        return out;
    }

    public static boolean saveCache(File file, List<Catalog.Item> items) {
        List<Game> games = new ArrayList<>();
        if (items != null) {
            for (Catalog.Item it : items) {
                String place = Catalog.robloxPlaceId(it);
                if (place == null) continue;
                games.add(new Game(it.label, place, "", "", "", -1));
            }
        }
        return saveGames(file, games);
    }

    public static boolean saveGames(File file, List<Game> games) {
        if (file == null || games == null) return false;
        try {
            File parent = file.getParentFile();
            if (parent != null) parent.mkdirs();
            StringBuilder sb = new StringBuilder(256);
            sb.append("{\"items\":[");
            boolean first = true;
            for (Game g : games) {
                if (g == null || g.placeId == null || g.placeId.isEmpty()) continue;
                if (!first) sb.append(',');
                first = false;
                sb.append("{\"title\":").append(Json.quote(g.title))
                  .append(",\"placeId\":").append(Json.quote(g.placeId));
                if (!g.universeId.isEmpty()) sb.append(",\"universeId\":").append(Json.quote(g.universeId));
                if (!g.contentMaturity.isEmpty()) sb.append(",\"contentMaturity\":").append(Json.quote(g.contentMaturity));
                if (!g.ageRecommendation.isEmpty()) sb.append(",\"ageRecommendation\":").append(Json.quote(g.ageRecommendation));
                if (g.minimumAge >= 0) sb.append(",\"minimumAge\":").append(g.minimumAge);
                sb.append('}');
            }
            sb.append("]}");
            File tmp = new File(file.getPath() + ".part");
            try (OutputStreamWriter w = new OutputStreamWriter(new FileOutputStream(tmp), StandardCharsets.UTF_8)) {
                w.write(sb.toString());
            }
            if (file.exists() && !file.delete()) { tmp.delete(); return false; }
            return tmp.renameTo(file);
        } catch (Exception e) { return false; }
    }

    static Object first(Map<?, ?> m, String... keys) {
        for (String k : keys) {
            if (m.containsKey(k) && m.get(k) != null) return m.get(k);
        }
        return null;
    }
    static String str(Object v) { return v == null ? "" : String.valueOf(v); }
    static String digits(String s) {
        if (s == null) return "";
        StringBuilder b = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') b.append(c);
        }
        return b.toString();
    }
    static boolean truthy(Object v) {
        if (v instanceof Boolean) return (Boolean) v;
        return "true".equalsIgnoreCase(str(v));
    }

    /** Tiny JSON reader (objects, arrays, strings, numbers, booleans, null). */
    static final class Json {
        static Object read(String s) { return new P(s).parse(); }
        static String quote(String s) {
            if (s == null) return "\"\"";
            StringBuilder b = new StringBuilder(s.length() + 2);
            b.append('"');
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                if (c == '"' || c == '\\') b.append('\\').append(c);
                else if (c == '\n') b.append("\\n");
                else if (c == '\r') b.append("\\r");
                else if (c == '\t') b.append("\\t");
                else if (c < 32) b.append(String.format("\\u%04x", (int) c));
                else b.append(c);
            }
            return b.append('"').toString();
        }
        static final class P {
            final String s; int i, n;
            P(String s) { this.s = s == null ? "" : s; this.n = this.s.length(); }
            Object parse() { Object v = val(); skip(); return v; }
            Object val() {
                skip();
                if (i >= n) return null;
                char c = s.charAt(i);
                if (c == '{') return obj();
                if (c == '[') return arr();
                if (c == '"') return str();
                if (c == 't' && n - i >= 4 && s.startsWith("true", i)) { i += 4; return Boolean.TRUE; }
                if (c == 'f' && n - i >= 5 && s.startsWith("false", i)) { i += 5; return Boolean.FALSE; }
                if (c == 'n' && n - i >= 4 && s.startsWith("null", i)) { i += 4; return null; }
                return num();
            }
            Map<String, Object> obj() {
                Map<String, Object> m = new LinkedHashMap<>();
                i++;
                while (i < n) {
                    skip();
                    if (i < n && s.charAt(i) == '}') { i++; break; }
                    String k = str();
                    skip();
                    if (i < n && s.charAt(i) == ':') i++;
                    m.put(k, val());
                }
                return m;
            }
            List<Object> arr() {
                List<Object> a = new ArrayList<>();
                i++;
                while (i < n) {
                    skip();
                    if (i < n && s.charAt(i) == ']') { i++; break; }
                    a.add(val());
                }
                return a;
            }
            String str() {
                if (i < n && s.charAt(i) == '"') i++;
                StringBuilder b = new StringBuilder();
                while (i < n) {
                    char c = s.charAt(i++);
                    if (c == '"') break;
                    if (c == '\\' && i < n) {
                        char e = s.charAt(i++);
                        if (e == 'u' && i + 4 <= n) {
                            try { b.append((char) Integer.parseInt(s.substring(i, i + 4), 16)); }
                            catch (NumberFormatException ignored) { }
                            i += 4;
                        } else if (e == 'n') b.append('\n');
                        else if (e == 'r') b.append('\r');
                        else if (e == 't') b.append('\t');
                        else b.append(e);
                    } else b.append(c);
                }
                return b.toString();
            }
            Object num() {
                int start = i;
                if (i < n && (s.charAt(i) == '-' || s.charAt(i) == '+')) i++;
                while (i < n) {
                    char c = s.charAt(i);
                    if ((c >= '0' && c <= '9') || c == '.' || c == 'e' || c == 'E' || c == '+' || c == '-') i++;
                    else break;
                }
                String t = s.substring(start, i);
                try {
                    if (t.indexOf('.') >= 0 || t.indexOf('e') >= 0 || t.indexOf('E') >= 0) return Double.valueOf(t);
                    long v = Long.parseLong(t);
                    if (v >= Integer.MIN_VALUE && v <= Integer.MAX_VALUE) return Integer.valueOf((int) v);
                    return Long.valueOf(v);
                } catch (NumberFormatException e) { return t; }
            }
            void skip() {
                while (i < n) {
                    char c = s.charAt(i);
                    if (c == ' ' || c == '\n' || c == '\r' || c == '\t' || c == ',') i++;
                    else break;
                }
            }
        }
    }
}
