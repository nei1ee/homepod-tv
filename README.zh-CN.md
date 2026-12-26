# HomePod TV

[English](README.md) · 简体中文

HomePod TV 通过 AirPlay 将 Android TV 上的应用声音转发到 HomePod。支持单只 HomePod 播放，也可以用两只 HomePod 分别播放左右声道（实验性功能）。

[![HomePod TV 在 Android TV 上选择客厅立体声组合、调节 AirPlay 预缓冲的界面](docs/images/homepod-tv-zh.png)](docs/images/homepod-tv-zh.png)

## 使用

1. 将电视和 HomePod 接入同一局域网，在 Apple「家庭」中允许同一网络的设备访问 HomePod。目前不支持密码配对。
2. 在 HomePod TV 中选择单只音箱或标有 `(L+R)` 的组合，播放测试音。使用两只音箱时，确认左侧播放低音、右侧播放高音。如果顺序相反，停止测试，选择「互换左右声道」，再播放测试音确认。
3. 停止测试，选择「转发应用声音」，按系统提示授权，然后打开播放器。
4. 回到 HomePod TV 即可调节音量或停止转发。

选中音箱后，可在开始播放前调整 AirPlay 预缓冲。默认 250 毫秒，想进一步降低延迟可试 100 毫秒。如果声音断续，可改用 1500 或 2000 毫秒。两只音箱共用同一设置，实际音画延迟还取决于设备和网络。

「转发时自动静音本机」默认开启。应用开始采集后会尝试静音 Android 媒体音轨，停止转发时解除本次静音。原本已静音的设备会保持静音。测试音不改变本机音量。如果静音后 HomePod 也没有声音，请关闭这个选项后重试。两项设置都会保存在本机。

## 兼容性与限制

- 转发应用声音需要 Android 10 或更高版本。Android 8 和 9 仅支持播放测试音。
- 只能转发允许音频采集的应用声音，无法转发受保护的音轨或 HDMI 输入的声音。
- AirPlay 传输有延迟，电视扬声器可能同时出声。
- 双声道模式通过 AirPlay 组标识识别组合，初次由组长播放左声道。应用在电视上按组合保存手动分配，修改音箱别名后仍会应用。双机同步效果和兼容性仍需实机验证。

## 构建

使用 Android Studio 内置的 JDK 和 Android SDK 37，在项目根目录运行以下命令即可执行单元测试并构建调试版 APK。

```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

APK 位于 `app/build/outputs/apk/debug/app-debug.apk`。

## 版本发布

安装时请从[最新发行版](https://github.com/nei1ee/homepod-tv/releases/latest)下载正式签名 APK。日常 CI 生成的调试版和未签名 APK 仅用于测试。

管理员可在已合入 `main` 的提交上推送 `v主版本.次版本.修订号` 标签发布新版。每段取值为 0–999，不能有前导零，版本号须高于最新发行版。只有仓库管理员可以管理 `v*` 标签。

**Release APK** 工作流会运行单元测试和 lint，构建标签对应的源码，签名并核验证书，最后发布 APK、源码包和 SHA-256 校验文件。在 `main` 上手动运行只验证签名流程，不会发布。要在本地重建未签名版本，可运行 `./gradlew :app:assembleRelease -PreleaseVersion=0.2.0`，将版本号替换为去掉 `v` 的标签名。

## 在 Android TV 模拟器上发现 HomePod

如果 Mac 能发现音箱，但 Android Studio 模拟器收不到局域网的 mDNS 响应，在 Mac 上打开终端，从项目根目录运行以下命令。需要 Go 1.25 或更新版本，以及 Xcode 命令行工具。

```bash
go run ./tools/homepod-discovery/main.go
```

保持终端运行，在模拟器里安装并启动 Debug 版，打开音箱列表。选择「重新搜索」可再次读取 Mac 上的发现结果。

Go 工具通过 macOS 的 Bonjour 发现音箱，只监听 Mac 的 `127.0.0.1:8765`。Debug 版在模拟器里通过 `10.0.2.2:8765` 读取结果，播放时直接连接 HomePod。正式版使用 Android 的局域网发现。

## 许可证

应用整体采用 [GPL-3.0](LICENSE)。其中，AirBridge 的 `AlacCodec.kt` 源自 FFmpeg，采用 [LGPL-2.1-or-later](app/src/main/assets/licenses/LGPL-2.1.txt)。第三方代码的来源、修改记录和许可见[署名与依赖许可](app/src/main/assets/NOTICE.md)。

## 致谢

本项目基于 [henry753951/android-tv-airplay-hub](https://github.com/henry753951/android-tv-airplay-hub) 的 HomePod 音频输出功能改造而来，感谢原项目的贡献者。

HomePod 和 AirPlay 是 Apple Inc. 的商标。本项目由社区独立开发，与 Apple Inc. 无隶属关系，未获其赞助或认可。
