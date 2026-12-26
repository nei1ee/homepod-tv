# HomePod TV

English · [简体中文](README.zh-CN.md)

HomePod TV streams app audio from Android TV to a HomePod over AirPlay. You can also use two HomePods for separate left and right channels (experimental).

[![HomePod TV on Android TV with the Living Room stereo pair selected and AirPlay buffer controls visible](docs/images/homepod-tv-en.png)](docs/images/homepod-tv-en.png)

## Getting started

1. Connect your TV and HomePod to the same local network. In the Apple Home app, go to **Home Settings → Speakers & TV** and select **Everyone on the Same Network**. Password pairing is currently unsupported.
2. In HomePod TV, choose a single speaker or a pair labeled `(L+R)` and select **Play Test Tone**. For a pair, listen for a low tone on the left followed by a higher tone on the right. If the channels are reversed, stop the test, select **Swap left and right**, and test again.
3. Stop the test, select **Send App Audio**, and follow the Android permission prompts. Open the app you want to hear.
4. Return to HomePod TV to adjust the volume or stop streaming.

### Playback settings

- **AirPlay buffer** defaults to 250 ms. Before streaming, try 100 ms for lower latency or 1500 or 2000 ms if the audio skips. Both speakers use the same setting. Actual latency also depends on your devices and network.
- **Auto-mute local audio** is on by default. HomePod TV tries to mute the TV's media audio when capture starts and restores it when streaming stops. If the TV was already muted, it stays muted. Test tones leave the TV volume unchanged. If muting the TV also silences your HomePod, turn this option off and try again.

Both settings are saved on the TV.

## Compatibility and limitations

- Streaming app audio requires Android 10 or later. Android 8 and 9 support test tones only.
- Apps must allow audio capture. Protected audio and HDMI inputs cannot be streamed.
- AirPlay adds latency, so audio may lag behind video. The TV speakers may also play at the same time.
- Stereo mode identifies pairs by their AirPlay group ID. The group leader initially plays the left channel. The TV remembers channel assignments for each pair, even after you rename a speaker. Synchronization and compatibility still need testing on physical devices.

## Build

Use the JDK bundled with Android Studio and Android SDK 37. From the project root, run the unit tests and build the debug APK with:

```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Releases

To install the app, download the signed APK from the [latest release](https://github.com/nei1ee/homepod-tv/releases/latest). The debug and unsigned APKs in regular CI runs are for testing.

Maintainers can publish by pushing a new `vMAJOR.MINOR.PATCH` tag on a commit already on `main`. Each component must be 0–999 with no leading zeros, and the version must be newer than the latest release. Only repository admins can manage `v*` tags.

The **Release APK** workflow runs tests and lint, builds the tagged source, signs the APK, checks the certificate, and publishes the APK, source archive, and SHA-256 checksums. A manual run on `main` verifies signing without publishing. To rebuild an unsigned release locally, use `./gradlew :app:assembleRelease -PreleaseVersion=0.2.0`, substituting the tag without `v`.

## Discover HomePods in the Android TV emulator

If your Mac can find your speakers but the Android Studio emulator receives no mDNS responses, run the following command from the project root on your Mac. It requires Go 1.25 or later and the Xcode Command Line Tools.

```bash
go run ./tools/homepod-discovery/main.go
```

Leave the helper running. Install and launch the debug APK in the emulator, then open the speaker list. Select **Search Again** to refresh the results.

The helper uses Bonjour on macOS and listens only on `127.0.0.1:8765`. The debug app reads the results via `10.0.2.2:8765` and streams directly to the HomePod. Release builds use Android's local network discovery.

## License

HomePod TV is distributed under the [GNU GPL v3](LICENSE). AirBridge's `AlacCodec.kt` derives from FFmpeg and is licensed under [LGPL-2.1-or-later](app/src/main/assets/licenses/LGPL-2.1.txt). See [third-party notices](app/src/main/assets/NOTICE.md) for sources, modifications, and licenses.

## Acknowledgments

HomePod TV builds on the HomePod audio output module from [henry753951/android-tv-airplay-hub](https://github.com/henry753951/android-tv-airplay-hub). Thanks to the original contributors.

HomePod and AirPlay are trademarks of Apple Inc. This independent community project is not affiliated with, sponsored by, or endorsed by Apple Inc.
