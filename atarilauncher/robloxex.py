"""Popular Roblox experiences: official place IDs and public thumbnail URLs.

Place IDs were checked against https://www.roblox.com/games/<id>/ on 10 Nov 2026.
Covers are fetched at runtime from Roblox's public thumbnail API and cached on the device.
Nothing official is bundled. Roblox needs its own account and parental controls.
On Linux, Roblox runs via Sober or cloud only.
"""
from __future__ import annotations

import json
import re
from dataclasses import dataclass
from pathlib import Path

from . import covers, paths

THUMB_API = ("https://thumbnails.roblox.com/v1/places/gameicons"
             "?placeIds={id}&returnPolicy=PlaceHolder&size=512x512&format=Png&isCircular=false")
GAME_URL = "https://www.roblox.com/games/{id}/"
DEEP_LINK = "roblox://placeId={id}"
# Only these hosts are accepted for cached pictures.
THUMB_HOSTS = ("tr.rbxcdn.com", "thumbnails.roblox.com")

NOTE = "Needs a Roblox account and parental controls. On Linux, Roblox runs via Sober or cloud only."


@dataclass(frozen=True)
class Experience:
    id: str            # stable CodeAque id
    title: str
    place_id: int      # official Roblox place id


# Verified via the official /games/<placeId>/ page title and canonical URL (Nov 2026).
EXPERIENCES: list[Experience] = [
    Experience("rbxbrook", "Brookhaven", 4924922222),
    Experience("rbxadopt", "Adopt Me!", 920587237),
    Experience("rbxbloxfruits", "Blox Fruits", 2753915549),
    Experience("rbxgarden", "Grow a Garden", 126884695634066),
    Experience("rbxmm2", "Murder Mystery 2", 142823291),
    Experience("rbxtower", "Tower of Hell", 1962086868),
    Experience("rbxnds", "Natural Disaster Survival", 189707),
    Experience("rbxpiggy", "Piggy", 4623386862),
    Experience("rbxdoors", "Doors", 6516141723),
    Experience("rbxjail", "Jailbreak", 606849621),
    Experience("rbxarsenal", "Arsenal", 286090429),
    Experience("rbxbee", "Bee Swarm Simulator", 1537690962),
]
BY_PLACE = {e.place_id: e for e in EXPERIENCES}
BY_ID = {e.id: e for e in EXPERIENCES}


def game_url(place_id: int | str) -> str:
    return GAME_URL.format(id="".join(c for c in str(place_id) if c.isdigit()))


def deep_link(place_id: int | str) -> str:
    return DEEP_LINK.format(id="".join(c for c in str(place_id) if c.isdigit()))


def cache_path(place_id: int | str, root: Path | None = None) -> Path:
    return (root or (paths.data_dir() / "icons")) / f"roblox-{place_id}.png"


def parse_thumb_url(body: bytes | str) -> str:
    """Pick the official thumbnail URL from the public API JSON, or ''."""
    try:
        data = json.loads(body if isinstance(body, str) else body.decode("utf-8", "replace"))
    except (ValueError, UnicodeDecodeError):
        return ""
    rows = data.get("data") if isinstance(data, dict) else None
    if not isinstance(rows, list) or not rows:
        return ""
    url = str(rows[0].get("imageUrl") or "")
    return url if _allowed(url) else ""


def _allowed(url: str) -> bool:
    if not url.startswith("https://"):
        return False
    host = re.sub(r"^https://", "", url).split("/", 1)[0].lower()
    return host in THUMB_HOSTS or host.endswith(".rbxcdn.com")


def find_cached(place_id: int | str, root: Path | None = None) -> str:
    p = cache_path(place_id, root)
    return str(p) if p.is_file() else ""


# --- live discovery -------------------------------------------------------
# Explore home is a few pages of sorts. After that cursor ends, omni-search
# page tokens keep the row going. Category chips use get-sort-content, then
# that topic's search. No login and no API keys.

