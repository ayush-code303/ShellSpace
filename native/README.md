# Native Host Package Builds (`com.shellspace.desktop`)

This directory holds source-build inputs for ShellSpace's embedded Termux-class host userland (`bootstrap.tar` + `jniLibs/arm64-v8a/*.so`).

Prebuilt `.deb` archives for other `applicationId`s are intentionally excluded from Git so wrong-prefix binaries are never bundled.

- `guest/` — Guest helper C source (`libevp_md2`)
- `loader/` — `loader.apk` source (`Loader.java` — keep class name `com.termux.x11.Loader`)
- `package-lists/` — SSOT host bootstrap package lists (`termux-lib-ssot.txt`)
- `patches/` — PRoot 16 KB page-size loader patch

Build instructions are documented in [`docs/BUILDING.md`](../docs/BUILDING.md) and automated in `.github/workflows/build-bootstrap.yml`.
