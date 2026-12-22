#!/usr/bin/env bash
# Screenshots one Arabic block view rendered inside an LTR container and inside an RTL one.
set -x
mkdir -p blocks
adb install -r blocksample-apk/app-debug.apk
adb shell am force-stop com.sample.block
adb shell am start -W -n com.sample.block/.MainActivity
sleep 6
adb exec-out screencap -p > blocks/01-block-rtl-vs-ltr.png
adb shell uiautomator dump /sdcard/b.xml >/dev/null 2>&1
adb pull /sdcard/b.xml blocks/01-block.xml >/dev/null 2>&1
adb logcat -d -v threadtime | grep -i BlockSample > blocks/01-log.txt