EXPLORE_SORTS = "https://apis.roblox.com/explore-api/v1/get-sorts"
EXPLORE_CONTENT = "https://apis.roblox.com/explore-api/v1/get-sort-content"
OMNI_SEARCH = "https://apis.roblox.com/search-api/omni-search"
CACHE_NAME = "roblox-discover.json"
PAGE_WAIT_S = 0.28
SEARCH_SEEDS = (
    "a", "e", "i", "o", "s", "m", "t", "c", "b", "r",
    "obby", "simulator", "tycoon", "roleplay", "racing", "adventure", "puzzle", "survival",
)
# id, label, continuation query. Empty id is the whole feed.
CHIPS = (
    ("", "All", ""),
    ("top-trending", "Trending", "game"),
    ("top-playing-now", "Popular", "game"),
    ("up-and-coming", "New", "new"),
    ("fun-with-friends", "Friends", "friends"),
    ("trending-in-adventure", "Adventure", "adventure"),
    ("trending-in-obby-and-platformer", "Obby", "obby"),
    ("trending-in-rpg", "RPG", "rpg"),
    ("trending-in-shooter", "Shooter", "shooter"),
    ("trending-in-sports-and-racing", "Racing", "racing"),
    ("trending-in-puzzle", "Puzzle", "puzzle"),
    ("trending-in-survival", "Survival", "survival"),
    ("learning-and-explore", "Learning", "learning"),
)


@dataclass(frozen=True)
class Game:
    title: str
    place_id: str
    universe_id: str = ""
    content_maturity: str = ""
    age_recommendation: str = ""
    minimum_age: int = -1


@dataclass(frozen=True)
class Feed:
    session_id: str
    sorts_token: str = ""
    sorts_open: bool = True
    sort_id: str = ""
    query: str = ""
    user_search: bool = False
    search_token: str = ""
    seed: int = 0
    content_open: bool = False
    content_token: str = ""
    open: bool = True
    wait_s: float = 0.0
    note: str = ""
    empty_streak: int = 0

    def has_more(self) -> bool:
        return self.open


@dataclass(frozen=True)
class Step:
    feed: Feed
    games: tuple
    token: str
    http: int


def _sid() -> str:
    import uuid
    return str(uuid.uuid4())


def _enc(s: str) -> str:
    from urllib.parse import quote
    return quote(s or "", safe="")


def begin(session_id: str = "") -> Feed:
    return Feed(session_id or _sid())


def begin_category(session_id: str, sort_id: str) -> Feed:
    sid = session_id or _sid()
    sort_id = sort_id or ""
    if not sort_id:
        return begin(sid)
    return Feed(sid, sorts_open=False, sort_id=sort_id, query=_query_for(sort_id), content_open=True)


def begin_search(session_id: str, query: str) -> Feed:
    sid = session_id or _sid()
    q = (query or "").strip()
    if not q:
        return begin(sid)
    return Feed(sid, sorts_open=False, query=q, user_search=True)


def _query_for(sort_id: str) -> str:
    for cid, _label, query in CHIPS:
        if cid == sort_id:
            return query
    return ""


def next_url(feed: Feed) -> str:
    if feed is None or not feed.open:
        return ""
    if feed.sorts_open:
        url = EXPLORE_SORTS + "?sessionId=" + _enc(feed.session_id)
        if feed.sorts_token:
            url += "&sortsPageToken=" + _enc(feed.sorts_token)
        return url
    if feed.content_open:
        url = EXPLORE_CONTENT + "?sessionId=" + _enc(feed.session_id) + "&sortId=" + _enc(feed.sort_id)
        if feed.content_token:
            url += "&pageToken=" + _enc(feed.content_token)
        return url
    q = feed.query or SEARCH_SEEDS[max(0, min(feed.seed, len(SEARCH_SEEDS) - 1))]
    url = OMNI_SEARCH + "?searchQuery=" + _enc(q) + "&sessionId=" + _enc(feed.session_id) + "&pageType=Game"
    if feed.search_token:
        url += "&pageToken=" + _enc(feed.search_token)
    return url


