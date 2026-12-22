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


# The launcher on a software-rendered emulator ANRs and its dialog covers the camera app,
# so the shutter tap lands on the dialog instead of the button. Clear it first.
dismiss_anr() {
  adb shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1
  adb pull /sdcard/u.xml /tmp/anr.xml >/dev/null 2>&1
  if grep -q "isn.t responding" /tmp/anr.xml 2>/dev/null; then
    echo "ANR dialog present, closing it" >> "cams/anr.log"
    grep -o 'text="[^"]*isn.t responding[^"]*"' /tmp/anr.xml >> "cams/anr.log"
    if C=$(python3 ci/tap.py /tmp/anr.xml "Close app" "closeapp"); then
      adb shell input tap $C
      sleep 3
    fi
  fi
}

# After the shutter the camera app shows a review screen with a tick. Until that tick is
# pressed the capture activity never returns a result to the app that asked for it.
accept_capture() {
  local name="$1"
  adb shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1
  adb pull /sdcard/u.xml /tmp/review.xml >/dev/null 2>&1
  cp /tmp/review.xml "cams/${name}-review-ui.xml"
  for label in "Done" "Save" "OK" "Accept"; do
    if C=$(python3 ci/tap.py /tmp/review.xml "$label" "$label"); then
      echo "accepted with '$label' at $C" > "cams/${name}-accept.txt"
      adb shell input tap $C
      return 0
    fi
  done
  echo "no review button found" > "cams/${name}-accept.txt"
}

# Taps the camera app's shutter. Falls back to the centre-bottom of a 1080x2400 screen.
tap_shutter() {
  local name="$1"
  adb shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1
  adb pull /sdcard/u.xml /tmp/cam.xml >/dev/null 2>&1
  cp /tmp/cam.xml "cams/${name}-camera-ui.xml"
  for label in "Shutter" "Take photo" "Take picture" "Capture"; do
    if C=$(python3 ci/tap.py /tmp/cam.xml "$label" "$label"); then
      echo "shutter by label '$label' at $C" > "cams/${name}-shutter.txt"
      adb shell input tap $C
      return 0
    fi
  done
  echo "shutter by fallback tap 540 2205" > "cams/${name}-shutter.txt"
  adb shell input tap 540 2205
}

grant_and_run() {
  local pkg=$1 label=$2 apk=$3 tag=$4 readperm=$5
  adb install -r "camsample-apk/$apk" 2>&1 | tee "cams/${label}-install.txt"
  adb shell pm clear "$pkg" >/dev/null 2>&1
  adb shell pm grant "$pkg" android.permission.CAMERA 2>&1 | tee "cams/${label}-grant.txt"
  adb shell pm grant "$pkg" "android.permission.$readperm" 2>&1 | tee -a "cams/${label}-grant.txt"
  adb logcat -c
  adb shell am start -W -n "$pkg/.MainActivity"
  sleep 8
  dismiss_anr
  adb exec-out screencap -p > "cams/${label}-1-launch.png"
  # the app launches the capture activity by itself; press its shutter
  tap_shutter "$label"
  sleep 6
  dismiss_anr
  accept_capture "$label"
  sleep 8
  dismiss_anr
  adb shell dumpsys window | grep mCurrentFocus > "cams/${label}-1c-focus.txt"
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
  # the app starts the capture activity on its own, so there is no in-app button to press:
  # tap the shutter again from the second launch and record whether the result comes back.
  adb logcat -c
  sleep 2
  dismiss_anr
  tap_shutter "${label}-3"
  sleep 6
  dismiss_anr
  accept_capture "${label}-3"
  sleep 8
  dismiss_anr
  adb exec-out screencap -p > "cams/${label}-3-camera.png"
  adb shell dumpsys window | grep -E 'mCurrentFocus' > "cams/${label}-3-focus.txt"
  adb logcat -d -v threadtime > "cams/${label}-3-camera-log-full.txt"
  grep -i -E "$tag" "cams/${label}-3-camera-log-full.txt" | tail -40 > "cams/${label}-3-camera-log.txt"
  adb shell input keyevent KEYCODE_BACK
}

grant_and_run com.sample.camera before app-debug.apk CamSample READ_EXTERNAL_STORAGE
grant_and_run com.sample.camerafixed after app-fixed-debug.apk CamSampleFixed READ_MEDIA_IMAGES
