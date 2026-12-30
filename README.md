# Holdfast

Blocks Reddit and Chrome, blocks reddit.com in every other browser, and protects itself from being switched off. Blocking is instant; every unblock waits 24 hours (counted on uptime, so changing the phone clock doesn't skip it).

## Get the APK (GitHub builds it for you)

1. Create a **private** repo on github.com (private matters: the signing key is in it).
2. Upload this whole folder to it (drag and drop on the web works, keep the folder structure, including `.github`).
3. Open the **Actions** tab, wait about 4 minutes for "Build APK" to go green, then download the APK from the run's Artifacts.

Every later push builds a new APK that installs straight over the old one.

## Install on the Galaxy A55 (order matters)

1. Open the APK, allow installs from your browser/Files when asked.
2. Settings > Apps > Holdfast > ⋮ (top right) > **Allow restricted settings**. Needed on Android 13+ for sideloaded apps, or the Accessibility switch stays grey.
3. Open Holdfast > **Activate uninstall protection** > Activate.
4. Open Holdfast > **Open Accessibility settings** > Installed apps > Holdfast > On.
5. Settings > Battery > Background usage limits: make sure Holdfast is **not** in sleeping apps.

Do 3 before 4: once the blocker is on, Settings pages showing "Holdfast" get blocked.

## Updating the rules

- Add apps/sites inside the app: instant.
- Change defaults or behaviour: edit `Rules.java` / `BlockerService.java`, push, install the new APK.

## What tamper protection covers

While it is on, these close as soon as they open: Holdfast's own Settings pages and uninstall dialog, Developer options, the Safe mode button in the power menu, the two settings-reset pages, Maintenance mode, the app-pinning page, the sleeping-app lists, the power saving options page and the phone language page. If an app is already pinned when something needs blocking, Holdfast locks the screen instead (unpin the app or restart the phone). The checks read Settings in English; in any other phone language every Settings page that mentions Holdfast and every installer screen is closed.

The page that switches a device admin app on or off closes the instant it opens, for every app, before anything on it has loaded. If Android is asked to switch Holdfast's uninstall protection off anyway, Holdfast steps out, goes home and locks the screen before Android can show its confirmation. Settings screens are also re-read more often, so a page that fills in late is caught sooner.

Tapping Holdfast's own row in Settings closes Settings at once, before its page opens. A new Settings or uninstall screen also can't be tapped until it has been read (an invisible cover, `Shield.java`, usually a third of a second and never more than 1.2 seconds for a page that is let through). A page being closed is hidden behind it as well. The device admin page locks the screen, because its "Deactivate and uninstall" button removes an app without asking it first.

In Samsung's Accessibility area, every page that names Holdfast closes whatever its wording: the list of installed apps, Holdfast's own page and the shortcut pickers. The Accessibility menu and its other pages stay open.

Reddit is recognised by its address, by the titles its pages use and by its links, so it is also closed inside viewers that show no address and under other web addresses. Reddit apps are recognised by name and by being the app that opens Reddit links.

## Installs from files

While this rule is on, the screens that install an app from a file are closed, and a new app opens only if it came from an app store or from an updater that is part of the phone's own software. That covers the Play Store, the Galaxy Store, and built-in updaters such as the one Samsung phones carry for Meta's apps, which updates Messenger outside the Play Store. An app installed from a file never counts, whichever app handled the file, and neither do the install screen itself, the computer cable or the phone-to-phone copier. Apps that were installed from files before the rule began are on a saved list and keep working.

**One app from a file, without switching the rule off.** "Allow one app from a file (24h)" starts the usual 24-hour wait. After it the pass is ready for a day and its window can be opened once. For 15 minutes the install screens are let through, the first new app installed from a file goes on the saved list, and the window closes. Anything else installed from a file stays closed, and so does that app if it is a browser, a Reddit app or a manga app.

**SongScape's own updates.** SongScape (`app.songscape.phone`) updates itself from Aaron's PC. That passes only when SongScape is already installed and allowed, carries its own certificate (pinned in `BlockerService`), and has told Android that the app it is installing is SongScape. A first install of it, and any other app, still follows the rule above.

If an app is closed by this rule, the block screen ends with "Installed by:" and the app the phone has on record as its installer, so a wrong closure can be traced from one screenshot.

## Reddit

Reddit is blocked in three places at once: the Reddit app on the blocked apps list (it stays there whether or not the app is installed), and `reddit.com` and `redd.it` on the blocked sites list, which also closes other Reddit apps and Reddit under other web addresses. The Reddit section of the app shows whether all three are in place. If one is missing, or a change that would open one is waiting, **Block all of Reddit now** puts everything back in one tap and drops those waiting changes. Other waiting changes are left alone. Build 33 did this once by itself the first time it ran.

A second rule sits underneath, on by default and with the same 24-hour wait to switch off: if Reddit is ever unblocked, it closes when something marked mature is on screen. That means an NSFW or 18+ tag on a post or community, a name with "nsfw" in it, an age gate, or the settings that switch such content on. It reads labels, so it only knows what Reddit marks, and it reacts once the label is on screen. Rules that forbid such content ("No NSFW") and ordinary sentences that use the word are left alone. It is a second layer, not a substitute for the block.

## Manga

One rule, on by default, with the same 24-hour wait to switch off. While it is on:

- **Reading apps don't open.** An app counts as one if its name or id says so (manga, manhwa, manhua, webtoon, comic and similar words, in several languages), if it is on a built-in list of known readers whose names don't say it (Tapas, Toomics, Shonen Jump and others), or if it opens links to a reader site itself without being a general browser. That covers apps installed later too. Apps that came with the phone are never counted, and general book apps (Kindle, Play Books) are left alone. The Manga section of the app lists the installed apps the rule currently closes.
- **Reader sites are closed inside every app**, the same way a blocked site is: when the address shown above a web page is a reader site. That is judged by the site's name only (a name with manga, manhwa, manhua or webtoon in it, a translation group's "...scans" site, or one on a built-in list), so a search for the word, a shop page for a book, or an article about manga stays open.
- **A reader page is also recognised without its address**, for viewers that show none and for sites whose name says nothing: by the site name a page title is signed with ("One Piece - MangaDex"), or by what is on the page (it uses the word, and it has chapter-turning links or a run of numbered chapters). An online book with chapters, or an article that mentions manga, has only one of the two and stays open.