def _norm(s) -> str:
    return ("" if s is None else str(s)).strip().lower()


def band(maturity: str = "", rec: str = "", min_age: int = -1) -> str:
    m, r = _norm(maturity), _norm(rec)
    try:
        age = int(min_age)
    except (TypeError, ValueError):
        age = -1
    if "restricted" in m or "mature" in m or "17" in m or "17+" in r or "18+" in r or "restricted" in r or age >= 17:
        return "adult"
    if m == "minimal" or "minimal" in r or "all ages" in r or "everyone" in r:
        return "minimal"
    if m == "mild" or "mild" in r:
        return "mild"
    if m in ("moderate", "medium") or "moderate" in r or "12+" in r or "13+" in r or (12 <= age < 17):
        return "teen"
    return "unknown"


def band_of(g: Game) -> str:
    return band(g.content_maturity, g.age_recommendation, g.minimum_age)


def allowed(profile: str, g: Game) -> bool:
    b = band_of(g)
    if profile in (None, "", "all"):
        return True
    if profile == "kids":
        return b == "minimal"
    if profile == "kids12":
        return b in ("minimal", "mild", "teen")
    return False


def keep(games, profile: str = "all") -> list:
    out, seen = [], set()
    for g in games or []:
        if g is None or not g.place_id or g.place_id in seen:
            continue
        if profile not in (None, "", "all") and not allowed(profile, g):
            continue
        seen.add(g.place_id)
        out.append(g)
    return out


def merge(have, more) -> list:
    return keep(list(have or []) + list(more or []), "all")


def _digits(v) -> str:
    return "".join(c for c in str(v or "") if c.isdigit())


def _truthy(v) -> bool:
    return v is True or (isinstance(v, str) and v.lower() == "true")


def _game_from(obj: dict) -> Game | None:
    if not isinstance(obj, dict) or _truthy(obj.get("isSponsored")):
        return None
    if _truthy(obj.get("isPaidAccess")) or _truthy(obj.get("paidAccess")):
        return None
    price = obj.get("price")
    if isinstance(price, (int, float)) and price > 0:
        return None
    place = _digits(obj.get("rootPlaceId") or obj.get("placeId") or obj.get("rootPlaceID"))
    title = str(obj.get("name") or obj.get("title") or "").strip()
    if not place or not title:
        return None
    uni = _digits(obj.get("universeId") or obj.get("universeID") or "")
    mat = str(obj.get("contentMaturity") or obj.get("content_maturity") or "")
    rec = str(obj.get("ageRecommendationDisplayName") or obj.get("ageRecommendation") or obj.get("displayNameWithHeaderShort") or "")
    raw_age = obj.get("minimumAge", obj.get("minimum_age", -1))
    try:
        age = int(raw_age)
    except (TypeError, ValueError):
        age = -1
    return Game(title, place, uni, mat, rec, age)


def _add(out: list, seen: set, rows) -> None:
    if not isinstance(rows, list):
        return
    for row in rows:
        g = _game_from(row) if isinstance(row, dict) else None
        if g is None or g.place_id in seen:
            continue
        seen.add(g.place_id)
        out.append(g)


