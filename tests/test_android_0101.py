"""0.10.1: Android boot animation entry and Roblox/Minecraft featured tiles (source checks; untested on a device)."""
from pathlib import Path

AND = Path(__file__).resolve().parents[1] / "android"
SRC = AND / "app/src/main/java/com/codeaque/launcher"
SHA = "b1616fad964be479a5c125505defbd1b9b99fa3cef97cff3f09b5ea35b3600c1"


def test_bootanim_constants_and_flow():
    b = (SRC / "BootAnim.java").read_text()
    assert "https://github.com/hoodlumasylum/codeaque/releases/download/bootanim-v1.0/" in b
    assert SHA in b and '"codeaque-bootanim"' in b and "com.topjohnwu.magisk" in b
    assert "magisk --install-module" in b and "/remove" in b and "UNTESTED" in b
    m = (SRC / "MainActivity.java").read_text()
    assert 'case "bootanim": bootAnim();' in m
    for s in ("BootAnim.matches(md.digest())", "MediaStore.Downloads", "setProgress",
              "Restore original boot animation", "\"Restart now\"", "getLaunchIntentForPackage(BootAnim.MAGISK_PKG)",
              "Install from storage", "bootAnimAvailable()", "BootAnim.dataLocalInstallCmd",
              "BootAnim.systemInstallCmd", "showBootAnimError", "\"Details\""):
        assert s in m, s
    assert "SU_PATHS" in m and "SuRun.FORM_IDS" in m and "SuRun.stdinScript(cmd)" in m
    assert "suBatch(" in m and "shouldRetry()" in m


def test_bootanim_not_bundled_and_manifest_queries():
    assert not any(p.suffix == ".zip" for p in (AND / "app/src/main").rglob("*"))
    man = (AND / "app/src/main/AndroidManifest.xml").read_text()
    for pkg in ("com.topjohnwu.magisk", "com.roblox.client", "com.mojang.minecraftpe"):
        assert f'<package android:name="{pkg}" />' in man
    assert 'WRITE_EXTERNAL_STORAGE" android:maxSdkVersion="28"' in man


def test_featured_roblox_minecraft_first_without_logos():
    c = (SRC / "Catalog.java").read_text()
    assert '"Featured", "display", KIDS_ON, SETTINGS_TILE, INSTALL_KIDS, ROBLOX, MINECRAFT' in c
    assert '"com.roblox.client"' in c and '"com.mojang.minecraftpe"' in c
    h = (SRC / "HomeView.java").read_text()
    assert "cat = 0; catAnim = 0;" in h
    m = (SRC / "MainActivity.java").read_text()
    assert "market://details?id=" in m and "https://play.google.com/store/apps/details?id=" in m
    assets = [p.name.lower() for p in (AND / "app/src/main/res").rglob("*")]
    assert not any("roblox" in n or "minecraft" in n or "duat" in n for n in assets)


KIDS = {  # package: PEGI rating read from play.google.com (en_GB) on 7 Nov 2026
    "com.pokemon.pokemonplayhouse": 3, "jp.pokemon.pokemonquest": 3, "jp.pokemon.pokemonsmile": 3,
    "jp.pokemon.poketoru": 3, "com.sega.sonicdash": 3, "com.budgestudios.googleplay.HotWheelsUnlimited": 3,
    "com.budgestudios.googleplay.PawPatrolRescueWorld": 3, "com.tocaboca.tocalifeworld": 3, "com.kiloo.subwaysurf": 7,
    "com.bandainamcogames.dbzdokkanww": 16, "com.bandainamcoent.dblegends_ww": 16, "com.bandainamcoent.dbgekishinsquadra": 16,
}


def test_kids_row_official_listings_only():
    c = (SRC / "Catalog.java").read_text()
    assert 'new Category("kids", "Kids", "pad", KIDS)' in c
    block = c.split("Item[] KIDS = {", 1)[1].split("};", 1)[0]
    pkgs = [l.split('"')[-2] for l in block.splitlines() if 'app("' in l]
    assert pkgs == list(KIDS)
    assert [p for p, v in KIDS.items() if v not in (3, 7)] == ["com.bandainamcogames.dbzdokkanww", "com.bandainamcoent.dblegends_ww", "com.bandainamcoent.dbgekishinsquadra"]
    for bad in ("pokemonunite", "pokemongo", "pokemoncafemix", "rom", "emu"):
        assert bad not in block.lower()


def test_home_chooser_never_reprompts():
    man = (AND / "app/src/main/AndroidManifest.xml").read_text()
    filters = man.split("<intent-filter>")[1:]
    home = [f for f in filters if "category.HOME" in f]
    assert len(home) == 1 and "category.LAUNCHER" not in home[0] and "LEANBACK" not in home[0]
    assert man.count("<activity ") == 2 and 'launchMode="singleTask"' in man   # 0.10.87: + The F-Zone
    fz = man.split('android:name=".FZoneActivity"', 1)[1].split("/>", 1)[0]
    assert 'android:exported="false"' in fz and "intent-filter" not in fz   # never a second Home
    # 0.10.30: the CodeAque Adult / Settings aliases are app-drawer entries only, never a second Home
    for alias in man.split("<activity-alias")[1:]:
        assert "category.HOME" not in alias.split("</activity-alias>")[0]
    m = (SRC / "MainActivity.java").read_text()
    assert "RoleManager.ROLE_HOME" in m and "isRoleHeld" in m
    body = m.split("private void maybeAskHomeOnce()", 1)[1].split("\n    }\n", 1)[0]
    assert body.index('getBoolean("homeAsked", false)') < body.index('putBoolean("homeAsked", true)') < body.index("isDefaultHome()") < body.index("createRequestRoleIntent")
    # never fires a HOME intent; 0.10.21 Lock mode only queries Home apps and pins its own HOME filter (device owner)
    assert "CATEGORY_HOME" not in m.replace("addCategory(Intent.CATEGORY_HOME), PackageManager.MATCH_DEFAULT_ONLY", "").replace(
        "queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), 0)", "").replace("home.addCategory(Intent.CATEGORY_HOME);", "")
    assert 'case "homeapp": case "home":' in m
    assert "Settings.ACTION_HOME_SETTINGS" in m and "Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS" in m
    assert m.count("maybeAskHomeOnce();") == 1


