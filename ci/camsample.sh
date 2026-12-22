#!/usr/bin/env bash
# Compares the generator's old permission emission with the fixed one, on Android 15.
# Grants what the user would grant, then checks whether the app still asks again.
set -x
mkdir -p cams
adb logcat -c
adb shell cmd package resolve-activity -a android.media.action.IMAGE_CAPTURE > cams/0-resolve-image-capture.txt 2>&1
adb shell am start -a android.media.action.IMAGE_CAPTURE > cams/0-start-image-capture.txt 2>&1
sleep 4
adb shell dumpsys window | grep mCurrentFocus > cams/0-focus-after-intent.txt
adb shell input keyevent KEYCODE_BACK; sleep 2

grant_and_run() {
  local pkg=$1 label=$2 apk=$3 tag=$4 readperm=$5
  adb install -r "camsample-apk/$apk" 2>&1 | tee "cams/${label}-install.txt"
  adb shell pm clear "$pkg" >/dev/null 2>&1
  adb shell pm grant "$pkg" android.permission.CAMERA 2>&1 | tee "cams/${label}-grant.txt"
  adb shell pm grant "$pkg" "android.permission.$readperm" 2>&1 | tee -a "cams/${label}-grant.txt"
  adb logcat -c
  adb shell am start -W -n "$pkg/.MainActivity"
  sleep 6
  adb exec-out screencap -p > "cams/${label}-1-launch.png"
  # the capture activity is on top now: press the shutter (centre-bottom of a 1080x2400 screen)
  sleep 3
  adb shell input tap 540 2205
  sleep 6
  adb exec-out screencap -p > "cams/${label}-1b-after-shutter.png"
  adb logcat -d -v threadtime | grep -i "$tag" > "cams/${label}-1-launch-log.txt"
  grep -i 'onActivityResult\|captured image' "cams/${label}-1-launch-log.txt" >> "cams/${label}-1-capture-result.txt"
  # second launch: does it ask for permissions again even though they are granted?
  adb shell am force-stop "$pkg"
  adb logcat -c
  adb shell am start -W -n "$pkg/.MainActivity"
  sleep 6
  adb exec-out screencap -p > "cams/${label}-2-relaunch.png"
  adb logcat -d -v threadtime | grep -i "$tag" > "cams/${label}-2-relaunch-log.txt"
  adb shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1; adb pull /sdcard/u.xml "cams/${label}-2-relaunch.xml" >/dev/null 2>&1
  adb shell dumpsys package "$pkg" | grep -E 'android.permission.(CAMERA|READ|WRITE)' | head -8 > "cams/${label}-perms.txt"
  # press the camera button and see whether the capture activity actually opens
  adb shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1; adb pull /sdcard/u.xml "cams/${label}-3-ui.xml" >/dev/null 2>&1
  adb logcat -c
  if C=$(python3 ci/tap.py "cams/${label}-3-ui.xml" "TAKE PICTURE" "Take picture"); then
    echo "tapping at $C" > "cams/${label}-3-tap.txt"
    adb shell input tap $C
    sleep 3
    adb shell input tap $C
    sleep 6
    adb exec-out screencap -p > "cams/${label}-3-camera.png"
    adb shell dumpsys window | grep -E 'mCurrentFocus' > "cams/${label}-3-focus.txt"
    adb logcat -d -v threadtime > "cams/${label}-3-camera-log-full.txt"
    grep -i -E "$tag|Camera|ActivityTaskManager.*START" "cams/${label}-3-camera-log-full.txt" | tail -40 > "cams/${label}-3-camera-log.txt"
    adb shell input keyevent KEYCODE_BACK
  fi
}

grant_and_run com.sample.camera before app-debug.apk CamSample READ_EXTERNAL_STORAGE
grant_and_run com.sample.camerafixed after app-fixed-debug.apk CamSampleFixed READ_MEDIA_IMAGES