def parse_page(body: str | bytes | None) -> tuple:
    """Return (games, next_token) from explore sorts, sort content, or omni-search."""
    if not body:
        return [], ""
    try:
        data = json.loads(body if isinstance(body, str) else body.decode("utf-8", "replace"))
    except (ValueError, UnicodeDecodeError):
        return [], ""
    if not isinstance(data, dict):
        return [], ""
    token = str(data.get("nextSortsPageToken") or data.get("nextPageToken") or "")
    out, seen = [], set()
    results = data.get("searchResults")
    if isinstance(results, list):
        token = str(data.get("nextPageToken") or "")
        for group in results:
            if not isinstance(group, dict):
                continue
            kind = str(group.get("contentGroupType") or "")
            if kind and kind.lower() not in ("game", "games"):
                continue
            _add(out, seen, group.get("contents") if group.get("contents") is not None else group.get("games"))
        return out, token
    sorts = data.get("sorts")
    if isinstance(sorts, list):
        for sort in sorts:
            if not isinstance(sort, dict):
                continue
            kind = str(sort.get("contentType") or "")
            if kind and kind not in ("Games", "Game"):
                continue
            sid = str(sort.get("sortId") or "").lower()
            if "paid-access" in sid or "paidaccess" in sid:
                continue
            rows = sort.get("games")
            if not isinstance(rows, list):
                rows = sort.get("content")
            _add(out, seen, rows)
    elif isinstance(data.get("games"), list):
        _add(out, seen, data.get("games"))
    return out, token


def _phase_token(feed: Feed) -> str:
    if feed.sorts_open:
        return feed.sorts_token
    if feed.content_open:
        return feed.content_token
    return feed.search_token


def _advance_past(feed: Feed) -> Feed:
    if feed.user_search:
        return Feed(feed.session_id, open=False, query=feed.query, user_search=True, sort_id=feed.sort_id)
    if feed.sorts_open:
        return Feed(feed.session_id, sorts_open=False, open=True, wait_s=PAGE_WAIT_S)
    if feed.content_open:
        if feed.query:
            return Feed(feed.session_id, sorts_open=False, sort_id=feed.sort_id, query=feed.query, open=True, wait_s=PAGE_WAIT_S)
        if not feed.sort_id:
            return Feed(feed.session_id, sorts_open=False, open=True, wait_s=PAGE_WAIT_S)
        return Feed(feed.session_id, open=False, sort_id=feed.sort_id, query=feed.query)
    if not feed.query and feed.seed + 1 < len(SEARCH_SEEDS):
        return Feed(feed.session_id, sorts_open=False, seed=feed.seed + 1, open=True, wait_s=PAGE_WAIT_S)
    return Feed(feed.session_id, open=False, query=feed.query, user_search=feed.user_search, sort_id=feed.sort_id, seed=feed.seed)


def interpret(feed: Feed, http: int, body: str | None, retry_after_s: float = 0) -> Step:
    if feed is None:
        feed = begin()
    if not feed.open:
        return Step(feed, (), "", http)
    if http in (429, 503):
        wait = retry_after_s if retry_after_s > 0 else min(30.0, max(2.0, (feed.wait_s or 2.0) * 2))
        return Step(Feed(**{**feed.__dict__, "wait_s": wait, "note": "Roblox is busy. Your games are still here."}), (), "", http)
    if http == 0 or http >= 500:
        return Step(Feed(**{**feed.__dict__, "wait_s": max(2.5, feed.wait_s), "note": "Couldn't load more games. Scroll to try again."}), (), "", http)
    if http != 200 or not body:
        nxt = _advance_past(feed)
        return Step(Feed(**{**nxt.__dict__, "wait_s": 0.8, "note": ""}), (), "", http)
    games, token = parse_page(body)
    streak = 0 if games else feed.empty_streak + 1
    stuck = bool(token) and token == _phase_token(feed)
    end = (not token) or stuck or streak >= 2
    if not end:
        if feed.sorts_open:
            nxt = Feed(feed.session_id, sorts_token=token, sorts_open=True, sort_id=feed.sort_id, query=feed.query,
                       user_search=feed.user_search, seed=feed.seed, open=True, wait_s=PAGE_WAIT_S, empty_streak=streak)
        elif feed.content_open:
            nxt = Feed(feed.session_id, sorts_open=False, sort_id=feed.sort_id, query=feed.query, user_search=feed.user_search,
                       seed=feed.seed, content_open=True, content_token=token, open=True, wait_s=PAGE_WAIT_S, empty_streak=streak)
        else:
            nxt = Feed(feed.session_id, sorts_open=False, sort_id=feed.sort_id, query=feed.query, user_search=feed.user_search,
                       search_token=token, seed=feed.seed, open=True, wait_s=PAGE_WAIT_S, empty_streak=streak)
        return Step(nxt, tuple(games), token, 200)
    return Step(_advance_past(feed), tuple(games), token, 200)


