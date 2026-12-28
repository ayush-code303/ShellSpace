# GPU Acceleration

ShellSpace automatically detects the device GPU vendor and selects the best driver path:

| SoC / GPU | Driver | Notes |
|---|---|---|
| Qualcomm Adreno | **Turnip + Zink** | Vulkan-accelerated desktop &amp; OpenGL apps via Mesa Turnip container builds |
| ARM / MediaTek Mali (v10+) | **PanVK** | Experimental Vulkan driver via `panvk-kbase-android` releases; KDE compositing stays off by default for low RAM usage |
| All other GPUs / fallback | **VirGL** | Reliable OpenGL ES virtual renderer supported across PRoot and Chroot guests |

If a guest fails to render a window under Turnip or PanVK, open **Distro Settings → Hardware Acceleration** and switch back to **VirGL**.
