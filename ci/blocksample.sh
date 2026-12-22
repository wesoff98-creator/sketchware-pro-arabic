#!/usr/bin/env bash
# Screenshots one Arabic block view rendered inside an LTR container and inside an RTL one.
set -x
mkdir -p blocks
adb install -r blocksample-apk/app-debug.apk
adb shell am force-stop com.sample.block
adb logcat -c || true
adb shell am start -W -n com.sample.block/.MainActivity
sleep 6
adb exec-out screencap -p > blocks/01-block-rtl-vs-ltr.png
adb shell uiautomator dump /sdcard/b.xml >/dev/null 2>&1 || true
adb pull /sdcard/b.xml blocks/01-block.xml >/dev/null 2>&1 || true
adb logcat -d -v threadtime > blocks/01-logcat-full.txt || true
grep -i -E 'BlockSample|AndroidRuntime|FATAL' blocks/01-logcat-full.txt > blocks/01-log.txt || true
adb shell dumpsys window | grep mCurrentFocus > blocks/01-focus.txt || true
exit 0