def _retry_after(header: str | None) -> float:
    if not header:
        return 0.0
    try:
        sec = float(header.strip())
    except ValueError:
        return 0.0
    if sec < 0:
        return 0.0
    return min(sec, 60.0)


def http_get(url: str, timeout: float = 12.0) -> tuple:
    """Return (code, body, retry_after_seconds). code 0 is a network failure."""
    if not url:
        return 0, "", 0.0
    import urllib.request
    req = urllib.request.Request(url, headers={
        "User-Agent": "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 Chrome/130.0 Safari/537.36",
        "Accept": "application/json",
    })
    try:
        with urllib.request.urlopen(req, timeout=timeout) as resp:
            return resp.status, resp.read(2_000_000).decode("utf-8", "replace"), _retry_after(resp.headers.get("Retry-After"))
    except Exception as exc:
        code = getattr(exc, "code", 0) or 0
        retry = 0.0
        if hasattr(exc, "headers") and exc.headers is not None:
            retry = _retry_after(exc.headers.get("Retry-After"))
        return int(code or 0), "", retry


def fetch(feed: Feed) -> Step:
    if feed is None or not feed.open:
        return interpret(feed, 0, "", 0)
    code, body, retry = http_get(next_url(feed))
    return interpret(feed, code, body, retry)


def discover_cache_path(root: Path | None = None) -> Path:
    base = root or (paths.data_dir() / "icons")
    return Path(base) / CACHE_NAME


def save_cache(games, root: Path | None = None) -> bool:
    try:
        dest = discover_cache_path(root)
        dest.parent.mkdir(parents=True, exist_ok=True)
        rows = []
        for g in list(games or [])[:160]:
            if g is None or not g.place_id:
                continue
            rows.append({
                "title": g.title, "placeId": g.place_id, "universeId": g.universe_id,
                "contentMaturity": g.content_maturity, "ageRecommendation": g.age_recommendation,
                "minimumAge": g.minimum_age,
            })
        tmp = dest.with_suffix(".part")
        tmp.write_text(json.dumps({"items": rows}), encoding="utf-8")
        tmp.replace(dest)
        return True
    except OSError:
        return False


def load_cache(root: Path | None = None) -> list:
    dest = discover_cache_path(root)
    if not dest.is_file():
        return []
    try:
        raw = dest.read_bytes()
        if len(raw) < 8 or len(raw) > 2_000_000:
            return []
        data = json.loads(raw.decode("utf-8", "replace"))
    except (OSError, ValueError, UnicodeDecodeError):
        return []
    items = data.get("items") if isinstance(data, dict) else None
    out, seen = [], set()
    _add(out, seen, items)
    return out


def fetch_one(place_id: int | str, http: covers.Http | None = None, root: Path | None = None) -> str:
    """Download and cache the official game icon. Returns the file path or ''."""
    pid = "".join(c for c in str(place_id) if c.isdigit())
    if not pid:
        return ""
    dest = cache_path(pid, root)
    if dest.is_file():
        return str(dest)
    http = http or covers.Http()
    meta = http.get(THUMB_API.format(id=pid), max_bytes=200_000)
    url = parse_thumb_url(meta or b"")
    if not url:
        return ""
    data = http.get(url, max_bytes=2_000_000)
    if not data or len(data) < 200:
        return ""
    dest.parent.mkdir(parents=True, exist_ok=True)
    tmp = dest.with_suffix(".part")
    tmp.write_bytes(data)
    tmp.replace(dest)
    return str(dest)