def test_force_landscape_is_opt_in_root_only():
    r = (SRC / "Rotation.java").read_text()
    assert "accelerometer_rotation 0" in r and "wm fixed-to-user-rotation enabled" in r and "user_rotation" in r and 'MODES = {"off", "0", "1", "3"}' in r
    m = (SRC / "MainActivity.java").read_text()
    assert 'prefs.getString("rotation", "off")' in m and m.count("forceLandscape();") >= 1 and "forceLandscapeThen(i)" in m
    body = m.split("private void forceLandscape()", 1)[1].split("\n    }\n", 1)[0]
    assert "c == null || !bootAnimAvailable()" in body
    sug = m.split("private void maybeSuggestRotation()", 1)[1].split("\n    }\n", 1)[0]
    assert "putString" not in sug  # only suggests, never switches on
    assert 'act("Force landscape for games", "display", "rotation")' in (SRC / "Catalog.java").read_text()


def test_play_store_tile_on_featured():
    c = (SRC / "Catalog.java").read_text()
    assert '"Featured", "display", KIDS_ON, SETTINGS_TILE, INSTALL_KIDS, ROBLOX, MINECRAFT, PLAY_STORE,' in c and '"com.android.vending"' in c
    m = (SRC / "MainActivity.java").read_text()
    assert "Play Store not installed" in m
    assert '<package android:name="com.android.vending" />' in (AND / "app/src/main/AndroidManifest.xml").read_text()


def test_geforce_now_on_featured():
    c = (SRC / "Catalog.java").read_text()
    assert "ROBLOX, MINECRAFT, PLAY_STORE, GEFORCE_NOW," in c and 'app("GeForce NOW", "cloud", "com.nvidia.geforcenow")' in c
    assert '<package android:name="com.nvidia.geforcenow" />' in (AND / "app/src/main/AndroidManifest.xml").read_text()


def test_kids_mode_big_and_locked_down():
    c = (SRC / "Catalog.java").read_text()
    km = c.split("public static List<Category> kidsMode()", 1)[1].split("\n    }\n", 1)[0]
    assert "addGameTabs(" in c and '"kcloud"' in c and "allowedEmus" in c
    assert 'if (adult) c.add(new Category("kcloud"' in c
    assert 'else c.add(new Category("kcloud"' not in c
    assert "cloudGaming(" in c and "if (cloudGaming(it)) return true;" in c
    assert "cloudGamingPkg(" in (SRC / "MainActivity.java").read_text()
    kp = (SRC / "KidsPlay.java").read_text()
    assert '"kpuzzle"' in kp and '"kstyle"' in kp and "KidsPlay.CAT_IDS" in c
    for bad in ("RETROARCH", "romfolder", "settings", "ask", "projector", "k56", "bios"):
        assert bad not in km.lower().replace("kids games", "")
    h = (SRC / "HomeView.java").read_text()
    assert "KIDS_SCALE = 1.7f" in h and "(kids ? 34 : 20) * s" in h
    assert "onKeyLongPress" in h and "host.open(Catalog.KIDS_OFF)" in h and "e.startTracking()" in h
    # 0.10.45: tabbed big-tile grid (~2 rows), hold A / long-press ticks, Install (N)
    assert "browseCols()" in h and "span / 2.08f" in h and "installFab(" in h
    assert "togglePick(" in h and '"Install ("' in h and "tickBadge(" in h and "getBadge(" in h
    assert "KEYCODE_BUTTON_A" in h and "activateHeld" in h and "holdAt" in h
    assert "void installPicked(" in h
    assert "coverTile(c, it, sel, false)" in h and "nameInside" in h
    ma = (SRC / "MainActivity.java").read_text()
    assert "void installPicked(" in ma and 'askPin("Parent PIN: install games"' in ma and "startStoreQueue(copy)" in ma
    # 0.10.46: scrolling tab strip; no overlapping labels; robust art loader
    assert "layoutTabs()" in h and "tabMinGap()" in h and "ensureTabInView(" in h and "hitTab(" in h
    assert "horizontally scrolling tab strip" in h and "tabFollow" in h
    assert "KEYCODE_BUTTON_L1" in h  # L1/R1 already change category; setCat now scrolls the tab into view
    assert "styled name-tile" in h and "titleCard(c, it, sel)" in h
    assert "installedIcon(" in ma and "PlayArt.isFreshMiss(" in ma
    m = (SRC / "MainActivity.java").read_text()
    assert 'case "kids": kidsMode(true);' in m and 'case "kidsoff": kidsMode(false);' in m
    assert 'Catalog.kidsMode(allRoms, kidsNew, approved, kids12(), allowedEmus)' in m and 'getBoolean("kidsMode", false)' in m


def test_geforce_now_web_client_on_handhelds():
    m = (SRC / "MainActivity.java").read_text()
    assert "it == Catalog.GEFORCE_NOW && Catalog.gfnInBrowser(handheld())" in m
    assert m.index("Catalog.gfnInBrowser(handheld())") < m.index("Intent i = launchIntent(it);")
    assert 'setPackage("com.android.chrome")' in m
    assert '<package android:name="com.android.chrome" />' in (AND / "app/src/main/AndroidManifest.xml").read_text()


def test_play_listing_art_runtime_only():
    a = (SRC / "PlayArt.java").read_text()
    assert 'PLAY = "https://play.google.com"' in a and 'IMG_HOST = "https://play-lh.googleusercontent.com/"' in a
    m = (SRC / "MainActivity.java").read_text()
    assert 'new java.io.File(getCacheDir(), "playart")' in m and "requestPlayArt(" in m
    assert "installedIcon(" in m and "artLoader.requestPlay(" in m
    pa = m.split("private android.graphics.Bitmap playArt(", 1)[1].split("private final Map<String, android.graphics.Bitmap> coverCache", 1)[0]
    assert "it.webUrl != null" not in pa and "requestPlayArt(" in pa
    t = (AND / "app/src/test/java/com/codeaque/launcher/CatalogTest.java").read_text()
    assert "com.sun.net.httpserver.HttpServer" in t and "playArtChecks();" in t
    for p in (AND / "app/src/main").rglob("*"):
        assert not p.name.endswith((".icon.png", ".feature.png"))


