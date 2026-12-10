![CodeAque](docs/branding/codeaque-banner.png)

# CodeAque — a game launcher for your living-room PC

![CodeAque home screen](docs/screenshot.png)

**CodeAque** is a full-screen, controller-friendly "console style" menu for a Linux gaming PC.
Pick a game from a wall of big covers, press **A** (or **Enter**), and it starts.

* **Steam** games (found automatically, even on several drives) with the artwork Steam already has on disk,
* **retro and modern console games** — Atari 2600/5200/7800/Lynx/Jaguar, NES, SNES, N64, Game Boy/GBA, Genesis, Master System,
  Saturn, Dreamcast, PlayStation 1/2/**3**/PSP, GameCube/Wii/Wii U, Switch, 3DS/DS, **Xbox Classic**, Arcade/MAME, DOS, ScummVM, Amiga,
  C64, MSX, ZX Spectrum and more — through the emulators you install,
* an **Add Games** button that copies games from a **USB stick** into your library,
* **Favourites** and **Recent** lists, **search**, sorting, and play time.

> **About the name.** "CodeAque" is just the name of this personal hobby project (it was called "Atari" up to version 0.3.x and "Code" up to 0.4.6 - the old
> `atari` and `code` commands, `~/.config/atari`, `~/.local/share/atari` and the GitHub address still work, so nothing breaks when you update).
> It is **not** affiliated with, endorsed by, or connected to any company - not Atari, not Microsoft's Visual Studio Code, not anyone else.
> Console names such as "Atari 2600" appear only as the names of systems the emulators play. There are **no company logos, character art or
> trademarked artwork** in it: the CodeAque logo (`docs/branding/`) is original artwork by the project owner (made with AI tools, 1254 px), the console tiles are original vector glyphs,
> the banner is a generated neon gradient, and covers are generated placeholders unless you provide your own.
> **No games, ROMs, emulators, BIOS files, firmware or keys are included** — you need to own the games you play
> and supply your own BIOS/firmware where an emulator needs it.

| Search with a controller | Add Games from a USB stick |
|---|---|
| ![search](docs/screenshot-search.png) | ![add games](docs/screenshot-add-games.png) |
| **Emulators page** | **Setup screen** |
| ![emulators](docs/screenshot-emulators.png) | ![setup](docs/screenshot-setup.png) |

(The screenshots use made-up demo games. With no games yet you get a friendly empty screen: `docs/screenshot-empty.png`.)

## What's new in 0.10.90

- **The whole GTA V logo is visible on the F-Zone picker.** On the K56 the three tiles covered the bottom of the background art's GTA V / ONLINE logo. The picker background video and its poster are now drawn at 86% size, anchored to the top and centred, so the logo (including the FIVE V badge and the ONLINE bar) sits above the tiles. The characters' heads stay at the top. The blurred backdrop fills the gaps at the sides. The boot splash and loading screens are unchanged.

- **Screen brightness in the F-Zone.** A sun with a vertical level bar sits in the left side gap of the picker. Drag it with touch, or focus it with the controller (d-pad left from the first tile) and use d-pad up/down. It sets the system brightness (auto-brightness is switched off when you change it) and remembers the level. If Android hasn't allowed CodeAque to change system settings, it changes only the F-Zone window, so it never crashes. To allow system brightness over USB: `adb shell appops set com.codeaque.launcher WRITE_SETTINGS allow`.
- **"GTA 6" tile** next to GTA V Story, GTA Online and Cairo, with a gold COMING SOON badge and a dimmed look. It can be focused with the controller; selecting it only shows "GTA 6 is coming soon." and launches nothing.

## What's new in 0.10.89

- **F-Zone device mode.** When on, CodeAque (Home app and device owner) opens straight to a full-screen GTA splash (the story loading art, about 3 s, with the picker-loop audio) and then the F-Zone picker (GTA V Story, GTA Online, Cairo). It does this on every boot, every Home press and every return from a game. No Kids home, no other sections and no games list. Lock task stays on. It is on by default when `Build.MODEL` is `K56`. Turning it on or off needs the parent PIN: hold the gear (top right) in the F-Zone.
- **Self-update fix.** Before CodeAque installs its own signed APK it clears `DISALLOW_INSTALL_APPS` and `DISALLOW_INSTALL_UNKNOWN_SOURCES`, then puts them back afterwards (Kids: both; F-Zone device mode: unknown sources only). F-Zone device mode never applies `DISALLOW_INSTALL_APPS`. Before this, a device-owner Kids/kiosk device could fail with "User restriction prevents installing". Kids mode no longer ends the update window while the download is still running.
- **Cairo icon.** The crop is wider, so the N and O of NEO CAIRO and the top of the ankh are no longer clipped.

## What's new in 0.10.88

**The F-Zone is now a game picker over Code's looping video**, for Frances's KinHank K56.

- **Background video.** Code's `picker-loop.mp4` plays in the background and fills the screen. As supplied it jumped when it restarted, so it now plays forwards and then backwards (19.9 s). The joins at the turn and at the loop are smooth. It is re-encoded to H.264 at 1280x720 (3.3 MB) and played muted.
- **Sound.** The sound is its own looping track, `picker-audio.m4a`. It is cut from 0.7 s into Code's audio, past its fade-in from silence, so repeating it has no quiet dip. There is a small level change where it loops (it ends around -36 dB and restarts around -30 dB). The sound plays while the picker is up, stops as soon as a button is tapped, and starts again when she comes back.
- **Poster.** Until the video draws its first frame, the picker shows `loading-story.png`.
- **Three big buttons along the bottom**, over a subtle dark gradient, with a gold outline: **GTA V Story** (normal GTA, Sunshine app "GTA Story Mode"), **GTA Online** and **Cairo** (Sunshine app "Cairo"). Each opens Moonlight straight into that Sunshine app.
- **Loading screens.** After a tap, a full-screen loading image shows for about 1.5 s before Moonlight takes over: `loading-story.png` for GTA V Story, `loading-online.png` for GTA Online and Cairo. The images are compressed to WebP (about 0.55 MB each) and are otherwise unchanged.
- **Unchanged:** the kiosk lock, Code's hidden exit (hold the gear, then his PIN), and no other games, store or installed-apps list.
- **PC side:** `Install-FZone.ps1` now also adds the Sunshine app **Cairo** (`FZone-Cairo.ps1`: the Hoodlum Asylum server, then FiveM for GTAV Enhanced, on the virtual screen).

The Android APK in this release is 0.10.88 (versionCode 186), 104,895,852 bytes.

## What's new in 0.10.87

**The F-Zone on the Android launcher**: a calm, grown-up GTA screen for Frances's KinHank K56. It has no screen-time limits.

- **Splash.** About 2 s of a dark screen with a gold F-ZONE wordmark, then straight into the F-Zone.
- **Two big tiles: GTA Story Mode and GTA Online.** Each one opens Moonlight (`com.limelight`, or `com.limelight.root`) through its shortcut trampoline with the PC name (default `DESKTOP-HHDDPSC`) and the Sunshine app name, so the stream goes straight into that game without Moonlight's menus.
- **GTA only for now.** Cairo, Get Games (one-click Aptoide plus Aptoide searches) and a My Games grid are in the code but switched off, and nothing in the UI turns them on. Installed apps are never shown. Other games come in later updates that Code authorises.
- **Settings > The F-Zone:** **Start in The F-Zone** (CodeAque and Home open it), and **Lock device to The F-Zone** (parent PIN). The lock makes CodeAque the Home app (with root: `cmd package set-home-activity`) and tries to make CodeAque the device owner with root (`dpm set-device-owner`). As device owner it uses a full lock-task kiosk: only CodeAque, Moonlight and the package installer can run, Home and Recents are disabled, and the status bar pull-down is blocked. Android refuses device owner while a Google account is on the device. In that case the F-Zone falls back to screen pinning, which is unpinned while Moonlight streams and pinned again when she comes back. Pinning is weaker: Back + Recents held together can unpin it.
- **Code's exit:** hold the small gear at the top right (or long-press Select), then enter the parent PIN. The menu has **Open full CodeAque** (unlocks until the next restart), the lock and start toggles, the PC name, and Open Moonlight for pairing.

The F-Zone tile is on Featured, on its own row on the default adult home, and in Settings. It never appears in Kids mode.

**PC side** (`tools/fzone-rig/`). `Set up F-Zone streaming.bat` is one click: Windows asks for admin once, then `Install-FZone.ps1` does the rest. Every download is SHA-256 checked:

