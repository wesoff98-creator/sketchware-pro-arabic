#!/usr/bin/env bash
# Runs the generated-style camera sample (before) and the fixed-emission sample (after) on API 35.
set -x
mkdir -p cams

dump() { adb shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1; adb pull /sdcard/u.xml "$1" >/dev/null 2>&1; }
tap_labels() { local xml=$1; shift; local c; c=$(python3 ci/tap.py "$xml" "$@") && adb shell input tap $c && return 0; return 1; }

run_app() {
  local pkg=$1 label=$2 apk=$3 tag=$4
  adb install -r "camsample-apk/$apk" 2>&1 | tee "cams/${label}-install.txt"
  adb shell pm clear "$pkg" >/dev/null 2>&1
  adb logcat -c
  adb shell am start -W -n "$pkg/.MainActivity"
  sleep 6
  dump "cams/${label}-1-launch.xml"; adb exec-out screencap -p > "cams/${label}-1-launch.png"
  adb logcat -d -v threadtime | grep -i "$tag" > "cams/${label}-log-launch.txt"
  # accept the system permission dialog if it is up
  tap_labels "cams/${label}-1-launch.xml" "While using the app" "Only this time" "ALLOW" "Allow" || true
  sleep 4
  dump "cams/${label}-2-after-allow.xml"; adb exec-out screencap -p > "cams/${label}-2-after-allow.png"
  # press the camera button
  if tap_labels "cams/${label}-2-after-allow.xml" "Take picture" "TAKE PICTURE"; then
    sleep 6
    adb exec-out screencap -p > "cams/${label}-3-camera.png"
    adb shell dumpsys window | grep -E 'mCurrentFocus|mFocusedApp' > "cams/${label}-3-focus.txt"
    adb shell input keyevent KEYCODE_BACK; sleep 2
  fi
  # relaunch: does it ask for permissions again?
  adb shell am force-stop "$pkg"
  adb shell am start -W -n "$pkg/.MainActivity"
  sleep 5
  dump "cams/${label}-4-relaunch.xml"; adb exec-out screencap -p > "cams/${label}-4-relaunch.png"
  adb logcat -d -v threadtime > "cams/${label}-logcat-full.txt"
  grep -i "$tag" "cams/${label}-logcat-full.txt" > "cams/${label}-log-final.txt"
  grep -i -A 25 'FATAL EXCEPTION' "cams/${label}-logcat-full.txt" > "cams/${label}-crash.txt"
  adb shell dumpsys package "$pkg" | grep -Ei 'android.permission.(CAMERA|READ|WRITE)' | head -10 > "cams/${label}-perms.txt"
}

adb uninstall com.sample.camerafixed >/dev/null 2>&1 || true
run_app com.sample.camera before app-debug.apk CamSample
run_app com.sample.camerafixed after app-fixed-debug.apk CamSampleFixed