def test_rotation_ignores_app_orientation_and_runs_before_launch():
    r = (SRC / "Rotation.java").read_text()
    assert "wm set-ignore-orientation-request true || cmd window set-ignore-orientation-request true" in r
    assert "Orientation Manager" in r
    m = (SRC / "MainActivity.java").read_text()
    body = m.split("private boolean forceLandscapeThen(Intent i)", 1)[1].split("\n    }\n", 1)[0]
    assert body.index("su(c, null)") < body.index("start(i)")
    assert "if (!forceLandscapeThen(i)) start(i);" in m


def test_roblox_tile_is_original_drawn_art():
    h = (SRC / "HomeView.java").read_text()
    assert "blockyArt" not in h and "private void buddy(" not in h
    assert "if (it == Catalog.ROBLOX && cov == null)" not in h
    assets = [p.name.lower() for p in (AND / "app/src/main/res").rglob("*")]
    assert not any("roblox" in n or "duat" in n for n in assets)


def test_marvel_rivals_gfn_tile():
    c = (SRC / "Catalog.java").read_text()
    assert 'act("Marvel Rivals", "cloud", "gfn:rivals")' in c and "GEFORCE_NOW, MARVEL_RIVALS" in c
    assert "game-id=" in c and "utm_source=codeaque&utm_campaign=launcher" in c
    m = (SRC / "MainActivity.java").read_text()
    body = m.split("private void openRivals()", 1)[1].split("\n    }\n", 1)[0]
    assert body.index("gfnInBrowser(handheld())") < body.index('getLaunchIntentForPackage("com.nvidia.geforcenow")') < body.rindex("openWeb(Catalog.RIVALS_GFN)")
    assert 'case "gfn:rivals": openRivals();' in m
    assert not any("rivals" in p.name.lower() or "2767030" in p.name for p in (AND / "app/src/main").rglob("*"))


def test_kids_mode_wifi_tile_only():
    c = (SRC / "Catalog.java").read_text()
    km = c.split("public static List<Category> kidsMode()", 1)[1].split("\n    }\n", 1)[0]
    assert 'new Category("kwifi", "Wi-Fi & Update", "wifi", KIDS_WIFI, KIDS_UPDATE)' in c and 'KIDS_WIFI = act("Wi-Fi", "wifi", "wifi")' in c
    m = (SRC / "MainActivity.java").read_text()
    body = m.split("private void openWifi()", 1)[1].split("\n    }\n", 1)[0]
    assert body.index("Settings.Panel.ACTION_WIFI") < body.index("Settings.ACTION_WIFI_SETTINGS") and "SDK_INT >= 29" in body
    assert "@Override public String wifi()" in m and "ACCESS_WIFI_STATE" in (AND / "app/src/main/AndroidManifest.xml").read_text()
    assert '"wifi".equals(f.action) ? host.wifi()' in (SRC / "HomeView.java").read_text()


def test_dreamcast_section_own_files_only():
    c = (SRC / "Catalog.java").read_text()
    assert 'DREAMCAST = app("Dreamcast", "disc", "com.flycast.emulator")' in c and "c.add(dreamcast(roms));" in c
    sc = (SRC / "DcScan.java").read_text()
    assert '"roms/dc"' in sc and '"roms/dreamcast"' in sc and '"download"' in sc and 'equalsIgnoreCase(part)' in sc and ".gdi" in sc and ".cdi" in sc and ".chd" in sc
    m = (SRC / "MainActivity.java").read_text()
    assert "scanDreamcast();" in m and 'setPackage("com.flycast.emulator")' in m and "isExternalStorageManager()" in m
    assert "http" not in sc.lower() and "download(" not in sc.lower()
    names = [p.name.lower() for p in (AND / "app/src/main").rglob("*")]
    assert not any(n.endswith((".gdi", ".cdi", ".chd", ".bin")) or "dc_boot" in n for n in names)


def test_dreamcast_usb_and_own_bios_import():
    sc = (SRC / "DcScan.java").read_text()
    assert '"/storage"' not in sc  # roots come from MainActivity
    m = (SRC / "MainActivity.java").read_text()
    assert 'DcScan.volumeRoots(new java.io.File("/storage"), new java.io.File("/mnt/media_rw"))' in m
    assert "importBios(roots)" in m and "Custom Paths > BIOS Folders" in m
    assert 'FLYCAST_DATA = "Android/data/com.flycast.emulator/files/data"' in sc and '"dc_boot.bin"' in sc and '"dc_flash.bin"' in sc


def test_android_update_popup():
    m = (SRC / "MainActivity.java").read_text()
    pop = m.split("void updatePopup(UpdateInfo u, String mine)", 1)[1].split("\n    }\n", 1)[0]
    assert '"New update ready (v" + u.version + ")"' in pop and '"Update now"' in pop and '"Later"' in pop
    assert "UpdateInfo.snoozed(u.version" in pop and "install(u)" in pop and "setTextSize(big)" in pop
    assert "Settings" not in pop.replace("SHA256SUMS", "")
    assert "if (!manual)" in m and "runOnUiThread(() -> updatePopup(u, mine)); return;" in m
    assert 'if (prefs.getBoolean("kidsMode", false)) return;   // 0.10.37: badge only' in m
    assert 'putString("updKnown", u.version)' in m


