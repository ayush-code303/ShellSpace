# Release Compliance Checklist

ShellSpace (`com.shellspace.desktop`) is licensed under the **GNU General Public License v3.0 (GPL-3.0)**.

## Before Publishing a Release APK

- [x] Include GPL-3.0 [LICENSE](LICENSE), [NOTICE.md](NOTICE.md), and [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
- [x] Use original ShellSpace Panther branding assets (`assets/logo/`, `app/src/main/res/mipmap-*`, `app/src/main/assets/xfce4/wallpaper/`).
- [x] Ensure `scripts/verify_rootfs_shas.sh` passes for all 12 distro rootfs archives.
- [x] Ensure `app/src/main/assets/bootstrap.tar` is built specifically for `com.shellspace.desktop` (never reuse another `applicationId`'s binaries).
- [ ] Populate the `rootfs` GitHub release tag with `bootstrap_com.shellspace.desktop.tar`, `jniLibs_com.shellspace.desktop.tar`, and the 12 verified rootfs archives.
- [ ] Configure repository secrets (`ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`) for signed release APKs.
- [x] Verify APK contents with `scripts/verify_apk_host_assets.sh` in CI.
- [x] Publish `SHA256SUMS` alongside every release asset.