- Official **Sunshine** (LizardByte v2026.914.233613 MSI).
- **ViGEmBus** 1.22.0, so the K56's controls arrive as a virtual Xbox 360 pad.
- **Virtual Display Driver** 26.12.3 (VirtualDrivers, installed with nefcon like the project's own silent-install script). This adds a hidden 1920x1080 second screen.
- Sunshine set to stream **only that virtual screen** (`output_name` = its device id, found in Sunshine's display list). Input is **gamepad only** (`keyboard = disabled`, `mouse = disabled`), and Sunshine never changes the monitor layout (`dd_configuration_option = disabled`). The PC name is set to `DESKTOP-HHDDPSC`.
- Two Sunshine apps (GTA only for now). Any apps already there are kept. **GTA Story Mode** starts plain GTA V Enhanced, with no FiveM and any ScriptHook files parked in the existing `_gta_mod_backup`. **GTA Online** starts the same game with `-StraightIntoFreemode`. `FZone-Cairo.ps1` (Hoodlum Asylum server, then FiveM for GTAV Enhanced) is ready but not added yet. Each launch script moves the game window, borderless, onto the virtual screen, so it doesn't open on Code's monitor. If the virtual screen is missing, the script refuses to start the game. GTA's `PauseOnFocusLoss` was already `0` in `settings.xml`.

After that, Moonlight needs pairing once (see `PAIRING.txt`).

**Shared rig limits:** this is one PC with one RX 580, and only one GTA can run at a time. Starting a GTA tile closes FiveM. The stream carries the PC's normal sound output, mixed with anything Code is playing. Windows sends a controller to the focused window, so if Code is clicking around on his own screen, GTA on the virtual screen may not react to her pad until it has focus again. Code's mouse can also wander onto the hidden screen if he moves it past the edge. The plan is for the rig to become her dedicated stream PC once Code's laptop arrives.

The Android APK in this release is 0.10.87 (versionCode 185).

## What's new in 0.10.86

**A Nova Class tile on the Android launcher.** The tile uses Nova's own gold face art (no third-party logos). If the Nova Class app is installed (package `com.codeaque.nova`), the tile opens it. If it is not, it opens the latest [Nova.apk](https://github.com/hoodlumasylum/nova/releases/latest/download/Nova.apk) from the Nova GitHub releases page (`releases/latest`, not a fixed tag).

On Android, the tile is on the Featured row (classic home), on its own Nova Class row on the default adult (kids-style) home, and at the start of the Nova row in Kids mode, so students can open the class app from there.

The Android APK in this release is 0.10.86 (versionCode 184).

Untested: unit tests for the catalogue (package, latest APK URL, gold-face art, Featured / adult home / Kids row, and that an uninstalled tile does not go to Play Store) passed here. This has not been run on Code's Android phone, has not launched a live Nova Class install, and has not downloaded the APK from a phone.

## What's new in 0.10.85


**A Grok Bot tile on the PC console home and the Android launcher.** The tile uses CodeAque's own chat glyph (not a third-party logo). It is hidden in Kids mode on both platforms. CodeAque never handles a Grok Bot login or API key — you sign in inside the official app yourself.

On the PC (Linux Mint), the tile sits on the console home (the Steam / first row, after Steam Big Picture) and at the start of All Apps. If the official Linux app is installed (`grok-bot`, from the official `.deb` at [cursor.com/download/bot](https://cursor.com/download/bot)), the tile opens it. If it is not installed, the official Linux download page opens in the browser, with a short message that there is no official web chat app. Linux packages are official: `.deb`, `.rpm` and AppImage.

On Android, the tile is on the Featured row (classic home) and on its own Grok Bot row on the default adult (kids-style) home. If the official app is installed (package `ai.x.grok.bot`), the tile opens it. If it is not, it opens the official [Google Play page](https://play.google.com/store/apps/details?id=ai.x.grok.bot) so you can install it from Play Store only.

The Android APK in this release is 0.10.85 (versionCode 183).

Untested: unit tests for the official URLs, finding the Linux command, the home tile (and Kids mode hiding it), launching the installed app or opening the download page, and the Android catalogue / Kids mode checks passed here. An offscreen preview of the PC home row was rendered here. This has not been run on Code's PC, Win600, or Android phone, has not opened a live Grok Bot install or Play Store session, and has not been tried in Kids mode on his machines.

## What's new in 0.10.84


**CodeAque-only mode now starts CodeAque itself, not the Mint desktop.** The 0.10.83 update could write the LightDM auto-login file correctly, yet after a restart you were still on the desktop. The usual one-command update built the session program from the extracted folder in `/tmp`; once that folder was gone, the session could not find CodeAque and started Cinnamon instead. The session now looks up the installed start script (`~/.local/share/atari-launcher/run.sh`) at runtime and skips leftover `/tmp` paths. It also starts a session bus (so a browser can open), and writes Mint's saved session (`AccountsService` and `~/.dmrc`) to "CodeAque" so a leftover "Cinnamon" choice cannot win. If the files say CodeAque-only but this login is still the Linux desktop, Start mode says so and will repair it (it will not claim "already set"). Every logo-tap and every Yes / No / Cancel on the confirm page is written to `~/.local/share/codeaque/mode.log` and shown on screen.

**Fav Sites tiles open in the browser again.** Clicking a saved site showed "Unknown app" because the launcher treated `fav:` tiles as PC apps. They now open in the same browser as DuckDuckGo (with a fallback to Firefox or `xdg-open` if needed). Failures are logged and shown on screen. The update also adds you to the `input` group and installs a small udev rule and `steam-devices`, so `/dev/input/event*` is readable after you log out once (this was the "gamepad: not readable by this user" message).

**Steam stays running when you leave or minimise it.** Returning to CodeAque (or minimising Steam) no longer closes the Steam client, so downloads continue in the tray. Steam windows are minimised, never unmapped.

The Android APK attached to this release is unchanged (0.10.82). This PC update does not change the Android app.

Untested: unit tests for Fav Sites launch, the session script preferring the installed `run.sh`, AccountsService, confirm-page logging, Steam staying in the tray, and the install.sh gamepad steps passed here. This has not been run on Code's desktop or Win600, has not written to a real LightDM or AccountsService file, has not used a live pkexec box, and has not installed steam-devices on his machine. Please run the manual update command, then log out or restart, and see that the computer starts in CodeAque-only mode (not the Mint desktop), that Fav Sites and DuckDuckGo open a browser, that Steam stays running when you come back to CodeAque, and that if something is wrong a message appears on screen (and in `~/.local/share/codeaque/mode.log`).

## What's new in 0.10.83

**CodeAque-only mode now tells you what happened, and the update command finishes the setup.** On Linux Mint the main LightDM file (`/etc/lightdm/lightdm.conf`) can have its own auto-login lines, and those win over CodeAque's small drop-in file. Turning CodeAque-only on could look like it worked, then after a restart you were still on the Mint desktop — it felt like nothing happened. CodeAque now comments those lines out (a backup is kept) when you choose Use CodeAque only, or when you run the update with `--yes`. If anything still fails, a large on-screen message explains it. Every switch and logo-tap is written to `~/.local/share/codeaque/mode.log`. The first logo tap already shows a countdown, so you can tell the taps are counting. If the password window is not needed (the update is already running as root), the files are written without pkexec.

**The usual one-command update now installs Steam properly too.** `./install.sh --yes --autostart` (one password) adds 32-bit (i386) support, installs `steam-installer` and the 32-bit runtime libraries, installs policykit and openbox for CodeAque-only mode, and writes the session files. If one apt step fails, the rest still run and the message says what failed. **Fix Steam** also notices when `/usr/bin/steam` and `/usr/games/steam` are missing (a leftover Steam folder from the bootstrap is not enough) and offers to install steam-installer.

The Android APK attached to this release is unchanged (0.10.82). This PC update does not change the Android app.

Untested: unit tests for the LightDM conflict fix, the mode log, logo-tap feedback, Fix Steam offering steam-installer when the program is missing, and the install.sh contents passed here. This has not been run on Code's desktop or Win600, has not written to a real `/etc/lightdm/lightdm.conf`, has not used a live pkexec password box, and has not installed steam-installer on his machine. Please run the manual update command, then log out or restart, and see that the computer starts in CodeAque-only mode, that Steam's `steam` command is there, and that if something is wrong a message appears on screen (and in `~/.local/share/codeaque/mode.log`).

## What's new in 0.10.82

**DuckDuckGo is back on the home screen, under a new Fav Sites row.** On the PC console home the web browser tile had been easy to miss: it lived only in the classic Streaming list, under the name "Web Browser". It is now a clear **DuckDuckGo** tile on the Fav Sites row (and still opens DuckDuckGo in a normal browser window — CodeAque does not have its own in-page browser). On Android the DuckDuckGo tile had been dropped; the leftover "browser" action even opened Google. That is restored: DuckDuckGo opens https://duckduckgo.com/.

**You can save websites to Fav Sites.** Because browsing happens in the computer's (or phone's) own browser, there is no star button on the web page itself. On the Fav Sites row, choose **Add fav site**, then type or paste the address. On the PC, after you come back from DuckDuckGo with Esc twice, CodeAque can also offer to save the last site you visited in that window. Each saved site is a tile with the site's own icon (fetched once and kept on the device; a globe is used if none is found) and the site name underneath. Opening a tile opens that site in the browser.

**Long-press, right-click, or Y removes a saved site** (a confirm page asks first). Mouse, touch and the controller all work. **Kids mode hides the whole Fav Sites row**, including DuckDuckGo and Add fav site — there is no bypass. Fav Sites are included in Backup & Restore (0.10.81) automatically.

Untested: unit tests for add/remove, favicon cache, reading the last DuckDuckGo site from a browser profile, Kids hiding the row, and the handheld category layout passed here. The Android APK was rebuilt here. This has not been tried on Code's PC, a living-room TV, a real controller, a phone, a K56 or a Win600, and has not used a live favicon download or a real Chrome/Firefox history after a DuckDuckGo session. Please try this install and see that the Fav Sites row is on the home screen, that DuckDuckGo opens from it, that you can add a site (and, on the PC, save the last site you visited), that the tile shows an icon and opens the site, that long-press / right-click / Y can remove it after a confirm, and that the row is gone in Kids mode.

## What's new in 0.10.81

**Backup & Restore in Settings** copies what you have set up onto a USB stick, so you can move it to another CodeAque computer (such as the Win600) without doing the setup again. One big button writes a single file named `CodeAque-Backup-YYYY-MM-DD.tar.gz`. If no stick is plugged in, you can save it to Downloads. A progress bar shows while it works, and the final file size is shown at the end.

The backup includes CodeAque settings, tiles, layout, covers, Fav Sites (with site icons, when you have them), emulator saves and save states (RetroArch and the other emulators CodeAque knows), Steam game saves that live in Proton folders (for games that do not use Steam Cloud), and a list of installed apps and emulators so the other computer can reinstall them.

**Games, ROM files, BIOS, firmware, Steam game folders, passwords, keys, tokens and browser logins are left out.** Steam games still need to be downloaded again on the other computer (sign in to Steam there). Steam Cloud already keeps many Steam saves. The Xbox (xemu) hard-disk image and the Ask CodeAque model are not copied (they are large; set Ask CodeAque up again if you use it).

**Restore** finds the backup on the stick, asks you to confirm, saves a safety copy of what is already on that computer first, then puts your files back. If the user name or home folder is different, paths in settings are pointed at this computer. After that, a button can install the same programs (it asks first, and uses the usual password box). The page is built for a 1280×720 screen and works with a controller only.

Kids mode hides Backup & Restore (leave Kids mode with the parent PIN first). A terminal fallback is also included: `bash scripts/codeaque-backup.sh backup` and `bash scripts/codeaque-backup.sh restore FILE`.

The Android APK attached to this release is unchanged. This PC update does not change the Android app.

Untested: unit tests for what is included and left out (saves in, BIOS/ROMs/games/secrets/Steam libraries out), path rewriting when the home folder changes, the safety copy before restore, refusing unsafe archive paths, the Settings row (including hiding it in Kids mode), and the confirm / progress page wiring passed here. This has not been run on Code's desktop or Win600, has not written to a real USB stick, has not restored onto a second Linux Mint user, has not reinstalled apps with a real pkexec password box, and has not been tried with a controller on a 1280×720 screen. Please try this install and see that Settings > Backup & Restore can write a backup file, that the progress bar and final size appear, that Restore asks before it starts, and that your settings and saves show up on the Win600 after you plug the stick in and confirm.

## What's new in 0.10.80

**A Free & Legal search sits on the PC console home** (the Downloads row, and also on Games Store). It is a big, readable, on-screen-keyboard search: type with a real keyboard, or move the pad on the keys and press A. Mouse and touch work the same as on the other pages. It queries only three legal sources:

* the **Internet Archive** (archive.org's official advancedsearch API), limited to software, films and audio that carry a public-domain or freely licensed licence URL
* **itch.io free games**, via the official itch.io browse / search pages already filtered to free — opened in the browser, or in the itch.io app if you already have it installed
* **official Linux download pages** from a curated list (Linux Mint, Ubuntu, Fedora, Debian, openSUSE, Arch Linux, Pop!_OS, elementary OS and Zorin OS)

A result opens in the browser. When an Internet Archive item has a `.torrent` file, CodeAque downloads that official Archive torrent and hands it to **Transmission**, which is already a CodeAque tile. No second torrent app is added, and no torrent search plugins or pirate indexes are bundled or linked. There are no third-party logos — the tile uses CodeAque's own search icon.

**Kids mode hides this feature.** The tile is removed from the console home, and the page itself will not search or open results while Kids mode is on.

Untested: unit tests for the legal-only query filter, the three sources, handing an Archive `.torrent` to Transmission, Kids mode hiding the tile and the page, and the on-screen keyboard wiring passed here, and an offscreen preview of the search page was rendered here. This has not been run on Code's PC, a living-room TV, or with a real controller. It has not been tried against a live Internet Archive or itch.io session, a real Transmission install prompt, or Kids mode on his machine. Please try this install and see that Free & Legal appears on the console home (Downloads and Games Store), that the keyboard is large and usable with a pad, a keyboard or a mouse, that results come from the Internet Archive, itch.io free games and official Linux pages only, that an Archive torrent opens in Transmission, and that the feature is hidden in Kids mode.

## What's new in 0.10.79

**Steam install and Fix Steam now set up the 32-bit libraries the Steam Runtime actually needs.** On Linux Mint 22 / Ubuntu 24.04, "Couldn't set up the Steam Runtime. Are you running low on disk space?" is usually missing i386 libraries or a broken first-run runtime folder, not a full disk. CodeAque now enables i386 multiarch, installs Steam (`steam-installer`, or `steam` if that is what Mint has) plus `libc6:i386`, `libgl1:i386` and `libgl1-mesa-dri:i386`, and moves a broken `ubuntu12_32/steam-runtime` aside so Steam can rebuild it. Your games in steamapps are never deleted. A password box appears for the system packages. If that box is closed, the exact Terminal command is shown in large text.

**A large progress bar shows while Steam is installing or updating.** First the apt step, then Steam's own bootstrap / runtime download (read from `~/.steam/steam/logs/bootstrap_log.txt` and Steam's "Downloading update (x of y KB)" lines), with a status such as "Steam is downloading its update... 45%". If the exact percent is not known yet, the bar moves on its own and the latest status is still shown. If Steam's Runtime dialog appears while that download is still running, CodeAque tells you to wait — that message is often wrong mid-download.

**Steam Play (Proton Experimental) is turned on for all titles by default.** After Steam is set up, and whenever CodeAque starts (with Steam closed), it writes Steam's official `proton_experimental` default into `config.vdf` (with a backup first, and without changing a tool you already chose, or any per-game setting). Windows games can then start from a CodeAque tile with `steam://rungameid/...`. Some titles will still need a different Proton version; that is normal compatibility, not a missing setting.

**CodeAque now recognises Steam even if it is not on the usual PATH.** It looks for `/usr/bin/steam`, `/usr/games/steam` (where Mint's steam-installer puts the wrapper), Flatpak `com.valvesoftware.Steam`, Snap, and the data folders `~/.steam/steam` and `~/.local/share/Steam` (including a first-run folder that does not have steamapps yet). It launches with the matching command.

**If Steam is already running in the tray, clicking the Steam tile no longer leaves you on a bare desktop.** CodeAque asks the running client to show its window (`steam steam://open/main`, or Big Picture when that setting is on) and raises it with wmctrl or xdotool. If no window appears within about 10 seconds, CodeAque stays on screen with a message and a **Restart Steam** button (this stops the hidden client and starts it again). Games still start with `steam://rungameid/<id>`.

**Tap the CodeAque logo on the PC home screen ten times (within about five seconds) to switch start mode.** A mouse click, a finger tap, or controller A while the logo is highlighted all count. After five taps a large toast counts down ("5 more taps to switch to Linux mode", or "…to CodeAque-only mode" the other way). The tenth tap asks you to confirm, then uses the same Start mode path as Settings (password box, backups, log out or restart for it to take effect). It works in both directions. In Kids mode, leaving CodeAque-only also asks for the parent PIN first.

Untested: unit tests for the repair steps, progress parsing, Proton default, detection, window raise and restart, and the logo 10-tap confirm (including the Kids parent PIN gate) passed here. This has not been run on Code's PC, has not clicked through a real pkexec password box, has not watched a live Steam bootstrap download, and has not been tried with a real tray icon, wmctrl/xdotool on his display, a Windows game such as The Quarry, or ten taps on a real TV / controller / Kids PIN. Please try this install and see that Fix Steam / Install Steam show a progress bar, that Steam is still listed as installed after you close and reopen CodeAque, that clicking the Steam tile brings its window forward (or offers Restart Steam if it stays hidden), that Steam Play is on for all games, and that ten taps on the home logo (with a confirm) can switch between CodeAque-only and the Linux desktop.

## What's new in 0.10.78

**A USB or Bluetooth mouse can now move the tiles on the Android-style home (the bottom row as well as the top).** The category strip at the top already scrolled with a mouse drag. The game and app row at the bottom now works the same way: hover over a tile to select it (the same highlight as the controller), left-click to open it, click-and-drag to scroll the row with a smooth fling, and use the scroll wheel (vertical or horizontal). A short click still opens the tile; a drag does not. Right-click is Back, the same as the B button. The same mouse actions work on the top-bar icons (Wi-Fi, and the camera icon in adult mode) and in the list that opens from a tile.

**Kids mode is included, and the pad still works.** The parent PIN and Kids filters are unchanged. Touch, the controller and the D-pad keep their existing behaviour. The row does not fight a live drag (the same jitter-free rule as 0.10.51 / 0.10.66), and the locked top-bar geometry from 0.10.66 is unchanged.

Untested: unit tests passed, a live offscreen mouse test of the console home ran here, and the APK was built here. This has not been tried with a real USB or Bluetooth mouse on Code's PC, a phone, a K56, or a Win600. Please try this install and see that you can drag the bottom tile row like the top category row, that the wheel moves the row, that hover highlights a tile, that a short click opens it, that a drag does not, and that right-click goes back. Please also check that a controller or finger still works as before.

## What's new in 0.10.77

**The first-run setup screen (and Settings) now groups anything that still needs installing at the top.** Rows whose program is missing — Start recording (F9) when ffmpeg (or wf-recorder on Wayland) is not installed, Install emulators and apps while an essential emulator is missing, and Steam: install, rescan, drives when Steam is not installed — sit under a small **Needs installing** heading, each in a yellow box with a clear **INSTALL** tag. Rows that are already fine stay in their usual order below.

**The focused row stays obvious, even on a yellow box.** A white inner ring sits inside the yellow outline so the cursor is still easy to see. After an install finishes, that row drops the yellow box and returns to its normal place, and the cursor stays on it rather than jumping. Setup text is a little larger so it is easier to read. Controller and keyboard up/down still skip the heading and work as before.

Untested: unit tests passed and an offscreen preview of the setup screen was rendered here. This has not been run on Code's PC, a living-room TV, or with a real controller. Please try this install and see that missing items are grouped at the top with a yellow INSTALL box, that the highlight is clear on a yellow row, that a finished install puts the row back in its normal place without the cursor jumping, and that you can still move with the pad or keyboard and leave with DONE / CONTINUE or Esc / B.

## What's new in 0.10.76

**A camera icon sits in the top bar, next to Wi-Fi.** In adult mode, tap it to open the B612 camera app if it is already installed. If it is not installed, it opens B612's Google Play page (never a sideload or a bundled APK). The glyph is a generic camera, not B612's logo. Size and placement match the existing Wi-Fi icon, and the tab-strip geometry from the 0.10.66 jitter fix is unchanged.

**Kids mode hides the icon.** B612 has social and sharing features, so the simpler safe option is to hide the button in Kids mode rather than asking for the parent PIN.

**Adult first-run can install it in one tap.** There is no bundled installer. On first run, or the first time you are in adult mode after this update, if B612 is not installed, CodeAque shows a one-time "Install camera app" prompt that opens the same Play Store page. The top-bar icon keeps that Play Store fallback afterwards.

Untested: unit tests passed and the APK was built here. This has not been run on a real phone, a K56, or a Win600. Please try this install and see that the camera icon appears next to Wi-Fi in adult mode, opens B612 or its Play page, stays hidden in Kids mode, and that the first-run prompt appears once in adult mode when B612 is not installed. Please also check that the top bar does not jitter when you swipe the game row.

## What's new in 0.10.75

**The Listening / Mic button no longer flickers in a loop.** On 0.10.74 the right-hand button flipped between "Listening" and "Mic" several times a second, the meter flashed, and nothing was ever transcribed — even with no screen recorder. The cause was in the app: after a recognizer error (often an instant CLIENT or BUSY from cancelling and starting in the same moment, or the offline recognizer failing at once), the hands-free loop restarted immediately and never gave up. Starting also cancelled an idle recognizer and started it again, which races and fails instantly.

**Restarts now back off, then stop.** A quiet immediate restart is only used for no-match or speech-timeout after a real listen of about a second. Instant errors wait 300 ms, then 1 s, 2 s, 4 s, and after five quick failures the loop stops on "Tap Mic to talk" (or "Mic busy, another app may be using it" for busy/audio). The Listening / Mic display is held for 300 ms so it cannot flash. Error codes are written to the log; long-press the version line in Chat to show them on screen.

**One recognizer, no start/cancel race.** The SpeechRecognizer is kept and reused. It is destroyed only when it must be replaced. A start is delayed a short moment after a cancel, and a second start is ignored while one is already in flight. If the offline-preferred recognizer fails instantly, Chat switches to online once and stays there. The hidden-listen service is not allowed to run while Chat is open.

0.10.71–0.10.74 fixes (no listening during TTS, phone-voice fallback in 400 ms, first-word handling, longer endpoint, adult-safe small talk, tolerant maths) are unchanged.

Untested: unit tests passed and the APK was built here. This has not been run on a real phone, a K56, or a Win600. Please try this install and see that the Mic button stays steady, words are transcribed, and a failure shows "Tap Mic to talk" instead of flickering.

## What's new in 0.10.74

**She no longer listens to herself.** 0.10.73 opened the mic about half a second before Heart was *estimated* to finish. That estimate used how much audio had been written so far, so it fired on the first AudioTrack chunk — often four to eight seconds before any sound played. The status went back to Listening, and she transcribed her own reply ("s is", then "s sure about that you can ask me…") on top of his words. The mic now opens only after real playback-completion (AudioTrack / system TTS onDone). Transcripts that fuzzy-match her last reply are discarded.

**Replies start speaking quickly.** Heart (Kokoro) was taking four to eight seconds to synthesise a line on his phone. If Heart has not started audio within about 400 ms, the same line is spoken at once with the phone's TextToSpeech. Heart is still used when it starts in time. A short tail of silence is written at the end of playback so the last syllable is not cut off.

**Only one thing may hold the mic.** Starting the recognizer a second time, or leaving the hidden-listen service's AudioRecord running, could raise the system toast "Another app is using the microphone." Chat now releases that service's mic immediately, will not cancel-and-restart a recognizer that is already listening, and only one SpeechRecognizer or AudioRecord is allowed at a time.

**A stray leading "s" is dropped.** "What's eight times eight" and "I'm not sure" were coming through as "s eight times eight" and "s sure about that" — the first word was clipped, and leftover echo was kept. Leading one-letter ASR junk is stripped, and "You said …" is cleared at the start of each new turn.

**"seven time sever" is 49.** The maths intent now treats "time" as "times" and number-word slips such as "sever" as "seven".

0.10.71–0.10.73 fixes (first-word buffer after she *has* finished, longer endpoint, adult-safe small talk, no mid-conversation onboarding, no "brain isn't ready" line, Roblox fuzzy match, identical speech and bubble) are unchanged.

Untested: unit tests passed and the APK was built here. This has not been run on a real phone, a K56, or a Win600. Please try this install and see that she does not transcribe her own replies, speech starts within about half a second, "what's eight times eight" and "seven times seven" are answered in full, and the "another app is using the microphone" toast does not appear from Nova herself.

## What's new in 0.10.73

**Listening keeps the first words.** The mic now opens about half a second before she finishes speaking, so the start of a line such as "I'm fine" or "let's play" is not clipped. A clear "Your turn" cue is shown only when it is truly his turn.

**She waits longer after he pauses.** A turn no longer ends about a second after a short word such as "You…". The silence window is about 1.8 seconds (a little longer for a single short word), and a minimum utterance length is required.

**Replies match the conversation.** "I'm fine thank you" (even heard as "on fine thank you") and "let's play with me" are small talk, answered at once. A very short or unclear line such as "u" gets "Sorry, I missed that. Say it again?" — not the first-time onboarding greeting mid-chat. Adult mode never says "ask a grown-up". The same fallback is not repeated twice in a row. Chat keeps the last few turns so she knows this is mid-conversation.

**Simple lines do not wait on the brain.** Built-in intents answer immediately. The on-device brain is only used for open questions, still with a short budget.

**No long pause in the middle of a short reply.** Short answers are spoken as one utterance, so Heart does not leave a multi-second gap between "I'm not sure." and the next sentence. The reply bubble can scroll so the full text is visible.

0.10.71–0.10.72 fixes (Roblox fuzzy match, identical speech and bubble, Heart pre-warm, no "brain isn't ready" line) are unchanged.

Untested: unit tests passed and the APK was built here. This has not been run on a real phone, a K56, or a Win600. Please try this install and see that the first words are kept, she does not cut him off after a short "you", simple lines such as "I'm fine thank you" are answered at once without "ask a grown-up" or a long Thinking… pause, and speech has no long gap in the middle of a short reply.

## What's new in 0.10.72

**She never says "my thinking brain isn't ready yet".** If the on-device brain is missing or still loading, she answers at once from built-in game knowledge, small talk, or a short friendly best-effort line. If the brain is already loaded, it has about two and a half seconds to answer; after that she falls back. The model is preloaded when the app starts and is kept in memory. Chat shows "Thinking…" only briefly — never a long stall.

**Listening stays with you.** After she finishes speaking, the mic opens again in about a fifth of a second, and the recognizer is kept warm instead of being torn down each turn. Partial words appear live in the bubble. A timeout or "no match" restarts listening quietly, so you should not have to repeat yourself. Offline / on-device recognition is preferred when the phone has it, with an automatic fallback if that path fails.

0.10.71's Roblox fuzzy match, identical speech and bubble, and Heart pre-warm are unchanged.

Untested: unit tests passed and the APK was built here. This has not been run on a real phone, a K56, or a Win600. Please try this install and see that she never says the brain isn't ready, a question gets a quick answer, and you can talk after she finishes without repeating yourself.

## What's new in 0.10.71

**"Tell me about Roblox" works even if the on-device brain is not loaded.** 0.10.70 answered a common question with "my thinking brain isn't ready yet" because the Gemma file is not bundled (it is an optional ~800 MB download). On a phone that already had the file, load could still be in progress, or skipped when free RAM looked tight after Heart was loaded, and Chat bailed out immediately instead of waiting or using a built-in answer. Chat now answers well-known games from built-in knowledge, waits for an in-flight load, tries to load a file that is already on the phone even if free RAM looks tight, and shows "Getting my brain ready…" (with a real download percent when a download is in progress). If the brain is not on the phone, a grown-up can download it in the Nova tab.

**Misheard game names are matched.** Leading ASR noise such as "o" or "ut" is stripped, and names like "roe box", "robecks", "row blocks", and "mine craft" are mapped to Roblox and Minecraft.

**Speech starts sooner, and matches the bubble.** The 14-second gap was Heart synthesizing a long fallback as one job before any audio. Heart is pre-warmed after load, the first sentence is spoken at once, and the spoken line is the same string as the pinned bubble. Quote marks are dropped for TTS (they were truncating words inside a quoted span) and the fallback no longer uses quotes or a long tail that was clipped from the bubble.

Untested: unit tests passed and the APK was built here. This has not been run on a real phone, a K56, or a Win600. Please try this install and see that "tell me about Roblox" (including a misheard "roe box") gets a game answer at once, the spoken line matches the bubble, and speech starts without a long pause.

## What's new in 0.10.70

**Chat answers what you actually said.** "Uh, how are you?" was heard as "u how were you" and Nova still replied with a hello. Filler words (uh, um, u, so) are stripped first. A greeting match only fires when the whole line is a hello — not because it contains a greeting-ish word. How are you, what's your name, what can you do, thanks, and bye have short kid-safe replies. Anything else goes to the on-device brain; if that brain is not loaded, she gives a helpful fallback that repeats what she heard, not another greeting.

**Listening ends about a second after you stop talking.** The old 1.2 s silence end often never fired because the silence gate sat above the room noise, and the phone's own recognizer was not stopped when it returned a final result. The noise floor is now learned from the room, listening stops 1.2 s after the last speech, and a final result from the system recognizer ends the turn at once.

**Tapping Mic while she is speaking starts listening.** It no longer repeats the previous prompt or the greeting. The Mic meter follows the live input on both listeners. The "Listening..." pill and the status line follow the real state (listening, thinking, or speaking). Contractions such as "I'm" are spoken correctly (curly apostrophes are straightened for Heart and the phone voice). The "another app is using the microphone" warning only appears when the mic is truly silent, not just because a screen recorder is on.

Untested: unit tests passed and the APK was built here. This has not been run on a real phone, a K56, or a Win600. Please try this install and see that "how are you" gets a real reply, listening ends soon after you stop talking, a Mic tap during a reply starts a new listen, the meter moves, the status pill is honest, and "I'm" is spoken.

## What's new in 0.10.69


**Installing the built-in listening pack no longer resets the app or leaves it stuck on the splash.** After the 75 MB speech pack finished downloading, Chat started the built-in listener straight away and loaded the native model in-process (often on the screen thread). On some phones that load aborted the app (a native crash or a memory kill). The next start could then stick on the splash. The pack is now loaded only when you tap Mic, in the background, with a time limit. A marker file is written before native init and cleared after it, so if the app dies mid-load the next start marks that pack bad and skips it. The launcher falls back to the phone's own listener, and Chat offers "Download again" or the older, smaller 45 MB pack. Model file names are checked (encoder, decoder, joiner, tokens, int8). The download still streams to disk. The model is still never bundled in the APK.

Untested: unit tests passed and the APK was built here. This has not been run on a real phone, a K56, or a Win600. The first Mic tap after installing the pack may still crash once on a tight-memory phone; the next start should open home and skip the bad pack. Please try this install and see that home appears after the splash, and that talking still works with the phone's listener if the built-in pack is skipped.

## What's new in 0.10.68


**The launcher opens past the splash screen again.** After 0.10.67 some phones stayed on the CodeAque logo (the system splash) and never reached home. Opening Chat had started loading Nova's voice and on-device brain on a background thread, but the main thread then waited on the same lock to ask "is it loaded yet?" while building her panel — so the first frame never arrived, especially if the 360 MB voice pack was already on the phone. Home now paints first. Nova, speech files, Heart and the on-device brain start afterwards on background threads. The UI never waits on those loads, and a Nova failure cannot stop the launcher.

Untested: unit tests passed and the APK was built here. This has not been run on a real phone, a K56, or a Win600, and no emulator was available here to confirm the first frame reaches home. Please try this install and see that home appears after the splash.

## What's new in 0.10.67


**The Mic button works again.** On 0.10.66 the pinned reply ("Speaking… Hi, I'm Nova!…") was drawn on top of the text field and the Mic button on the short landscape Chat card, so taps never reached the button. The reply now has its own space above the input row, does not intercept touches, and the Mic hit target is at least 48 dp. The version label, mic meter, and listen status stay in that reserved bottom area so they still fit. Tapping Mic always toggles listening: it cancels a greeting or reply if one is in the way, the button shows **Listening**, and if the system recognizer fails to start she shows a short message and tries built-in listening.

**She listens after the greeting, and she does not tell jokes on her own.** Opening Chat no longer flashes "Listening…" for a second and then go quiet. After she finishes saying hello, she starts listening and stays in that state. Jokes only happen if you tap **Tell me a joke** or clearly ask for one — her own greeting cannot trigger one, and she will not speak over you.

**Kids mode is tuned for a 6-year-old.** Replies are very short, simple, warm and encouraging, with easy words. She is patient with unclear speech, gentle with simple maths and spelling, playful but safe, and will suggest asking a grown-up when something is risky. If a child is rude or swears, she stays calm, says "let's use kind words", does not repeat the swear words, does not scold, and keeps helping. The playtime line is only for a real playtime or screen-time question.

Untested: these changes were unit-tested and the APK was built here. They have not been tried on a real phone, a K56, or a Win600. Tapping Mic on the short landscape Chat card, listening after the greeting, the joke change, and the 6-year-old persona on a device remain untested.

## What's new in 0.10.66

**The top category row no longer shakes while you swipe it.** In 0.10.65 the icons and labels were redrawn every frame of a horizontal swipe at a fractional Y, and the selected tab grew and shrank (which also moved its label). That made the whole strip crawl up and down by 1–2 pixels until the row came to rest. The game row was already steady — while it scrolls, the rest of the home is frozen as a snapshot. The category row has to move, so this build locks it instead: a fixed row height, a fixed icon size, one-line labels at one size, pixel-aligned Y, and widths measured only when the list or the screen size changes, not on every scroll frame. Kids mode uses the same tab strip, so it gets the same fix. This is a custom-drawn row, not a RecyclerView.

**Listening waits for you to finish talking.** She no longer cuts off after a fixed 5-second window. Built-in listening now uses end-of-speech: it keeps the mic open while you talk, stops about 1.2 seconds after you go quiet, and allows up to about 15 seconds. If the phone's own speech service returns words, those are preferred; built-in listening is the fallback, with a better English model (about 75 MB, downloaded if you want it).

**"What is eight times eight" is no longer treated as playtime.** Canned replies only match whole words or phrases, with a confidence check, so the word "times" does not trip the "If play time is finished…" line. A small arithmetic helper answers things like "eight times eight" and "what's 5 plus 3" (including number words, and tidying slips such as "S EIGHT TIMES EH"). Anything that is not a confident canned match is sent to the on-device brain when it is available.

**You can read her reply while she speaks.** The answer stays pinned in Chat, not only in a scrolling area that was clipped to nothing on a short landscape window. Built-in transcripts are shown in lowercase.

**"Another app is using the microphone" is only for a truly silent mic.** If the level meter is moving, that message is not shown — it was a false alarm when the capture was not actually all zeros.

Untested: these changes were unit-tested and the APK was built here. They have not been tried on a real phone, a K56, or a Win600. The still category row, 1.2-second end-of-speech listening, the new 75 MB listening pack, arithmetic answers, pinned reply text, and the silent-mic warning on a device remain untested.

## What's new in 0.10.65

**The greeting starts at once.** Opening Chat no longer sits on "Thinking…" for a long silent wait. Nova speaks a canned greeting (no on-device brain, no Grok) and shows **Speaking…** while she talks, never Thinking. Heart and the on-device brain warm up in the background when the app starts, so they are ready for later replies. If Heart is still loading, that first greeting may use the phone's voice so it is not silent.

**Replies are shorter and start sooner.** A simple "Hello" gets an instant canned reply. The on-device brain is capped at 40 tokens. As soon as a longer answer is ready, she speaks the first sentence and then the rest. While she is actually thinking, the status shows elapsed time, for example "Thinking… 3s".

**The mic meter is live.** It is driven from the system recognizer's RMS and from the built-in listener's AudioRecord levels, and it decays toward empty when levels stop arriving, so a stuck yellow block can no longer look like a live meter.

**Built-in listening is the default once it is downloaded**, and it listens for about 8 seconds with end-of-speech detection. If the system recognizer hears nothing, she switches automatically; if the pack is not downloaded, Chat offers "Get built-in listening" with one tap, above the meter so a short landscape window cannot clip it. If our own AudioRecord reads only silence, Chat says "Mic is getting no sound. Another app may be using it". The Chat title no longer wraps to one letter per line.

Untested: these changes were unit-tested and the APK was built here. They have not been tried on a real phone, a K56, or a Win600. Instant greeting with a cold Heart load, the live mic meter on a device, automatic 8-second built-in listening, all-zero mic detection while a screen recorder is running, and first-sentence streaming of a longer reply remain untested.

## What's new in 0.10.64

**Built-in listening is the obvious path in Chat.** "Get built-in listening" stays on the Chat screen whenever the pack is not downloaded, above the fold, with a visible mic level bar (a labelled Mic meter with a gold outline, so it is not a dark strip on a dark card). On a short landscape Chat window, those controls were previously clipped under "Get speech service". The Play Store button is now a secondary control in the scrolling area. Chat and Nova's tab show a **CodeAque 0.10.64** version label so a screenshot can confirm the installed build.

**A deaf or busy system recognizer falls over sooner.** If the phone's speech service starts but hears nothing, she switches to built-in listening after one empty try when the pack is downloaded, instead of five. If the mic is busy (a screen recorder is a common cause), she still pauses her own hidden-listen service and tries once more; if it is still busy and built-in listening is on the phone, she switches to that automatically.

**The installed Google speech service is used correctly.** "Get speech service" is hidden when Speech Recognition & Synthesis (or any recognition service) is already on the phone. The default system recognizer is tried first; the on-device one is only a later retry, because that on-device engine can report itself available with no English pack and then listen in silence. If that service still returns nothing, she falls over to built-in listening when the pack is downloaded.

**Heart stays on once it is downloaded.** A slow first load no longer trips the 12 second reply timer and hands the next line to the phone's voice. Timeouts and a failed synth retry Heart, or show the error; they never mix Heart and the phone's voice in one conversation.

These changes were unit-tested and the APK was built here. They have not been tried on a real phone, a K56, or a Win600. The new Chat layout on a short landscape screen, automatic fallback to built-in listening when a screen recorder holds the mic, the version label on a device, using the installed Google speech service without the on-device-first path, and Heart staying on for every line on a phone remain untested.

## What's new in 0.10.63

**Listening no longer depends on Google.** If this phone has no speech service (common without the Google app), or the system recognizer keeps failing, Nova can use a built-in offline listener. It is a small English model (about 45 MB) that you download when you want it, the same way as her voice — it is not stored in the app. Chat and Nova's tab say why she is not hearing you, for example "No speech service on this phone, using built-in" or "Mic permission denied", and a mic level bar shows whether the microphone is actually open. If the mic was not allowed and the system will not ask again, you get an Open Settings path.

**The system recognizer is tried more carefully.** On Android 12 and newer she will use the phone's on-device recognizer when it is there. She asks for English as en-GB, then en-US if that fails. She no longer starts with "prefer offline", which silently failed on phones with no offline language pack. After five empty tries she falls over to the built-in listener if it is downloaded, instead of only showing "Tap Mic to talk". "Mic is busy" first releases Nova's own hidden-listen service and tries once more, so that service cannot sit on the mic and look stuck.

**She no longer vibrates.** Opening, moving, pinching, or hiding Nova does not use haptic feedback. Muting the recognizer start beep no longer turns notification volume to zero (that put many phones into vibrate mode, so the start cue buzzed). It uses silent mode for a moment and always restores your ringer. The hidden-listen and Screen Time notification channels also have vibration turned off.

These changes were unit-tested and the APK was built here. They have not been tried on a real phone, a K56, or a Win600. Built-in listening (model download, AudioRecord, and recognition quality), the on-device system recognizer, the mic meter on a device, and the silent-mode beep mute on a phone remain untested.

## What's new in 0.10.62

**Listening no longer flashes on and off.** While hands-free mode is on, the Listening chip stays put between recognizer restarts, instead of hiding every time a silence timeout or "no match" comes back. Restarts wait 300 ms at first, then back off up to 2 seconds if she keeps hearing nothing. After five empty tries she stops and shows "Tap Mic to talk" — tap Mic to start again. The start beep is muted while the recognizer starts (system and notification volume only, and it is always restored). She never restarts the mic while she is speaking or thinking.

These changes were unit-tested and the APK was built here. They have not been tried on a real phone, a K56, or a Win600. The steady Listening chip, the backoff, and start-beep ducking on a device remain untested.

## What's new in 0.10.61

**A conversation that can last more than one turn.** Each reply path releases its locks, even if Heart is slow or fails. If a reply takes too long she says a short fallback and listens again. While she is working you will see **You said: …** and **Thinking…**. What you are still saying appears in a live caption, not in the input field, so the field cannot jump on its own. The mic waits 1.5–2 seconds of silence before it stops, so a question is less likely to be cut off.

**A clear message when the mic is busy.** If another app is using the microphone (a screen recorder is a common one), she shows: "Mic is busy, maybe screen recording? Tap Mic to try again", and she does not keep retrying in a loop.

**Her mouth moves with Heart.** The jaw follows the real loudness of the audio that is playing, timed with the playback head, so it opens and closes with the words.

**The portrait and the Heart tag stay put.** Listening and status changes no longer rebuild or shift the Chat layout, so her face does not twitch and the tag does not flicker.

**"Find a game."** The greeting says "find a game" (not "find a games"), and the line she speaks is the same as the line on the screen.

**Adult mode scrolling is smoother.** Covers are decoded and rounded on a background thread into a size-stable cache, and heavy glows pause during a fling. The grown-up home keeps its busy look when it is still.

These changes were unit-tested and the APK was built here. They have not been tried on a real phone, a K56, or a Win600. Heart mouth sync and the multi-turn loop on a device, and adult-home scroll feel on a phone, remain untested.

## What's new in 0.10.60

**One voice at a time, and no looping intro.** Opening Chat or asking a question starts a single utterance. A new line cancels any leftover on-device job and the phone's text-to-speech, so she cannot talk over herself. After she finishes, the mic stays closed for a short moment and anything that matches the line she just said is ignored, so her own speech cannot restart the same greeting.

**The Chat field and suggestion chips stay put while she is talking.** Heard results and chip taps are not applied mid-speech, so "Hello" cannot jump to "How do I play?" while she is still answering.

**You can see which voice is speaking.** A small Heart or Phone voice tag is shown next to her while she talks (and in the Chat header). If Heart is downloaded but cannot start, the real error is shown in Chat and she falls back to the phone's voice.

These changes were unit-tested and the APK was built here. They have not been tried on a real phone, a K56, or a Win600. Heart load and playback on a device, and the on-screen engine tag during speech, remain untested.

## What's new in 0.10.59

**The Install button stays until you install.** If a new CodeAque is ready, an Install bar stays on the home screen and in Kids mode until the installed version is no longer older than the one offered. It comes back after a restart. Later or Back only closes the pop-up; the bar does not time out or hide for a few hours.

**Listening works when the phone has no speech service.** Chat always has a Mic button for tap-to-talk. If this phone has no recognition service (common without the Google app, or on a custom ROM), you will see: "No speech service on this phone - install Speech Recognition & Synthesis from Google from Play Store", with a button that opens that Play Store page. If the in-app recognizer is missing but the system speak-now screen is there, Mic uses that instead. The mic asks for permission first. Listening and errors are shown on the Chat screen. After she finishes speaking, listening starts again even if the speech engine never sent a "done" callback (that used to leave the mic stuck off). English (en-GB) is requested so a phone whose language is not English still listens in English.

**Heart sounds like English.** The on-device voice is loaded with the US English lexicon (`lexicon-us-en.txt`) and language `en-us`, and the speaker is the official Heart id (3) for the v1.0 multi-lang model — not a Chinese `zf_*` voice. Playback uses the model's own sample rate (24 kHz), mono 16-bit. The phone's fallback voice is forced to English (UK, then US) and will not switch to the phone's default if that default is not English.

These changes were unit-tested and the APK was built here. They have not been tried on a real phone, a K56, or a Win600. Heart speech on a real device, SpeechRecognizer on a phone with no Google app, and the system speak-now fallback remain untested.

## What's new in 0.10.58

**Nova stays in CodeAque.** The over-other-apps bubble is gone, so she no longer blocks the game under her. A leftover overlay from 0.10.57 is stopped when you install this update. (Display over other apps may still be asked for Screen Time Strict mode, which is separate.)

**Double-tap hides her.** A single tap still opens Chat immediately. A second tap hides her until you turn **Show Nova** on in the Nova tab (also in Kids mode). You will see: "Nova hidden - turn her back on in the Nova tab."

**Listen after Type instead.** Tapping Listen (when you leave text mode) hides the keyboard, asks for the mic if needed, and starts hands-free listening (after she finishes speaking). Soft mic errors restart the recognizer.

**Optional: Keep listening while hidden** (off by default), in the Kids Nova tab and in Grown-ups > Nova. If you turn it on and then hide her, a "Nova is listening" notification can keep listening even in a game. She answers by voice only and is not drawn over the game. Stop on the notification, or turn the switch off, ends it. This has to be started while CodeAque is open.

**Heart voice actually used once downloaded.** 0.10.57 only used Heart if the engine was already loaded, so after a download or restart she kept the phone's voice. She now loads Heart when the pack is on disk, without a restart. Nova's tab shows **Using phone voice**, **Downloading x%**, **Heart ready**, or **Heart failed: reason**, plus **Test voice** (it tells you which engine spoke) and a **voice speed** slider. Heart defaults to 0.85 (a little slower); the phone's voice defaults to 0.90.

These changes were unit-tested and the APK was built here. They have not been tried on a real phone, a K56, or a Win600. Background SpeechRecognizer while a game holds audio focus varies by phone and is untested. Heart load and mouth sync on a real device remain untested.

## What's new in 0.10.57


**She speaks straight away, and her mouth moves.** Until Nova's own voice is downloaded, she uses the phone's text-to-speech, and she does that even if the download is missing or the on-device engine cannot start. Her mouth moves whenever she is speaking, from a talking timer (and from the playback volume once her own voice is installed). Opening Chat no longer starts the mic while she is still saying hello, which could stop the phone's voice and freeze her mouth.

**A clear button to get her voice.** If her own voice is not on the phone, Chat shows a short note and a "Get Nova's voice" button, with download progress and an error if it fails. The same download is at the top of Grown-ups > Nova, not hidden under the long explanation.

These changes have not been tried on a real phone, a K56, or a Win600. The listen-while-speaking guard, the system-TTS fallback rule, and the mouth timer were unit-tested here. Real-device speech, the 360 MB download, and mouth sync on a phone remain untested.

## What's new in 0.10.56


**Nova's own voice.** A grown-up can download Nova's voice in Grown-ups > Nova (about 360 MB, not bundled in the app). The default is a warm American English voice from the Apache-2.0 Kokoro model (Heart). Bella and Emma are optional extras that use the same download, with a Preview button. Until it is downloaded, or if it cannot load, she uses the phone's text-to-speech. Her mouth still moves with the speech (from the playback volume for the new voice). This is Nova's voice only.

**On-device brain.** Smarter Nova can optionally download Google's Gemma 3 1B model (about 800 MB, accepted under the Gemma Terms of Use in Settings). She still only presents as Nova. Answers go through a kid-safe prompt and filter; if the model is missing, the phone is too weak, or an answer is not safe, she falls back to her local set and a short Simple English Wikipedia fact when that is turned on.

**The black circle is gone.** The leftover dark studio fringe around Nova's cut-out is removed, and there is no gold ring, drop shadow, or rectangle behind her — only her face and hair, with the small speaker button kept. Tapping anywhere outside a text field and the keyboard (game tiles, background, tabs, Nova's chat except the field) closes both the system keyboard and the custom CodeAque keyboard.

These changes have not been tried on a real phone, a K56, or a Win600. Layout, the kid-safe filter, and previews were checked here only. On-device voice, mouth sync from playback, model download, Gemma on a real phone, and IME hide on a device remain untested.

## What's new in 0.10.55


**Search for a game fits.** The Kids Search bar is a comfortable height, with the placeholder and typed text sized to sit in the middle with padding, including on a short landscape phone. The category chips stay under the bar and do not overlap it. The same field is only on the Kids Search tab (grown-up home has no shared search bar).

**She listens when text mode is off.** If Voice talk is on, opening Chat starts a hands-free conversation: she greets you, then listens without a button press, and listens again after each answer. She pauses the mic while she is speaking so she does not hear herself. A gold Listening… label in Chat and a pulse on her bubble show when she is listening. If the mic permission is missing, she asks once. Tap Type instead or Back to type, or Close to leave.

**You can put the keyboard away.** After typing in Search, in Nova Chat, or in another pop-up field, Done or Enter, Back, a tap outside the field, or controller B closes the keyboard. The custom CodeAque keyboard (used when the system one does not appear) has a visible Hide key, and GO also puts it away. The system IME is closed with hideSoftInputFromWindow.

These changes have not been tried on a real phone, a K56, or a Win600. Search-bar layout, keyboard hide paths, and the listen loop were unit-tested or previewed here only. Hands-free listening, the mic permission, and IME hide on a real device remain untested.

The on-device kid-safe model arrived in 0.10.56.

## What's new in 0.10.54

**No PIN for CodeAque updates in Kids mode.** Wi-Fi & Update, and the "New update ready" popup, can install a CodeAque update without the parent PIN. Settings, leaving Kids / adult mode, installing other apps, raw Play, sideloading, Screen Time, and changing Kids vs Kids 12+ still need the PIN. The 10-minute installer window still opens so Android can finish the install. A device still on 0.10.53 has to enter the PIN once to install 0.10.54; after that, later CodeAque updates in Kids will not ask. Devices on 0.10.48 still cannot update from Kids (installer bounce) — leave Kids, Update, then turn Kids back on.

**No PIN to enter Kids mode from the home screen.** The Kids Mode tile and Settings > Kids mode turn on the last-used Kids / Kids 12+ profile with no PIN and no extra question. Leaving still needs the PIN. Changing the profile stays PIN-protected.

**She can move.** Dragging Nova starts as soon as a finger moves past the usual touch slop, so a real swipe on the bubble moves her (0.10.53 often cancelled that move). Tap, double-tap (~250 ms) and pinch still work. She still snaps to the nearest left or right edge and remembers the spot.

**Ask works in Chat.** The Ask and Close buttons sit under the answer, with a 48 dp touch target. Taps on Ask, chips, the text field and the mic go to those controls instead of being eaten by the overlay.

**Voice talk.** A Mic button in Chat uses the phone's own speech recognizer (offline if the phone has the pack, otherwise it may use the network recognizer). Recognised words go through the same kid-safe Ask path, and she speaks the answer if voice is on. She only listens while the mic is active. Grown-ups > Nova has a Voice talk on/off switch (default on). The first use shows a short explanation, then Android's mic permission. If the recognizer or permission is missing, you can still type.

**Smarter Nova.** When a learning question is not already in her local set and Smarter Nova is on (default on, Grown-ups > Nova), she can look up a short fact and keep only one or two kid-safe sentences. If it is unsafe or the lookup fails, she says she is not sure and suggests asking a grown-up. No account, no API key, no model picker. She always introduces herself as Nova. Licence credit for Simple English Wikipedia (CC BY-SA) is in About, not in Kids Chat. An on-device model is not in this build; that is planned for 0.10.56.

**No round circle around her.** The bubble is a cut-out of her portrait with a soft edge and a light shadow, at the corner, after a drag, and in the large pinched-out view.

**Mouth and face.** While she speaks, the talking-mouth is driven by TTS start/end callbacks (unique utterance ids, posted to the UI thread) with a duration fallback if a phone never fires those callbacks. She also blinks, idles with a soft smile or a slight brow raise, and her hair and shoulders sway a little.

**A more natural voice.** She picks the best on-device English voice she can find (UK if the phone has one, preferably a female voice), with a slightly warmer pitch and an unhurried rate, and short pauses between sentences.

**Double-tap tucks her into a corner.** She stays visible, just smaller, in the nearest corner. Tap the tucked bubble to bring her back. Hide in Chat, or Hide Nova in the grown-ups Nova section, leaves the gold edge tab. Turn Show Nova off to hide her completely (no tab).

**Opens in voice mode.** If Voice talk is on, opening her greets you and then listens. After she answers she listens again, so you can have a back-and-forth. Tap Type instead or Back to type in Chat, or Close to leave. The Mic button also starts or stops the loop.

**Full flowing hair.** The portrait crop is wide enough to keep her braids and feather in frame, with a subtle sway.

**Nova section.** Grown-ups Settings has a Nova row: Nova (the full panel), Show Nova, Voice talk, Smarter Nova, Hide Nova, and Show Nova over other games (that last one still needs the parent PIN).

These changes have not been tried on a real phone, a K56, or a Win600. Drag, Ask, the mic, Smarter Nova lookups, the mic permission, TTS mouth-sync, the chosen voice, the conversation loop, tuck, and Hide were unit-tested or previewed here only.

## What's new in 0.10.53

**Nova in Kids mode.** The corner bubble is shown on the Kids home as well as in Adult mode. In Kids mode she only talks about finding and playing games, the Learning tab, and clean jokes. She does not give Settings, PIN, or how-to-leave-Kids help, and she does not send anyone to a link. A parent can still hide the bubble in Settings > Nova. The optional overlay over other games stays off in Kids mode.

**She talks.** In Kids mode, opening Nova greets the child out loud (system text-to-speech) and she speaks her replies, with a talking-mouth animation made from her own portrait (soft, cross-faded lip frames — not a drawn oval). Sound is on by default; mute is on the bubble and in her panel.

**Tell me a joke.** A button tells a pre-written, offline, age-6-friendly joke (no insults, toilet humour, scares or religion) and speaks it aloud.

**Chat panel.** The open panel is titled Chat (not Nova). It uses a glassy dark card with a soft gold edge so it sits closer to the home tiles.

**Move her about.** Long-press the bubble, then drag her. She snaps gently to the nearest left or right edge and remembers the spot. A swipe that moves before the long-press is not a drag. A swipe that starts on the bubble cannot be handed to the game row (she sits above the home), so start a row scroll off the bubble.

**Tap for voice.** A single tap on the bubble turns her voice on, opens Chat and speaks a greeting. Tap again and her voice goes off and Chat closes. In the large (pinched-out) view, the second tap only mutes; pinch in or Back to shrink. The Sound on / Muted control (and the speaker badge) can mute or unmute without closing Chat. A second tap within about 250 ms is a double-tap instead, so the single-tap action waits that beat.

**Pinch to make her big.** Pinch out on the bubble or the open Chat panel for a large portrait plus Chat, nearly full screen. Pinch in to shrink back to the bubble. A second finger on her starts a pinch and no longer cancels a drag mid-way.

**Double-tap to hide.** Double-tap the bubble to hide her. A small gold tab stays on the edge she was on; tap the tab to bring her back. Grown-ups > Nova has a Show Nova toggle. Turning that off hides her completely (no tab). Turning it back on also clears a double-tap hide so she appears again.

These changes have not been tried on a real phone, a K56, or a Win600.

Devices already on 0.10.48 cannot update through Kids-mode Update: use the parent PIN to leave Kids mode, then Update, then turn Kids back on.

## What's new in 0.10.52


**Nova on the Android home.** A corner bubble uses Nova's original portrait, with a light Canvas blink, gaze and breathing animation that is not on the game-row scroller. Tap to expand or collapse an offline helper that can answer simple CodeAque questions (updates, Kids mode, search, Screen Time, the PIN). No account, no API keys, no data collection. System text-to-speech only, if you use Hear it.

**Nova over other games is optional.** A parent can turn it on in Settings > Nova (PIN), then grant Android's Display over other apps permission. It stays off in Kids mode. Some phones, full-screen games, or Kids lock may still hide or block the bubble.

**Kids can install age-filtered games without the PIN.** GET on a game already allowed for Kids or Kids 12+ opens only that game's Play page. A Grown-ups setting, Ask PIN to install games (off by default), turns the PIN back on. Leaving Kids mode, Settings, raw Play browsing, sideloading and Screen Time still need the PIN. Kids 12+ stays filtered to PEGI 12.

These changes have not been tried on a real phone, a K56, or a Win600.

Devices already on 0.10.48 cannot update through Kids-mode Update: use the parent PIN to leave Kids mode, then Update, then turn Kids back on.

## What's new in 0.10.51


**Smoother one-row scrolling.** The 0.10.50 row still felt jittery because snap was fighting the finger (the first draw after a move treated the fling as ended and eased the row back toward the focused tile between touch events), covers were decoded at full size and scaled with a rounded `clipPath` every frame, paints and shaders were allocated during `onDraw`, the whole screen (phoenix background and embers) was invalidated while the row moved, and a late cover download could redraw mid-fling. 0.10.51 keeps the same one-canvas home (not a RecyclerView: the main APK is still built with aapt2/d8 and no AndroidX, and the IME, category chips, swipe-anywhere row, PIN and Screen Time are wired to this view). Snap never runs while a finger is down. A fling coasts, then eases to a tile. Covers are centre-cropped once to the exact tile size and cached. Chrome (background, tabs, hints) is frozen to a snapshot while the row is busy. New art waits until the row is still. A 60 Hz physics bench is in the unit tests; that is not a measurement on a phone GPU.

**Covers fill the tile edge to edge.** Each cover is trimmed of transparent icon padding, then centre-cropped to the tile's exact pixel size, including the rounded corners. The baked picture is drawn slightly under the gold stroke so there is no dark hairline or letterbox band inside the frame. Big bold titles and the GET / PLAY badges stay.

**Better cover when Play has no feature graphic.** Listings that only publish a square icon (for example a silhouette) now use the game's own first Play Store screenshot as the wide cover, then the trimmed icon, then the installed icon. An older cache that only has the icon is retried once for a screenshot. Official feature graphics still win. Transient Play failures are still retried and are not stored as a miss.

These changes have not been tried on a real phone, a K56, or a Win600.

## What's new in 0.10.50


**Kids search uses the phone keyboard.** The Search tab now has a real text field. Tapping it (or pressing A on a controller while the field is focused) opens the device's own keyboard, not a keyboard drawn in the middle of the screen. Search or Go on that keyboard runs the same in-launcher Play search as before — installed games first marked PLAY, then GET after a parent PIN, never a raw Play Store search. The Kids lock and lock-task allow-list let the current keyboard app stay up; they do not bounce it away. If no system keyboard appears (for example on some handhelds), the old on-screen keyboard is shown as a fallback.

**Category chips on Search.** Under the search field, kids can tap Puzzle, Racing, Adventure, Learning, Action or Creative. Each chip loads age-filtered Play results plus the bundled catalogue for that category, as the usual big PLAY/GET tiles, with infinite paging, a retry message if Play cannot be reached, and a catalogue fallback so the row is never left empty.

**Covers back to the 0.10.48 look.** Game tiles on the tabbed home again fill the tile with a centre-cropped cover and put the big bold title over the lower part of the picture. The 0.10.49 fitted-art caption strip is gone. Tile size is still the same as Wi-Fi / Update. Smoother scrolling, focus scale, and swipe-anywhere row scrolling from 0.10.49 stay.

## What's new in 0.10.49

**Kids mode can install from the Play Store after the parent PIN.**
 On 0.10.48 the Kids lock (and, if CodeAque is the device owner, the kiosk allow-list and the "no installing apps" rule) bounced or blocked the Play Store even after the PIN was entered, so ticked or tapped games never installed. After a correct parent PIN, 0.10.49 opens the game's Play Store page and lets Play Store stay open for 10 minutes, or until you return to CodeAque, then locks again. Kids still cannot open the Play Store without the PIN. Nothing is sideloaded.

**Update works in Kids mode after the parent PIN.** On 0.10.48, Update behind the PIN still failed: the Kids lock bounced Android's package installer, and (when CodeAque is the device owner) the kiosk allow-list and the "no installing apps" / "no unknown sources" rules blocked our own signed APK. After the PIN, 0.10.49 temporarily allows only the system installer to confirm this CodeAque update, then locks again. It does not open Play Store or allow other sideloads. Devices already on 0.10.48 cannot get this fix through Kids-mode Update: use the parent PIN to leave Kids mode, then Update, then turn Kids back on.

**Allowed hours in Screen Time.** In the PIN-protected Screen Time settings a parent can set allowed play hours (for example 16:00–19:00) in this device's local time, with optional different hours at the weekend. Outside the window, Kids mode shows a friendly lock screen: "Play time is over – back at 4pm." A parent PIN can add time or unlock for today. This works alongside the daily limit and Strict mode.

**Covers that fit, and a caption under the art.** The one-row home still uses the same tile size as Wi-Fi / Update, but tiles prefer the square Play / app icon so a wide feature banner (with the name already in the picture) is not cropped and then labelled again. The whole picture is fitted in the tile, with a dark fill of the same art behind it; the big bold title sits in a solid caption strip at the bottom.

**Smoother game-row scrolling.** D-pad and stick moves ease the focused tile into the centre; a fling coasts and snaps to a tile. You can drag or fling the row from anywhere on the home screen except the tab bar and buttons (the logo and the background count). The focused tile has a slight scale-up. Off-screen tiles are skipped, and covers still load in the background and are cached — this home is drawn on one canvas, not a RecyclerView.

**Kids search, inside CodeAque.** Kids mode has a Search tab with a controller- and touch-friendly on-screen keyboard. Typing a name (for example minecraft, lego or racing) searches Google Play in the background — the same public Play listings the catalogue already uses — and shows age-filtered games as the usual big tiles with covers. Installed games allowed in this Kids profile are listed first and marked PLAY (they launch straight away, no PIN). Games not on the device are marked GET: a parent PIN opens that game's Play Store page and the 10-minute install window, never the raw Play Store search. After an install, the game appears on the Kids home (in its category, or under My New Games). If Play cannot be reached, CodeAque falls back to its bundled kid-safe catalogue and a last-good cache, and shows "Couldn't load more games, tap to retry." Game tabs also keep their last good list so they are not left empty. 17+ / PEGI 16 titles never appear in Kids; Kids 12+ stops at 12+ / Mild.

## What's new in 0.10.48


Game tiles on the tabbed home (Kids, Kids 12+, adult default, and Roblox) are now the **same size and style as the Wi-Fi / Update tiles**: one row of big equal tiles, the cover filling each tile (centre-cropped, not stretched), and the game name in the same big bold uppercase type over the lower part of the cover. Long names shrink or ellipsize so they stay inside the tile. Classic home is unchanged.

## What's new in 0.10.47

Games on the tabbed home (Kids, Kids 12+, and the adult default) are back on **one horizontal row** of large cover tiles — the sleeker layout from before the 0.10.45 two-row grid. Category tabs, tick-to-install, covers and infinite paging stay. Classic home layout is unchanged.

## What's new in 0.10.46

**Scrolling category tabs (Android).** Adult mode has many tabs, and on a small landscape screen the old equal-width labels ran into each other ("Puzzle Racing Adventure Learning Roblox-style…"). The tab strip now scrolls sideways. Each tab keeps a fixed minimum gap and is wide enough for its full name, so labels never overlap, clip or merge. The selected tab is always scrolled fully into view, including when you change tabs with L1/R1. You can also drag the strip itself.

**Covers and icons that actually load.** Game tiles (including Cloud / Xbox Cloud / GeForce NOW / Luna / RetroArch) use the installed app's own icon from PackageManager when the app is on the device, otherwise the official Play Store icon (or Roblox thumbnail / Steam cover) fetched at runtime. A small queue of three parallel downloads, with retries and backoff, means scrolling queues work instead of dropping it, and a failed first try is not remembered as a permanent miss. Pictures are cached on disk and looked up by package (or place / Steam id), never by a recycled tile index, so a late download cannot appear on the wrong game. If no picture is available, the tile is a styled name-card — not a blank bar. Nothing third-party is bundled.

## What's new in 0.10.45

**Big tiles on the tabbed Kids home (Android).** The Puzzle, Racing, Adventure, Learning, Roblox-style, Roblox (and, in adult mode, Cloud) tabs still sit along the top, with the same controller hints at the bottom, but each tab is now a grid of large cover/icon tiles — about two rows on a small landscape screen such as the Win600/K56 — with the game name under each tile and a small GET badge when it isn't installed. A focused tile keeps the gold glow. Lists still page as you reach the end, and D-pad / stick movement follows the grid (up from the first row returns to the category tabs). Adult mode's default home uses the same grid; Settings → Classic home layout still switches back to the old busy tile row. Icons and covers come from the official Play listing at runtime; nothing third-party is bundled.

**Tick and install several games at once.** A long-press on a big game tile, or holding A (or Enter / D-pad centre) on the controller, toggles a green tick on that tile. While any games are ticked, a floating **Install (N)** button appears. It asks for the parent PIN, then opens each ticked game's Play Store page in turn (skips already-installed; shows "Next game (3 of 10)" when you return). A normal tap still opens or gets a single game. Works in Kids, Kids 12+ and adult.

**Many more verified Play Store games.** Each kids category now has well over 100 games with a checked en_GB PEGI rating (PEGI 3 and 7 for Kids; up to 12 for Kids 12+). Adult mode shows every rating. Counts on 16 Nov 2026:

- Puzzle: 747 in Kids, 769 in Kids 12+, 798 in adult
- Racing: 279 in Kids, 296 in Kids 12+, 331 in adult
- Adventure: 162 in Kids, 189 in Kids 12+, 228 in adult
- Learning: 470 in Kids, Kids 12+ and adult
- Roblox-style: 390 in Kids, 404 in Kids 12+, 438 in adult

Only real Play Store IDs are listed. PEGI 16/18 titles stay out of Kids / Kids 12+.

## What's new in 0.10.44

**No Cloud gaming in Kids mode (Android).** Kids and Kids 12+ no longer show a Cloud tab, or Xbox Cloud, GeForce NOW, Amazon Luna, Boosteroid, or Marvel Rivals tiles. Those stay in adult mode. Kids shows only Android games (including Roblox, Roblox-style, and the kids categories) plus any emulators a parent ticked in Emulators in Kids mode.

## What's new in 0.10.43

**Kids-style home is the adult default (Android).** Adult mode now uses the same tabbed, vertical scrolling layout as Kids mode (icon, name and description under each category). The old busy tile layout is still available from Settings → Classic home layout. Anyone who already turned that toggle on keeps the classic layout; everyone else gets the new default.

**All age ratings in adult mode.** The adult tabs (Puzzle, Racing, Adventure, Learning, Roblox-style, Roblox, Cloud, and the remaining adult categories) list games of every age rating, all ages through 17+. The Roblox and Roblox-style lists are unfiltered. Kids and Kids 12+ keep their PEGI limits.

## What's new in 0.10.42

**CodeAque boot animation on non-Magisk root (Android).** The default path no longer needs Magisk. After a SHA-256-checked download, CodeAque unpacks its own original stored `bootanimation.zip` (not the Magisk module wrapper) and copies it to `/data/local/bootanimation.zip` with `chmod 644`, `chown root:root`, and `restorecon`/`chcon` when possible. Many phones read the animation from there. If Magisk is present, the existing systemless module install stays the default. An optional advanced step (separate confirm, parent PIN, and a warning that a bad write can stop the phone booting) remounts `/` or `/system` or `/product` read-write, backs up each existing system animation to `/sdcard/Download/codeaque-bootanim-backup/` first, verifies the backup's size and hash, and only then copies ours in with the original permissions and SELinux context. If the remount fails (dynamic partitions / read-only), it stops with a short plain message and changes nothing. **Restore original boot animation** (PIN) removes `/data/local/bootanimation.zip` and restores those backups. Errors are a short plain-English line with an expandable Details button, not a wall of `su` text. Uses the same SuRun runner (stdin first). Not tried on a real phone.

**Kids / Kids 12+ home (Android).** The Kids home now has category tabs at the top: Puzzle, Racing, Adventure, Learning, Roblox-style, Roblox, and Cloud (Xbox Cloud, GeForce NOW, Amazon Luna, Boosteroid — age-appropriate platforms). Each game tab is a vertical scrolling list with the game's icon, name and a short description (icons and art come from the official Play listing at runtime; nothing third-party is bundled). Lists are paged, deduped, cached for offline, and age-filtered: Kids sees only PEGI 3 and 7; Kids 12+ may also show PEGI 12. Installed games launch. A game that isn't installed shows GET: that opens only that game's Play Store page (`market://details?id=...`) so it can be installed — no copying or sideloading of game files. Age-filtered GET games do not need the parent PIN by default (easier for a child or nephew). Grown-ups Settings has **Ask PIN to install games** (off by default) to turn the PIN back on. Leaving Kids mode, Settings, raw Play browsing, sideloading, and Screen Time still need the PIN. Kids 12+ stays filtered to PEGI 12. Blockman GO (PEGI 16) and Rec Room (not listed on Play in the UK) are not in the Kids lists.

**Install kids games (Android).** Adult Settings and a Featured tile open a PIN-protected picker with the same category tabs, tick boxes, Select all per tab, and a parent PIN to confirm. CodeAque then opens each ticked game's Play Store page in turn (skips already-installed; shows "Next game (3 of 10)" and continues when you return). Play Store pages only.

**Emulators in Kids mode (Android).** Emulators and ROM tiles (Retro, Dreamcast, PSP, Trilogies, Co-op, Box Set, Streams, Media) stay hidden in Kids and Kids 12+ by default. A PIN-protected Settings screen lists installed emulator apps with tick boxes, separately for Kids and Kids 12+. Ticked ones appear in that profile and stay that way until changed.

**Default PIN hint.** While the parent PIN is still the factory default (1234) and has never been changed, every PIN pop-up shows "Default PIN: 1234, change it in Settings". After the parent sets their own PIN, the hint never shows again. This uses a stored `pin_changed` flag, never the stored hash.

## What's new in 0.10.41

**Lock phone on non-Magisk root (Android).** On a phone such as the K56, "Lock phone to CodeAque" no longer stops at `su: failed to exec /system/bin/dpm set-device-owner ...: No such file or directory`. The root runner now talks to `su` on its input first (plain `dpm set-device-owner ...` lines, then `exit`), and only then tries other forms (`su -c sh -c`, `su 0 /system/bin/sh -c`, `su root /system/bin/sh -c`, `su -c /system/bin/sh -c`, and `su -c` with the command split into separate arguments). A "failed to exec" / "No such file" / "not found" result is never treated as the final answer — the next form is tried. If every form fails to start the command, the dialog lists each short result. If `dpm` does run and Android refuses (accounts already on the phone, already provisioned, more than one user), the dialog shows that reason in plain English. Hide other launchers uses the same runner. Not tried on a real phone.

## What's new in 0.10.40

**Phone Settings (Android).** Adult Settings has parent-PIN **Phone Settings**, **Phone Accounts** and **Home app** buttons. They open the system Settings app (`Settings.ACTION_SETTINGS`), Accounts (`ACTION_SYNC_SETTINGS`, or Settings if that screen is missing), and the Home-app picker (`ACTION_HOME_SETTINGS`). Each starts with `FLAG_ACTIVITY_NEW_TASK`. If screen pinning / lock-task is on, it is stopped first and the Settings app is allowed in the lock-task list for that session, so Android will actually open it. The system Settings app stays visible in adult mode (including Lock mode); only Kids mode hides it. After the PIN, CodeAque will not bounce the parent back out of Settings. Not tried on a real phone.

## What's new in 0.10.39

**Exit CodeAque (Android).** Adult Settings and the Power row have a parent-PIN **Exit CodeAque** item. It opens Android's Home-app settings (`Settings.ACTION_HOME_SETTINGS`, or Default apps if that screen is missing) so you can pick the stock launcher. If screen pinning / lock-task is on, it is stopped first. Always start in Kids mode is unchanged: the next time you open CodeAque it still starts in Kids or Kids 12+.

**Lock-phone error text.** If setting device owner through root fails (for example a Java stack from `DevicePolicyManagerServiceShellCommand.runSetDeviceOwner`), the dialog now puts the first useful line at the top in plain English (accounts already on the phone, already provisioned, and similar) and trims the stack trace. Not tried on a real phone.

## What's new in 0.10.38

**Lock phone to CodeAque on non-Magisk root (Android).** On a rooted phone such as the K56 (`su` at `/system/xbin/su`, not Magisk), "Lock phone to CodeAque" no longer treats the whole `dpm ...` line as a program name. The root runner now tries `su -c`, then `su 0 sh -c`, then `su root sh -c`, then writes the command to `su`'s input. The command itself is `/system/bin/dpm set-device-owner ...`, with `cmd device_policy set-device-owner ...` as a fallback. If it still fails, the dialog shows the actual output (for example when a Google account is already on the phone) and short steps: remove accounts or factory-reset, or use adb. **Hide other launchers** uses the same runner and `/system/bin/pm`. Not tried on a real phone.

## What's new in 0.10.37

**Kids Roblox feed, Kids 12+, and Screen time (Android).** Normal Kids mode now uses the same infinite Roblox explore feed as Roblox Mode, but only games Roblox rates **Minimal / all ages**. A new **Kids 12+** profile (Settings, behind the parent PIN) also allows Mild and up to 12+ / 13+. 17+, unrated, sponsored and paid-access games are hidden. If the rating cannot be read, Kids mode falls back to the official 12-game short list — it never shows an unfiltered feed. Switching Kids / Kids 12+ needs the parent PIN.

**Screen time** (Settings, parent PIN): a daily play limit of Off, 15, 30, 45, 60, 90, 120 minutes, or a custom number. Time is counted only while a game launched from Kids mode is in the foreground, and it pauses when CodeAque comes back. The time left is shown on the Kids home. When it hits zero, game tiles say **Time's up** and launching asks for the parent PIN (add 15 or 30 minutes, or unlock for today). The count resets at local midnight and is stored only on the device. Optional **Strict** mode tries to bring the Kids home to the front when time runs out, with a full-screen Time's up gate. A parent can grant **Display over other apps** (more reliable on Android 10+) and **Usage access** (so Strict can also bounce back if Android Settings, the Play Store or the package installer comes to the front). A 5-minute warning notification is shown when time is almost up.

**Kids mode hides app installs.** The Play Store, Files, package installer and browser-download tiles are not on the Kids home. CodeAque's own Update / APK install asks for the parent PIN. Android cannot force-close another app without device-owner rights, so without Strict (and usage access) a child who leaves CodeAque some other way is only blocked when they come back. Not tried yet on a real phone.

**Always start in Kids mode (Android, on by default).** Opening CodeAque — a cold start, or coming back as the Home app after a reboot — starts in the last-used Kids or Kids 12+ profile. Leaving to adult mode still needs the parent PIN. Grown-ups can turn this off in Settings (behind the PIN). A parent who has just left Kids mode is not bounced back until the next restart.

**Emulator apps stay in adult mode.** RetroArch, PPSSPP, Dolphin, DuckStation, AetherSX2 / NetherSX2, Citra, Lime3DS, Yuzu-family, Ryujinx-family, Skyline, Vita3K, mGBA, Snes9x, MAME, Redream, Flycast, Mupen64, Lemuroid, DraStic, melonDS and similar apps (matched by known packages plus a cautious "emu" / "emulator" heuristic) are hidden from Kids and Kids 12+ app and games lists. They stay on the adult home. Dreamcast and PSP rows in Kids mode list only the player's own game files, not the emulator tile.

**Parent PIN (Android).** A wrong or empty PIN, or Cancel / Back / a tap outside the dialog, no longer lets a home-screen app open. OK, keyboard Enter and controller A all use the same check, and the dialog stays open after a wrong PIN so the key press cannot reach the tile underneath.

**Tile art (Android).** Bundled "Duat Realm" pictures and labels have been removed from tiles. Covers are the game's own picture at runtime (or the app icon / a plain title card when there isn't one). Linux never shipped that art.

**Lock phone to CodeAque in Kids mode (Android).** A Settings toggle (adult, parent PIN, off by default) tries to screen-pin CodeAque while Kids mode is on, so the Recents / Home swipe is blocked. Android may show its own "pin this screen" confirmation the first time. Leaving Kids mode with the parent PIN calls stopLockTask(). Games opened from the Kids home are allowed to stay in front (pinning is paused for that app). If the child swipes to Recents or another app that was not just launched, CodeAque tries to come back the same way as Strict screen time. Without device owner, a child can usually unpin with Back + Recents, and Android 10+ may block the bounce unless "Display over other apps" and Usage access are granted. Status bar, power menu and a safe-mode boot cannot be fully blocked without device owner. Not tried yet on a real phone.

**Lock phone to CodeAque (optional device owner, Android).** A Settings item (adult, parent PIN) can make CodeAque the device owner so Kids mode is a real kiosk: no Recents swipe, no notifications, and no app installs until a parent leaves with the PIN. On a rooted phone (the K56 has `su` at `/system/xbin/su`) it runs `dpm set-device-owner com.codeaque.launcher/.AdminReceiver` after you allow the superuser prompt. If there is no root, or if Android refuses because a Google account is already on the phone, CodeAque shows the same steps as `docs/android-kiosk-setup.md` (USB debugging and `adb` from Linux Mint on the Dell). This only works on a factory-reset phone with no accounts. **Remove device owner** (Settings, parent PIN) clears it so the phone is not stuck. Root is not required for anything else. Not tried on a real phone.

**Hide other launchers (Android).** Settings (parent PIN) can turn off the other Home apps so Android stops asking which one to use. Nothing is uninstalled, and Undo is in the same menu. If CodeAque is the device owner, it hides them with Android's `setApplicationHidden` (no root). On a rooted phone it uses `su -c 'pm disable-user --user 0 <package>'` and looks for any `su` (including `/system/xbin/su` on the K56, not only Magisk). If the phone is neither rooted nor the device owner, the menu says so in plain language. Not tried on a real phone.


## What's new in 0.10.36

**Parent PIN dialog on short landscape screens.** The PIN prompt is compact so OK and Cancel stay on screen on a wide, short handheld. The message is one short line (for example "Enter the parent PIN (default 1234)."), and "Forgot PIN?" shows the reset hint. IME Done / Enter and controller A / DPAD_CENTER submit the PIN on every parent PIN dialog (Settings, Adult mode, Change PIN, and the rest).

## What's new in 0.10.35

**Kids mode Settings PIN.** Tapping Settings or Adult mode from Kids mode always asks for the parent PIN first, even if the PIN was entered a minute earlier (for example after leaving Kids mode and turning it back on). A wrong PIN or Cancel leaves Kids mode as it is. Keyboard Enter / OK submits the PIN. If no PIN is set yet, you are asked to create one (4-6 digits, typed twice).

**Roblox Mode** on Android tries the public explore feed even when the phone's "online" check is wrong or stale, so it should no longer get stuck on the official 12-game list when the network is actually up. Kids mode still keeps the official short list only.

Not tried yet on a real phone.

## What's new in 0.10.34

**Roblox Mode** on Android now refreshes from Roblox's public, unauthenticated explore API each time you open it, then loads the next page as you scroll near the end. Covers still come from Roblox's public thumbnails API and are cached on the device. If you are offline, the last cached list is shown, then the official short list of popular places. Tiles still open with the official `roblox://placeId=` link (or the official games page). Kids mode keeps the official short list only, because the public explore feed includes titles Roblox rates above minimal. No login and no API keys are used. Not tried yet on a real phone.

## What's new in 0.10.33

**Fix Steam** in Settings (and offered when a Steam launch fails). On the Win600 / Linux Mint, Steam can say "Couldn't start Steam. Are you running low on disk space?" even when there is plenty of space. One press checks free space at the Steam folder and in /tmp, updates Flatpak Steam and installs the 32-bit GL32 runtime for the same Platform version, moves a broken first-run bootstrap (`ubuntu12_32` and `package`) aside so Steam can rebuild it (games in steamapps are never deleted), and for the native .deb installer enables i386 and installs `steam-installer` / `steam-libs-i386` if they are missing (password box via pkexec, no terminal). Progress is shown on screen, then Steam is started in Big Picture (`steam -bigpicture` or `flatpak run com.valvesoftware.Steam -bigpicture`). Not tried yet on a real Win600.

## What's new in 0.10.32

Big cover tiles for **Trilogy Mode**, **Co-op Mode**, **Roblox Mode** and **Box Set Mode** on the handheld home (and on Android). Official Steam and Roblox covers are fetched at runtime and cached on the device; CodeAque's own art is only the fallback. Roblox tiles are official place links (`roblox://` on Android, Sober or the official page on Linux). **Box Set Mode** is a simple full-screen view of the Trilogy and Co-op box-set for an adult (Code's sister): enter it from a big tile or Settings. Leave with the visible **Exit** button or by holding Start/Select — no PIN (Kids/lock mode is unchanged). A Settings toggle, **Lock into Box Set Mode on reboot**, starts CodeAque at login straight into Box Set Mode after every reboot (the existing autostart, also refreshed by Win600 `--emulators-only` updates). Turning the toggle off stops the reboot lock; leaving Box Set Mode does not.

## What's new in 0.10.31

- **Rotate screen (Win600).** On launch, CodeAque detects the Win600's portrait panel (720x1280) and rotates it (and the touchscreen) to landscape. Settings > Rotate screen steps Auto / Normal / Left / Right / Inverted. Auto is the default. The Win600 installer and in-app updates also set this. Untested on a real device yet.
- **Handheld tab bar on small screens.** The top category row scrolls sideways and keeps the selected tab in view. On cramped screens (Win600 1280x720, and smaller like 800x480) unselected tabs show the icon only and the selected tab shows its name, so labels never overlap.
- **Co-op tab.** A Way Out, It Takes Two, Split Fiction (note: may need the EA app) plus popular co-op RPGs (Baldur's Gate 3, Elden Ring, Diablo IV, Borderlands, Stardew Valley, Terraria, Valheim, and more). Heavy games note they need a strong PC. Diablo III is not on Steam so it is left out.
- **Trilogies tab.** Get-on-Steam shortcuts for Uncharted, Tomb Raider, GTA, Assassin's Creed, The Talos Principle and Life is Strange. Official Steam store links only (opens `steam://store/<id>` when Steam is installed, otherwise the HTTPS store page). No game files, no third-party logos. Uncharted and GTA V note that they need a strong PC (try cloud gaming). The co-op games note they may need the EA app.

## What's new in 0.10.30

- The CodeAque icon now fits the home screen, plus new Adult mode and Settings shortcuts.
- **Icon fix.** The old icon was one square picture that phones zoomed into, so it read "DEAC". It is now a proper Android adaptive icon with the whole CodeAque logo inside the safe area, so round, squircle and rounded-square icon shapes all show the full logo. Older Android versions get padded icons, Android 13+ themed icons get a one-colour version, and TV boxes get a fitted banner.
- **CodeAque Adult and CodeAque Settings icons.** Two extra icons in the app drawer (drag them to the home screen). Each opens CodeAque and asks for the parent PIN, then goes straight to Adult mode or to Settings. A wrong PIN changes nothing. Long-press the CodeAque icon for the same two shortcuts.
- **Lock Mode stays locked.** While Lock Mode is on, the two extra icons are switched off, and they come back when Lock Mode is turned off. The long-press shortcuts still ask for the PIN and never show the Lock Mode option, so the hidden 7-tap logo menu is still the only way to turn Lock Mode off.
- **Grown-ups row in Kids mode.** Big Adult mode and Settings tiles (tap or controller), both behind the parent PIN.
- **Settings tile on the grown-up home,** right next to the Kids Mode tile at the top.

Not tried yet on a real CodeAque phone: the new icon on Code's launcher, the two extra icons, the long-press shortcuts, and switching the extra icons off in Lock Mode. Some launchers remove an icon from the home screen when it is switched off, so after Lock Mode is turned off the extra icons may need dragging back from the app drawer.

## What's new in 0.10.29

- One tap opens a tile, swipe left or right to change section, and there is an on-screen Back button.
- Rows scroll more smoothly, with a finger fling and when you move with a controller.
- **Lock Mode.** In Settings, a parent turns Lock Mode on with the parent PIN. The PIN starts as 1234 and is changed in Settings, Change PIN. It is saved only on the device, as a salted hash, and it is never sent anywhere. Once Lock Mode is on, the Lock Mode option disappears from Settings. CodeAque stays the home screen, so a child cannot open Android settings or another launcher from inside CodeAque. The way out is hidden on purpose: tap the CodeAque logo 7 times quickly, enter the PIN, then choose Turn off Lock Mode or Open Android Settings. After 5 wrong PINs there is a short wait before the next try.
- **Safe contacts.** Settings, Safe contacts asks for the PIN, then a parent can add, edit or remove a name and a number. They stay on the device. In Kids mode, Phone / Messages shows only those people. A tap calls or texts that number. There is no keypad and no other contacts.
- **Downloads** (grown-up home only, behind the PIN). Opens LibreTorrent if it is installed, or its Play Store or F-Droid page if it is not. It is never shown in Kids mode. CodeAque does not link to ROM, piracy or IPTV sites.
- The website home page is now the CodeAque Phone. It is not on sale.

Lock Mode does not need root, and it does not need the phone set up as a device owner. Android still lets someone pull down the notification shade, and a safe-mode start can still skip a home screen. An ordinary app cannot fully block those, and this version does not try to.

Safe contacts cannot stop every incoming call from an unknown number by itself. A parent can turn on Block unknown callers (Android 10 or newer). The phone then has to grant CodeAque the call-screening role. That is not the same as becoming the default phone app, some phones do not offer the role, and incoming texts are not filtered. If calls are not allowed, the phone's own app opens with the number filled in, and that app may show a keypad. Taking over the default phone app is future work.

Not tried yet on a real CodeAque phone: Lock Mode, the 7-tap parent menu, Safe contacts calls and texts, call screening, the Downloads tile, one-tap tiles, swipe, the on-screen Back button, and the smoother scrolling. The checks that run on a computer did pass. Please try it on the phone.

## What's new in 0.10.28

- **Home chooser fix:** on rooted devices (Magisk), CodeAque now makes itself the Home app at start-up with `cmd package set-home-activity` (or `pm set-home-activity`) and the Android HOME role, so the "choose Home app" box stops coming back after a restart. Magisk asks once.
- **Settings > Make CodeAque home:** does the same on demand.
- **Settings > Hide other launchers (PIN):** turns off the other Home apps with `pm disable-user` (nothing is uninstalled), with an Undo in the same menu.
- **Update available badge** on the Update tiles (Kids Wi-Fi & Update row and Settings), and the version number is now the first tile in Settings.
- The update pop-up waits until CodeAque's screen is in front, so another dialog or the Home chooser no longer hides it.

## What's new in 0.10.27

- **New app pop-up (normal mode):** when an app is installed, CodeAque shows its name and icon and asks which section
  it goes in (My Games, Featured, Games, Cloud, Retro, Streams, Media, Games Store, Accounts or All Apps), with a smart
  guess already picked. "Also add to Kids mode" is off; turning it on needs the parent PIN. Save or Skip.
- **Settings > Sort apps:** move any app to another section or change its Kids access later (PIN in Lock mode).
- Apps a parent adds to Kids mode show in Kids mode's "My New Games", even video apps. Everything is stored on the device.
- **Phoenix theme:** new original theme with Hoodlum Asylum's own fiery phoenix art, rising embers, a big PHOENIX
  title and red / orange / gold colours. Settings > Theme now opens a picker with big previews.
- **Kids Themes tile:** kids can pick a theme themselves (no PIN); it changes only the look.

## What's new in 0.10.26

- **Big Kids Mode button:** the first big tile on the home screen (top row, selected when CodeAque opens). One tap or A
  turns Kids mode on, no PIN needed. Leaving Kids mode still needs the parent PIN.

## What's new in 0.10.25

- **Update pop-up fixed:** CodeAque now checks for a new version every time it starts or you come back to it (at most
  every 30 minutes), in normal and Kids mode. If the check fails it quietly tries again in 5 minutes. "Later" hides the
  pop-up for 4 hours.

## What's new in 0.10.24

- **Kids mode shows games only:** no streaming, TV, IPTV, video or music apps (YouTube, Netflix, TikTok, Twitch, VLC,
  Kodi, Plex, Pluto TV, Tubi, BBC iPlayer, Spotify and similar), even if one was installed during a Kids session, and
  no All Apps list. They also won't open from Kids mode. Normal mode is unchanged.

## What's new in 0.10.23

- **Parent PIN out of the box:** the PIN is 1234 until you change it in Settings > Change PIN (current PIN, then the new
  one twice). It is stored hashed like any other. While it is still 1234, the PIN box reminds you to change it.
- **Kids mode:** leaving Kids mode (every way, including holding Select) and opening the Play Store (the Play Store
  tile, or "Get" on a game that isn't installed) need the parent PIN.
- Lock mode now uses the same parent PIN. Forgot it? Clearing CodeAque's data resets it to 1234.

## What's new in 0.10.22

- **Safe contacts** (Settings > Safe contacts, PIN-protected in Lock mode): a parent adds names and numbers, or picks
  them from the phone's contacts (contacts permission asked only when Import is tapped). Stored on the device only.
- **Call & Text** tile (only on devices that can make calls): lists only the safe contacts with big Call and Text
  buttons. There is no way to type a number in CodeAque. The call permission is asked the first time.
- Optional (Android 10+, untested on a real device): **Block unknown callers** rejects incoming calls from numbers not
  on the list, and **Only call safe numbers** cancels outgoing calls to other numbers while Lock mode is on, from any
  dialer. Emergency calls are never stopped.
- Limits: without "Only call safe numbers", a child who reaches the phone or messages app outside CodeAque (for example
  from a notification) can dial or text anyone; the messages app can change who a text goes to; incoming texts are not
  filtered.

## What's new in 0.10.21

- **Lock mode** (Settings > Lock mode): a parent sets a 4-6 digit PIN, kept on the device only as a salted hash. While
  it is on, Settings, turning Kids mode or Lock mode off, Android settings shortcuts, Files and other Home apps need the
  PIN; phone, contacts, messages and Android settings apps are hidden and won't open from CodeAque; if CodeAque stops
  being the Home app, a PIN prompt appears. Wrong PINs make you wait longer each time. Forgot the PIN? Clear CodeAque's
  data in Android's app settings to reset it (this also resets CodeAque's other settings).
- Optional full kiosk (untested on a real device): see `docs/android-kiosk-setup.md`. Settings > Lock phone to CodeAque (parent PIN) uses `su` when it is present, otherwise adb:
  `adb shell dpm set-device-owner com.codeaque.launcher/.AdminReceiver` on a device with no accounts. Kids mode and Lock mode then also
  pin CodeAque on screen (lock task, games still open), keeps it as Home and blocks factory reset, safe boot, new users,
  calls and SMS. Turning Lock mode off offers "Off + remove full kiosk".
- What the soft lock (no device owner) can't stop: the notification shade and quick settings, incoming calls and their
  notifications, the power menu, recovery / factory reset, safe mode, and apps opened from outside CodeAque.

## What's new in 0.10.20

- More reliable in-app updates: each download is retried up to 4 times, redirects are followed safely, and if GitHub's
  download server is having trouble the checksum and APK come through GitHub's API instead. Errors now say what went wrong.

## What's new in 0.10.19

- Bigger, bolder game names on every tile (Roblox, Minecraft, Marvel Rivals, Kids Games, Dreamcast and PSP games, title
  cards and the normal home rows), with a darker fade behind them. Long names wrap onto two lines.

## What's new in 0.10.18

- Five more Hoodlum Asylum original Dreamcast covers: Sonic Adventure, Sonic Adventure 2, Spider-Man, Street Fighter III
  Third Strike and Toy Story 2 (Buzz Lightyear to the Rescue). Same loose name matching; your own cover file still wins.

## What's new in 0.10.17

- Kids Games tiles are now full wide pictures: each game's own Google Play feature graphic (fetched on the device and
  cached, never bundled). A game without one shows its icon, enlarged and centred over a blurred copy of itself. The
  game's name stays along the bottom of the tile.

## What's new in 0.10.16

- Dreamcast games get Hoodlum Asylum's own original covers when the name matches: Crazy Taxi, Jet Grind Radio / Jet Set
  Radio, Marvel vs Capcom, Mortal Kombat Gold, Prince of Persia, Rayman 2 and Shenmue discs 1 and 2. Matching ignores
  case, spaces and punctuation, and checks the game's folder name too. Shows in normal and Kids mode. Your own cover file
  in the game's folder still takes priority.

## What's new in 0.10.15

- **Kids mode:** the Dreamcast and PSP rows show only games. The emulator tile appears only when a row has no games.
  The normal home screen is unchanged.

## What's new in 0.10.14

- **Dreamcast and PSP games in Kids mode.** The last good game scan is saved and shown straight away, on the normal home
  screen and in Kids mode. A fresh scan then runs in the background. Once Magisk has allowed CodeAque, that scan uses
  root without asking again. If a scan finds nothing, the last good list is kept.

## What's new in 0.10.13

- A PSP game with "Vice City" in its name uses Hoodlum Asylum's own "Vice City" cover art, cropped so no console or
  rating marks are shown. Your own cover file in the game's folder still takes priority.

## What's new in 0.10.12

- **Game covers on Dreamcast and PSP tiles**, in Kids mode too. If a game's folder has your own picture, it is shown:
  `cover.png/jpg/webp`, `folder.jpg`, `boxart.*`, or a picture with the game's or folder's name. Otherwise CodeAque
  draws its own title card with the game's name in big bold text and a colour picked from the name. No box art is
  downloaded or bundled.
- **Cleaner game names**: region and bracket tags are removed, for example "Crazy Taxi (USA) [!]" becomes "Crazy
  Taxi". "Disc 1" and "Disc 2" are kept.

## What's new in 0.10.11

- **More ways to find Dreamcast and PSP games.** If listing folders finds nothing, CodeAque asks Android's file index
  (MediaStore). On a grown-up's **Rescan** it can also search as root on rooted devices; Magisk asks first.
- **Settings → Scan details** shows the file-access state and every folder tried, with whether it exists, whether it
  can be read, and how many entries it lists. If a Rescan finds no Dreamcast games, the details open by themselves.
  Not in Kids mode.

## What's new in 0.10.10

- **Dreamcast games in folders at the root of an SD card or USB stick**, for example `Crazy Taxi/<game>.gdi`. `.gdi` and
  `.cdi` files are always found. `.chd` files are found when the card is labelled "Dreamcast" or the folder name says
  Dreamcast. Android's own folders (DCIM, Music, Pictures, Android and so on) are skipped.

## What's new in 0.10.9

- **Dreamcast and PSP games in `ROMS/Dreamcast` and `ROMS/PSP`** on any SD card or USB stick. Folder names now match
  in any case (ROMS, roms or Roms; Dreamcast, dreamcast or dc; PSP or psp). Games are found up to three folders deep,
  for example `ROMS/Dreamcast/<Game>/<game>.gdi`. Every storage volume Android reports is checked.
- **Rescan** tile in both sections and in Settings. When a section has no games, it shows which folders were searched
  (not in Kids mode).

## What's new in 0.10.8

- **Files tile in the PSP section** as well, so you can copy PSP games from a USB stick. It is not shown in Kids mode.
- **Kids mode:** the GeForce NOW tile is gone from the Play row. Marvel Rivals stays (it opens through the GeForce NOW
  web link), and GeForce NOW is still on the normal home screen.
- **Kids mode:** the GeForce NOW tile is gone from the Play row. Marvel Rivals stays (it opens through the GeForce NOW
  web link), and GeForce NOW is still on the normal home screen.

## What's new in 0.10.7

- **Files tile** in the Dreamcast section. It opens the device's own file manager so you can copy games and BIOS from
  a USB stick: put games in a folder called `Dreamcast` and the BIOS in `BIOS`. If there is no file manager, it opens
  Settings → Storage instead. The tile is not shown in Kids mode.
- **PSP section**, on the normal home screen and in Kids mode. The PSP tile opens PPSSPP (or PPSSPP Gold), or its Play
  Store page if neither is installed. Your own `.iso`, `.cso` and `.pbp` games are added automatically, plus `.chd`
  files inside PSP folders. CodeAque looks in `ROMs/psp`, `PSP/GAME`, `PSP` and `Download` on internal storage, SD
  cards and USB sticks, and opens each game directly in PPSSPP. Nothing is downloaded and no art is bundled.

## What's new in 0.10.6: update pop-up (PC and Android)

- When CodeAque finds a newer release, a big pop-up says **New update ready (vX)**, with a short what's-new line from the
  release notes and two large buttons: **Update now** and **Later**. They work with a controller, keyboard or touch.
- **Update now** starts the normal update, the same one as the update badge (PC) or Settings > Update (Android): no
  terminal, and the download is checked against SHA256SUMS.txt.
- **Later** hides the pop-up for that version until CodeAque is started again. The update badge stays. On Android the
  pop-up also shows in Kids mode, where it only offers the update.

- **Kids mode: Update CodeAque tile** next to Wi-Fi. It checks for an update and runs the normal update if there is
  one; otherwise it says "You're up to date!". No other settings are shown.
- **Kids mode: new games show up by themselves.** Apps installed while Kids mode is on (for example from its Play
  Store tile) get their own "My New Games" row with their own icon. CodeAque spots them as soon as Android reports the
  install, and checks again when you come back from the Play Store. Grown-ups can remove them in Settings > Kids mode
  games (hidden in Kids mode).

- **Wide covers on the Featured row** (and the Kids mode Play row). GeForce NOW shows its own Google Play feature
  graphic, fetched while the app runs and cached; nothing is bundled. Until it arrives, or offline, the tile shows the
  icon. Roblox, Minecraft and Marvel Rivals use a runtime cover or the app icon (or a plain title card). No bundled
  "Duat Realm" art.

## What's new in 0.10.5

- **Kids mode Wi-Fi tile:** a big Wi-Fi row in Kids mode. It opens Android's Wi-Fi panel on Android 10+, or Wi-Fi settings on
  older versions. Under the tile it shows whether Wi-Fi is off, not connected, or connected (and the network name when
  Android allows it). No other grown-up settings are shown.

- **Dreamcast section** (normal home, after Retro, and in Kids mode). A "Dreamcast" tile opens Flycast, or its Play page if
  it isn't installed. Next to it are your own Dreamcast game files (.gdi / .cdi, and .chd in Dreamcast folders), found
  automatically in ROMs/dc, roms/dreamcast, Dreamcast and Download on internal storage and SD cards. Each one opens in
  Flycast. On Android 11+ this needs "All files access": grown-ups can turn it on in Settings > Find Dreamcast games.
  The scan also covers SD cards and USB OTG sticks (/storage/..., and /mnt/media_rw when Android allows it).
  Nothing is downloaded or linked, and no BIOS, games or Sega art are bundled. Kids mode never shows file import.
- **Your own Dreamcast BIOS:** if CodeAque finds your dc_boot.bin (or dc_bios.bin) and dc_flash.bin, at the correct sizes,
  in a storage root, BIOS, BIOS/dc, ROMs/dc, Download or RetroArch/system/dc, it copies them into Flycast's data folder
  (Android/data/com.flycast.emulator/files/data). Android 11+ only allows that with root (Magisk). Without root, CodeAque
  tells you to add that folder in Flycast > Settings > Custom Paths > BIOS Folders instead. BIOS files are never bundled or
  downloaded.

## What's new in 0.10.4: Marvel Rivals on GeForce NOW (Android)

- **Marvel Rivals tile** on the Featured row and in the Kids mode Play row. It opens the game's official GeForce NOW
  deep link (https://play.geforcenow.com/games?game-id=4b44eb06-3d68-4ca0-92b8-ce4ffd20dff4).
  - On RK3566 / Anbernic handhelds it opens in Chrome (or the default browser).
  - Elsewhere it uses the GeForce NOW app if it is installed (or just opens the app if it can't take the link),
    otherwise the browser.
- The tile picture is the official Steam store header for app 2767030. It is fetched while the app runs and cached, and
  never bundled. Offline, the tile shows CodeAque's icon and the label "Marvel Rivals".

## What's new in 0.10.3: pictures on Android game tiles

- Play games that aren't installed yet (Featured, Kids, Kids mode, GeForce NOW) now show the game's own picture from
  its official Google Play listing. CodeAque fetches it over HTTPS while running and keeps it in the app's cache. Nothing
  is bundled. A wider feature graphic is used only when the listing clearly marks one; otherwise the listing icon is used.
- **A Roblox tile with new art:** a bright blocky scene with two of CodeAque's own characters, drawn by the app
  itself. It has no Roblox characters or logo.
- **Force landscape, second try (RG353M):** before the game opens, CodeAque now also tells Android to ignore the
  orientation an app asks for (`wm set-ignore-orientation-request true`). The game only opens after the lock is in place.
  If a game is still sideways, the Play Store app "Orientation Manager" is suggested.
- Installed games keep their own installed icon. Offline, or if a listing can't be read, the tile shows CodeAque's icon
  and label as before. Labels are always shown.

## What's new in 0.10.2

- **GeForce NOW on the Featured row** (after Roblox, Minecraft and the Play Store). The app opens with its own icon when
  installed; otherwise the tile opens its official Google Play page. The Cloud row still has the web version.
  On RK3566 / Anbernic handhelds (GammaOS), where the app's sign-in fails (`nvidia://auth_redirect`), the tile opens the official
  web client https://play.geforcenow.com instead, in Chrome if installed, otherwise the default browser.
- **Kids mode** (Settings > Kids mode, recommended on the RG353M): the home shows only three big rows: Play (Roblox,
  Minecraft, GeForce NOW), Kids Games and Play Store, with larger tiles and labels for 640x480. Retro, game files, Ask,
  projector and Settings are hidden. Grown-ups hold Select (or Y / Menu) for a second to turn it off.
- **Kids row: Dragon Ball.** Dragon Ball Z Dokkan Battle, Dragon Ball Legends and Dragon Ball Gekishin Squadra (official
  Bandai Namco listings, PEGI 16 on Google Play UK) were added with the parent's OK. No other PEGI 16 titles.

## What's new in 0.10.1: boot animation and Featured tiles (Android)

- **Featured row first on the Android home:** Roblox, Minecraft and the Play Store. The Play Store tile says "Play Store not installed" if it's missing. Installed apps open with their own icon. If they're
  missing, the tile shows CodeAque's generic icon and its name, and opens the Google Play page. No logos are bundled.
- **Kids row** (second row): Pokémon Playhouse, Pokémon Quest, Pokémon Smile, Pokémon Shuffle, Sonic Dash,
  Hot Wheels Unlimited, PAW Patrol Rescue World, Toca Boca World (all PEGI 3) and Subway Surfers (PEGI 7). These are
  official Google Play listings and use the same tiles as Featured. The Dragon Ball games, Pokémon UNITE, GO and
  Café ReMix are left out: Google Play UK lists them as PEGI 16.
- **Settings > Force landscape for games** (root only, off by default). For handhelds such as the RG353M on GammaOS 1.5,
  where some games like Roblox open sideways. Before a game opens it uses root to lock the screen rotation and make every app follow it (`wm fixed-to-user-rotation`), even apps like Roblox that pick their own orientation. Choose it again
  to try the next rotation (0, 90, 270), or turn it back off. On RK3566 / Anbernic devices CodeAque suggests it once.
  *Untested on a real device*: if it doesn't help, the Play Store app "Orientation Manager" works on GammaOS.
- **Home chooser fix:** the Home intent filter is now separate, so tapping "Always" sticks. CodeAque only asks to be Home
  once, through Android's Home role, and never asks again once it is the default.
- **Settings > CodeAque boot animation** (only shown where Magisk or root is present). It downloads the
  `bootanim-v1.0` Magisk module into Downloads with a progress bar and checks its SHA-256. **Install now** then asks
  Magisk for root and offers a restart. Without root it opens the Magisk app (Modules > Install from storage).
  **Remove boot animation** undoes it at the next restart, or you can disable the module in Magisk.
  *Untested on a real device.*

## What's new in 0.10.0: pictures on the tiles

- **Game tiles** show the game's own picture. Steam, Lutris, Heroic and retro covers already did this. Now **World Games picks** do too, along with **Free on Steam / free games**: they use the art from the game's own official store listing (Steam by app id, Flathub for a Flatpak game). It is downloaded once when you are online and kept in `~/.local/share/atari/icons/`.
- **App tiles** show the icon of the app **installed on your computer** (its .desktop Icon= from your icon theme, or the Flatpak export). Nothing is downloaded for apps or websites any more.
- **Everything else** shows CodeAque's own simple icon: apps not installed yet, websites and streaming services, store catalogue and search tiles, and categories. Every tile keeps its text label.
- Offline: tiles keep the pictures already saved; anything else shows CodeAque's icon. Nothing third-party is bundled in the app or the release.
- Android: the launcher already shows the device's own app icons (PackageManager) and CodeAque's icon otherwise. It is unchanged apart from the version.

## What's new in 0.9.9 — Ask CodeAque (PC, local AI helper)

- **Ask CodeAque** (Settings > Ask CodeAque, or the Ask CodeAque tile in console-home Settings): a chat helper that answers CodeAque questions (adding games, updating, World Games, Get Games, Accounts, CodeAque-only mode, controllers). It runs a small **local, offline** model on this PC: no API key, no account, no online AI service, no per-question cost. It only gives advice; it never asks for passwords and never points to piracy / ROM sites. If it does not know, it says so.
- **One-time setup, one press, no terminal, no administrator password:** downloads the official Ollama runtime from ollama.com and the **Qwen2.5 1.5B Instruct (Q4_K_M, 986 MB, Apache 2.0)** model from Ollama — about **2.5 GB in total**, into `~/.local/share/atari/local-ai/`. Nothing is bundled in the release and nothing downloads until you press Set up. Setup first checks for **8 GB of available memory** (skip it on smaller PCs) and **7 GB free disk**.
- After setup it works with no internet; it talks only to 127.0.0.1. Chats stay in memory and are not saved to disk.
- PC only: Android, K56 and Projector mode are unchanged.
- Not tested on real hardware: the full download, answer quality and speed on an 8 GB laptop.

## What's new in 0.9.8 — World Games on PC

- **World Games:** a new top row on the PC console home for Chinese, Japanese and Korean games. Publisher catalogue tiles open official Steam store pages; selected games include Yume Nikki, Black Myth: Wukong, Wandering Sword, DAVE THE DIVER and Eternal Return.
- **English support:** search tiles use Steam's English-language filter. Open a game's Steam page to check whether English subtitles, voice audio or both are listed. Prices stay on Steam, and no third-party artwork is bundled.

## What's new in 0.9.7 — tap the Update-ready banner

- **PC console home:** the top "Update X ready" notice is now a button. Tap or click it and the same Update screen as Settings > Update CodeAque opens (notes, install, restart). You no longer have to dig through Settings for an update that is already waiting.
- **Classic PC top bar:** the green UPDATE pill was already wired the same way; it keeps that behaviour and shows a hand cursor on hover.

## What's new in 0.9.6 — Projector mode, free movies, Games Store

- **Projector mode (Android):** Settings > Projector mode. Bigger tiles, TV overscan-safe margins, Cloud and Media first. TV boxes and projectors get a one-time hint.
- **Free Movies & TV:** Pluto TV, Tubi, Plex Free, Freevee, plus BBC iPlayer / ITVX / Channel 4 (UK). Opens each service's own app or website. IPTV uses your own playlist in VLC (Android) or Hypnotix (PC).
- **Games Store:** Top / Free / Paid pages on the official stores (Steam, Epic, GOG, Humble). Prices stay on the stores. Marvel Rivals stays pinned in Free when available.
- **Accounts:** sign in inside each platform's own app. CodeAque never sees a password.
- **Website:** one-tap Android / Projector / TV box APK download button.

## What's new in 0.9.5 — game pictures, Steam and PC Games at the top

- **Pictures of your games.** My Games tiles are now tall box-art tiles. PC: Steam's own library pictures (from Steam's local cache, else Steam's public image server), Lutris's and Heroic's saved covers, and libretro box art for your ROMs (fetched once and cached; nothing is included in CodeAque). Android: the game's own banner or icon, and libretro box art for files in your game folders. Without a picture a tile gets CodeAque's own coloured art (no logos).
- **Steam first.** A Steam tab is first in the top bar: Steam Big Picture plus your installed Steam games (PC); Steam Link and the Steam app (Android). Steam games come first in My Games.
- **PC Games tab** (PC) right after Steam: Lutris, Heroic (Epic / GOG / Amazon) and Windows games installed on this PC.

| PC | Android |
|---|---|
| ![PC Steam tab](docs/screenshot-pc-steam-covers.png) | ![Android My Games](docs/screenshot-android-covers-1280.png) |

(Screenshots use made-up demo games and art.)

## What's new in 0.9.4 — your installed games on the home screen, true full screen

- **Android: My Games.** The home screen finds the games already installed on the device (apps Android marks as games) and shows them first, with their real icons. Emulators you already have (RetroArch, PPSSPP, DuckStation, …) get a tile too. **All Apps** lists every installed app. The rows update by themselves when you install or remove an app. CodeAque no longer asks for the "see all apps" permission.
- **Android: your own game files.** *Add game folder* (My Games, or Settings > Game folders) opens Android's folder picker; game files in that folder are listed and open with an emulator you have installed. Nothing is downloaded or included.
- **Android: real full screen.** No status bar or navigation bar (swipe from the edge to see them for a moment), drawn under the camera cut-out, re-applied after dialogs and when you come back.
- **PC: the same home as the Android app.** CodeAque on the PC now opens the console-style home: My Games (Steam, Lutris, Heroic and Windows games already installed, your ROM systems, installed emulators), Retro, Cloud, Emulators, Streams, Media, Music, Downloads, All Apps and Settings. Settings > Controllers, Update CodeAque, themes and CodeAque-only mode work as before. *Settings > Classic home* goes back to the old grid.

| PC | Android |
|---|---|
| ![PC console home](docs/screenshot-pc-console-home.png) | ![Android My Games](docs/screenshot-android-mygames-1280.png) |

(The game in the Android screenshot is a made-up test app.)

## What's new in 0.9.3 — the old look is gone everywhere after an update

- **The boot screen uses Code's red / chrome splash** (start menu, start-up splash with a live loading bar, login screen). Before this, the boot pictures still had the old gold art.
- **After an update, CodeAque checks the pictures stored outside its own folder** (under /boot and /usr/share). If they're old, Settings > Boot opens with one highlighted row: press it and type your password once. If only quiet boot is on, its logo is replaced straight away, again after one password box.
- **The update also tidies up old leftovers:**
  - Menu, autostart and desktop shortcuts that start an older CodeAque folder now start the updated one.
  - An old CodeAque intro video picked in Settings is removed so the current one plays. Your own videos are kept.
  - CodeAque-only mode counts as needing an update when it starts an older copy.
- **The Update screen and page headers have the neon look.**

## What's new in 0.9.2 — Christmas theme, updates everywhere, website

- **Christmas theme** (PC, Handheld, Android): falling snow, icy blues with festive red and green, snow-capped tiles and a soft original chime. Android suggests it once each December.
- **Update from Handheld mode**: Settings > Update CodeAque, plus an "Update ready" notice. Updates replace everything: app, themes, splash, icons, intro video, emulator settings and menu entries.
- **Android self-update**: Settings > Update downloads the new APK, checks its SHA-256 and opens Android's install prompt. Versions 0.9.1 and older have no updater, so install the 0.9.2 APK once by hand.
- **No-terminal first install**: double-click `CodeAque-Install.desktop` from the release page. It downloads the latest release, checks it against SHA256SUMS.txt and installs it for your user. A password box appears only if some system parts are missing.


- New website for codeaque.com (source in `website/`, published with GitHub Pages).
- Handheld mode: Settings > **Update CodeAque** tile and a small "Update ready" notice in the status bar. It uses the
  same in-app updater as the PC launcher (Settings > Update CodeAque): it checks the latest release, shows the version,
  downloads it, checks SHA256SUMS.txt, installs over your copy (your own account, no password needed) and restarts.

## What's new in 0.9.1 — new splash screen

- Code's new splash (red and chrome CODEAQUE, "INITIALISING SYSTEM...") is now the start-up screen in the PC launcher,
  Handheld / Win600 mode and the Android launcher. Its loading bar fills and the dots light up while CodeAque starts.
- It fits 1280x720 and 640x480 screens without cutting into the logo. Any key, click, tap or button skips it.
- The bundled start-up video was rebuilt from the splash (`tools/make_intro_video.sh`).

## What's new in 0.9.0 — new look, Android themes

- **New CodeAque logo and a pure gaming look everywhere** (PC launcher, Handheld mode, Android launcher,
  start-up video): dark charcoal, the white CODEAQUE logo and a neon cyan accent. The old Egyptian
  artwork (ankh, Anubis, pyramids, gold & emerald) is gone from the defaults.
- **Android launcher themes** (Settings > Theme): **Neon** (default), **Power Up** (orange & blue energy
  aura, power-up sound) and **Catch** (red, white & yellow sunburst, spinning-star select, chime).
  All original art and sound.
- **Android: Settings > Wallpaper** uses your own picture from the device as the background.
- Untested on real handhelds (RG353V, RG3566, Win600).

## What's new in 0.8.0 — Win600 installer and Android launcher (untested on real hardware)

- **Anbernic Win600:** one command installs CodeAque, every supported emulator, sets them up for the
  1280x720 screen and the built-in pad, turns on Handheld mode and starts at login:
  `bash scripts/install-win600.sh`. Step-by-step guide (Live USB, boot keys, install): [docs/win600.md](docs/win600.md).
- **CodeAque Launcher for Android** (RG3566 and similar): a light home-screen app in the Handheld look
  that opens your installed apps, offers the Play Store page for missing ones, and opens RetroArch for
  retro. `codeaque-launcher.apk` is on the release. Guide: [docs/android.md](docs/android.md). Source: `android/`.
- Nothing is bundled: no BIOS, firmware, keys, ROMs or games.

## What's new in 0.7.0 — Handheld Edition (untested on real hardware)

- New Handheld mode for small 1280x720 gamepad devices (made with the Anbernic Win600 in mind).
- Big, gamepad-only menu: Games, Cloud, Emulators, Streams, Media, Music, Downloads, Settings. PC launchers are hidden.
- Emulators hub with all supported systems, original icons, no logos. Nothing is bundled: bring your own games and BIOS files.
- Soft new sounds and a flowing wave background that follows Reduce effects (AUTO turns them down on weak chips).
- Switch on: Settings > Handheld mode, or start once with `--handheld`. To boot straight into it, turn Handheld mode on and use `install.sh --autostart`. Leave with Settings > Leave Handheld.
- Not yet tried on a real Win600.

## What's new in 0.6.1

**Updating:** in-app update (Settings) as usual.

* **Sleeker home screen.** The highlighted game's own picture fills the whole screen behind the menus, blurred and darkened. It fades across when you move and drifts a little sideways. Games without a picture get a soft emerald and gold glow in the game's colour.
* **See-through "glass" panels** with softer rounded corners, fine light edges and soft shadows. The top bar is much slimmer, the hint bar is thinner, the covers are bigger and there is more space around everything.
* **Smooth movement:** the focused cover and system tile grow a little and glow, with eased animations.
* **Settings > Reduce effects** (AUTO / ON / OFF) turns off the blur, the shadows and the big picture. AUTO switches them off by itself on weak graphics chips (software drawing, older Intel HD, Atom and similar). The old *Reduce animations* setting still stops everything moving.
* **Grid / list with the pad:** press the right stick (R3), or V on the keyboard. It is shown in the hint bar.
* **Pad reminder is now a small note** at the top right, with an X to close it. It shows only when a pad that was connected earlier drops. It hides as soon as you use the keyboard or the mouse. *Settings > Show pad reminder* turns it off, and the choice is remembered. Remove and re-pair is in Settings > Controllers.

![Home 1920x1080](docs/screenshot-home-1920x1080.png)

### Not tested
- Not looked at on the Dell itself, so the speed (60 fps) and the AUTO detection are not checked on real hardware. Screenshots here are drawn by the computer's processor, not a graphics chip.
- The demo games have no pictures, so the screenshots show the glow rather than blurred game art. The fade between two pictures is checked by an automatic test.
- The pad reminder only knows pads that were connected while CodeAque was running. A pad that dropped before CodeAque started shows no note; Settings > Controllers still lists it.

## What's new in 0.6.0

**Updating:** in-app update (Settings) as usual.

* **New home screen.** Pill tabs along the top (the chosen one glows gold), a row of system tiles (gold frame on the chosen one), a side list with how many games each system has, and a big header for the chosen system with its name, a short description, a drawn console picture and small info chips (games, favourites, played).
* **Games row with Filter, Sort and a grid / list switch**, then a **Recently Played** row. Everything works with a controller, the keyboard or the mouse. The grid / list choice is also in Options.
* **Cloud Gaming tiles:** Xbox Cloud Gaming, GeForce NOW, Amazon Luna, Boosteroid, Antstream Arcade and Blacknut. Each opens full screen in the browser. You need your own account (and usually a subscription) with each service, and a good internet connection.
* **EA app and Rockstar Games Launcher** tiles: one press installs them through Lutris (Lutris must be installed), the next press starts them. Games with anti-cheat often refuse to run on Linux.
* All pictures are drawn by CodeAque; no company logos.

![Home 1920x1080](docs/screenshot-home-1920x1080.png)

### Not tested
- Not looked at on the Dell itself; checked in screenshots at 1366x768 and 1920x1080.
- The cloud services and the Lutris installs of the EA app and Rockstar launcher were not run for real (no accounts here).
- Utomik is not included: it closed in January 2025.

## What's new in 0.5.8

**Updating:** in-app update (Settings) as usual.

* **Streaming and app tiles are sharp now.** The Netflix tile (and YouTube, Disney+, Spotify, Instagram, Steam and the other app tiles) used each website's small downloaded icon, stretched up to the tile's size, so it looked blurry. They now use CodeAque's own drawn (vector) pictures in gold on emerald, with the name underneath, for example a screen with a play button and "Netflix". They stay sharp at any screen size.
* **No company logos:** these tiles no longer download or show any website's or app's logo. Game art (game covers, free games) is unchanged.
* **All small icons** (top bar, system tiles, menus) are now drawn at your screen's real pixel density with extra head-room, so they stay crisp when the screen is scaled up or a tile grows when selected.
* **Game covers** are now loaded at the tile's real size on your screen (at least 512 px) instead of a fixed size.

### Not tested
- Not looked at on the Dell itself. Checked in screenshots here at normal and double (2x) scaling.

## What's new in 0.5.7

**Updating:** in-app update (Settings) as usual. About 15 seconds after it starts, CodeAque asks for your password once to update its Bluetooth helper.

### Xbox: one-tap "Fix game file"
* **Why a game can stop at the Xbox logo:** xemu only starts **XISO** images. A full disc dump (Redump-style) has the game further into the file, and xemu stops at the logo.
* CodeAque checks every Xbox game file by itself:
  - XISO: the Xbox disc header (`MICROSOFT*XBOX*MEDIA`) at 0x10000
  - full disc dump: the same header at 0x18300000 + 0x10000
* The tile shows a hint:
  - **"Fix game file"** for a full disc dump
  - **"Not an Xbox disc"** for a Dreamcast game (Shenmue 1 is a Dreamcast game: move it to the Dreamcast folder), a disc of another console, or a damaged or half-copied file
* **Options > Fix my game > Fix game file:** one tap makes a trimmed XISO **copy** next to the original (`<name>.xiso`). Progress shows on the page, then **Done**. The library then shows the game once, as the copy, and starts it.
* **The original is never changed or deleted.** Found while testing: extract-xiso renames the file it converts to `.old`. So CodeAque never hands it your file, only a link to it in a private folder, and checks your file is unchanged afterwards. The same protection is now used for the automatic conversion at launch. In older versions that conversion could have renamed your original to `<name>.iso.old`. If you find such a file, rename it back.
* The free tool **extract-xiso** (open source, XboxDev) is downloaded once if needed: the official Linux build, pinned and checked by SHA-256. No games, BIOS or keys are downloaded.

### Controllers
* **Home banner:** "Pad not connected: press PS (some non-Sony pads need SHARE + PS each time)", with **REMOVE AND RE-PAIR (R)**. Below it: "Used this pad on Windows or a PS4? It remembers only one - hold SHARE + PS to bring it back here. Xbox pads: press the Xbox button."
* Third-party PS4-style pads often have to be paired again each time (SHARE + PS). That is how many of them work, not a CodeAque fault.
* **Kept connectable, also after sleep:** CodeAque's Bluetooth helper now runs all the time and checks every 20 seconds. It keeps the adapter on, **connectable** and bondable (`btmgmt`), keeps paired pads **Trusted**, and turns page scan back on if it is off. It also covers waking from sleep.
* **Send diagnostics** now shows:
  - `btmgmt info`: the adapter address and its current settings, with a warning if it is not connectable
  - `bluetoothctl show`: Powered, Pairable, Discoverable
  - the saved key fingerprint, and whether the pairing helper is running and what it answered
  - **only the useful Bluetooth log lines** (input, HID, connect, auth, pairing, key, refused, the pad's address) instead of the start-up audio lines
* The pairing helper now also accepts the HID "Authorize service" request when Bluetooth does not name the device. It still says no when no pad is paired here.
* **Xbox Series / One Bluetooth pads:** paired from CodeAque's pairing page (hold the small pair button on top until the Xbox logo flashes fast). Linux's built-in support is used, so xpadneo is not needed. They reconnect with the Xbox button and get the Xbox button hints and the same automatic emulator setup as other pads.

### Not tested on real hardware
- Fix game file: the conversion was really run here with the real extract-xiso on a made-up disc dump. It was not tried on Shenmue II or on the Dell. If the game still stops at the logo after fixing, the file itself may be damaged.
- Bluetooth helper and diagnostics: tested with pretend tools only.
- No Xbox Bluetooth pad was available to test.

## What's new in 0.5.6

**Updating:** in-app update (Settings) as usual, then restart the computer once.

### PS4 pad: just press PS after a restart
* **Found from your diagnostics:** CodeAque itself was getting in the way. Every few seconds it tried to call the pad (Bluetooth log: `Host is down (112)`). When you pressed PS and the pad tried to connect in, Bluetooth refused it because CodeAque's own attempt was still running (`Refusing input device connect: Operation already in progress (114)`).
* **Fixed:** CodeAque no longer calls out to PlayStation / Bluetooth controllers at all. The 3- and 8-second connect loop and the 10-second "quick connect" are gone for pads. CodeAque only keeps Bluetooth on, keeps the computer connectable and keeps the pad Trusted, and lets the pad connect in when you press PS.
* **Pairing makes a proper bond:** Remove and re-pair now switches the adapter on and pairable, pairs with the helper in the same step, and marks the pad Trusted before it finishes.
* **Saved pairing key check:** after Remove and re-pair, and in Send diagnostics, CodeAque checks (password once) that a key for the pad is saved in `/var/lib/bluetooth`. It shows **Saved pairing key: yes / NO** plus a short fingerprint (never the key itself). If the fingerprint changes between checks, it tells you the pad was paired again somewhere else.
* The home banner and the Controllers page now show **Trusted** and **Bonded (key saved)** plainly.
* **Dual boot:** if you pair the pad in Windows (or with a PS4), it gets a new key and Linux's key stops working. Then only SHARE + PS works here. Pair it in one place only.

### Xbox: "Get a formatted hard disk" now always finishes
* *Why it failed:* the checksums CodeAque expects are right. I checked them again against xemu's official release today: the zip `d9f5a4c1...` and `xbox_hdd.qcow2` inside it `eb35d069...` both match. But xemu **writes to the disk while you play**, so after one use the file no longer matches, and CodeAque refused to touch it.
* **Now:** the existing file is **renamed, never deleted**, to `xbox_hdd_formatted.qcow2.<date-time>.bak`. Then the verified fresh disk goes in place and `hdd_path` is set. One tap, with a progress bar, then **Done** (it names the .bak). If the download fails, your old disk is put back where it was.

### Not tested on real hardware
- Not tried on the Dell or with the real DS4. The pad fix matches the errors in your Bluetooth log, but I could not press PS here. Tested with pretend Bluetooth tools.
- The disk fix ran with a real download of xemu's disk and pretend files. It was not run inside xemu on the Dell.

## What's new in 0.5.5

**Updating:** in-app update (Settings) as usual. About 15 seconds after CodeAque starts, it asks for your password once to apply the new Bluetooth fixes. Then **restart the computer once**.

### What changed
* **The pairing helper could say "no" to your own pad.** When the DS4 connects, Bluetooth may ask "Authorize service ... (yes/no)" without naming the pad. CodeAque 0.5.4's helper then answered **no**. Now it uses the pad Bluetooth reported just before that question, so it says yes to your paired pad and still no to strangers. This is the most likely reason pressing PS did nothing.
* **Quick connect after PS:** as soon as the helper sees your paired pad wake up, CodeAque asks it to connect again and again for about 10 seconds. While a pad is waiting, the background check also runs every 3 seconds instead of every 8.
* **The computer stays reachable for the pad:** at boot and in the fix, the adapter is made connectable and bondable (`btmgmt connectable on`, `bondable on`).
* **Kernel parts a PS4 pad needs** (`uhid`, `hidp`, `hid_playstation`) are loaded now and at every start (`/etc/modules-load.d/codeaque-bluetooth.conf`).
* **The pad is not dropped for being idle:** `IdleTimeout=0` in `/etc/bluetooth/input.conf`.
* The fix runs by itself once in 0.5.5 (password once). Old files are kept as `*.codeaque.bak`.
* **Home banner fits the screen now** (it was cut off on the right): "Wireless Controller: press PS to connect  [REMOVE AND RE-PAIR (R)]".

### Send diagnostics (new)
* **Settings > Controllers > Send diagnostics** (also on the Bluetooth pairing page). It shows:
  - for your pad: paired / trusted / bonded (key saved) / connected
  - the adapter: powered, pairable, discoverable
  - the kernel parts: bluetooth, hidp, uhid, hid_playstation, each yes or NO
  - the last 20 lines of the Bluetooth service log from this start
* Take a photo and send it. If the pad still does not connect, this shows which step fails.

### What to try
1. Update, enter the password when asked, then **restart the computer**.
2. On the home screen, press **PS** once and wait about 10 seconds.
3. If it still does not connect: open Settings > Controllers > **Send diagnostics** right after pressing PS, and photograph it.
4. As a last resort, press **REMOVE AND RE-PAIR** (hold SHARE + PS until the light double-blinks first), restart, and try PS again.

### Not tested on real hardware
- Not tried on the Dell or with the real DS4. Tested with pretend Bluetooth tools and an offscreen screen.
- The agent fix is my best guess at the cause, not proven. If the log shows a different error (for example a missing key, which can happen if Windows paired the pad since), the diagnostics will show it.
- The Bluetooth log only shows if this user may read the system log. On Mint, admin users normally can; otherwise it says "not readable".

## What's new in 0.5.4

**Updating:** in-app update (Settings) as usual. About 15 seconds after CodeAque starts, it asks for your password once to apply the new Bluetooth fixes.

### Where the Remove and re-pair button is now
* **Home screen:** whenever a controller is paired but not connected, a blue banner appears under the top bar: **"Wireless Controller: press the PS button to connect"** with a big red **REMOVE AND RE-PAIR (R)** button. Click it or press **R** on the keyboard. The pad pill at the top right also says **"Pad: press PS to connect"**.
* **Settings > Controllers** and **the Bluetooth pairing page**: the same **REMOVE AND RE-PAIR** row is the first thing on the page.
* *Why you could not find it in 0.5.3:* the button only appeared after you pressed Search on the pairing page. Now it shows for any paired pad that is not connected, with no searching first.
* How to use it: hold **SHARE + PS** on the pad until the light double-blinks, then press the button. It removes the old pairing, pairs, trusts and connects the pad, then checks that the pairing key was saved.

### Why the pad did not come back after a restart (what was found and changed)
* **In CodeAque mode there was nothing to say yes to the pad.** That full-screen session has no desktop and so no Bluetooth helper (blueman) running. When a DS4 reconnects, Bluetooth can ask someone to approve it, and with nobody there it was refused. **CodeAque now runs its own pairing helper the whole time it is open.** It only says yes to controllers already paired on this computer, or the one being re-paired, and says no to everything else.
* **Bluetooth is switched on at every start, even before CodeAque opens.** Fix controller reconnect now also turns the Bluetooth service on at startup, unblocks the radio, and adds a small system helper (`codeaque-bluetooth-on.service`) that switches the adapter on at boot. It also sets `JustWorksRepairing=always`, which lets a DS4 pair again without a code.
* **The Bluetooth icon in the Mint panel:** the same fix installs blueman (the Mint panel's Bluetooth icon) if it is missing (needs internet). In CodeAque mode there is no panel, so you do everything inside CodeAque instead.
* **The fix runs by itself once** in 0.5.4 when anything above is missing (password once, typed in CodeAque's own box). After that it does not ask again.
* **Controller check** now also shows whether the Bluetooth service starts at boot, whether it is running, whether the boot helper is there, and whether blueman is installed.
* **A DS4 normally has to be woken with the PS button:** a switched-off PS4 pad cannot be called by the computer. Press PS once after the restart. The banner tells you this.

### Not tested on real hardware
- Not tried on the Dell or with the real DS4 in CodeAque mode. Tested with pretend Bluetooth tools and an offscreen screen.
- My main suspect is the missing pairing helper in CodeAque mode, but I could not prove it from here. If the pad still does not come back after pressing PS, press Controller check and send me what it says.
- Installing blueman needs internet; if it fails, nothing else is affected.

## What's new in 0.5.3



* **The on-screen buttons now match the pad in your hand.** Use a PS4 / PS5 pad (DualShock 4, DualSense - "Wireless Controller") and the bottom bar shows cross / circle / square / triangle in PlayStation-style colours, OPTIONS and L1 / R1. Use an Xbox pad and it shows A / B / X / Y in their colours, the Menu button and LB / RB. Other pads get the Xbox style (the layout they use). It switches by itself, live, to whichever pad pressed a button last - no setting needed.
* The written prompts change too: "Esc / B = back" becomes "Esc / Circle = back", "Enter / A" becomes "Enter / Cross" and so on, on every page, in Settings, the import screen and the WiFi screen.
* **Settings > Button pictures: Auto / PlayStation / Xbox** if you want to fix one style (Auto is the default).
* The button shapes are drawn by CodeAque - no Sony or Microsoft logos.

### Not tested on real hardware
- Tested with an offscreen screen and made-up pad names / button presses (PS4, PS5, Xbox, 8BitDo names); not with the real DS4 on the Dell. The style is chosen from the pad's name as Linux reports it ("Wireless Controller" = PlayStation; names with "Xbox" / "Microsoft" = Xbox); a pad with an unusual name gets the Xbox style - use the Settings switch then.
- A few prompts written inside emulators or Steam are their own and are not changed.

### Picture shape (no more side bars)
* **Settings > Picture shape: Fill screen** (default) / **Widescreen hack** / **Original**, written into each emulator's own settings by itself before every game:
  - Fill screen: the picture uses the whole screen, full height, no side bars (stretched). PCSX2 `AspectRatio = Stretch`, DuckStation `Stretch To Fill` (integer scaling off, so no gap at the top), Dolphin stretch, PPSSPP stretch, RetroArch "Full" with integer scaling off, xemu `fit = stretch`.
  - Widescreen hack: a real wide picture where the emulator has one (PCSX2 widescreen patches + 16:9, DuckStation widescreen hack, Dolphin widescreen hack, xemu 16:9); some games show small glitches with it.
  - Original: the game's own shape (4:3 for The Great Escape on PS2: bars at the sides).
* A copy of each settings file is kept once (`*.codeaque.bak`); nothing else in them changes.

### Not tested (picture)
- Written in each emulator's documented setting names and checked on sample files only; not tried by running The Great Escape here. RetroArch's "Full" index (24) is from RetroArch 1.10+ and may differ in older versions. Whether PCSX2 has widescreen patches for a given game depends on the game.

### Xbox: "Get a formatted hard disk" now shows what it is doing
* *Why it seemed to do nothing in 0.5.2:* the download itself worked, but the xemu page never refreshed when it finished (the page was not marked as "on screen" for background jobs), so no result appeared.
* Now the page shows a progress bar - **Downloading / Checking / Setting it up** - and then **"Done, set up."** with the exact `hdd_path` read back from xemu.toml. If anything fails (no internet, checksum mismatch) it says why in plain words, with **Try again** and **Open xemu's disk page in the browser** (download it there, then "Find my BIOS files in Downloads").
* Tested: the real download + checksum + xemu.toml write ran here for real (into a test folder); the page flow was tested with a pretend download. Not tried on the Dell.

### Boot menu: a reminder to update it
* *Why the old menu was still there:* the new menu (only CodeAque and Windows) is written when you press **Install CodeAque boot screen**; updating CodeAque does not touch the boot files by itself.
* Now, after an update, if the boot screen was installed before and the start menu still has the old entries, CodeAque opens **Settings > Boot screen** once by itself: **one tap** on the highlighted row (plus your password) updates it.
* Settings > Boot screen shows **"Boot menu: up to date"** with the entries, or **"Boot menu is NOT up to date - press to update it"** listing what is still there.
* After Install, CodeAque reads `/boot/grub/grub.cfg` back. If it still lists Mint's or os-prober's entries, it says so plainly and offers the same one-tap fix.
* Not tested on the Dell: checked with sample grub.cfg files and pretend tools.
* **Only "CodeAque" and "Windows"** now (in that order): the "UEFI Firmware Settings" entry (`/etc/grub.d/30_uefi-firmware`) is switched off too, with its old setting kept in the backup; Restore switches it back on (so does "Recovery entry: SHOWN"). The computer's firmware setup is still reachable with the Dell's own F2 key at power-on.
* **Countdown fits:** it now reads "Starting CodeAque in 5s" in a wider box (it was cut off on the right at 1366x768). Press Install boot screen once more to get both changes (CodeAque reminds you once after the update).
* Not tested on the Dell: the GRUB layout is checked with the preview picture only; GRUB's real font size at 1366x768 was not seen.

### PS4 pad reconnecting after a restart
* **Automatic, no taps:** CodeAque now keeps Bluetooth switched on and, every few seconds, asks each paired controller that is not connected to connect (and marks it Trusted if it was not). So after a restart, switching the DS4 on with PS should bring it back by itself while CodeAque runs.
* **Reconnect settings applied by themselves:** the first time CodeAque 0.5.3 starts with a paired pad and the Bluetooth settings are not right (AutoEnable, FastConnectable, ClassicBondedOnly=false), it applies Fix controller reconnect on its own. Changing /etc/bluetooth needs the administrator, so **the password box appears once** - that cannot be avoided; after that it never asks again.
* **Remove and re-pair (one tap):** a pad that shows **Paired** but does not connect when you press PS usually has a stale pairing. On the Bluetooth page, next to such a pad: hold SHARE + PS until the light double-blinks, press **Remove and re-pair** - CodeAque removes the old pairing, searches, pairs (with a pairing agent so the key is saved), trusts and connects it, then reads it back to make sure **Trusted** and **Bonded** stuck.
* **Controller check:** for each paired pad shows paired / trusted / bonded (key saved) / connected, plus the Bluetooth settings that matter (AutoEnable, FastConnectable, ClassicBondedOnly, UserspaceHID), and points to the fix.
* **Fix controller reconnect** now also sets `FastConnectable=true` and `ReconnectAttempts=7`, restarts Bluetooth and **reads the files back** to confirm the change stuck (0.5.2 did not check). UserspaceHID is shown but left as Mint set it.
* Dual boot: only matters if a pad was ever paired in Windows (one adapter = one key per pad); Controller check mentions it as the less likely cause.
* Not tested on the Dell or with the real DS4: checked with a pretend bluetoothctl. Whether the stale pairing is the cause there is the best guess from your description; Controller check will show it.

### CodeAque USB (plug and play)
* **Plug in a USB stick and CodeAque looks at it by itself** (Mint mounts sticks automatically): it scans it with Find my games and Find my BIOS files and shows the list. Then one tap:
  - **Play them from the USB stick** - nothing is copied; the stick's game folders are added to each console, and the games show while the stick is plugged in (when it is unplugged they disappear from the list - nothing is deleted - and come back next time), or
  - **copy them to this computer** (the usual button at the bottom), and
  - if BIOS files are on it: **check and copy them**.
* **Settings > Make a CodeAque USB:** pick a plugged-in stick and CodeAque adds a `CodeAque` folder with one folder per console, a `BIOS` folder and a README. It **does not format or erase anything** - your files on the stick stay. (Formatting was left out on purpose: it is the one step that can destroy data, and an existing stick works fine.)
* Legal only: CodeAque includes and downloads no commercial games, BIOS or keys; the README says so.
* Not in this version: greying out unplugged games instead of hiding them, and pre-filling a stick with free homebrew (I could not yet check each homebrew file's licence properly).
* Not tested with a real USB stick on the Dell: tested with a folder pretending to be a plugged-in stick.

**CodeAque Live USB (0.5.9):** a bootable stick image (Linux Mint based, UEFI + Secure Boot + BIOS) that starts straight into CodeAque, with Try (keeps your settings), Install (next to Windows) and Safe graphics. How to download, check and write it with Rufus: [docs/live-usb.md](docs/live-usb.md). Older plan: [docs/live-usb-plan.md](docs/live-usb-plan.md).

## What's new in 0.5.2

- **Controllers just work:** PS4 DualShock 4 moves the menus (also when switched on later); before every game CodeAque writes player 1's pad into PCSX2, DuckStation, Dolphin, RetroArch and xemu by itself. Bluetooth search really searches now (DS4 tip: hold SHARE + PS), paired pads are trusted, and "Fix controller reconnect" stops re-pairing.
- **Xbox:** one-tap formatted hard disk (xemu's own, checksum verified); full disc dumps are detected and converted to XISO when extract-xiso is there.
- **Games open full screen** (Settings switch, ON by default) in every emulator.
- **Modern Games:** Steam games with ProtonDB badges; anti-cheat games say so and offer Play on Windows.
- **Boot menu:** only CodeAque and Windows (recovery switch), wider entries, Mint splash removed from every kernel; status shows the active Plymouth theme.
- **Top bar:** search no longer overlaps ADD GAMES; the bar shrinks to fit.

## What's new in 0.5.1

* **Steam at boot now really stays hidden.** *Cause in 0.5.0:* in CodeAque-only mode CodeAque's own Steam watcher saw the Steam it had just started at boot as "a Steam CodeAque did not start" and asked it to open Big Picture - and Steam's "Start in Big Picture mode" setting (which CodeAque had switched on in earlier versions) did the same - so Steam came up full screen in front. Now: the boot start is marked as CodeAque's own (never asked for Big Picture), "Start in Big Picture mode" is switched off while Steam is closed when "Start Steam at boot (hidden)" is on (the Steam tile still opens Big Picture), and for the first 2 minutes any Steam window that appears is minimised (or hidden, when there is no window manager) with `xdotool` / `wmctrl`, and CodeAque is put back in front - once more when Steam has finished loading. The installer now adds `xdotool` and `wmctrl`. `steam -silent` goes to the real Steam (native or Flatpak) unchanged.
* **Quiet boot + CodeAque splash work together.** Installing the boot screen while Quiet boot is on keeps the hidden menu (Shift / Esc shows it) and only changes the theme and splash; `quiet splash` stays in the kernel options; the CodeAque Plymouth theme is set as the default (plymouthd.conf `Theme=codeaque`, `ShowDelay=0` so a fast start still shows it, and the default.plymouth link), `update-initramfs` runs and CodeAque checks the splash really is inside the start-up files. With NVIDIA's own driver, `nvidia-drm.modeset=1` is added (without it no splash can show). Turning Quiet boot on later also uses the CodeAque splash when it is installed. **Settings > Boot screen** has a status line: installed yes/no, CodeAque splash active yes/no (and which Plymouth theme), Quiet start on/off, and a warning when this start had no `splash` in its kernel options. *If you installed the 0.5.0 boot screen, press Install CodeAque boot screen once more.*
* **No Linux Mint logo at start, restart or shut-down:** Install CodeAque boot screen makes the CodeAque splash the default Plymouth theme (default.plymouth link + `plymouth-set-default-theme` + plymouthd.conf, then `update-initramfs -u`), so the same splash shows when shutting down and restarting; the login screen (LightDM's slick greeter, also shown when switching between the desktop and CodeAque-only mode) gets CodeAque's picture and no Mint logo (only when that greeter is installed; its old file is backed up). **Restore old boot screen** puts all of it back. The Dell logo in the first second comes from the computer's own firmware and cannot be changed by CodeAque.
* **Themes are easy to find:** a **Theme** entry in the left list (also in CodeAque-only mode), and Theme is now the first line in Settings.
* **World Games** (left list): Japan / China / Korea tabs with your games from each region (found by the region tag in the file name, like `(Japan)`, `(J)`, `(Korea)`, `(China)`) and a short list of games their makers give away for free, each with year, system, CodeAque's own description and the official Steam page: Yume Nikki (Japan); NARAKA: BLADEPOINT and Marvel Rivals (China); MapleStory, Lost Ark and Eternal Return (Korea - the first two use a kernel anti-cheat and may not run on Linux). No ROM / ISO sites, no art.

- **Brightness**: Settings > Brightness and a quick slider (sun) on the home screen; brightnessctl, then /sys/class/backlight, then xrandr; one-tap **Fix brightness** (acpi_backlight=native, then vendor; backup + Undo). Untested on the Dell.
- **Controller pill always on the home screen** ("No controller - tap to pair"), battery from kernel / UPower / BlueZ. Untested with a real pad.
- **Xbox:** Make hard disk (installs qemu-utils if needed, blank 8 GB disk, how to format it), Flatpak BIOS paths made permanent, Find BIOS files in Downloads.

## What's new in 0.5.0

* **Pair a Bluetooth controller** (Controllers page): plain steps for putting common pads into pairing mode, then **Search** (15 seconds), a list with controllers first, and one press to **pair, trust and connect** (BlueZ's `bluetoothctl`, the same as the desktop's Bluetooth settings). The administrator password is asked in CodeAque's own box only if Bluetooth is blocked or its service is stopped. Paired pads can be reconnected or forgotten.
* **Controller battery in the top bar:** a small pill per connected pad - the percentage, "Charging 40%", "Full", or "Battery unknown" for a wireless pad that does not report it (wired pads without a report are not shown). At 15% or less the pill turns red and CodeAque says once "Controller battery low". Read from `/sys/class/power_supply`, with UPower as the second source; checked every 20 seconds.
* **Screen to TV** (Settings > Screen to TV): HDMI cable steps; shows which screens are plugged in; **Same picture on both screens**, **TV only** and **This screen only** (X11 with `xrandr`; a change undoes itself after 15 seconds unless you press **Keep this**); wireless steps for Miracast (opens GNOME Network Displays when installed) and Chromecast (from Chrome / Chromium).
* **Steam games stuck on "Starting Steam... 26 s" fixed.** CodeAque no longer waits for Steam's window process before asking for the game: if Steam is running it asks straight away (`steam://rungameid/<id>`); if Steam is starting it asks after at most 12 s, and then **asks again every 8 seconds** (up to 8 times) until the game's process appears. Steam is started with `-silent` (Big Picture `-gamepadui` in CodeAque-only mode or when that setting is on). Steam is now also recognised by its process name and `~/.steam/steam.pid` (its helpers rewrite their command lines, which hid a running Steam). Every step goes to `session.log`, and the Now Playing screen has **Copy Steam log** (Y / C): CodeAque's Steam steps plus the end of Steam's own logs, copied to the clipboard and saved as `~/CodeAque-steam-log.txt`.
* **Start Steam at boot (hidden)** (Settings, on by default when Steam is installed): when CodeAque starts (CodeAque-only mode and desktop) it runs `steam -silent`, so Steam signs in with **its own** remembered login and waits in the background without taking the screen; games then open with just `steam://rungameid`. CodeAque never sees or stores a Steam password. If Steam has no remembered login, CodeAque shows "Open Steam once to log in" instead.
* **Every Steam game uses the fixed start** (Heavy Rain, Marvel Rivals, all others). For **Marvel Rivals**, if it does not start, CodeAque shows the known fix: Steam launch option `SteamDeck=1 %command%` (from ProtonDB / Steam community reports).
* **Create** (left list): **Unreal Engine** - a guided page with the official Linux download page (you sign in there with your free Epic account), finds an unpacked `UnrealEditor` (or pick it yourself) and starts it; with an honest note that it needs a strong computer (best on the new RTX laptop). Nothing is downloaded by CodeAque. **Roblox Studio** - says plainly it has no Linux version; when this computer also has Windows in its boot menu, **Reboot into Windows** (once, after you confirm). **Godot** (free, open source) - installed only when you press Install.
* **Boot screen** (Settings > Boot screen): **Install CodeAque boot screen** - a start-up menu made from CodeAque's boot art with plain gold **CodeAque** (default, starts by itself after 5 s) and **Windows**, the distro's Advanced options as a small last line for recovery, and a new splash: falling code made of our own symbols, a slow glow on the eyes, logo and ankh, a live green / gold progress bar and fade-in / fade-out; **Animated splash: OFF** gives a still picture for older graphics cards. It backs up `/etc/default/grub`, the old theme and the old splash choice first, turns on the Windows search (os-prober), runs `update-grub`, reads `grub.cfg` back, and puts everything back by itself if a step fails. **Restore old boot screen** undoes it. It never touches partitions, the disk layout or Windows. (The four-pane window shape in the art was replaced by an original ankh made of code symbols; the baked-in text and bar are live now.)
* **Find my BIOS files** (Settings, Emulators, and the missing-BIOS message): one press looks through Downloads (also inside .zip / .7z / .rar) by name, size and checksum, shows each file and where it goes, and copies on Yes (also updating `xemu.toml`). Nothing is downloaded.
* **Find my games** (Settings and Add Games): looks through Downloads, Desktop, Documents, USB drives, game folders and archives for **your own games and backups**, works out the console per file (extension, header, size, disc images, Xbox folders, multi-disc sets kept together), lists them by system with the destination, and moves or copies (your choice) into `~/Games/CodeAque/<system>`, then rescans. Unknown files and duplicates are skipped and listed. No downloads of any kind.
* **PC Games Installer:** Windows game folders are recognised and the main program is picked (setup, uninstall, redistributables and crash reporters are skipped; you can change the pick). A `setup.exe` can be run through the PC Games Installer and the installed game is then added. Each game has its own folder for Windows settings. The support files are installed only when you press Install (password in CodeAque's box). Anti-cheat warning included. (Advanced: this uses umu / Proton / Wine behind the scenes.)
* **Themes** (Settings > Theme): CodeAque Gold (default), Midnight, Neon, Light and Hoodlum Asylum (dark teal / purple with gold and a rain effect you can switch off). Applies at once and is remembered; every theme is checked for readable text and a visible controller highlight; one file per theme, and your own files in `~/.config/atari/themes/`.
* **Sim & Tycoon** (left list): your simulation and management games from Steam, PC Games, DOS and consoles (by title or genre), plus any you add or hide yourself. **Theme Hospital** is the featured game at the top, played with CorsixTH using **your own** Theme Hospital files, found automatically (GOG, EA / Origin, Heroic, ~/Games, Downloads, PC Games folders, Steam); without them it says "You need your own Theme Hospital files". Optional open-source engines, installed only when you press Install: CorsixTH (MIT), OpenRCT2 (GPL-3.0, your RCT2 files), OpenTTD (GPL-2.0, free with OpenGFX / OpenSFX / OpenMSX), Augustus (AGPL-3.0, your Caesar III files). No game data, logos or art included.
* **The project moved to github.com/hoodlumasylum/codeaque.** The updater checks the new address first and the old one as a fallback; old links redirect; the `atari` / `code` / `codeaque` commands and file names are unchanged.

## What's new in 0.4.9

* **Xbox: "Failed to open flash file ''" fixed.** *Cause:* xemu writes its own `xemu.toml` with **empty** file paths the first time it starts, and CodeAque only wrote the paths when no `xemu.toml` existed - so the paths stayed empty. Now CodeAque checks and fills in the `[sys.files]` paths (`bootrom_path`, `flashrom_path`, `eeprom_path`, `hdd_path`) after **Add BIOS files**, again **just before every Xbox game starts**, and on demand with **Settings > Emulators > Xbox: check and repair xemu settings**. A path you chose yourself that still works is never changed; the other settings in the file are left alone; a copy of the old file is kept once (`xemu.toml.codeaque-backup`). It handles the Flatpak file (`~/.var/app/app.xemu.xemu/data/xemu/xemu/xemu.toml`), the normal/AppImage one (`~/.local/share/xemu/xemu/xemu.toml`) and a portable `xemu.toml` next to the program.
* **BIOS names and sizes.** `Complex_4627.bin`, `Complex 4627`, `complex-4627-v1.03.BIN`, Cerbios, `MCPX v1.0.rom` ... are recognised (copied under the standard name), the sizes xemu needs are checked (boot ROM 512 bytes; BIOS 256 KB / 512 KB / 1 MB), and a single unnamed file of the right size next to the other Xbox files is offered as the BIOS (marked "unusual file - check it"). A missing boot ROM, BIOS or disk image is named in plain words - on the repair page and instead of xemu's own empty dialog when you press Play.
* **Make hard disk (8 GB)** button, always shown: installs `qemu-utils` if needed (asks for your password), makes a blank `xbox_hdd.qcow2` in xemu's folder and writes `hdd_path`. A blank disk must still be formatted (xemu's free ready-made disk, your own Xbox's disk, or XboxHDM / FATXplorer); the page explains. Temporary Flatpak `/run/user/.../doc/...` BIOS paths are copied into xemu's folder automatically. Nothing is bundled or downloaded.
* **File viewer ("My files"):** every folder now shows **where you are** (breadcrumb), **Up**, and **All places**. The list of places has **Downloads, Games, Videos, each games folder (~/Games/Atari, ~/Games/Code, ~/Games/CodeAque) with its console folders, and the BIOS / emulator / CodeAque data folders** (xemu, RetroArch, DuckStation ... look-only: nothing there can be renamed or deleted). Links to folders (for example a games folder on another drive) were hidden before and now open; broken links stay hidden.
* **Controllers page** (left list under **Settings**, and **Settings > Controllers**): lists the gamepads Linux found (name, USB / Bluetooth, ids), a **Test buttons** mode that shows each button and stick you press live (the pad does not move CodeAque's menus for those 20 seconds), and **Set up pad for xemu**, which writes the pad as **player 1** (an Xbox controller) into xemu's settings (`[input.bindings] port1_driver` / `port1`, and `[input] auto_bind = true`, with the old file saved once as `xemu.toml.codeaque-backup`). The page says plainly what it could not try: there is no xemu on the build computer, so the binding is not tested with a real xemu and real pads. xemu may use a newer SDL whose pad id differs slightly; that is why xemu's own automatic binding is left on.
* **Steam games: no more stuck "loading".** A game that is **already running** is no longer asked for again (Steam ignores that, and CodeAque sat on "loading"): CodeAque brings the game's window to the front (needs `xdotool` or `wmctrl`, X11) and tracks it. While a game is running, the Now Playing screen has **Back to the game** and **Stop waiting - back to CodeAque** (Esc / B); the old "CodeAque was minimised" flag is reset on each launch; waiting for a game to start now gives up after 150 s with a plain message (Cancel is there all along).

## What's new in 0.4.8

* **Start mode: Linux desktop or CodeAque only - no commands.** *Settings > Start mode* has two clear choices, **Use Linux desktop** and **Use CodeAque only (console mode)**. It shows the current setting, read back from the computer's own files, asks for your password in the on-screen box (once), and then offers **Log out now** or **Restart the computer now** (the restart asks again, with No highlighted).
  - *Use Linux desktop* copies the three console-mode files to `/var/lib/atari-launcher/kiosk-backup/` and then removes them (the auto-login to the CodeAque session goes away). CodeAque stays installed, is put in the Mint menu and as an icon on the desktop, and your games, saves and settings are untouched.
  - *Use CodeAque only* writes the three files again (same as before).
  - If another LightDM file still auto-logs in to the CodeAque session, the result says which file.
* **Power menu > Quit to the Linux desktop** (only in console mode): asks first, then logs out into the Mint desktop for this login only, with no password. The next start is CodeAque again.
* The old *CodeAque-only mode* page is still there (details, update, repair), under the new row.
* By hand, in a Terminal (for helpers): back to the desktop - `sudo rm /etc/lightdm/lightdm.conf.d/90-atari-kiosk.conf` and restart. Console mode again from the backup - `sudo cp -p /var/lib/atari-launcher/kiosk-backup/90-atari-kiosk.conf /etc/lightdm/lightdm.conf.d/ && sudo cp -p /var/lib/atari-launcher/kiosk-backup/atari-session /usr/local/bin/ && sudo cp -p /var/lib/atari-launcher/kiosk-backup/atari.desktop /usr/share/xsessions/` and restart.

## What's new in 0.4.7

* **New name and logo: CodeAque.** The app is now called **CodeAque** everywhere you can see it (window title, menus, About page, Power menu
  "Restart CodeAque", menu entry, boot text, donate text) and had the gold-and-emerald logo on the loading screen (replaced in 0.9.0), the Plymouth
  boot screen, the top bar, the app icon and the new **Help > About CodeAque** page. Nothing you set up changes: the commands `code`, `atari`
  and `code-launcher` still work, there is a new `codeaque` command, settings stay in `~/.config/atari`, updates still come from the same GitHub
  address with the same `atari-<version>` files, and existing installs get the new name and command on their first start after updating.
  Games in `~/Games/CodeAque/<system>` are found too (as well as `~/Games/Atari` and `~/Games/Code`). The older version notes below still say "Code".
  The logo file is 1254 pixels wide - fine on a TV, **not print quality for metal stickers** (`docs/branding/codeaque-cutline.png` is only a
  rough outline to start from).

- **Delete game.** Every game from your games folders, every Windows game you added and every Steam game has a **DELETE GAME** button under PLAY / FAVOURITE in the game panel (D-pad: right to the panel, down to the button, A), and the **Delete** key does the same on the game list. It opens a page that asks first: the highlight starts on **No, keep it**, and the page shows the game's name, its file or folder, and its size ("4.0 KB in 1 file"). Only **Yes, delete it** deletes; Esc / B means no.
  - *Only inside your games folders.* CodeAque deletes only inside `~/Games/Atari`, `~/Games/Code`, `~/Games/CodeAque` and the folders set in Settings for a system - never the folder itself, never your home folder or a system folder (such a "games folder" is ignored), never anything a symlink or a `..` path leads outside to (a link inside a game folder is removed as a link; what it points to is left alone). The check is done again right before each file is removed. A game that lives somewhere else is not deleted and the page says so.
  - A game is its file (plus the `.bin` tracks listed in its `.cue` / `.gdi`), or for an unpacked Xbox game or a PS3 game its own folder (a folder game that sits straight in a console's folder, e.g. `xbox/default.xbe`, is refused rather than wiping the console folder). A Windows game that CodeAque unpacked is deleted with its folder and forgotten; a Windows game kept elsewhere is only removed from the library (its files stay).
  - *Saves are kept by default.* A switch on the page deletes the save files that lie next to the game with the same name (`.srm`, `.sav`, `.state1` ...); saves an emulator keeps in its own folders are never touched. Another switch deletes the game's cover picture (kept by default). Favourite / recent / play-time entries of the deleted game are forgotten.
  - *Steam games are never deleted by CodeAque.* The page says so and offers **Open Steam to uninstall it** (Steam's own uninstall window, `steam://uninstall/<id>`; Steam is started first if needed).
  - It ends with a success or error text ("Deleted Super Thing: 4.0 KB freed (1 file). Saves were kept." or what could not be removed) and the game disappears from the library. Games from Heroic / Lutris, apps and tools have no Delete button (uninstall them in their own program).

## What's new in 0.4.6

- **Quiet boot: the boot menu no longer pops up (audit of Mint / Ubuntu GRUB behaviour).** Causes found by reading Ubuntu's and Mint's GRUB scripts (not observed on the Dell - see "Not tested"):
  1. *Ubuntu's `30_os-prober` forces the menu* (`timeout_style=menu`, 10 s) whenever os-prober finds another system, and Mint turns os-prober back on in `50_linuxmint.cfg` (`GRUB_DISABLE_OS_PROBER=false`). Windows deleted, but a leftover "Windows Boot Manager" on the EFI partition or an NTFS recovery partition (Dell SupportAssist / WinRE) is enough.
  2. *`00_header` shows the menu after any boot that did not finish* ("recordfail": `set timeout=${GRUB_RECORDFAIL_TIMEOUT:-30}` and `timeout_style=menu`), e.g. after a power-button shutdown - and always on UEFI when GRUB cannot write its `grubenv`.
  3. *Code 0.4.5 left the menu visible* when another system looked present (logo and text only), and its page then still said "no boot menu". Now the page says so and offers **Hide the boot menu too**, and the "another system" note names the Windows-type partitions (with a Dell recovery hint).
  Fix: Quiet boot now also writes `/boot/grub/custom.cfg` (a marked block: `timeout_style=hidden`, `timeout=2`). `41_custom` reads it at the very end of `grub.cfg`, so it beats both rules above (Esc / Shift in the 2 s window still shows the menu; Turn off removes only Code's block and keeps anything else in that file). It also sets `GRUB_RECORDFAIL_TIMEOUT=2`, clears a stale `recordfail`, and checks that `update-grub` really rewrote `/boot/grub/grub.cfg` (a new step fails and rolls back if it did not). After turning it on, Code reads `grub.cfg`, `custom.cfg` and the rest back and shows the real result in the page ("menu hidden, 2 s window; custom.cfg last word: yes; quiet splash: yes", or what is NOT applied); the read-back also lists what could still show the menu.
- **Copy boot report.** A button on the Quiet boot page and in Settings saves `~/Downloads/code-boot-report.txt`: Code version, OS / kernel / UEFI / Secure Boot, `/etc/default/grub` and every `grub.d/*.cfg` (uncommented lines), `custom.cfg`, the boot-state keys of `grubenv`, the timeout / menu / quiet lines of `grub.cfg`, `efibootmgr -v`, `lsblk`, Plymouth, the read-back, and the boot lines of Code's session log. No passwords (lines that look like secrets are left out).
- **The Dell logo is firmware.** The logo at power-on is drawn by the computer's UEFI / BIOS before Linux or GRUB runs, so Code cannot remove it. Settings and the Quiet boot page now say so, with the hint to look in the BIOS (F2) for Fast Boot (POST Behavior > Fastboot) and any "logo" / "Full Screen Logo" option; some models have no switch.
- **Unpacking shows a percentage bar.** Extract here runs in the background (the screen stays responsive) and shows a bar with the percentage, the file being unpacked, "x MB of y MB - file 3 of 12", and a **Cancel** button (Esc / B too; Cancel removes the half-made folder). zip and tar are byte-based (written in 1 MB pieces, so even one huge file moves and Cancel reacts at once); 7z and rar read the tool's own percentage and its listed total size (or count the bytes written so far); with no total known the bar slides to and fro. The end shows a success or error message.
- **Fixed: games you put into `~/Games/Atari/xbox` (e.g. Shenmue 2) were not shown.** Cause (reproduced with a test): Code only scanned folders saved in Settings, and `~/Games/Atari/<system>` was only remembered after Code itself had copied a game there - a file dropped in by hand was invisible (this affected every console, not just Xbox; Xbox itself, xemu and its `.iso` / `.xiso` / unpacked `default.xbe` folder support were already there). Now `~/Games/Atari/<system>` (and `~/Games/Code/<system>`) is always scanned: the folder name may be the system id, its name or an alias, in any letter case (`xbox`, `Xbox`, `xbox-classic`, `Xbox Classic`, `originalxbox`, `xiso`, `ps2`, `PlayStation 2` ...), press Rescan. A folder Code does not recognise (e.g. `Xbox Games`) or a game file lying loose in `~/Games/Atari` is **flagged**: a toast on start and Rescan, the empty-library screen and Settings say which folder and which system it looks like (guessed from the name or from inside the disc image), and a **Fix** button renames the folder (or moves the file) for you - never overwriting. Xbox guide: the Emulators page now lists the files you must supply from your own Xbox (`mcpx_1.0.bin` boot ROM, BIOS `Complex_4627v1.03.bin`, `xbox_hdd.qcow2` hard-disk image, optional `eeprom.bin`) with `[found]` / `[needed]`, and where the games go. Nothing is bundled or downloaded.
- **BIOS packs: zip / 7z / rar / tar in Add BIOS files.** Add BIOS files has a new **Choose a zipped BIOS pack...** (a file chooser that also reads USB sticks), and the file viewer (**My files**) has **Use as BIOS pack** on every archive. Code unpacks it in the background into its own work folder with the same percentage bar, file name and Cancel as the file viewer (a protected pack asks for the password), finds the files each emulator needs (also Xbox: boot ROM, BIOS under its usual names, any `.qcow2` hard-disk image becomes `xbox_hdd.qcow2`, `eeprom.bin`), shows what was found and **what is still missing** per console, copies the ticked files to the right folders (xemu: its data folder and a `xemu.toml` when all three required files are there), deletes the unpacked copy and ends with "Still missing: ..." or "Nothing else is missing". Your pack is never changed; no BIOS is bundled or downloaded. A multi-GB Xbox disk image is copied as one file, so its copy step shows file count, not bytes.

## What's new in 0.4.5

- **Quiet boot / password bug fixed: Code now asks for the administrator password on its own screen.** The old button relied on pkexec (a polkit password window), which cannot appear in Code-only mode (no desktop, no authentication agent) or sits behind Code. Every privileged action (Quiet boot on/off, Update Code-only mode, installing the window manager, installing apps, power fallback) now opens Code's own password box (on-screen keyboard works with a controller; the password is shown as dots) and runs the command with `sudo -S`. The password is only sent to sudo's standard input - never put on a command line, in the environment, in config or in session.log - and is kept in memory for at most 90 s so a multi-step action asks once. A wrong password asks again with the reason (5 tries); Esc / Cancel is a clean "password window was closed - nothing changed"; a user not allowed to use sudo gets a plain message. Where no in-app dialog exists (tests, command line) nothing changes (pkexec).
- **Quiet boot really applies, and says honestly what is applied.** Writes `GRUB_TIMEOUT_STYLE=hidden`, a 2 s timeout (Shift / Esc shows the menu), `quiet splash`, `GRUB_HIDDEN_TIMEOUT_QUIET`, in `/etc/default/grub.d/zz-code-quiet.cfg` (read after Mint's `50_linuxmint.cfg`); sets `GRUB_DISABLE_OS_PROBER=true` when the only Windows entry is a leftover "Windows Boot Manager" (no Windows disk) so it is not listed again; runs update-grub, installs the Plymouth theme with the Code logo, update-initramfs, and verifies each step (a failure undoes everything and names the step; a competing grub.d file is named). The Quiet boot page now has a **read-back list** (marker, grub.cfg hides the menu, kernel line has quiet + splash, competing overrides, plymouthd.conf Theme, theme files, the boot image contains the theme, leftover Windows entry, and what THIS start-up actually used). Still fully reversible (Turn off).
- **File viewer ("My files").** A big green **OPEN THE FILE VIEWER** button at the top of Downloads, and **My files** in Options. Browses `~/Downloads`, `~/Games` and `~/Videos` only, with sizes, item counts and free disk space. For a file: **Open** (videos play full screen), **Extract here** (one button: zip, tar / tar.gz / .xz / .bz2, 7z, rar - into a new folder next to it, never overwriting; unsafe paths in an archive are refused), **Add to my games** (pick the system), **Rename** (typing box), **Delete** (asks first; the highlight starts on No). A password-protected archive asks for the password on the same in-app dialog. If 7-Zip / unrar is missing the screen shows an **Install** button. Esc / B goes up one folder.
- **Steam game launch no longer sticks on "Starting up...".** Inferred cause (not observed on the Dell): Code sent `steam://rungameid/...` right away, so when Steam was not yet running (or still starting, with no Big Picture UI yet) the request was dropped or started a second client and Code kept waiting. Now Code starts Steam first (Big Picture in Code-only mode), waits until its UI is up, then sends the launch, then waits for the game process, with live status on the NOW PLAYING screen (Starting Steam / Starting the game / Waiting for the game ...), a hint after about 60 s, a **Cancel - back to Code** button (Esc / B), a resend of the launch if nothing started, a clear message if Steam closes before the game starts, and every step written to `session.log` ("steam launch: ...").
- **Intro: the original video, with sound, filling the screen.** The shipped intro is byte-identical to the video you sent - the audio track (AAC) was never stripped. The no-sound cause: the intro was muted whenever the sound-effects switch was off. It now has its own switch (Settings > **Intro sound**, on by default), plays at volume 85 of 100, explicitly un-muted, scaled to fill the whole display (`--panscan=1.0`, no black bars), and any key or controller button skips it.
- **Support Code (optional).** A **Support Code (optional)** button in Settings and in the Options menu opens the PayPal donate page (https://paypal.me/Codeemulator) in a browser window (its own private profile; Esc twice or Guide + B returns to Code). Code is free; nothing is ever shown unless you press it - no pop-ups, no reminders. The link is one constant (`DONATE_URL` in `atarilauncher/donate.py`) so it can be changed later.

## What's new in 0.4.4

- **Steam always opens in Big Picture in Code-only mode, however it is started.** (1) The Steam tile always uses `-gamepadui` there (the "Open Steam in Big Picture" setting can no longer turn it off in Code-only mode). (2) Steam's own setting "Start Steam in Big Picture Mode" is switched on (`StartupMode = 1` in `~/.steam/registry.vdf`, written only while Steam is closed, with a backup `registry.vdf.code-backup`). (3) A `steam` wrapper is put first in Code's PATH, so a plain `steam` started by anything Code launches gets `-gamepadui` (or opens Big Picture in an already-running Steam). (4) While Code runs, a Steam client that Code did not start (an autostart entry, a desktop menu, a terminal) is told, 12 s and again 35 s after it appears, to open Big Picture (`steam://open/bigpicture`, harmless if Big Picture is already open).
- **Steam's desktop dialogs (game Properties, Settings) no longer vanish.** They were opening behind (or off the edge of) Code's full-screen window in a session without a window manager. Now: Code hides itself while Steam runs (Code-only mode), the Code-only page has **Install the window manager (openbox)** (one password; the session already starts openbox when it is installed, so windows stack and focus properly after a restart), and the Steam page and the Big Picture setting say to use Big Picture's own menus for Properties and Settings.
- **Steam Play (Proton) for all games by default** (Code-only mode): `CompatToolMapping > "0"` in Steam's `config/config.vdf` is set to `proton-experimental` when no tool was chosen yet (never overwrites your choice; per-game choices kept; Steam closed; backup `config.vdf.code-backup`). Off switch: `proton_default = false` in `[steam]` of config.toml. A button on the Steam page does it on demand.
- **BandLab tile (web music studio).** A **BandLab (music studio)** tile in the Studio area, right next to the built-in Studio. It opens bandlab.com/studio in its own browser window (own private profile, so you sign in once and it remembers you), **Esc twice** (or Guide + B) returns to Code, and the microphone is allowed for recording (Chrome / Chromium / Brave get `--use-fake-ui-for-media-stream` for this window only; Firefox gets a `user.js` pref in its BandLab profile) - choose the input device in BandLab's own audio settings. The icon is fetched at runtime (coloured initial until then); nothing of BandLab is bundled.

## What's new in 0.4.3

- **Power menu.** Options (F10 / Menu / the controller's Start button) > **Power: restart Code, restart device, shut down** (the last entry; it replaces "Quit Code" / "Restart Code", which are now inside it). **Restart Code** relaunches the app (in Code-only mode it ends Code and the session program starts it again), **Quit Code** (desktop only), **Restart device**, **Shut down** and **Sleep**. Restart and shut down ask first, and the highlight starts on **"No, go back"**, so a stray Enter / A cancels. It runs `systemctl reboot` / `systemctl poweroff` / `systemctl suspend` (normally no password for the person at the computer), and if the system refuses it asks for the password with `pkexec systemctl ...`; if that fails too, the reason and the plain command are shown. Works the same in Code-only mode.
- **Quiet boot is fixed and now always tells you what happened.** What was wrong in 0.4.2 (found by reading the code, not observed on the Dell): (1) GRUB lists **"Windows Boot Manager" even after Windows is deleted** (its old files stay on the EFI partition), and 0.4.2 treated any Windows entry as "another system is here" and left the menu showing - now it only counts when an NTFS / BitLocker partition still exists, and there is a "hide the menu anyway" button for the other cases; (2) the boot-splash theme was only chosen with `update-alternatives`, but current Plymouth reads its theme from `/etc/plymouth/plymouthd.conf`, which only `plymouth-set-default-theme` writes - Code now uses that tool (and remembers your previous theme to put it back); (3) the GRUB file was named `90-code-quiet.cfg`, so a later `grub.d` file could override it - it is now `zz-code-quiet.cfg` (the old file is removed); (4) nothing checked that it worked and a missing command inside the script was shown as "password window closed" - now Code checks `grub.cfg` really contains the hidden-menu setting and the boot image really contains the Code theme, puts everything back if not, and names the step that failed; (5) the result was only a short toast - now the first line of the page says **DONE:** or **FAILED:** with the reason, a 20-second message appears, and every step is written to `~/.local/share/atari/session.log`.
- **See what quiet boot did, in one line** (Terminal; works on 0.4.2 too):

  ```bash
  ls -l /etc/code-boot /etc/default/grub.d /usr/share/plymouth/themes/code; cat /etc/default/grub.d/*code* 2>/dev/null; grep -c 'timeout_style=hidden' /boot/grub/grub.cfg; grep -n "menuentry 'Windows" /boot/grub/grub.cfg; plymouth-set-default-theme; cat /etc/plymouth/plymouthd.conf 2>/dev/null; update-alternatives --display default.plymouth | head -6; lsblk -o NAME,FSTYPE,LABEL; tail -20 ~/.local/share/atari/session.log
  ```

  or, on 0.4.3: `cd ~/.local/share/atari-launcher && python3 -m atarilauncher.quietboot --check`.

## What's new in 0.4.2

- **Updater fix** ("The downloaded file is damaged or was changed (its checksum does not match)"): the release files were fine. When a connection ended early (Wi-Fi drop, sleep, proxy), the old download code quietly accepted the half file, and the checksum step correctly refused it. The updater now checks the length the server announced, retries dropped connections (resuming where they stopped), asks for fresh uncached bytes, tries once more from scratch with a fresh checksum list before giving up, and a real mismatch shows the expected and actual SHA256 and the file size.
- **Code-only mode: closing an app must show Code, never the Mint desktop.** (a) Code now takes the whole screen back after an app closes whenever Code-only mode is *installed* - also when this copy of Code was started from the desktop menu or an autostart entry instead of the Code-only session (before, only a copy started by the session program did). (b) The session program (now version 3) writes `~/.local/share/atari/session.log` (every start of Code, exit code and run time, and the exact reason if it ever starts the desktop), and Code adds a line when it starts (is it the Code-only session or inside Cinnamon?) and 2 s after every app closed (is the window visible / active?). (c) Settings > Code-only mode shows what is wrong (no window manager, an auto-login file pointing at the wrong session, a leftover "desktop once" note, Code running inside the desktop) and the last log lines.
- **"Update Code-only mode" is always in Settings** while Code-only mode is installed (value UPDATE NEEDED or Up to date; password once; also at the top of the Code-only page).
- **One command to put Code-only mode right** (rewrites the three files and clears a leftover "desktop once" note; asks for the sudo password):

  ```bash
  cd ~/.local/share/atari-launcher && rm -f ~/.config/atari/desktop-once && python3 -c "from atarilauncher import kiosk; print(kiosk.enable_script('$USER'))" | sudo sh
  ```

- **One command to see what is going on** (works on 0.4.1 too):

  ```bash
  echo "session=$DESKTOP_SESSION desktop=$XDG_CURRENT_DESKTOP kiosk=$ATARI_KIOSK"; ls -l /usr/local/bin/atari-session /usr/share/xsessions/atari.desktop /etc/lightdm/lightdm.conf.d/*; grep -h "version\|^RUN" /usr/local/bin/atari-session; ls ~/.config/autostart 2>/dev/null; pgrep -a "cinnamon|muffin|openbox|nemo-desktop"; tail -15 ~/.local/share/atari/session.log 2>/dev/null
  ```

- **Quiet boot - hide the Mint branding** (Settings > "Quiet boot: hide the Mint logo and menus", reversible, password once). Hides the GRUB menu (a 2 second window: hold Shift on old BIOS, tap Esc on UEFI, and the menu is there), switches kernel / systemd start-up text off, and replaces the Mint boot logo with the Code logo on black (a Plymouth theme called "code", chosen with update-alternatives; Mint's theme stays installed). It is **not** hidden when another system (Windows, macOS ...) is on the disk, GRUB still appears by itself after a failed boot, recovery mode is untouched, and if any step fails everything is put back. The login screen is skipped by Code-only mode's auto-login; it is not restyled. By hand: `sudo rm /etc/default/grub.d/90-code-quiet.cfg && sudo update-alternatives --remove default.plymouth /usr/share/plymouth/themes/code/code.plymouth && sudo update-grub && sudo update-initramfs -u`.
- **If the in-app updater cannot be trusted on your connection, one command does the same by hand** (resumes if it drops, checks the SHA256 against the release's own list, keeps your settings and games):

  ```bash
  cd ~/Downloads && curl -fL --retry 8 --retry-all-errors -C - -o atari-0.5.8.tar.gz https://github.com/hoodlumasylum/codeaque/releases/download/v0.5.8/atari-0.5.8.tar.gz && curl -fsSL https://github.com/hoodlumasylum/codeaque/releases/download/v0.5.8/SHA256SUMS.txt | grep ' atari-0.5.8.tar.gz$' | sha256sum -c - && tar xzf atari-0.5.8.tar.gz && cd atari-0.5.8 && ./install.sh --yes
  ```

## What's new in 0.4.1

- **Intro: truly full screen, original quality.** The bundled intro is now the original video file (1280x720, ~7.5 MB; it is not 1080p, so nothing is up-scaled) instead of a re-compressed copy. mpv / VLC / ffplay are started borderless, always on top and full screen, keep the whole picture (black bars if the aspect differs, never cropped), and hide the pointer; Code's own window also goes full screen for the intro and returns to window mode afterwards.
- **Code-only mode never drops to the desktop.** Root cause: the session script ended (and logged out to the login screen, where Cinnamon is the default) whenever Code itself ended after 30 seconds or more - and games / emulators were started in Code's own process group, so an app that signalled its group could take Code down with it. Now every app runs in its own session, the session script restarts Code whenever it ends (only a deliberate exit code 64 or the one-off desktop flag leave; five quick crashes in a row still fall back to the desktop so you are never locked out), "Quit Code" is "Restart Code" in this mode, and Code re-takes the whole screen when an app closes. **If Code-only mode was switched on by an older Code, open Settings > Code-only mode once and press "Update Code-only mode" (password once): the session file lives in /usr/local/bin, which a normal update cannot rewrite.**
- **Roblox fix screen** (shown after a failed start, and under Options > Fix my game > Fix Roblox, or Help): step by step with a **Run fix** button, Sober's and Code's log paths and an honest limit. It checks the Flathub store and where Sober came from, runs `flatpak update`, tests DNS / internet / the clock / the file-picker portal, and names the cause. It also handles Sober's **"Permission Update Required"**: Code shows the command in plain English first, runs exactly `flatpak override --user --filesystem=xdg-run/app/com.discordapp.Discord:create --filesystem=xdg-run/discord-ipc-0 --device=all org.vinegarhq.Sober` (your user only, Sober only), then starts Roblox again - and applies it when it installs Sober.

- **Spotify in the background, with music buttons in the top bar.** Two tiles in *Streaming & Social*: **Spotify** (Spotify's own desktop app, Flatpak `com.spotify.Client`, one-button install) and **Spotify (web player)** (your Chrome / Firefox, own profile; music needs Widevine, which Chrome has). Both **keep playing behind Code**: press **Esc twice** (or Guide + B) and Code comes back *without* closing Spotify. While anything is playing or paused, small buttons **previous / play-pause / next** and the track name appear next to the clock (mouse, touch, keyboard or controller - Right from the WiFi button). They talk to the player through MPRIS with **`playerctl`** (`sudo apt install playerctl`; "Install everything" adds it too) and also work with other MPRIS players. Needs your own Spotify account; no Spotify logos are shipped (tile icons are fetched when Code runs).

## 0.4.0

- **Web browser + Downloads (new):** the *Web Browser* tile (Streaming & Social) opens a normal browser window with an address bar and back / forward buttons, starting at a neutral search engine; Esc twice or Guide + B returns to Code. Options > Downloads lists what you saved in `~/Downloads` (with a "still downloading" marker), and a finished file gets **Add to my games**: choose its system and it moves into `~/Games/Atari/<system>` (also reachable as `~/Games/Code/<system>`). It uses Chrome / Chromium / Brave / Firefox from your PC - no embedded engine, so pause / resume and speed are the browser's own. Code does not recommend, bookmark or link any download site, and bundles no games.
- **Torrent client (new):** *Transmission* (open source) is a tile in PC Apps and installs with one button (also from Options > Downloads); `.torrent` files in Downloads open in it. No torrents, trackers or site lists are included; use it for files you own or may legally share.
- **Go Live (new):** Options > Go Live installs **OBS Studio** with one button and opens it with a ready "Code Go Live" screen-capture scene (written once, never overwrites yours); you paste your own stream key into OBS - Code never sees or stores it. *Twitch*, *TikTok LIVE* and *YouTube Live* tiles open their web dashboards in the browser window (icons are fetched when Code runs; no logos are shipped). Linux has no OBS "Game Capture" (Windows-only): the scene captures the screen; F9 is still the built-in recorder. **TikTok LIVE Studio is Windows / Mac only**, so on Linux TikTok works through OBS with the server URL + key from TikTok's web LIVE page, and TikTok only gives those to accounts that qualify.

### New name: Code
The project is now called **Code** (it was "Atari"). New logo, window title, menu entry, Settings, Help, installer and updater messages.
**Nothing breaks when you update:** the old `atari` command, `~/.config/atari`, `~/.local/share/atari`, `~/Games/Atari`, the `atari.desktop` menu / autostart entry,
Code-only mode files and the update address all keep working (from 0.5.0 the GitHub project is `hoodlumasylum/codeaque`; the old address `hoodlumasylum/atari` forwards to it), so an existing install updates in place with all
settings, favourites and games. A new `code` command is added too - **unless** that name is already taken (Visual Studio Code uses it), in which case
`atari` and `code-launcher` still start Code. Release files are still called `atari-<version>.tar.gz` so older copies can update.
- **Branding:** `docs/branding/` has the logo, a banner and a **one-colour sticker version** (SVG + 4000 px PNG, black on transparent) for metal transfer stickers.
  The logo and intro were made with AI tools - such art may not be copyrightable or trademarkable (details in `docs/branding/README.md`).

### WiFi screen
Settings > **WiFi** (or the WiFi button next to the clock on the home screen): a list of nearby networks with signal bars, *Connected* / *Saved* marks, an
on-screen keyboard for the password (controller: D-pad + A, L1 delete, R1 switch abc / ABC / 123#+=, "/" show the password; keyboard and mouse / touch work too),
*Join a hidden network...*, **Forget** (press twice) and a clear connected / "password not accepted" message. It uses NetworkManager's `nmcli` with no root password,
stores the password inside the connection (no desktop applet needed), so it **works in Code-only mode**. No WiFi adapter, WiFi switched off or no NetworkManager
each give a plain-English message (and *Turn WiFi on*). Note: `nmcli` receives the password as a command argument, visible to other programs on the same computer for a moment.


### Start-up intro
- **Your own intro video.** Put a video in **Settings > Choose intro video** (a big-button file picker that starts in Downloads, or Videos / a USB stick). Code keeps its own copy as `~/.local/share/atari/intro.mp4` (also `.webm`, `.mkv`, `.mov`; or just drop the file there yourself). It plays **full screen before the home screen**. **Any key, a mouse click or any controller button skips it.** Sound follows Settings > *Sound effects*. It plays through **mpv** (installed with Linux Mint's media apps), else **ffplay**, else **VLC**; if none is installed or playback fails, Code quietly skips the intro and starts normally. It can never keep Code waiting longer than the clip itself (plus a second or two).
- **Settings:** *Intro video (your own)* ON/OFF (ON by default as soon as a file exists), *Choose intro video*, *Remove intro video* (deletes only Code's copy), *Code's start-up video (default)* ON/OFF, and *Play the intro now* to preview.
- **A 10-second Code intro comes with the app** (`atarilauncher/assets/intro/code-intro.mp4`, the Code logo reveal with an orchestral sting; ~3.6 MB, 720p). It plays when you have no video of your own; your own video (above) replaces it. With no video player installed, a short original animation (3.6 s, wordmark over the flowing waves) plays instead. Switch it off in Settings.
- **No third-party logos are shipped.** The shipped video and the logo are original artwork supplied by the project owner (made with AI tools - see *Branding* below).
- **Code-only mode** (0.3.2) and the Esc-twice return from Netflix / Kodi / Steam keep working exactly as before; the intro is simply the first thing you see after login.
- Screenshots (`--screenshot`) and `--selftest` never play an intro.

### Roblox: "Install Roblox - application bundle (APK) required"
That is **Sober's** screen (not Code's) for when Sober could not download Roblox by itself. Researched Oct 2026 in Sober's docs and issues (#2375, #2376, #2384): it is not that Roblox dropped x86_64. Sober downloads the app through its own update service and Google Play; when that fails twice it falls back to asking for a file. Seen causes: Sober's update service was broken for about a day in July 2026 (repaired by Sober's team on their server, no new version needed), a network / DNS / provider that blocks Google Play or `sober.vinegarhq.org`, or a very old Linux.
- Code now **notices** this (from Sober's log) when you close Sober, tests the connection to Sober's server and Google Play, and - if they are reachable - runs `flatpak update org.vinegarhq.Sober` and starts Sober **once more** (it retries the download itself). If the connection is blocked it skips the useless retry.
- If it still fails you get a plain-English message (blocked network -> try DNS 1.1.1.1 or a VPN, an adult can do it in Network settings; otherwise Sober's service is probably down - try later), also under **Help > Roblox asks for an application bundle** and **Fix my game** (button *Update Sober and test the connection*).
- **Limit, said honestly:** if Sober's service is down, Code cannot fix it. Roblox publishes no Linux APK, and Code never downloads, bundles or scrapes one. Picking an APK by hand in Sober's window needs the exact version it names plus the x86_64 part from a source you trust - not recommended for kids.

## What's new in 0.3.2

- **Original Xbox games (.iso) are found.** Add Games now looks *inside* a disc image to tell the console (Xbox, GameCube, Wii, PS2, PS1, PSP, Sega CD, Saturn), so `Shenmue II (USA).iso` in any folder just works. If it still cannot tell, it asks **"Which system is this?"** with big buttons (Xbox Classic, PlayStation 2 …) instead of skipping the file, and the result screen lists every skipped file with the reason and what was in the folder (e.g. "1 .iso, 1 .txt"). **CHOOSE SYSTEM** brings the question back. Unpacked Xbox game folders (with `default.xbe`) are found too; to start one Code turns it into a disc image with the small tool `extract-xiso` (or you use a single `.iso`).
- **Steam opens full screen in Big Picture** (`steam -gamepadui`, or the `steam://open/bigpicture` link when Steam is already open). Settings > *Open Steam in Big Picture (full screen)* turns it off (default ON). Back to Code: press **Esc twice** (or hold Esc 1 s, Ctrl+Esc, or hold **Guide + B** on a controller): Code leaves Big Picture and comes back - Steam keeps running. While a Steam game is on screen the keyboard gesture is ignored (the game owns Esc); the controller chord still works.
- **Fix Steam controller / gamepad permissions** (Help, the Steam page and Fix my game): one press installs Valve's udev rules (`steam-devices`) so Steam stops saying "Missing permissions for input devices". One password window.
- **Code-only mode** (Settings): the computer starts straight into Code with no Mint desktop. It writes three small files named "atari" (LightDM auto-login drop-in, an Code session entry, a session script) after a clear confirm screen and one password window.
  **Ways back:** Settings > *Back to Mint desktop* (removes the three files) - or Settings > *Open the Mint desktop once* (no password, this login only) - or at the login screen pick the **Cinnamon** session - or if Code cannot start three times in a row the Mint desktop starts by itself - or press **Ctrl+Alt+F2**, log in and run
  `sudo rm /etc/lightdm/lightdm.conf.d/90-atari-kiosk.conf && sudo systemctl restart lightdm`.
  Optional fast-boot tips (nothing is changed for you): `systemd-analyze blame`, then disable services you do not need (cups, ModemManager, bluetooth, NetworkManager-wait-online).
  Needs LightDM (Linux Mint's default). Not tested on real hardware yet - see the release notes.

## What's new in 0.3.1

### Get back from Netflix, YouTube, Kodi … with the keyboard
Web-app tiles (Netflix, YouTube, Disney+, Prime Video, Twitch, Instagram, Facebook, TikTok) and **Kodi** open full screen. To get back to Code press:

| What | Keys |
|---|---|
| **Esc twice quickly** (within 0.6 s) | closes the app, Code comes back |
| **Hold Esc for 1 second** | same |
| **Ctrl + Esc** | same, instantly |
| **Controller: hold Guide / Home, press B** | same |

**One single Esc still does what it always did** (leave video full screen). When the app or browser closes by itself, Code is raised and focused again.
A launch screen says *"Press Esc twice (or hold Esc for 1 second) to return to Code"* for a moment before the app covers it, and the same text is in **Help**.
Turn it off in **Settings → Esc returns to Code**. How it works: a tiny watcher reads the keyboard state of the X11 session (no key grab, no root, no extra Python
package), so it works on top of any full-screen window. A Chrome extension was rejected: Chrome 137+ ignores `--load-extension`, a page never sees the Esc that
leaves video full screen, and it could not help Firefox, Kodi or the controller. *Wayland-only sessions:* the keyboard gestures need X11 (the Linux Mint default);
the controller chord works everywhere.

### One-press Install for everything
Any tile whose program is missing shows **INSTALL** (a plus icon); one press installs it with progress and a plain-English result, then offers to open it.
Flatpak in your own account first (no password); a graphical password window only for apt packages and Google Chrome's `.deb`. **Settings → Emulators → Install emulators and apps**
has *Install essentials only* (RetroArch + cores, PCSX2, Dolphin, PPSSPP, melonDS, mGBA, Flycast) and *Install everything* (progress like "Step 2 of 32 — this can take 20+ minutes",
end-of-life chatter hidden, final summary). The same code runs `atari-install-everything [--essentials]`.
* **Steam**: a Steam tile with *Install Steam* (Flatpak `com.valvesoftware.Steam`, fallback `apt install steam-installer`), opens Steam for the first sign-in, finds Flatpak library paths,
  **Rescan Steam**, and a drive helper (ext4/btrfs/xfs good; NTFS/exFAT Windows drives and USB sticks warned about). "Install a Steam game" in **Free Games** opens `steam://install/<id>`.
* **Roblox (Sober)** has no official downloadable bundle — only Flathub. Opening a downloaded `.flatpak` by hand in Linux Mint gives **"Invalid Bundle"**; press **Install** on the tile instead.
  Code checks the computer first (x86-64, kernel 5.11+, SSE4.1; Vulkan is optional and `mesa-vulkan-drivers` can be added), explains the first start (Sober downloads Roblox itself; you sign in) and **Help** has an *Invalid Bundle* answer.
* **DuckStation's Flatpak is end-of-life** — Code installs DuckStation's official AppImage from GitHub into `~/.local/share/atari/emulators`, checked against GitHub's SHA-256, and no longer uses the Flatpak.
  Every other Flatpak id in the table was checked against Flathub (`scripts/audit_flatpaks.py` repeats the check: end-of-life flag and runtime); OpenArena's old id was fixed.

### Better covers
Smarter name matching (disc numbers, roman numerals, "The …"; `Shenmue (USA) (Disc 1).cdi` and `shenmue_disc1.gdi` both find Shenmue), sources in order: libretro box art → SteamGridDB
(only if *you* paste a free key in Settings) → Wikipedia's article picture (only the game's own infobox image, with an honest User-Agent; switch off in Settings) → libretro title screen → in-game screenshot.
**Options → Pick cover for the highlighted game** shows about eight candidates (or choose a file from disk / USB). **Help → Covers not found** lists the games without one; *Settings → Download covers*
retries. "Not found" is remembered for a few days and then tried again.

### Real icons on app tiles (nothing third-party is bundled)
Streaming & Social, PC Apps and Free Games tiles show each service's own icon, **downloaded to your computer on first use** and kept in `~/.local/share/atari/icons/`: the installed app's own icon first
(Flatpak / Kodi), else the Flathub store icon, else the site's favicon / apple-touch-icon, and Steam's own art for Steam free games. Offline or nothing found: Code's own coloured tile with the app's initials. *Settings → Download covers* re-checks.

### Screen recorder
**F9** (or controller **Guide + X**, the **Record screen** tile, or *Options → Record screen*) starts/stops recording the whole screen — it keeps going while a game or Netflix is full screen — with a red **REC** badge.
MP4 files go to `~/Videos/Atari Recordings/Code-<date>_<time>.mp4`. ffmpeg with x11grab + PulseAudio/PipeWire (libx264 ultrafast, or VAAPI via `[recording] encoder = "vaapi"`); on Wayland `wf-recorder`.
**Settings**: audio (none / game sound / microphone / both), quality, 30 or 60 fps, folder. ffmpeg is part of *install everything* and has an Install button. **Recordings** (a Tools tile and menu entry) lists them and plays with mpv.

### Studio first aid
If the Studio cannot start (numpy missing, no recording program, no microphone) it now says why in plain English with a **Fix Studio** button (also *Help → Studio does not work? Fix Studio*) that installs what is missing and switches the Studio on without a restart.
`install.sh` (and so the in-app updater) retries the numpy install and prints whether Studio support worked. Everything is logged to `~/.local/share/atari/logs/studio.log`, which **Help → Copy log** includes.

### Easier "Add Games"
*Options → Add Games* is a two-step wizard with big buttons: **From a USB stick**, **From a folder on this computer**, **A Windows game (.exe or .zip)** (and BIOS files), a visible **Back** button, Esc / B to go back, mouse, keyboard and controller. The folder picker starts at *USB sticks, Downloads, Home …* and has a *Back* row. Afterwards: **"Done - 12 games added"**, and the wizard remembers the last result.

*Untested on real hardware by the author:* Wayland, Flatpak installs, `pkexec` password windows, the Guide+B / Guide+X controller chords, PipeWire audio capture and VAAPI. Everything else runs in the test-suite (Xvfb + xdotool, fake HTTP, stubbed installers).

## What's new in 0.3.0

* **Covers download themselves.** After a scan (and from **Settings → Download covers**) Code fetches box art in the background,
  never blocking the screen ("Covers 12/80" shows progress, tiles update live). ROM games use the public
  [libretro thumbnails](https://thumbnails.libretro.com) server (`Named_Boxarts`, with smart name matching: `(USA)`, `(Rev 1)`, `[!]` etc.),
  Steam games use Steam's own local art first, then Steam's public CDN. Pictures are cached in `~/.local/share/atari/covers/`;
  your own pictures are never overwritten. It copes with being offline (tries again next time), has timeouts/retries and is polite
  (one request at a time). Turn the automatic run off in **Settings → Download covers automatically**. No account or API key needed.
* **Install everything.** **Settings → Emulators → Install emulators and apps** opens a terminal and runs `scripts/install-everything.sh`
  (also `atari-install-everything`): installs Flatpak if missing (apt, asks for your password first), adds Flathub for your user,
  then installs every emulator on Flathub plus RetroArch cores, and the PC apps below. Plain-English progress, carries on when one fails,
  prints a summary, safe to run again. All Flatpak IDs were checked against Flathub.
* **Add BIOS files** (next to **Add Games**, same USB picker). It finds *your own* BIOS / firmware files on a stick or folder by name (and known
  MD5 where there is one), shows a checklist and copies them to the right place for each emulator (RetroArch native/Flatpak, DuckStation,
  PCSX2, Flycast, melonDS, mGBA, xemu, Mednafen, Ryujinx/Eden keys…). **Code never downloads or includes BIOS files, firmware, keys or games** —
  only use files from consoles you own. PS3 firmware (`PS3UPDAT.PUP`) and Switch `prod.keys` get a short how-to. **Settings → Emulators** says in
  plain English what each console still needs ("PlayStation needs a BIOS file from your own console - use Add BIOS files").
* **Keyboard works in emulators.** Code now writes sane default keyboard bindings the first time it starts **Flycast** (arrows = D-pad, Z/X/C/V = A/B/X/Y,
  Enter = Start, WASD = stick, Q/E = triggers) — only when Flycast has no keyboard mapping yet, never overwriting yours — and **steps aside while a game
  runs** (its full-screen window is minimised and restored, raised and focused when the game quits) so the emulator gets the keyboard.
  A new **Controls** screen (Options → Help & getting started → Controls, or Settings → Emulators) lists the keys for each emulator, and the main keys are shown briefly when a game starts.
* **PC Apps / Stores.** One tile with Roblox (through **Sober**, an *unofficial* community runner — it may break after Roblox updates and you sign in to your own
  Roblox account), Heroic Games Launcher, Lutris, Bottles, itch.io, Prism Launcher, Minecraft Launcher and Moonlight. Each is detected automatically
  (Flatpak or installed program), shows an install hint if missing, and its command can be overridden under `[emulators]` in the config file
  (e.g. `heroic = "flatpak run com.heroicgameslauncher.hgl"`). Games you installed in **Heroic** and **Lutris** also appear in your library
  (read from their own files, never changed) and start through those apps.
* **Update Code from inside Code** (**Settings → Update Code**, or the green badge on the top bar): checks GitHub Releases (at most once a day, silently;
  turn it off in Settings), shows the release notes, downloads the new version, **verifies its SHA256** against the release's `SHA256SUMS.txt`, installs it
  (your settings, favourites and history are never touched; the old files are put back if anything fails) and offers to restart. No terminal needed.
  *0.3.0 is the first version that has this, so install 0.3.0 by hand once (steps below); later versions can update themselves.*
* **Add a Windows game** (Options → *Add Windows game*, or Help). Pick a `.exe`, or a `.zip` / `.7z` that has one inside; give it a name and (optionally) a cover
  picture. Archives are unpacked to `~/Games/Atari/windows/<name>/` and Code finds the main `.exe` for you (a pick-list if there are several).
  The game shows up under **Windows / PC**. It starts through, in this order: **umu-launcher** (`umu-run`), a **Proton** found on your PC (GE-Proton from
  ProtonUp-Qt, else Steam's own `steamapps/common/Proton*`), then **Wine**. Each game gets its own private Wine folder in
  `~/.local/share/atari/prefixes/<name>/`. The install-everything script installs umu-launcher (official GitHub release, SHA256-checked), Wine and ProtonUp-Qt
  (`net.davidotek.pupgui2`). The first start of a game downloads Proton once (a few minutes). Override the runner with `windows = "mycommand {exe}"` under `[emulators]`.
  Works with keyboard and gamepad (the file picker, name keyboard and pick-list are all D-pad friendly). Code downloads no games.
  *Example — the free fan game **Dreams of Saturn** (a Shenmue fan game; a Unity `.exe` inside a `.zip`; it needs a gamepad):* download the `.zip` yourself from the
  author's page, then Options → Add Windows game → choose the `.zip` → it finds the `.exe` → Add this game. Plug in a controller first.
* **Made for beginners.** *Options → Help & getting started* has a five-step checklist (1 install emulators, 2 add games from USB, 3 add BIOS files, 4 download covers, 5 Steam —
  each one press), a short FAQ, **Copy log** (puts Code's recent messages and setup on the clipboard to send to a helper) and **Safe mode: reset my settings**
  (press twice; the old settings are saved next to the new ones, and your games, favourites and play time stay). *Options → Fix my game* checks the highlighted game
  (game file there? emulator installed? BIOS present? controller found?) and says in plain English what to do. Errors are written to `~/.local/share/atari/launch.log`
  and shown with a hint; the Controls screen shows whether a controller was found.
* **Console-menu polish (PSP-style).** The selected system tile gently bobs and glows, icons in the tab bar and sidebar pop when selected, screens and game lists fade in,
  and two soft neon waves drift behind the library (two pictures slid sideways by the GPU — no shaders, nothing redrawn per frame; they pause while a game runs).
  **Settings → Reduce animations: ON** turns all of that off for a slow computer.
* **Sounds.** Original, synthesised UI sounds (made by `scripts/make_sounds.py` from plain sine waves and noise — no samples, nothing from anyone else): a navigate tick,
  select, back, favourite sparkle, a launch whoosh, a soft error tone and a startup chime. Gamepad presses make the same sounds as keys. **Settings** has *Sound effects*
  (on), *Music* (a quiet ambient loop, **off** by default, silent while a game runs), *Volume* (20–100 %). Sounds are played by a small helper process using `pygame`'s mixer
  (installed with the gamepad support) or, failing that, `paplay` / `pw-play` / `aplay`; if neither exists Code is simply silent. Config: `[ui]` in `config.toml`.
* **Streaming & Social** (its own tile): **Kodi** (`tv.kodi.Kodi`) plus web-app tiles for **YouTube** (the TV layout, `youtube.com/tv`), **Netflix**, **Disney+**, **Prime Video**,
  **Twitch**, **Instagram**, **Facebook** and **TikTok**. Each opens in a full-screen "app" window of a browser found on your PC — Google Chrome, Chromium, Brave or
  ungoogled-Chromium (`--app=URL --start-fullscreen`), else Firefox (`--kiosk`) — with **its own profile folder** (`~/.local/share/atari/webapps/<name>`), so you **sign in once per
  app** and it remembers you. The install-everything script adds **Google Chrome** (Flathub `com.google.Chrome`, includes Widevine) and the optional **AntiMicroX**
  (`io.github.antimicrox.antimicrox`, lets a controller move the mouse). Honest limits: Netflix, Prime Video and Disney+ need Widevine DRM (Chrome has it; Chromium/ungoogled may not play them;
  in Firefox accept its DRM prompt) and on Linux they stream at about **720p**, no 4K/HDR. Web pages are made for a mouse or touch screen: arrow keys + Enter work in YouTube TV, elsewhere
  use a mouse, touch, or AntiMicroX. The tiles are plain text tiles (no company logos). Use another browser with `browser = "mybrowser"` under `[emulators]` (Chromium-style flags are added).
* **Free Games** (its own tile): a short, hand-checked list of free-to-play games that run on Linux, each with a **Works on Linux** badge and the evidence. Steam games
  (Counter-Strike 2, Dota 2, Team Fortress 2, Path of Exile, Warframe, Marvel Rivals, THE FINALS, Brawlhalla — all ProtonDB gold, checked 2026-10-28) open Steam's free install page
  (`steam://install/<id>`) or start the game if you have it; open-source games (SuperTuxKart, 0 A.D., Xonotic, OpenArena, Luanti, Battle for Wesnoth, Warzone 2100, OpenTTD, Armagetron Advanced —
  all Flathub IDs verified) install through Flatpak on first Play. **Fortnite and Call of Duty / Warzone do NOT work on Linux** (their anti-cheat blocks it and Epic / Activision do not
  support it); Code shows an explanation instead of a fake launcher. Apex Legends, Destiny 2, Rainbow Six Siege and PUBG were also left out for the same reason. **Minecraft (Java)**
  works through **Prism Launcher** in PC Apps and needs your own Minecraft licence (Code includes nothing from Minecraft). Free Epic / GOG games: install **Heroic** (PC Apps); games
  you claim there appear in Code automatically. (Code does not read Epic's weekly free list itself.)
* **Hoodlum Asylum Studio** (Options → *Studio*, or the **Studio** tile): a small music studio in dark, gold and green, simpler than a full DAW, made for keyboard, gamepad and touch
  (big buttons; every screen also has on-screen ◀ ▶ ENTER BACK buttons). Screenshots: `docs/screenshot-studio-home.png`, `docs/screenshot-studio-beat.png`. Three big buttons:
  1. **Make a beat** — pick a style (**Trap, Drill, R&B, Afrobeats, Boom bap, Lo-fi, House**), then change speed (BPM), key, major/minor and a Chill↔Hard **vibe** slider, or press
     **Surprise me**. Code writes drums, 808 bass, chords and a tune and shows them in a **step-sequencer grid** with a moving playhead; **Play** previews it. All sounds are
     synthesised by Code itself with numpy (sine waves, noise, filters — no samples, nothing from anybody else).
  2. **Record your voice** — pick the microphone, optional 4-click **count-in**, record over the beat (it stops by itself at the end), keep **several takes**, play them back, trim the start/end
     (or **Auto-trim silence**; the count-in and the microphone's delay are cut off automatically so your voice lines up). Optional **headphone monitor** (hear yourself; use headphones).
  3. **Mix & share** — per-track **volume, pan, mute** and a one-press **effect** (*Vocal clean*, *Reverb*, *Echo*, *Vocal clean + reverb*), a **master loudness** (Quiet/Normal/Loud, with a limiter so it never clips),
     then **Save as WAV** or **MP3** (needs `ffmpeg` or `lame`; `sudo apt install ffmpeg`). Turn on **Advanced** to get a 3-band **EQ** and a **compressor** per track.

  Projects (beat, takes, mixer settings) are saved in `~/Music/Atari Studio/<project name>/` (`project.json`, `takes/*.wav`, the exported `.wav` / `.mp3`) — plain files you can copy anywhere.
  **Needs numpy**: `install.sh` installs it (about 20 MB); `./install.sh --no-studio` skips it and the Studio then explains how to add it.
  The beat maker sits behind a tiny interface (`atarilauncher/studio/beatgen.py`: a `name` and `generate(BeatRequest) -> Pattern`, plus `register_generator()`), so a real AI music model — local or
  an API — can be plugged in later without touching the screens, mixer or exports. *What it honestly is:* the built-in generator is **rule-based** (genre templates + a random seed), not AI, and the sounds are
  simple; it makes useful sketches, not finished records. *Limits:* recording uses `parecord` / `arecord` / `ffmpeg` and was only tested with **stand-in programs, not a real microphone**; the headphone monitor
  and the latency correction (a fixed 90 ms) are approximate; there is no auto-tune, no sample import, no piano-roll editing and no real-time effects while recording. The preview plays through the same small sound helper as the menu sounds.
* Upgrading from 0.2.x is safe: config and state are kept and new settings have defaults.

## What's new in 0.2.1

* **Fixed: could not leave the first-start setup screen.** Esc / B (and Enter on the new **DONE / CONTINUE** rows or the button in the top corner)
  now take you to the main screen, even with no games yet (you get the friendly empty screen with the **Add Games** button).
  The welcome screen only appears once; you can always reopen it from **Options → Settings**.
* Keyboard focus is now grabbed reliably when the window opens, after Alt-Tab, and if anything steals it. Mouse / touch work on every row and button.

## What's new in 0.2.0

* **New look**: banner with a red CODE wordmark, tab row (All Games / Favourites / Recent / Systems / Settings), live clock, a scrollable
  row of big console tiles, sidebar, cover grid, a detail panel with a big **PLAY** button, and a controller-hint bar.
* **Add Games** (top bar, Settings, empty screen): detects USB sticks, finds games on them, lets you tick what to copy (with total size),
  copies with a progress bar, skips duplicates, and never changes the USB stick.
* **Many more consoles** from one data-driven table, including **PlayStation 3 (RPCS3)** and **Xbox Classic (xemu)**, with native *and*
  Flatpak emulator detection. A new **Settings → Emulators** page shows what is installed and how to install the rest;
  `atari-install-everything` (or `scripts/install-everything.sh`) installs them from a terminal.
* Sort (A-Z, Z-A, Recently played, Recently added), "Show all systems" option, better covers (Steam library art, your own pictures).
* Your settings, favourites and play history carry over from 0.1.0 automatically.

---

## 1. Install (Linux Mint, Ubuntu, Fedora…)

You need a Linux computer with an internet connection (for the first install only).

1. Download **`atari-0.5.8.tar.gz`** from the [Releases page](https://github.com/hoodlumasylum/codeaque/releases/latest).
2. Open a **Terminal** and type:

   ```bash
   cd ~/Downloads
   tar xzf atari-0.5.8.tar.gz
   cd atari-0.5.8
   ./install.sh
   ```

   It may ask for your password to install a few standard system libraries (it asks first, and skips this when there is no terminal).
   It copies the app to `~/.local/share/atari-launcher`, creates a private Python environment there and adds **CodeAque** to your
   application menu (under *Games*) and an `atari` command. **You can delete the downloaded folder afterwards.**

   * Want it to open by itself when you log in (like a console)? Use `./install.sh --autostart`.
   * Other options: `--yes` (no questions), `--no-gamepad` (skip the controller library).
   * **Upgrading from 0.1.0** (or any older version): just run the same steps again. Your config (`~/.config/atari/config.toml`),
  favourites and history (`~/.local/share/atari/state.json`) are left alone.

To remove it later: `~/.local/share/atari-launcher/uninstall.sh` (your settings, play history and games are kept).

## 2. Start it

* Open your application menu and click **CodeAque**, or
* in a terminal: `atari` (add `--windowed` for a normal window instead of full screen; `./run.sh --windowed` works from a source folder too).

**Controls** (Xbox/PlayStation/Switch/8BitDo pads are all recognised by SDL):

| Do this | Keyboard | Controller |
|---|---|---|
| Move around | Arrow keys | D-pad / left stick |
| Select / play | Enter | A |
| Back / close | Esc | B |
| Add/remove favourite | F | X |
| Options menu (Add Games, sort, rescan, quit…) | F10 or O | Y |
| Change system (jump between consoles) | Tab | ≡ Menu/Start |
| Previous / next system | Q / E | LB / RB |
| Search | `/` | View/Back button, or the search icon |
| Sort | S | Y → Sort |
| Full screen on/off | F11 | — |

Search has an on-screen keyboard for controllers; with a real keyboard just type.
The console tile row shows only systems that have games (plus Steam); choose **Show all systems** to see every supported console.

## 3. Add your games

### From a USB stick (easiest)
1. Plug in the stick, choose **Add Games** (top bar, or Settings, or the empty-library screen).
2. Pick the drive (press **Refresh** if it isn't listed; **Browse folder…** lets you choose any folder instead, e.g. a card on another drive).
3. CodeAque scans the drive (read-only) for games by file type and folder name, and lists them by console with sizes.
   Tick the ones you want — *Select all* is there — and choose **Copy**.
4. Files go to `~/Games/Atari/<console>/` (or the folder you configured for that console) with a progress bar; files that already
   exist are skipped, **Cancel** stops cleanly, and then the library refreshes. The USB stick is never modified, and NTFS/exFAT/FAT
   sticks and big files (multi-GB discs) are fine. PlayStation 3 game folders (`PS3_GAME`/`EBOOT.BIN`), `.iso`, `.pkg`, and Xbox `.iso`/`.xiso` are recognised.

### From folders
On the **first start** CodeAque shows a setup screen (press **Esc**, or choose **DONE / CONTINUE**, to skip it and add games later). Later: **Options → Settings** (or the Settings tab). Pick a console, press **Enter**, choose the
folder with its games and **Use this folder**. CodeAque searches sub-folders and tidies names (`Super_Game (USA) [!].sfc` → "Super Game").
Folders like `~/ROMs/snes`, `~/Games/Atari/snes` are pre-filled when they exist.

### Steam
Nothing to do if Steam is installed normally: CodeAque looks in `~/.steam`, `~/.local/share/Steam`, the Flatpak and Snap locations and reads
**all** your Steam library folders, including drives under `/media`, `/mnt` or `/run/media`. It lists fully installed games (not tools such as Proton)
and starts them with Steam itself (`steam steam://rungameid/<id>`). Steam must be installed and signed in.

> **Steam libraries on NTFS Windows drives often fail under Proton; a Linux Steam library is recommended.** (More below, and in the Settings
> page and empty screen.)

### Covers
* **Steam games:** the artwork Steam already stored locally (`~/.steam/steam/appcache/librarycache/<appid>/library_600x900.jpg`, `header.jpg`).
* **Other games:** put a PNG or JPG named like the game (without extension) in `~/.local/share/atari/covers/`, e.g. `~/.local/share/atari/covers/Super Game.png`.
  (The older `~/.config/atari/covers/<console>/` folder still works.)
* **Downloaded covers** (see *What's new in 0.3.0*) are saved under `~/.local/share/atari/covers/` too: `<console>/<game file name>.png` for ROMs and `steam/<appid>_cover.jpg` for Steam. Your own pictures always win and are never replaced.
* Otherwise CodeAque draws a coloured placeholder cover. Nothing is downloaded unless you press **Download covers** or leave the automatic option on.
* Optional details (genre, players, release, rating) can be given in `~/.local/share/atari/metadata.json`:
  `{"Super Game": {"genre": "Platformer", "players": "1-2", "release": "1993", "rating": 4.5}}`.

## 4. Emulators

CodeAque doesn't contain emulators. Each console in the table lists emulators in order of preference — a program on your PATH **or** a Flatpak —
and CodeAque uses the first one it finds. Consoles without an emulator still show, with an install hint. See **Settings → Emulators**
(press Enter on a console to cycle the emulator or see how to install it), or in a terminal:

```bash
atari-install-everything --list              # what's installed, and how to get the rest
atari-install-everything duckstation pcsx2   # install only some via Flatpak (per-user, no sudo)
atari-install-everything                     # everything: emulators, cores and PC apps (the old name atari-install-emulators still works)
```

| Console | Default emulator candidates (Flatpak ID) |
|---|---|
| Atari 2600/5200/7800/Lynx/Jaguar, NES, SNES, Genesis, Master System, Game Gear, Sega CD, Saturn, PC Engine, Neo Geo, GB/GBC/GBA, MSX, Amiga, etc. | RetroArch (`org.libretro.RetroArch`) + the right core, or a standalone emulator (e.g. mGBA, VICE) |
| N64 | RMG, mupen64plus or RetroArch (mupen64plus-next) |
| PlayStation 1 / 2 / 3 / PSP | DuckStation (official AppImage, installed per user) / PCSX2 (`net.pcsx2.PCSX2`) / RPCS3 (`net.rpcs3.RPCS3`) / PPSSPP (`org.ppsspp.PPSSPP`) |
| GameCube / Wii / Wii U | Dolphin (`org.DolphinEmu.dolphin-emu`) / Cemu (`info.cemu.Cemu`) |
| Nintendo 3DS / DS | Azahar, Lime3DS or Citra / melonDS or DeSmuME |
| Dreamcast | Flycast (`org.flycast.Flycast`) |
| Xbox Classic | xemu (`app.xemu.xemu`) |
| Arcade, DOS, ScummVM, C64, ZX Spectrum… | MAME, DOSBox, ScummVM, VICE, Fuse via native programs or Flatpak |
| Switch | Configurable command only (set your emulator's command in Settings; no firmware or keys involved in CodeAque) |
| PS Vita | Note only (Vita3K installs games inside its own window) |
| Xbox 360 | Not supported on Linux |

**PlayStation 3:** started as `rpcs3 --no-gui <EBOOT.BIN | game folder | iso>`. Install with `flatpak install flathub net.rpcs3.RPCS3`.
You must install RPCS3's **firmware** and supply your own games; PS3 emulation is heavy on integrated graphics.
**Xbox Classic:** started as `xemu -dvd_path <iso>`. You supply your own BIOS/HDD image/games in xemu's settings.
**You must supply your own BIOS, firmware, keys and games for any emulator that needs them** — **Add BIOS files** (Options menu, Settings, or Settings → Emulators)
copies them from a USB stick for you, from consoles you own. CodeAque never downloads them.

### Keyboard keys in emulators
CodeAque steps aside while a game runs. **Help & getting started → Controls** (or Settings → Emulators) shows each emulator's keys. Flycast gets default keyboard bindings the first time (only if it has none).
RetroArch, DuckStation, PPSSPP, mGBA and PCSX2 use their own built-in keyboard defaults (listed on the Controls screen; change them inside the emulator).
Dolphin, melonDS and Switch emulators need a one-time setup inside the emulator.

Override anything in `~/.config/atari/config.toml` (or via the Settings page):

```toml
[systems.gba]
roms = ["/home/me/ROMs/gba"]
emulator = "mgba"                                          # pick a specific emulator from the table
command = "mgba-qt -f {rom}"                               # or a full custom command (empty = automatic)

[systems.ps3]
command = "rpcs3 --no-gui {rom}"

[systems.myconsole]                                        # brand-new console of your own
name = "My Console"
roms = ["/home/me/ROMs/mine"]
extensions = ["cdi", "gdi", "chd"]
command = "flycast {rom}"

[emulators]                                                # emulator program overrides
rpcs3 = "flatpak run net.rpcs3.RPCS3"
```

Placeholders in `command`: `{rom}`, `{rom_dir}`, `{rom_name}`, and for RetroArch `{retroarch}`, `{core_path}`, `{core}`, `{cores_dir}`.
Also available: `[steam] extra_libraries = [...]`, `[general] fullscreen = false`. Restart CodeAque (or *Options → Rescan*) after hand-editing.

Play time, favourites and recents are in `~/.local/share/atari/state.json`. A launch log (useful if an emulator won't start) is in `~/.local/share/atari/launch.log`.

---

## 4. Dual boot: Linux next to Windows

Goal: keep Windows exactly as it is and add Linux for a console-style gaming experience. Choose at power-on which one to use.
This is safe if you go slowly, but **partitioning can destroy data if something goes wrong**, so:

1. **Back up first.** Copy photos, documents and save games to an external drive or cloud storage. Not optional.
2. **Pick a Linux.** The easiest for newcomers is **Linux Mint** (Cinnamon edition) — friendly installer, works with
   Windows already on the disk. Gaming-focused options are **Bazzite** and **Nobara** (Steam and graphics drivers ready out of the box),
   but their installers are less forgiving for *sharing a disk* with Windows: they are happiest on their **own separate drive**.
   (CodeAque's installer is written for Mint/Ubuntu/Fedora-style systems; Bazzite/Nobara are *not tested* with it.)
3. **Check for BitLocker/Device Encryption** (Windows 11 often turns it on automatically). Find your **recovery key**
   at <https://account.microsoft.com/devices/recoverykey> *before* touching partitions; Windows may ask for it afterwards.
4. **Make room.** In Windows press `Win + X` → **Disk Management** → right-click your **C:** drive → **Shrink Volume**.
   Free **at least 100–200 GB** (more if you want many games). Leave the new space **unallocated** — don't format it.
5. **Turn off Fast Startup** (it leaves Windows' drives half-asleep so Linux can only open them read-only):
   Control Panel → Power Options → *Choose what the power buttons do* → *Change settings that are currently unavailable* →
   untick **Turn on fast startup** → Save. Then do a full **Restart** (not Shut down).
6. **Secure Boot.** Mint, Ubuntu and Fedora boot with Secure Boot **on**. Bazzite/Nobara may ask you to enrol a key the first time
   (follow their install guide). If a proprietary graphics driver (NVIDIA) asks you to set a one-time password and enrol a key on
   the next reboot, follow the blue screen's steps. Only if you still can't boot should you switch Secure Boot off in the BIOS —
   and note that some Windows games' anti-cheat wants it on.
7. **Create the installer USB.** Download the ISO from the distro's website, write it to a USB stick with
   [Balena Etcher](https://etcher.balena.io/) or Rufus, restart and pick the USB in the boot menu (usually F12, F11, F10 or Esc at power-on).
8. **Install alongside Windows.** In the installer choose **"Install Linux Mint alongside Windows Boot Manager"**
   (Ubuntu says "Install Ubuntu alongside Windows Boot Manager"). Drag the slider/choose the free space you made. Finish and restart.
   You will get a menu at every boot to choose Linux or Windows.
9. **After installing**, run Software Update, install the graphics driver (Mint: *Driver Manager*), install **Steam**
   (Software Manager) and sign in, then install CodeAque (section 1).

### Using your Windows Steam drive from Linux — read this
You will be tempted to point Linux at the Steam library you already have on Windows' drive so you don't re-download games.
**Honest warning:** it mostly doesn't work well.

* Windows drives use **NTFS**. Linux can read and write it (just click the drive in the file manager to mount it — it appears under
  `/media/<you>/` and CodeAque's folder browser lists it), and CodeAque **will list** Steam games found there.
* But Windows games run on Linux through **Proton**, which needs a real Linux file system. On NTFS, Proton games often **fail to start,
  crash, or lose saves**. Steam's own support pages say Steam libraries on NTFS are unsupported. Native Linux games can have the same trouble.
* If Windows is hibernating or "fast startup" is on, Linux can only open the drive **read-only** (or refuse), and updating games from
  both systems into the same folder can corrupt the library.

**What I recommend:** keep a **separate Steam library for Linux** on a Linux file system (**ext4**, or **btrfs**):
* best: a **dedicated second drive/SSD** formatted ext4 in Linux (the *Disks* app → format; *formatting erases the drive* — double check which one!), or
* a separate partition you create during the install, or just the default Linux home folder.

Then tell Steam about it: in **Steam → Settings → Storage**, open the drive drop-down → **Add Drive** (older Steam: *Settings → Downloads →
Steam Library Folders → Add Library Folder*), pick the drive's folder, and choose it as the default for new installs. In *Disks*
→ the drive → ⚙ → **Edit Mount Options** → untick *User Session Defaults* and tick *Mount at system startup* so it's
always there. CodeAque then finds every library Steam knows about automatically. Your Windows games stay on Windows; re-download
what you want on Linux (save games sync through Steam Cloud for many titles).

Other honest caveats: some games with kernel-level anti-cheat (many competitive multiplayer titles) don't run on Linux;
check [protondb.com](https://www.protondb.com) for each game; and big Windows updates occasionally reset the boot menu — Linux's installer docs
(or `boot-repair`) can restore it.

---

## Caveats and limits (honest list)

* CodeAque was **tested headlessly only** — with fake Steam libraries, fake ROMs and a fake USB mount — **not with a real controller, real USB stick,
  or real emulators**. Emulator command lines and Flatpak IDs are written from the emulators' documentation and may need a tweak on your system
  (use the `command =` override).
* The console tiles are original glyph art, not photos of consoles (by design: no company artwork).
* Steam play-time is measured by watching for the game's process; if it can't detect the start, the game still launches but no time is recorded.
* CodeAque does not manage Steam sign-in, downloads, Proton versions, or shader caches — Steam does.
* Controller input only works while CodeAque is the focused window (so it never steals input from a game).
* Wayland/X11 are both supported by Qt, but only headless (offscreen) testing was done. Full screen on some Wayland setups may need `F11`.
* Animations are kept light (no GPU effects) for integrated graphics, but performance was not measured on real hardware.
* Windows games: umu / Proton / Wine behaviour, anti-cheat/online games, and per-game quirks were **not tested on real hardware** (a stub runner was used in tests).
  Many Windows games need extra Wine components; Bottles/Lutris are better for those (games installed in Lutris/Heroic appear in CodeAque).
* The `.rar` and `.7z` formats need the `7z` program (`sudo apt install p7zip-full`, which the install-everything script also does).
* The Studio: see its entry above — rule-based beats (no AI model yet), recording not tested on a real microphone, MP3 export needs ffmpeg or lame.
* There is **no AppImage**; the tarball + `install.sh` is the supported way.

## Testing

```bash
.venv/bin/pip install -r requirements-dev.txt
.venv/bin/pytest
```

Covers the Steam parser, ROM scanner (incl. PS3 folders), the USB import (fake mounts, duplicates, cancel), config round-trips and migration,
emulator detection and launch-command building (native + Flatpak), play-time tracking, search/favourites/sort logic, controller logic, and
the real UI started headlessly (first run incl. Esc/B/Enter to leave setup, keyboard-focus loss, mouse clicks, empty, populated, Add Games end to end, Settings/Emulators pages). Screenshots:
`QT_QPA_PLATFORM=offscreen QT_QUICK_BACKEND=software ./run.sh --demo --windowed --size 1920x1080 --screenshot docs/screenshot.png`
(`scripts/make_demo_home.py` builds a fake home with ~20 games and a fake USB stick.)

## How it is built

Python 3 + **PySide6 / Qt Quick (QML)** for the interface; plain Python modules for Steam (`steam.py`, `vdf.py`), ROMs (`roms.py`),
the emulator table (`emulators.py`), USB import (`importer.py`), settings (`config.py`), storage (`store.py`) and launching (`launcher.py`).
Controllers are read by a small helper process using SDL2 (from the `pygame` package) and turned into key presses, so the keyboard and
controller share one code path.

## Licence and supporting CodeAque

CodeAque is **free to use, with no warranty**: MIT licensed - see `LICENSE`. CodeAque's own files are the only things shipped in this repository (its own logo, intro video and sound effects); its dependencies (PySide6 / Qt, pygame / SDL2, which are LGPL) are installed from their own packages and are not copied into it, so the MIT licence fits. If you like CodeAque and want to say thanks there is an optional **Support CodeAque** button in Settings and the Options menu that opens https://paypal.me/Codeemulator - entirely optional, CodeAque never asks or nags.