def test_kids_mode_new_games_and_update_tile():
    c = (SRC / "Catalog.java").read_text()
    assert 'KIDS_UPDATE = act("Update CodeAque", "download", "update")' in c and "KIDS_WIFI, KIDS_UPDATE" in c
    assert 'new Category("kadded", "My New Games"' in c and 'act("Kids mode games", "pad", "kidsgames")' in c
    m = (SRC / "MainActivity.java").read_text()
    assert "Intent.ACTION_PACKAGE_ADDED.equals(i.getAction()) && !i.getBooleanExtra(Intent.EXTRA_REPLACING, false)" in m
    assert "m.kidsInstalled(" in m and "kidsDiff();" in m and "kidsStoreOpened();" in m
    assert "Catalog.kidsMode(allRoms, kidsNew, approved, kids12(), allowedEmus)" in m and "You're up to date!" in m
    ki = m.split("void kidsInstalled(String pkg)", 1)[1].split("\n    }\n", 1)[0]
    assert 'getBoolean("kidsMode", false)' in ki and "getLaunchIntentForPackage(pkg) == null" in ki


def test_featured_wide_covers_and_roblox_art():
    h = (SRC / "HomeView.java").read_text()
    assert 'id.equals("steam") || id.equals("kplay")' in h and "(wide() ? (kids ? 220 : 292)" in h
    assert "blockyArt" not in h and "buddy(" not in h
    m = (SRC / "MainActivity.java").read_text()
    assert "it == Catalog.GEFORCE_NOW || it == Catalog.GFN || it == Catalog.XBOX" in m
    assert "ownFeature(html, i)" in (SRC / "PlayArt.java").read_text()
    assert "ArtLoader" in (SRC / "ArtLoader.java").read_text() and "PARALLEL = 3" in (SRC / "ArtLoader.java").read_text()


def test_rivals_tile_has_no_bundled_duat_art():
    m = (SRC / "MainActivity.java").read_text()
    h = (SRC / "HomeView.java").read_text()
    for r in ("duat_realm_s1", "duat_realm_blocks", "duat_realm_bricks"):
        assert f"R.drawable.{r}" not in m and r not in h
        f = AND / f"app/src/main/res/drawable-nodpi/{r}.webp"
        assert not f.exists()
    assert "blockyArt" not in h and "Duat" not in h
    assert "if (it == Catalog.MARVEL_RIVALS) return rivalsHeader();" in m
    # Linux launcher never bundled Duat art either
    root = AND.parent
    leftovers = [p for p in root.rglob("*") if "duat" in p.name.lower() and "test_android" not in p.name]
    assert leftovers == [], leftovers


def test_files_tile_not_in_kids():
    c = (SRC / "Catalog.java").read_text()
    assert 'FILES = act("Files", "folder", "filemgr")' in c
    assert "addGameTabs(" in c and 'new Category("kdc"' not in c
    assert "Copy games to a folder called Dreamcast (PSP games to PSP), BIOS to BIOS" in c and "Copy PSP games to a folder called PSP" in c
    m = (SRC / "MainActivity.java").read_text()
    body = m.split("private void openFiles()", 1)[1].split("private boolean tryStart", 1)[0]
    i = [body.index(x) for x in ("com.android.documentsui", "vnd.android.document/root", "CATEGORY_APP_FILES", "INTERNAL_STORAGE_SETTINGS")]
    assert i == sorted(i)
    assert 'case "filemgr": if (!prefs.getBoolean("kidsMode", false)) openFiles();' in m


def test_psp_section_mirrors_dreamcast():
    c = (SRC / "Catalog.java").read_text()
    assert 'PSP = app("PSP", "handheld", "org.ppsspp.ppsspp", "org.ppsspp.ppssppgold")' in c
    assert "if (files) { l.add(FILES); l.add(RESCAN); }" in c and "c.add(psp(roms));" in c
    assert 'new Category("kpsp"' not in c
    s = (SRC / "PspScan.java").read_text()
    assert "http" not in s.lower() and '"psp/game"' in s and '"roms/psp"' in s
    m = (SRC / "MainActivity.java").read_text()
    body = m.split("private void openInPpsspp(", 1)[1].split("/** Opens one game file directly in Flycast", 1)[0]
    assert "Intent.ACTION_VIEW" in body and 'store("org.ppsspp.ppsspp")' in body and "getLaunchIntentForPackage(pkg)" in body
    assert m.index("Catalog.isPspRom(it)") < m.index("Catalog.isDreamcastRom(it)) { forceLandscape(); openInFlycast")
    assert not any("psp" in p.name.lower() or "sony" in p.name.lower() for p in (AND / "app/src/main/res").rglob("*"))


def test_rescan_and_empty_note_grown_ups_only():
    m = (SRC / "MainActivity.java").read_text()
    assert 'case "rescan": if (!prefs.getBoolean("kidsMode", false)) rescanGames();' in m
    note = m.split("public String scanNote(String catId)", 1)[1].split("\n    }\n", 1)[0]
    assert note.index('prefs.getBoolean("kidsMode", false)') < note.index("scanNotes.get")
    assert '"No games found in: "' in m and "sm.getStorageVolumes()" in m
    assert '"roms/dreamcast"' in (SRC / "DcScan.java").read_text() and "MAX_DEPTH = 3" in (SRC / "PspScan.java").read_text()


def test_dreamcast_volume_root_scan():
    m = (SRC / "MainActivity.java").read_text()
    assert "DcScan.scanVolumeRoot(r, volLabels.get(k), dcFound, dcDirs);" in m and "v.getDescription(this)" in m
    sc = (SRC / "DcScan.java").read_text()
    assert '"dcim"' in sc and '"android"' in sc and '"audiobooks"' in sc


def test_scan_fallbacks_and_details():
    m = (SRC / "MainActivity.java").read_text()
    assert "MediaStore.Files.getContentUri(\"external\")" in m and "find /data/media/0 /mnt/media_rw" in m
    assert "(rescanAsked || prefs.getBoolean(\"rootScanOk\", false))) {   // root" in m   # su: a grown-up's Rescan, or once Magisk has said yes
    assert 'case "scandetails": if (!prefs.getBoolean("kidsMode", false)) showScanDetails();' in m
    assert 'android:name="android.permission.MANAGE_EXTERNAL_STORAGE"' in (AND / "app/src/main/AndroidManifest.xml").read_text()