The words and lists live in `Manga.java`. If an app or site is wrongly closed or wrongly left open, that file is where to fix it.

## Small windows

Going home closes a full-screen app. It does not close a pop-up window, and an app can keep showing in a corner while another one is in front. So when something blocked is in a window that covers clearly less than the screen (a pop-up window, split screen), Holdfast presses Back on it before going home, and does so every time it is touched. If it is still there the fourth time within half an hour, Holdfast locks the screen instead and says why. A blocked app that keeps producing screens while another app is in front (five times within eight seconds) also gets the screen locked. A full-screen app is closed the way it always was, and protected Settings dialogs keep their own handling. Holdfast locks the screen at most six times in ten minutes; past that it closes things without locking, so a mistake in these rules can never leave the phone locked in a loop.

## Testing a change without the phone

`tools/sim/run.sh` runs the real `BlockerService` and `Rules` code on a plain JVM against small stand-in Android classes: fake screens, a fake clock and a fake list of installed apps. `Checks` covers the page and address rules one by one; `Scenarios` plays whole sequences (opening a blocked app, a link tab from Claude, Gemini, Settings pages, the installer, web pages inside apps) and checks what Holdfast did. Add a case there for every rule you change.

    ANDROID_JAR=/path/to/android-34/android.jar tools/sim/run.sh

## Self-repair and Safe mode

Starting the phone in Safe mode switches every added app off, and Android leaves Holdfast's accessibility switch off afterwards. No app can stop that by itself. With one permission that only a computer can hand out, Holdfast can:

