#!/bin/sh
set -eu
pkg=com.hossam.cartiva
mkdir -p build/profile
adb shell am force-stop "$pkg"
adb shell am start -W -n "$pkg/shop.cartiva.MainActivity" >build/profile/startup.txt
adb shell dumpsys gfxinfo "$pkg" reset >/dev/null
echo 'Browse the catalog and open a product on the connected device for 20 seconds.'
sleep 20
adb shell dumpsys gfxinfo "$pkg" framestats >build/profile/frames.txt
adb shell dumpsys meminfo "$pkg" >build/profile/memory.txt