def test_game_covers_own_pictures_or_title_card():
    m = (SRC / "MainActivity.java").read_text()
    assert "if (Catalog.isDreamcastRom(it) || Catalog.isPspRom(it)) return gameCover(it);" in m
    body = m.split("private android.graphics.Bitmap gameCover(", 1)[1].split("private java.io.File coverFile(", 1)[0]
    assert "http" not in body and "su(\"ls -1" in body
    h = (SRC / "HomeView.java").read_text()
    card = h.split("private void titleCard(", 1)[1].split("private void drawCoverFrame(", 1)[0]
    assert "drawBitmap" not in card and "Sega" not in card and "Sony" not in card
    assert 'id.equals("kdc")' in h and 'id.equals("kpsp")' in h


def test_vice_city_own_cover():
    m = (SRC / "MainActivity.java").read_text()
    body = m.split("private android.graphics.Bitmap gameCover(", 1)[1].split("private java.io.File coverFile(", 1)[0]
    assert body.index("pick = f") < body.index("R.drawable.ha_vice_city") and "if (b == null && Catalog.isPspRom(it)" in body
    f = AND / "app/src/main/res/drawable-nodpi/ha_vice_city.webp"
    assert f.is_file() and f.stat().st_size < 120_000


def test_scan_cache_shared_with_kids_rows():
    m = (SRC / "MainActivity.java").read_text()
    sd = m.split("private void scanDreamcast()", 1)[1]
    assert sd.index('prefs.getStringSet("gameScanCache"') < sd.index("if (dcScanning || !canReadFiles()) return;")
    assert 'prefs.edit().putStringSet("gameScanCache", cache)' in m and "kept the last good list" in m
    assert "Catalog.kidsMode(allRoms, kidsNew, approved, kids12(), allowedEmus)" in m and "allRoms.addAll(dcFiles)" in m


def test_kids_rows_games_only():
    c = (SRC / "Catalog.java").read_text()
    assert "kidsGamesOnly(" in c
    assert 'new Category("kdc"' not in c and 'new Category("kpsp"' not in c
    assert "return g.toArray(new Item[0]);" in c
    assert "return (g.isEmpty() ? items : g).toArray(new Item[0]);" not in c


def test_ha_dreamcast_covers():
    m = (SRC / "MainActivity.java").read_text()
    body = m.split("private android.graphics.Bitmap gameCover(", 1)[1].split("private static int haDcRes(", 1)[0]
    assert body.index("pick = f") < body.index("Catalog.haDcCover(") and "if (b == null && Catalog.isDreamcastRom(it))" in body
    for n in ["crazy_taxi", "jet_grind_radio", "marvel_vs_capcom", "mortal_kombat_gold", "prince_of_persia", "rayman_2", "shenmue_disc_1", "shenmue_disc_2"]:
        f = AND / f"app/src/main/res/drawable-nodpi/ha_{n}.webp"
        assert f.is_file() and f.stat().st_size < 120_000


def test_kids_games_wide_covers():
    h = (SRC / "HomeView.java").read_text()
    m = (SRC / "MainActivity.java").read_text()
    assert 'id.equals("kgames")' in h and "host.wideCover(it)" in h and "Bitmap wideCover(Catalog.Item item);" in h
    body = m.split("public android.graphics.Bitmap wideCover(", 1)[1].split("private android.graphics.Bitmap playIconFor(", 1)[0]
    assert body.index("playFeature(pkg)") < body.index("iconBanner(src)")


def test_ha_dreamcast_covers_0118():
    m = (SRC / "MainActivity.java").read_text()
    for n in ["sonic_adventure", "sonic_adventure_2", "spider_man", "street_fighter_3", "toy_story_2"]:
        assert f"R.drawable.ha_{n};" in m
        f = AND / f"app/src/main/res/drawable-nodpi/ha_{n}.webp"
        assert f.is_file() and f.stat().st_size < 120_000


def test_big_bold_tile_names():
    h = (SRC / "HomeView.java").read_text()
    assert "private void tileName(" in h and '"sans-serif-black"' in h
    tiles = h.split("private void tiles(", 1)[1].split("private void titleCard(", 1)[0]
    cover = h.split("private void coverTile(", 1)[1].split("private void updBadge(", 1)[0]
    assert "tileName(c, lab" in tiles and "tileName(c, lab" in cover and "0.48f" in cover


def test_robust_update_download():
    m = (SRC / "MainActivity.java").read_text()
    f = m.split("private static void fetch(", 1)[1].split("static final class FatalHttp", 1)[0]
    assert "attempt < 4" in f and "setInstanceFollowRedirects(false)" in f and "User-Agent" in f and "Location" in f
    i = m.split("private void install(UpdateInfo u)", 1)[1].split("// ---------- 0.10.1", 1)[0]
    assert "u.apkDigest" in i and "u.apkApiUrl" in i and "getSimpleName()" in i


def test_lock_mode():
    m = (SRC / "MainActivity.java").read_text()
    man = (AND / "app/src/main/AndroidManifest.xml").read_text()
    op = m.split("public void open(Catalog.Item it) {", 1)[1].split("private void store(", 1)[0]
    assert op.index("mustPin(it.action)") < op.index("action(it.action); return;") and "LockPin.blocked(it.pkg)" in op
    assert "blockedTarget(i)" in op and 'case "lock": lockToggle();' in m and "lockResume();" in m.split("protected void onResume()", 1)[1][:400]
    assert 'putString("lockPin", LockPin.newHash(pin))' in m and "startLockTask()" in m and "setLockTaskPackages" in m
    assert ".AdminReceiver" in man and ".CodeAqueAdmin" in man and "BIND_DEVICE_ADMIN" in man and "category.HOME" in man
    assert 'act("Lock mode", "gear", "lock")' in (SRC / "Catalog.java").read_text()


