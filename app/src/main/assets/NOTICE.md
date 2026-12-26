# HomePod TV

Copyright (c) 2026 HomePod TV contributors (local modifications).
The combined application is distributed under the [GNU GPL v3](LICENSE)
without warranty. [Source and build instructions](https://github.com/nei1ee/homepod-tv).

## Android TV AirPlay Hub

HomePod TV derives from the HomePod audio output module in
[henry753951/android-tv-airplay-hub](https://github.com/henry753951/android-tv-airplay-hub)
at revision [`40eddb6`](https://github.com/henry753951/android-tv-airplay-hub/commit/40eddb62762f8cb6da3a621b8a5821991558f993) (GPL-3.0).
Thank you to the Android TV AirPlay Hub contributors. On 2026-12-26 the
HomePod TV contributors extracted the audio output module into a standalone
app, changed its package and UI, and added HomePod grouping and stereo transmission.

## AirBridge

The Kotlin sender, crypto helpers, PCM buffer, audio clock, adapted
playback capture and their protocol tests include Apache-2.0 code from
[kerrybob46644-commits/AirBridge](https://github.com/kerrybob46644-commits/AirBridge)
at revision `12d4fa781b86aaac6135e9279044d8a0f81fce21`.
Local changes integrate the package, cancellation, capture cleanup and input
validation. The full upstream license is retained in
[`licenses/AirBridge-Apache-2.0.txt`](licenses/AirBridge-Apache-2.0.txt).
AirBridge credits the Apache-2.0 clean-room
[airplay2-sender-cpp](https://github.com/akustikrausch/airplay2-sender-cpp) reference
and pyatv wire conventions.

## ALAC codec (LGPL-2.1-or-later)

AirBridge [licenses AlacCodec.kt separately](https://github.com/kerrybob46644-commits/AirBridge/blob/12d4fa781b86aaac6135e9279044d8a0f81fce21/README.en.md#L141)
under the [GNU Lesser General Public License v2.1](licenses/LGPL-2.1.txt)
or any later version. The Kotlin port references the following FFmpeg files
in [libavcodec](https://github.com/FFmpeg/FFmpeg/tree/master/libavcodec).

- `alacenc.c` — Copyright (c) 2008 Jaikrishnan Menon <realityman@gmx.net>
- `alac.c` — Copyright (c) 2005 David Hammerton
- `lpc.c` — Copyright (c) 2006 Justin Ruggles <justin.ruggles@gmail.com>

The codec is distributed without warranty, including the implied warranties
of merchantability and fitness for a particular purpose.

## Bouncy Castle

Bouncy Castle `bcprov-jdk18on` 1.79 supplies crypto primitives under its
[MIT-style license](licenses/Bouncy-Castle.txt).
