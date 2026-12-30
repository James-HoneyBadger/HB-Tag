# HB Label

A little native Android application I wrote for my old Honor 5X (HB Scout) and Brother PT-P750W label printer. My first Android app!

HB Label prints directly over Wi-Fi on my isolated HB-Retro network. No Google Play, cloud service, login, analytics or advertising. Android 6.0 or newer, 24 mm TZe tape, one to three lines of text with a preview.

## Installation

Download the APK from [Releases](https://github.com/James-HoneyBadger/HB-Label/releases). Allow installation from the chosen source in Android settings, or install with `adb install HB-Label-0.1.0.apk`. Only install APKs you trust. Tested on Android 6.0.1; newer Android releases may impose additional sideloading restrictions.

Connect to HB-Retro, enter your printer's IP address (default `192.168.50.50`), check the connection and print. This first version deliberately restricts printing to `192.168.50.0/24`. The printer needs a working AC adapter or its compatible Li-ion battery for Wi-Fi; ordinary AA cells do not support wireless printing.

## Build

Use JDK 11, Android SDK platform 23 and build-tools 30.0.3. Set `ANDROID_HOME` or `SDK_ROOT` to your SDK location, then run `./build.sh`. The script also supports the original SDK cache layout. It prompts for the local signing key password; keep that key private. The APK is produced in `build/`.

Raster protocol: [Brother PT-P750W reference](https://download.brother.com/welcome/docp100064/cv_pte550wp750wp710bt_eng_raster_102.pdf).

Tested on the Honor 5X with Android 6.0.1 and a PT-P750W: a complete physical label printed over HB-Retro on December 30, 2026. Job submission does not guarantee physical output. This is a small personal project, not an official Brother app. Developed with AI assistance and tested on my own hardware.

GPL-3.0.