def test_safe_contacts():
    m = (SRC / "MainActivity.java").read_text()
    man = (AND / "app/src/main/AndroidManifest.xml").read_text()
    assert "if (hasPhone()) cs.add(" in m and "FEATURE_TELEPHONY" in m
    ct = m.split("private void callText()", 1)[1].split("private String[] phoneApps()", 1)[0]
    assert "EditText" not in ct and "safeList()" in ct            # no free number box for the kid
    sl = m.split("private void safeLaunch(Intent i)", 1)[1].split("private void safeCall(", 1)[0]
    assert sl.index("SafeContacts.allowed(") < sl.index("startActivity(")
    imp = m.split("private void importSafe()", 1)[1][:400]
    assert "requestPermissions(new String[]{android.Manifest.permission.READ_CONTACTS}" in imp
    assert "safeLaunch(new Intent(Intent.ACTION_DIAL, Uri.parse(\"tel:\" + c.number)));" in m.split("onRequestPermissionsResult", 1)[1]
    assert "CALL_PHONE" in man and "READ_CONTACTS" in man and "BIND_SCREENING_SERVICE" in man and "BIND_CALL_REDIRECTION_SERVICE" in man
    assert 'android.hardware.telephony" android:required="false"' in man


def test_kids_pin_play_store_and_exit():
    m = (SRC / "MainActivity.java").read_text()
    oc = m.split("protected void onCreate(", 1)[1][:400]
    assert "ensurePin();" in oc and 'DEFAULT_PIN = "1234"' in m and "LockPin.newHash(DEFAULT_PIN)" in m
    op = m.split("public void open(Catalog.Item it) {", 1)[1][:2000]
    assert op.index("if (pinDialogOpen) return") < op.index("kidsPinGate(it)") < op.index("action(it.action)")
    g = m.split("private boolean kidsPinGate(", 1)[1].split("private boolean locked()", 1)[0]
    assert '"kidsoff".equals(it.action)' in g and "Catalog.opensStore(" in g
    st = m.split("private void store(String pkg) {", 1)[1][:300]
    assert 'getBoolean("kidsMode", false) && pinSet() && !pinFresh()' in st
    assert "DEFAULT_PIN_HINT" in m and "Default PIN: 1234, change it in Settings" in m
    assert "pin_changed" in m and "pinHintNeeded()" in m
    cp = m.split("private void changePin()", 1)[1].split("private boolean homePromptShown;", 1)[0]
    assert cp.index('PinAction.verify(cur.getText()') < cp.index('putString("lockPin", LockPin.newHash(pin))')
    assert "showPinDlg(" in cp and "addForgotPin(" in cp and "bindPinEnter(" in cp
    assert 'remove("lockPin")' not in m and "kidsPinSetup" not in m
    assert 'act("Change PIN", "gear", "changepin")' in (SRC / "Catalog.java").read_text()
    # 0.10.35: Settings / Adult mode from Kids always ask; Enter submits; no leftover PIN window
    assert 'case "adultpin": parentGo(false, true);' in m and 'case "settingspin": parentGo(true, true);' in m
    k = m.split('case "kidson":', 1)[1].split("break;", 1)[0]
    assert "pinOkUntil = 0" in k
    ap = m.split("private void askPin(", 1)[1].split("private void lockToggle()", 1)[0]
    assert "IME_ACTION_DONE" in ap and "setOnEditorActionListener" in ap and "BUTTON_POSITIVE" in ap
    assert "createParentPin(" in ap and "DEFAULT_PIN_HINT" in m and "pinHintNeeded()" in ap
    # 0.10.36: compact, scrollable PIN dialog; Forgot PIN? help; Enter / A / DPAD_CENTER submit
    assert "Forgot PIN?" in ap and "ScrollView" in ap and "showPinDlg(" in ap and "SOFT_INPUT_ADJUST_RESIZE" in ap
    assert "KEYCODE_BUTTON_A" in ap and "KEYCODE_DPAD_CENTER" in ap and "pinSubmitKey(" in ap
    assert "createParentPin(" in ap and "showPinDlg(dlg, a)" in ap
    # 0.10.37: only PinAction.ACCEPTED grants access; wrong / empty / Cancel do not dismiss into a launch
    assert "PinAction.verify(" in ap and "r != PinAction.ACCEPTED" in ap and "bindPinOk(" in ap
    assert "pinDialogOpen = true" in ap and "setPositiveButton(\"OK\", null)" in ap
    assert "if (pinDialogOpen) return" in m.split("public void open(Catalog.Item it) {", 1)[1][:400]
    assert "boolean pinDialogOpen();" in (SRC / "HomeView.java").read_text()
    assert "if (host.pinDialogOpen()) return true;" in (SRC / "HomeView.java").read_text()
    assert "if (host.pinDialogOpen()) return;" in (SRC / "HomeView.java").read_text()
    # Always start in Kids mode on cold start, before the first paint
    oc = m.split("protected void onCreate(", 1)[1].split("protected void onNewIntent(", 1)[0]
    assert oc.index("applyAlwaysKids()") < oc.index("rescan();")
    assert 'getBoolean("alwaysKids", Catalog.ALWAYS_KIDS_DEFAULT)' in m
    assert 'case "alwayskids": alwaysKidsToggle();' in m and "ALWAYS_KIDS" in (SRC / "Catalog.java").read_text()
    assert "emulatorPkg(pkg)" in m and "kidsEmulator(" in (SRC / "Catalog.java").read_text()
    # 0.10.37: screen-pin in Kids mode + bounce fallback (same bringKidsHome as Strict)
    assert 'case "kidslock": kidsLockToggle();' in m and "KIDS_LOCK" in (SRC / "Catalog.java").read_text()
    assert "startLockTask()" in m.split("private void syncKidsPinning()", 1)[1][:800]
    assert "stopLockTask()" in m.split("private void stopKidsPinning()", 1)[1][:600]
    assert "if (wasKids) stopKidsPinning();" in m
    assert "maybeBounceKidsLeave()" in m and "onUserLeaveHint" in m
    svc = (SRC / "ScreenTimeService.java").read_text()
    assert 'p.getBoolean("kidsLock", false)' in svc and "bringKidsHome(" in svc
    assert 'p.getString("kidsFgPkg"' in svc
    assert 'case "lockphone": lockPhone();' in m and 'case "removeowner": removeOwner();' in m
    assert "Catalog.DPM_SET_OWNER" in m and "Catalog.DPM_SET_OWNER_FALLBACK" in m and "/system/xbin/su" in m and "hasSu()" in m
    assert "/system/bin/dpm set-device-owner com.codeaque.launcher/.AdminReceiver" in (SRC / "Catalog.java").read_text()
    assert "cmd device_policy set-device-owner com.codeaque.launcher/.AdminReceiver" in (SRC / "Catalog.java").read_text()
    # failure dialog: after all su forms, or the dpm exception in plain English (no stack)
    fail = m.split("private void showDeviceOwnerFailed(", 1)[1].split("private void showAdbKioskGuide(", 1)[0]
    assert "SuRun.dialogMessage(batch)" in fail
    assert "at com.android" not in fail
    assert "Show ADB steps" in fail
    su_fn = m.split("private SuRun.Batch suBatch(", 1)[1].split("private int suRead(", 1)[0]
    assert "SuRun.FORM_IDS" in su_fn and "SuRun.stdinScript(cmd)" in su_fn
    assert "SuRun.argv(form, bin, cmd)" in su_fn
    sr = (SRC / "SuRun.java").read_text()
    assert sr.index('"stdin"') < sr.index('"su -c sh -c"') < sr.index('"su 0 /system/bin/sh -c"')
    assert "echo __RC=$?" in sr and "failed to exec" in sr
    assert "Catalog.DPM_SET_OWNER_ADB" in m
    # 0.10.39: PIN-protected Exit CodeAque in adult Settings and the Power row
    assert 'case "exitcodeaque": exitCodeaque();' in m
    assert 'action.equals("exitcodeaque")' in m
    assert 'case "phonesettings": case "settings":' in m
    assert 'case "phoneaccounts": case "accounts":' in m
    assert 'action.equals("phonesettings")' in m and 'action.equals("phoneaccounts")' in m and 'action.equals("homeapp")' in m
    oss = m.split("private boolean openSystemSettings(", 1)[1].split("private String resolveSettingsPackage(", 1)[0]
    assert "FLAG_ACTIVITY_NEW_TASK" in oss
    assert "stopLockTask()" in oss
    assert "allowSettingsInLockTask(" in oss
    assert 'putBoolean("parentSettings", true)' in oss
    allowfn = m.split("private void allowSettingsInLockTask(", 1)[1]
    assert '"com.android.settings"' in allowfn and "setLockTaskPackages" in allowfn
    assert "Catalog.settingsPkg(pkg)" in m and 'LockPin.blocked(pkg) && !Catalog.settingsPkg(pkg)' in m
    svc = (AND / "app/src/main/java/com/codeaque/launcher/ScreenTimeService.java").read_text()
    assert 'parentSettings' in svc and "Catalog.settingsPkg(fg)" in svc
    ex = m.split("private void exitCodeaque()", 1)[1].split("private boolean openHomeSettings()", 1)[0]
    assert "stopLockTask()" in ex
    assert "LOCK_TASK_MODE_NONE" in ex
    assert 'putBoolean("alwaysKids"' not in ex and 'putBoolean("kidsMode"' not in ex
    assert "Settings.ACTION_HOME_SETTINGS" in m
    assert "Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS" in m
    cat = (SRC / "Catalog.java").read_text()
    assert 'act("Exit CodeAque", "home", "exitcodeaque")' in cat
    assert 'new Category("power", "Power", "gear", EXIT_CODEAQUE)' in cat
    # Exit is not on the Kids home
    kids = cat.split("public static List<Category> kidsMode(List<Item> roms, List<Item> added, java.util.Set<String> approved)", 1)[1].split("/** Kids row", 1)[0]
    assert "EXIT_CODEAQUE" not in kids and "exitcodeaque" not in kids
    assert "KIDS_KIOSK_RULES" in m and "DISALLOW_INSTALL_APPS" in m and "DISALLOW_INSTALL_UNKNOWN_SOURCES" in m
    assert "syncDeviceOwnerKiosk(" in m and "clearDeviceOwnerApp(" in m
    assert (AND.parent / "docs/android-kiosk-setup.md").is_file()
    guide = (AND.parent / "docs/android-kiosk-setup.md").read_text()
    assert "sudo apt install adb" in guide and "dpm set-device-owner com.codeaque.launcher/.AdminReceiver" in guide
    assert "factory-reset" in guide.lower() and "no Google account" in guide
    assert (SRC / "AdminReceiver.java").is_file()
    assert '"kidsoff".equals(it.action) || "adultpin".equals(it.action) || "settingspin".equals(it.action)' in m
    rbx = m.split("private void refreshRoblox()", 1)[1].split("private void loadMoreRoblox()", 1)[0]
    assert "RobloxDiscover.newSession()" in rbx and "if (!online())" not in rbx
    discover = (SRC / "RobloxDiscover.java").read_text()
    assert "OMNI_SEARCH" in discover and "beginCategory" in discover and "EXPLORE_CONTENT" in discover
    home = (SRC / "HomeView.java").read_text()
    assert "robloxCategory" in home and "Press A to open this Roblox game" in home
    fz = (SRC / "FZone.java").read_text().lower()
    fza = (SRC / "FZoneActivity.java").read_text().lower()
    assert "roblox" not in fz and "roblox" not in fza


