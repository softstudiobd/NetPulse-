# NetPulse

Ultra-light live network speed meter and data-usage tracker for Android.
Written in plain Java, **zero third-party dependencies**.

## Download

[⬇️ Download APK — v4.5.2](https://github.com/softstudiobd/NetPulse-/releases/download/v4.5.2/app-release.apk)

## Features
- Live download / upload speed as a **status-bar icon** (a real notification icon, placed by the system, never overlaps other icons), updated every 0.5-5 seconds
- Icon styles: Dual (download + upload in two rows) or Big number (value over unit)
- Speed type: Download, Upload, Both or Total; Bytes or Bits
- Fixed units: Auto, B/s, KB/s, MB/s or GB/s — the selected unit is the minimum: it never scales down, but if the speed grows past it the display steps up (KB/s selected + 5 MB/s shows "5.0 MB/s", + 1.5 GB/s shows "1.5 GB/s")
- Customise the icon: font, font weight (Thin / Normal / Bold / Heavy), text size, letter spacing, icon width (Narrow / Normal / Wide / Extra wide), arrow size, short units (K/s), icon text colour, arrows, row order, hide when idle (with an adjustable idle threshold), refresh rate
- Live preview of the icon inside the app — it shows the exact same live values as the status bar, plus the numbers underneath
- Keeps running after the app is swiped from recents; restarts itself after boot or if the system stops it (watchdog: 15-minute job + a heartbeat you can set to 1 / 2 / 5 / 10 minutes)
- Sleeps completely when there is no network (no polling, no wake locks)
- Data usage: today / this billing cycle, 30-day chart, per-app breakdown (Mobile / Wi-Fi)
- Monthly data-plan limit with alerts at levels you choose (first alert 50-95%, second alert 90-100%)
- Fixed icon text size: B / KB / MB always draw at the size you chose
- Optional "Force colour" overlay: speed text in your icon text colour over the status bar — full width, any colour, any size — with an optional dark pill behind the text
- Built-in speed test (ping, download, upload) with a live speedometer, server choice (Auto / Cloudflare / OVH / Tele2 / Hetzner) and saved history you can clear
- Accent colour themes (app and notification shade): fixed colours, Heat (follows speed), Rainbow, Custom hue, Ember Orange

## What's new in v4.5.2
- Fixed unit is now a minimum unit: KB/s selected stays KB/s at slow speeds (75 B/s still shows "0.1 KB/s"), but when the speed grows the display steps up automatically — 5 MB/s shows "5.0 MB/s", 1.5 GB/s shows "1.5 GB/s". Same in bits mode (Kbps selected + 8 Mbps shows "8.0 Mbps"). Applies everywhere at once: status icon, notification title, Live preview, overlay and gauge

## What's new in v4.5.1
- Fixed-unit bug fixed: the selected unit (KB / MB / GB) is now honoured everywhere — status icon (both styles), notification title, Live preview and overlay. Before, the notification title could keep showing the old unit (Byte) after a settings change or a watchdog restart, because it was drawn from a cached value; the unit is now re-read fresh on every render
- Slow speeds no longer collapse to 0 in a fixed unit: with KB selected, 75 B/s shows "0.1 KB/s" (icon "0.1K") and 8.7 KB/s shows "8.5 KB/s" — one decimal, like the MB/GB units already did

## What's new in v4.5
- Icon studio: font weight (Thin / Normal / Bold / Heavy), letter spacing (-0.06 to +0.12 em), icon width (Narrow / Normal / Wide / Extra wide), arrow size (Small / Normal / Large), short units (K/s instead of KB/s), icon text colour
- Live preview fixed: it now shows the exact same live values as the status-bar icon (it used to sample separately and could show 0 while the top bar showed speed), is bigger and never squashes a wide icon, and shows the live numbers underneath
- The overlay (Force colour) now uses the new weight, spacing and icon colour, so it looks exactly like the preview
- Developer card: GitHub only — the Facebook button is removed
- The status-bar icon itself stays white (Android draws notification icons in one system colour); colour and full width are available through the overlay

## What's new in v4.4
- Notification speed: fixed units (Auto / B / KB / MB / GB), refresh choices 0.5 s – 5 s, hide-when-idle with an adjustable threshold
- Watchdog: idempotent re-arming (no duplicate network callbacks), self-healing on every heartbeat, stops cleanly when the meter is off, heartbeat interval is now adjustable
- Data-plan alerts: both alert levels are now adjustable
- Speed test: pick a preferred server, clear the saved history
- New Ember Orange accent (Soft Studio) and a title that follows your accent colour
- License changed to PolyForm Noncommercial 1.0.0 (see below)

## Requirements
- Android 8.0 (API 26) or newer
- Pure Java, no native libraries: one APK runs on both 32-bit and 64-bit phones
- Build: Android Studio / AndroidIDE, SDK platform 34, JDK 17, AGP 8.2.2

## Build
Open the folder as a project and run `assembleDebug` (or use *Build > Build APK*).

## Permissions (and why)
| Permission | Why |
|---|---|
| `ACCESS_NETWORK_STATE` | Know when a network appears / disappears |
| `POST_NOTIFICATIONS` | Show the speed icon in the status bar |
| `FOREGROUND_SERVICE` (+ special use) | Keep the meter alive in the background |
| `RECEIVE_BOOT_COMPLETED` | Start after the phone boots |
| `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` | Stop the system from killing the meter |
| `INTERNET` | Only for the in-app Speed Test (runs when you press Start) |
| `SYSTEM_ALERT_WINDOW` | Optional: coloured speed text over the status bar |
| `PACKAGE_USAGE_STATS` | Read Android's own data-usage statistics |
| `QUERY_ALL_PACKAGES` | Show app names and icons in the per-app list |

`INTERNET` is used only by the Speed Test, which sends/receives anonymous test data. No analytics, no tracking.
See [PRIVACY.md](PRIVACY.md).

## Setup on the phone
Allow Notifications, allow Usage access, set Battery to *Unrestricted*, and turn
Autostart ON if your phone has that setting.

## Contributors
- **Soft Studio BD** — author and owner
- **Muse** — development assistance
- **Claude** — development assistance

Contributors are credited here for development assistance only. They are not
GitHub collaborators and have no repository access.

## License
[PolyForm Noncommercial 1.0.0](LICENSE) (c) 2026 Soft Studio BD.

Anyone may use and modify NetPulse freely for noncommercial purposes.
Commercial use is **not** allowed — you may not sell NetPulse, sell a
modified version of it, or use it in a business. See the LICENSE file for
the full terms.

## Disclaimer
Provided "as is", without warranty. Speed and usage numbers come from the
Android system and may differ slightly from your carrier's billing.
