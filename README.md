# HB Tag

A little native Android application I wrote for my old Honor 5X (HB Scout) and Brother PT-P750W label printer. My first Android app! Formerly called HB Label.

HB Tag prints directly over local Wi-Fi; it originally started on my isolated HB-Retro network. No Google Play, cloud service, login, analytics or advertising. Android 6.0 or newer, 24 mm TZe tape, one to three lines of text with a preview.

## Installation

Download the APK from [Releases](https://github.com/James-HoneyBadger/HB-Tag/releases). Allow installation from the chosen source in Android settings, or install with `adb install path/to/downloaded.apk`. Only install APKs you trust. Tested on Android 6.0.1; newer Android releases may impose additional sideloading restrictions.

Connect your phone and printer to the same Wi-Fi network. Enter the printer's IPv4 address (for example `192.168.1.50`), check the connection and print. Version 0.2.0 accepts private and link-local IPv4 addresses on the phone's current Wi-Fi subnet; no cloud, discovery, cellular or off-subnet connections. Existing saved printer addresses are retained. The printer needs a working AC adapter or its compatible Li-ion battery for Wi-Fi; ordinary AA cells do not support wireless printing.

## Build

Use JDK 11, Android SDK platform 23 and build-tools 30.0.3. Set `ANDROID_HOME` or `SDK_ROOT` to your SDK location, then run `./build.sh`. The script also supports the original SDK cache layout. It prompts for the local signing key password; keep that key private. The APK is produced in `build/`.

Raster protocol: [Brother PT-P750W reference](https://download.brother.com/welcome/docp100064/cv_pte550wp750wp710bt_eng_raster_102.pdf).

Versions 0.1.0 and 0.2.0 were tested on the Honor 5X with Android 6.0.1 and a PT-P750W: complete physical labels printed over HB-Retro on December 30, 2026. The new subnet checks passed offline tests for other private network ranges; printing on those other networks has not been physically tested. Job submission does not guarantee physical output. This is a small personal project, not an official Brother app. Developed with AI assistance and tested on my own hardware.

GPL-3.0.
