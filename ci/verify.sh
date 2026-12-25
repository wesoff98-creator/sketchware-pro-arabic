#!/usr/bin/env bash
# Installs the built APK on the running emulator and captures the screens the user cares about.
set -x
mkdir -p shots
adb shell settings put global window_animation_scale 0 || true
adb shell settings put global transition_animation_scale 0 || true
adb shell settings put global animator_duration_scale 0 || true
adb install -r apk/*.apk
PKG=$(adb shell pm list packages | tr -d '\r' | sed 's/^package://' | grep -i 'sketchware' | head -1)
ACT=pro.sketchware.activities.main.activities.MainActivity

# 1. cold launch: the storage permission dialog / first screen
adb shell am force-stop $PKG || true
adb shell am start -W -n $PKG/$ACT
sleep 8
adb exec-out screencap -p > shots/01-first-launch.png
# A launcher frame is not a frame of the app: stop here if the app is not on top.
adb shell dumpsys activity activities | grep -m1 topResumedActivity > shots/01-top-activity.txt 2>&1
grep -q "$PKG" shots/01-top-activity.txt || { echo "FAIL the app never came to the foreground"; cat shots/01-top-activity.txt; exit 1; }
adb shell uiautomator dump /sdcard/ui1.xml >/dev/null 2>&1; adb pull /sdcard/ui1.xml shots/ui-01-first-launch.xml 2>/dev/null
adb logcat -d -v threadtime > shots/logcat-01-first-launch.txt

# 2. permission state as the system sees it
adb shell dumpsys package $PKG | grep -Ei 'granted|permission' | head -60 > shots/02-package-permissions.txt
adb shell appops get $PKG > shots/02-appops.txt 2>&1

# 3. grant "All files access" the way the user would (Android 11+ gate) and relaunch
adb shell appops set $PKG MANAGE_EXTERNAL_STORAGE allow 2>&1 | tee -a shots/03-grant.txt
adb shell appops get $PKG MANAGE_EXTERNAL_STORAGE 2>&1 | tee -a shots/03-grant.txt
adb shell pm grant $PKG android.permission.WRITE_EXTERNAL_STORAGE 2>&1 | tee -a shots/03-grant.txt
adb shell pm grant $PKG android.permission.READ_EXTERNAL_STORAGE 2>&1 | tee -a shots/03-grant.txt
adb shell am force-stop $PKG
adb shell am start -W -n $PKG/$ACT
sleep 10
adb exec-out screencap -p > shots/04-home-after-grant.png
adb shell dumpsys activity activities | grep -m1 topResumedActivity > shots/04-top-activity.txt 2>&1
grep -q "$PKG" shots/04-top-activity.txt || { echo "FAIL the app is not on top after the grant"; cat shots/04-top-activity.txt; exit 1; }
adb shell uiautomator dump /sdcard/ui2.xml >/dev/null 2>&1; adb pull /sdcard/ui2.xml shots/ui-04-home-after-grant.xml 2>/dev/null
# A one-time welcome guide sits on top of the home screen until it is dismissed.
if C=$(python3 ci/tap.py shots/ui-04-home-after-grant.xml "تمام، يلا نبدأ" "Got it, let us start"); then
  adb shell input tap $C
  sleep 3
  adb exec-out screencap -p > shots/04b-home-after-guide.png
fi
adb logcat -d -v threadtime > shots/logcat-04-home.txt

# 4. what the app managed to create on disk
adb shell ls -la /sdcard/ > shots/05-sdcard.txt 2>&1
adb shell ls -la /sdcard/.sketchware/ > shots/05-sketchware-dir.txt 2>&1
adb shell ls -la /sdcard/sketchware/ > shots/05-sketchware-legacy-dir.txt 2>&1

# 5. crash log if anything died
adb shell dumpsys dropbox --print | grep -i -A 20 'sketchware' | head -100 > shots/06-crashes.txt 2>&1
