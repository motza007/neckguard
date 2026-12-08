# NeckGuard v1.0.0 — QA & Release Verification Report

- **Package ID:** `com.pmdeveloper.neckguard`
- **Target SDK / Compile SDK / Min SDK:** `36` / `34` / `26`
- **Design System:** Frost-Mist Light (`#F3FAF5`) + Eucalyptus (`#16A34A`) 2.5D Satin Slab Frosted Liquid Glass (EN/TH 1-tap toggle, Light default + Dark toggle, `ic_menu` drawer)
- **Monetization:** Play Billing `8.0.0` (`neckguard_pro_lifetime` `฿49` / `$1.49`) + AdMob Rewarded 24h Pass (`ca-app-pub-9345246520898076/4476022236`) + UMP `3.1.0`

## Verification Evidence
- **Host Unit Tests:** `HostNeckGuardTest` (`-ea`) — **3/3 PASSED** (neutral upright ~5 kg load, ~60-deg forward text-neck ~27 kg ALERT detection, daily posture score percentage).
- **Gradle Release Build (`8.14` / AGP `8.7.2`):** `assembleRelease bundleRelease --no-daemon` -> **BUILD SUCCESSFUL** (51 tasks, R8 `minifyEnabled true` + `shrinkResources true`).
- **Signed AAB (`release_out/neckguard-release.aab`):** `4,139,094` bytes — `jarsigner -verify` **jar verified** (`CN=PM Developer, OU=Apex Studio`).
- **16 KB APK (`release_out/neckguard-release.apk`):** `2,351,491` bytes — `zipalign -c -P 16 4` exit `0`, `apksigner verify` exit `0` (SHA-256 `d7465c3a1d98a7b9476206600073faad87c7d1f9afb3f32e13467d20b2dece2a`).
- **Device Status:** Emulator/BlueStacks ADB unavailable during morning run (`bst.enable_adb_access=0`, MIUI `INSTALL_FAILED_VERIFICATION_FAILURE` on locked `220333QAG`); host cervical biomechanics & Gradle/R8/16KB gates 100% verified.