def test_kids_no_streams_or_all_apps():
    m = (SRC / "MainActivity.java").read_text()
    op = m.split("public void open(Catalog.Item it) {", 1)[1][:500]
    assert 'getBoolean("kidsMode", false) && Catalog.kidsBlocked(it, allowedEmus())' in op
    assert 'if (prefs.getBoolean("kidsMode", false)) { toast("Not available in Kids mode."); return; }' in m.split("private void allApps() {", 1)[1][:200]


def test_update_popup_every_resume():
    m = (SRC / "MainActivity.java").read_text()
    res = m.split("protected void onResume()", 1)[1][:600]
    assert "maybeUpdateCheck();" in res and "maybeDailyCheck" not in m and "24L * 3600" not in m
    mc = m.split("private void maybeUpdateCheck()", 1)[1][:300]
    assert "UpdateInfo.CHECK_EVERY_MS" in mc and "checkUpdate(false)" in mc and "kidsMode" not in mc and "locked()" not in mc
    cu = m.split("private void checkUpdate(boolean manual)", 1)[1].split("private void install(", 1)[0]
    assert "get(UpdateInfo.API)" in cu and "UpdateInfo.RETRY_MS" in cu
    g = m.split("private static String get(String url, String accept)", 1)[1][:200]
    assert "fetch(url, accept, out, null)" in g                         # the robust 0.10.20 fetch
    assert "snoozeUpdate(u.version)" in m and "UpdateInfo.SNOOZE_MS" in m


