# Building ShellSpace

Because Android isolates each app's data directory to `/data/data/<applicationId>/`, ShellSpace's embedded Termux host packages (`bootstrap.tar` + `jniLibs/*.so`) **must** be compiled for `com.shellspace.desktop`.

## 1. Fast Checks (No NDK or Bootstrap Required)

```bash
# Verify shell syntax across all 99 scripts
find scripts app/src/main/assets/scripts -name '*.sh' -exec bash -n {} +

# Cross-check all 12 distro rootfs SHA-256 pins
bash scripts/verify_rootfs_shas.sh

# Run Android Kotlin compilation and JVM unit tests
./gradlew :app:testDebugUnitTest -PskipBootstrapCheck=true

# Build Web Companion
cd web && npm ci && npm run lint && npm run build
```

## 2. Build the `com.shellspace.desktop` Host Bootstrap

### Via GitHub Actions (Recommended)
1. Open **Actions → Build Host Bootstrap (com.shellspace.desktop)**.
2. Click **Run workflow** (optionally check **Publish to 'rootfs' release**).
3. Wait for the build to complete and verify the generated `SHA256SUMS-bootstrap.txt`.
4. Update `HostBootstrap.SHELLSPACE.sha256` in `app/src/main/kotlin/com/shellspace/desktop/core/install/HostBootstrap.kt` with the printed SHA-256 hash.

### Locally
```bash
bash scripts/setup_native_deps.sh --bootstrap
NDK=/path/to/android-ndk-r29 NO_DOCKER=1 ./scripts/build_packages_for_appid.sh com.shellspace.desktop --list termux-lib-ssot
NDK=/path/to/android-ndk-r29 ./scripts/build_loader_apk.sh
NDK=/path/to/android-ndk-r29 ./scripts/build_guest_helpers.sh
python3 scripts/assemble_bootstrap.py --package-name com.shellspace.desktop --list native/package-lists/termux-lib-ssot.txt --mode full
./scripts/verify_bootstrap.sh com.shellspace.desktop
```

## 3. Mirror the 12 Pinned Linux Rootfs Archives

Populate the `rootfs` GitHub Release tag so in-app distro installs download from your own release host:

```bash
bash scripts/mirror_rootfs_release.sh <source-release-base-url> ayush-code303/ShellSpace
```

The script downloads each archive, strictly verifies its SHA-256 against `DistroInstallProfile.kt`, and uploads it to `rootfs`.

## 4. Build &amp; Sign the Android APK

### Via GitHub Actions
Configure optional signing secrets under **Settings → Secrets and variables → Actions**:
- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`

Then push a `v*` tag (e.g. `git tag v1.0.0 && git push origin v1.0.0`) or run **Actions → Build &amp; Release Android APK**.

### Locally
```bash
bash scripts/setup_native_deps.sh --x11
./gradlew :app:assembleRelease
bash scripts/verify_apk_host_assets.sh app/build/outputs/apk/release/app-release.apk
```
