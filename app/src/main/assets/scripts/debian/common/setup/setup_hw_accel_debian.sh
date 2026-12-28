#!/bin/sh
# Compatibility wrapper — Debian component id still points here.
# Implementation lives in setup_hw_accel_guest.sh + shellspace_gpu_common.sh
for f in \
    /tmp/setup_hw_accel_guest.sh \
    /usr/local/lib/shellspace/setup_hw_accel_guest.sh \
    "$(dirname "$0")/setup_hw_accel_guest.sh"
do
    if [ -r "$f" ]; then
        exec /bin/sh "$f" "$@"
    fi
done
echo "ShellSpace: setup_hw_accel_guest.sh not found — writing virgl"
mkdir -p /etc/shellspace
printf '%s\n' virgl > /etc/shellspace/gpu_mode
exit 0