def test_big_kids_mode_button():
    m = (SRC / "MainActivity.java").read_text()
    c = (SRC / "Catalog.java").read_text()
    assert 'KIDS_ON = act("Kids Mode", "pad", "kidson")' in c and '"Featured", "display", KIDS_ON,' in c
    k = m.split('case "kidson":', 1)[1].split("break;", 1)[0]
    assert 'putBoolean("kidsMode", true)' in k and "askPin" not in k and "AlertDialog" not in k
    assert '"kidsoff".equals(it.action)' in m                          # leaving still needs the PIN


def test_new_app_placer_and_sort_apps():
    m = (SRC / "MainActivity.java").read_text()
    c = (SRC / "Catalog.java").read_text()
    assert "newAppsCheck();" in m.split("protected void onResume()", 1)[1][:900] and "m.newAppsCheck();" in m
    nc = m.split("void newAppsCheck()", 1)[1][:700]
    assert 'getBoolean("kidsMode", false)' in nc and '"knownApps"' in nc
    ap = m.split("private void appPlacer(", 1)[1].split("private void sortApps()", 1)[0]
    assert "Catalog.guessSection(" in ap and '"Also add to Kids mode"' in ap and "k.setChecked(false)" in ap and 'askPin("Parent PIN: add to Kids mode"' in ap
    assert '"Save"' in ap and '"Skip"' in ap and "setIcon(icon)" in ap and '"kidsApproved"' in ap and '"placed"' in ap
    assert 'case "sortapps": sortApps();' in m and 'act("Sort apps", "grid", "sortapps")' in c and 'LockPin.needsPin' in m
    assert "Catalog.applyPlacements(" in m and "Catalog.kidsMode(allRoms, kidsNew, approved, kids12(), allowedEmus)" in m
    assert 'case "installkids":' in m and 'case "kidsemus":' in m and 'case "classichome":' in m
    assert 'getBoolean("classicHome", false)' in m and 'getBoolean("classicHome", true)' not in m
    assert "Catalog.adultBrowse(" in m and "KidsPlay.ADULT" in m


def test_phoenix_theme_and_kids_themes():
    m = (SRC / "MainActivity.java").read_text()
    h = (SRC / "HomeView.java").read_text()
    pal = (SRC / "Palette.java").read_text()
    assert 'new Palette("phoenix", "Phoenix"' in pal and "PHOENIX.embers = true" in pal and "PHOENIX};" in pal
    assert "R.drawable.phoenix_bg" in h and "private void embers(" in h and '"PHOENIX"' in h
    f = AND / "app/src/main/res/drawable-nodpi/phoenix_bg.webp"
    assert f.is_file() and f.stat().st_size < 200_000
    assert 'case "kthemes": themePicker();' in m and 'case "theme": themePicker();' in m
    tp = m.split("private void themePicker()", 1)[1].split("private boolean isGamePkg(", 1)[0]
    assert "Palette.ALL" in tp and 'putString("theme", t.id)' in tp and "askPin" not in tp and "action(" not in tp


def test_home_chooser_fix_and_update_badge():
    m = (AND.parent / "android/app/src/main/AndroidManifest.xml").read_text()
    assert m.count("android.intent.category.HOME\" />\n                <category android:name=\"android.intent.category.DEFAULT") == 1
    assert m.count("<activity ") + m.count("<activity-alias") >= 1
    assert all("category.HOME" not in a.split("</activity-alias>")[0] for a in m.split("<activity-alias")[1:])   # 0.10.30
    a = (AND.parent / "android/app/src/main/java/com/codeaque/launcher/MainActivity.java").read_text()
    assert "ensureHome();" in a and "Catalog.MAKE_HOME_CMDS" in a and "Catalog.ROLE_CMD" in a
    assert "/system/bin/pm disable-user --user 0 " in a and "/system/bin/pm enable " in a and 'askPin("Hide other launchers"' in a
    assert "setApplicationHidden" in a and "isApplicationHidden" in a
    assert '"/su/bin/su"' in a and '"/system/xbin/su"' in a and "command -v su || which su" in a
    assert 'su("id"' in a and "Needs root (Magisk)" not in a
    su_fn = a.split("private int su(String cmd, StringBuilder out)", 1)[1].split("private void bootAnimDownload()", 1)[0]
    assert "suBatch(" in su_fn and "SuRun.FORM_IDS" in su_fn and "shouldRetry()" in su_fn
    assert "SuRun.stdinScript(cmd)" in su_fn  # stdin form first; exec-miss is never final
    has = a.split("private boolean hasSu()", 1)[1].split("private java.util.List<String> suBinaries()", 1)[0]
    assert "canExecute()" not in has  # unprivileged apps often cannot execute /system/xbin/su
    assert "hasWindowFocus()" in a and "pendingPopup" in a and "Catalog.updateAvailable = true" in a
    h = (AND.parent / "android/app/src/main/java/com/codeaque/launcher/HomeView.java").read_text()
    assert "UPDATE AVAILABLE" in h