- switch itself back on after a restart, and straight away if it is switched off by hand while tamper protection is on;
- keep USB debugging off while tamper protection is on;
- block Safe mode itself. This is a separate rule, off until chosen. It sets the switch Android reads at startup before it looks at the Safe mode key. Stock Android honours that switch; whether a given phone does is checked by trying it once after turning the rule on.

**The one-time setup** needs a computer with Android's platform-tools and a USB cable.

1. In Holdfast, under Setup: **Start laptop setup (24h)**. When the wait is over the setup is ready, and stays ready for a week.
2. At the computer: **Open the laptop window now**. For 60 minutes Developer options are not blocked. Everything else stays protected.
3. On the phone: Settings > About phone > Software information, tap Build number 7 times. Then Settings > Developer options, switch on USB debugging.
4. Connect the cable, allow the computer when the phone asks, and run:
   `adb shell pm grant com.aaron.holdfast android.permission.WRITE_SECURE_SETTINGS`
5. Holdfast notices, closes the window and switches USB debugging off again.

**Keeping Holdfast installed.** Android can mark one app as "may not be uninstalled". The mark is part of the phone's own package list, so it holds in Safe mode too, where Holdfast can't run. It gives Holdfast no extra rights and updates still install. Only a computer can set it, so `tools/laptop/holdfast-setup.bat` does, by running `KeepInstalled` over the cable. The same file clears it again, once tamper protection has been off in the app (24 hours). It stops removal only: nothing is blocked while the phone is in Safe mode.

USB debugging left on outside that window closes every added app until it is switched off (the Developer options page stays reachable for that).

The block screen always has an **Open Holdfast** button, so the update and the 24-hour way out stay one tap away whatever else is being closed. If the main screen itself fails to draw, a bare screen with those two things takes its place.

**If Safe mode is blocked and something goes wrong**, the ways out are, in order: installing a fixed build from the Updates section; turning tamper protection off in Holdfast (24 hours), which also lets Safe mode through again; three crashes of Holdfast in a row, after which Safe mode is let through by itself; a factory reset. If Holdfast is ever removed by other means while the block is on, the phone's switch stays set, and `adb shell settings put global safe_boot_disallowed 0` clears it.

## Known escape hatches

Safe Mode (unless it is blocked, see above), factory reset, ADB from a PC (USB debugging sits behind the 24-hour wait). It raises friction, it doesn't make bypass impossible.

## Riyal Ledger (separate app, installed by Holdfast)

Riyal Ledger is Aaron's budget and savings forecast app. Holdfast blocks every browser and every app installed from a file, so the ledger can't run in a browser or be sideloaded normally. Instead it is built here, next to Holdfast, and Holdfast installs it.

- **Updates:** Riyal Ledger checks for a new version itself (at most every 6 hours) by comparing its build fingerprint with `ledger-hash.txt` in Holdfast's latest release. The fingerprint only changes when the ledger changes, so Holdfast-only rebuilds don't prompt. Tapping **Update** hands off to Holdfast (`com.aaron.holdfast.action.UPDATE_LEDGER`), which downloads `riyal-ledger.apk` and opens the installer the same way it updates itself. Holdfast shows no ledger buttons, except a one-time "Update Riyal Ledger" for installs older than build 18, which can't check for themselves.
- **Why it isn't blocked:** `BlockerService.isTrustedOwnApp` trusts exactly one package, `com.aaron.riyalledger`, and only when it is signed with Holdfast's own key. A different app can't borrow the name, and nothing else gets an exception.
- **It can't be used as a browser:** the app runs fully offline from bundled files, blocks every internet request and refuses to open any other page.
- **Source:** the web app lives in `aaronlancemanalo-art/riyal-ledger`. The `ledger/` module here is a thin Android shell; the workflow copies the web app into it on every build (`ledger/src/main/assets/ledger`, not committed). To ship a ledger change: push to riyal-ledger, then run **Build APK** here (Actions > Build APK > Run workflow).
- **Data** lives inside the Riyal Ledger app. Back up from its Settings > Data; Android asks where to save. Uninstalling the ledger app deletes its data.
