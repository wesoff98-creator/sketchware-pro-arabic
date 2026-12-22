#!/usr/bin/env bash
# Opens the real event editor (LogicEditorActivity) on the ready-made project, opens the block
# palette, adds blocks by tapping them, and screenshots the canvas at each step. This is the
# screen where blocks piled up against the right edge and overlapped each other.
set -x
mkdir -p ev
adb install -r apk/*.apk
adb shell appops set pro.sketchware MANAGE_EXTERNAL_STORAGE allow || true
adb push tmpl-files/. /sdcard/.sketchware/ || true
adb shell "mkdir -p /sdcard/.sketchware/resources/images/700 /sdcard/.sketchware/resources/sounds/700 /sdcard/.sketchware/resources/fonts/700" || true
UI="python3 ci/ui.py"
shot() { $UI dismiss >/dev/null 2>&1 || true; $UI shot "ev/$1.png"; $UI dump "ev/$1.xml" > "ev/$1.txt" 2>&1 || true; }
adb shell am force-stop pro.sketchware || true
# The editor activity is not exported, so a debug launcher inside the app opens it.
adb shell am start -W -n pro.sketchware/pro.sketchware.blocksample.EventEditorLauncherActivity \
  --es sc_id 700 --es id textview1 --es event initializeLogic --es event_text "عند إنشاء الشاشة" || true
sleep 10
shot 01-event-editor
# The palette opens from the puzzle button, tapped by its resource id so no coordinate guess is
# involved (a wrong coordinate opened Google Lens once).
$UI tapin 'fab_toggle_palette' >/dev/null 2>&1 || true
sleep 3
shot 02-palette-open
# A palette block is inserted after the block selected on the canvas, so the canvas block is
# tapped first. Taps use the block's own coordinates from the screenshot scale.
SIZE=$(adb shell wm size | tr -d '\r' | awk -F' ' '{print $3}')
W=${SIZE%x*}; H=${SIZE#*x}
adb shell input tap $(( W * 20 / 100 )) $(( H * 15 / 100 )) || true
sleep 2
shot 03-block-selected
$UI tap 'الظهور' >/dev/null 2>&1 || true
sleep 3
shot 04-first-block
$UI tap 'الظهور' >/dev/null 2>&1 || true
sleep 3
shot 05-second-block
$UI tap 'توست' >/dev/null 2>&1 || true
sleep 3
shot 06-third-block
adb logcat -d -v threadtime > ev/logcat.txt || true
exit 0
