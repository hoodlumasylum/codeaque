"""Live Roblox cursor: explore sorts, then omni-search pages. No network."""
from pathlib import Path

from atarilauncher import handheld, robloxex

SRC = Path(__file__).resolve().parents[1] / "android/app/src/main/java/com/codeaque/launcher"


def test_feed_walks_explore_then_search_and_keeps_the_cursor_on_errors():
    feed = robloxex.begin("sess")
    assert robloxex.next_url(feed).startswith(robloxex.EXPLORE_SORTS)
    assert "sortsPageToken" not in robloxex.next_url(feed)
    sorts = (
        '{"nextSortsPageToken":"page-2","sorts":[{"contentType":"Games","sortId":"top-trending","games":['
        '{"rootPlaceId":10,"name":"Min","contentMaturity":"minimal","minimumAge":0},'
        '{"rootPlaceId":17,"name":"Adult","contentMaturity":"restricted","minimumAge":17}]}]}'
    )
    step = robloxex.interpret(feed, 200, sorts, 0)
    assert len(step.games) == 2 and step.feed.open and step.feed.sorts_open and step.feed.sorts_token == "page-2"
    done = robloxex.interpret(step.feed, 200, '{"sorts":[{"contentType":"Games","sortId":"x","games":[{"rootPlaceId":11,"name":"Next","contentMaturity":"mild"}]}]}', 0)
    assert not done.feed.sorts_open and done.feed.open and done.feed.seed == 0
    assert "searchQuery=a" in robloxex.next_url(done.feed) and "pageType=Game" in robloxex.next_url(done.feed)
    search = (
        '{"nextPageToken":"s-2","searchResults":['
        '{"contentGroupType":"User","contents":[{"name":"Not a game","rootPlaceId":1}]},'
        '{"contentGroupType":"Game","contents":['
        '{"rootPlaceId":42,"name":"Searched","contentMaturity":"minimal","isSponsored":false},'
        '{"rootPlaceId":43,"name":"Ad","contentMaturity":"minimal","isSponsored":true},'
        '{"rootPlaceId":44,"name":"Paid","contentMaturity":"minimal","isPaidAccess":true},'
        '{"rootPlaceId":45,"name":"Mild","contentMaturity":"mild"}]}]}'
    )
    found = robloxex.interpret(done.feed, 200, search, 0)
    ids = [g.place_id for g in found.games]
    assert ids == ["42", "45"] and found.feed.search_token == "s-2" and found.feed.open
    assert [g.place_id for g in robloxex.keep(found.games, "kids")] == ["42"]
    assert [g.place_id for g in robloxex.keep(found.games, "kids12")] == ["42", "45"]
    busy = robloxex.interpret(found.feed, 429, "", 4)
    assert busy.feed.open and busy.feed.search_token == "s-2" and busy.games == () and "busy" in busy.feed.note.lower()
    offline = robloxex.interpret(busy.feed, 0, "", 0)
    assert offline.feed.open and offline.feed.search_token == "s-2" and "couldn't" in offline.feed.note.lower()


def test_category_and_typed_search_and_cache(tmp_path):
    cat = robloxex.begin_category("sess", "trending-in-obby-and-platformer")
    assert "sortId=trending-in-obby-and-platformer" in robloxex.next_url(cat)
    page = robloxex.interpret(cat, 200, '{"games":[{"rootPlaceId":77,"name":"Obby","contentMaturity":"minimal"}]}', 0)
    assert len(page.games) == 1 and not page.feed.content_open and page.feed.open
    assert "searchQuery=obby" in robloxex.next_url(page.feed)
    typed = robloxex.begin_search("sess", "brookhaven")
    end = robloxex.interpret(typed, 200, '{"searchResults":[{"contentGroupType":"Game","contents":[{"rootPlaceId":4924922222,"name":"Brookhaven","contentMaturity":"minimal"}]}]}', 0)
    assert not end.feed.open and end.games[0].place_id == "4924922222"
    assert robloxex.save_cache(page.games, tmp_path)
    loaded = robloxex.load_cache(tmp_path)
    assert [g.place_id for g in loaded] == ["77"]
    assert [g.place_id for g in robloxex.keep(loaded, "kids")] == ["77"]


def test_kids_search_and_fzone_stay_in_their_lanes():
    discover = (SRC / "RobloxDiscover.java").read_text()
    assert "OMNI_SEARCH" in discover and "beginCategory" in discover and "EXPLORE_CONTENT" in discover
    home = (SRC / "HomeView.java").read_text()
    assert "robloxCategory" in home and "Press A to open this Roblox game" in home
    main = (SRC / "MainActivity.java").read_text()
    refresh = main.split("private void refreshRoblox()", 1)[1].split("private void loadMoreRoblox()", 1)[0]
    assert "RobloxDiscover.newSession()" in refresh and "if (!online())" not in refresh
    assert "roblox" not in (SRC / "FZone.java").read_text().lower()
    assert "roblox" not in (SRC / "FZoneActivity.java").read_text().lower()


def test_roblox_covers_fill_tiles_and_live_tiles_launch():
    tiles = handheld.roblox_tiles()
    assert tiles and all(t.get("fit") is False for t in tiles)
    assert all(t["action"].startswith("roblox:") for t in tiles)
    live = handheld.roblox_live_tiles([robloxex.Game("Brookhaven", "4924922222", content_maturity="minimal")])
    assert live[0]["fit"] is False and live[0]["action"] == "roblox:4924922222"
    assert live[0]["key"] == "roblox:4924922222"
