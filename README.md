# Na3D PvE MOD Demo 0.2 — Android companion

## What this build is
A standalone Android app (Java + WebView, no third-party runtime dependencies) that provides the PvE demo controls, local battle simulation, and persistent configuration in Android SharedPreferences.

**It is not an in-game MOD.** It does not inject into `com.na3d.playtest`, patch `libil2cpp.so`, alter server-authoritative combat, or modify the original game APK. The UI labels and simulation are explicit about this boundary.

## Build environment
- JDK 17
- Android SDK Platform 35
- Android Build Tools 35.x
- Gradle 8.9
- Android Gradle Plugin 8.7.3 (resolved by Gradle from Google Maven)

## Build
From this directory:

```bash
./build.sh
```

Or open the directory in Android Studio and run **Build > Build APK(s)**. Output:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Install with:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Package: `com.na3d.pvemod.demo`  
Min Android: 6.0 (API 23)  
Target API: 28  
Version: 0.2

## Source layout
- `app/src/main/java/.../MainActivity.java`: WebView host and validated SharedPreferences bridge.
- `app/src/main/assets/index.html`: responsive Vietnamese UI and local combat simulation.
- `app/src/main/AndroidManifest.xml`: launcher activity and app metadata.

## Reverse-engineering notes verified against supplied files
- Original APK contains both `lib/arm64-v8a/` and `lib/armeabi-v7a/` Unity native libraries.
- Supplied `libil2cpp.so` is ELF64, little-endian, AArch64, ET_DYN.
- `dump.cs` declares `AttackCommand.ApplyDamageEffect(BattleRole, int, string, float)` at RVA `0xE7D884`, and `AttackCommand.update()` at RVA `0xE7DA7C`.
- `StartBattleData` fields include `curHP` at `0x34` and `maxHP` at `0x3C`.
- `BattleType` declares `YONG_CHUANG = 3` and `BOSS_TOWER = 11`.

RVA values are image-relative metadata, not ready-to-use runtime pointers. A real game patch needs version-matched runtime validation, call-site/ABI analysis, and a viable integration mechanism; none is implemented in this companion demo.

## Build without installing Android Studio (GitHub Actions)
1. Create a GitHub repository and upload the contents of this project folder.
2. Open the repository's **Actions** tab.
3. Select **Build Android APK** and press **Run workflow** (or push to `main`/`master`).
4. When the run completes, open its summary and download the artifact named `Na3D-PvE-Demo-0.2-debug-apk`.
5. Extract the artifact and install `app-debug.apk` on the Android device.

The workflow installs JDK 17, Android SDK Platform 35, Build Tools 35.0.0, and Gradle 8.9 on GitHub's runner. The resulting debug APK is signed with the standard debug key.
