#!/usr/bin/env bash
# Screenshots one Arabic block view rendered inside an LTR container and inside an RTL one.
# The activity is debug-only, in the app module, so it can build a real block view.
set -x
mkdir -p blocks
adb install -r blocksample-apk/app-debug.apk
adb shell am force-stop pro.sketchware
adb logcat -c || true
adb shell am start -W -n pro.sketchware/pro.sketchware.blocksample.BlockSampleActivity
sleep 8
# The launcher ANRs on a software-rendered emulator and its dialog covers the app.
adb shell uiautomator dump /sdcard/a.xml >/dev/null 2>&1 || true
adb pull /sdcard/a.xml /tmp/a.xml >/dev/null 2>&1 || true
if grep -q "isn.t responding" /tmp/a.xml 2>/dev/null; then
  if C=$(python3 ci/tap.py /tmp/a.xml "Close app"); then
    adb shell input tap $C
    sleep 3
  fi
fi
adb shell am start -W -n pro.sketchware/pro.sketchware.blocksample.BlockSampleActivity
sleep 6
adb exec-out screencap -p > blocks/01-block-rtl-vs-ltr.png
adb shell uiautomator dump /sdcard/b.xml >/dev/null 2>&1 || true
adb pull /sdcard/b.xml blocks/01-block.xml >/dev/null 2>&1 || true
adb logcat -d -v threadtime > blocks/01-logcat-full.txt || true
grep -i -E 'AndroidRuntime|FATAL' blocks/01-logcat-full.txt > blocks/01-log.txt || true
adb shell dumpsys window | grep mCurrentFocus > blocks/01-focus.txt || true

# The compile log screen with a sample failing build, to see the Arabic explanation on the real UI.
adb shell appops set pro.sketchware MANAGE_EXTERNAL_STORAGE allow || true
adb shell am force-stop pro.sketchware
adb shell am start -W -n pro.sketchware/pro.sketchware.blocksample.CompileLogSampleActivity
sleep 6
adb shell uiautomator dump /sdcard/c.xml >/dev/null 2>&1 || true
adb pull /sdcard/c.xml /tmp/c.xml >/dev/null 2>&1 || true
if grep -q "isn.t responding" /tmp/c.xml 2>/dev/null; then
  if C=$(python3 ci/tap.py /tmp/c.xml "Close app"); then adb shell input tap $C; sleep 3; fi
fi
adb logcat -d -v threadtime > blocks/02-logcat.txt || true
grep -i -A 20 'FATAL EXCEPTION' blocks/02-logcat.txt | tail -40 > blocks/02-crash.txt || true
adb exec-out screencap -p > blocks/02-compile-log.png
adb shell uiautomator dump /sdcard/d.xml >/dev/null 2>&1 || true
adb pull /sdcard/d.xml blocks/02-compile-log.xml >/dev/null 2>&1 || true

exit 0
