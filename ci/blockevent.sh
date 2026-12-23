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
# Tapping a palette block does not insert it; the editor inserts on drag-and-drop. Two blocks are
# dragged in, then the canvas is scrolled so both are inside the view, and screenshotted.
SIZE=$(adb shell wm size | tr -d '\r' | awk -F' ' '{print $3}')
W=${SIZE%x*}; H=${SIZE#*x}
BX=$(( W * 38 / 100 )); BY=$(( H * 65 / 100 ))
CX=$(( W * 45 / 100 )); CY=$(( H * 25 / 100 ))
adb shell input draganddrop $BX $BY $CX $CY 800 || true
sleep 3
shot 03-drag-one
adb shell input draganddrop $BX $(( BY + H * 9 / 100 )) $CX $(( CY + H * 10 / 100 )) 800 || true
sleep 3
shot 04-drag-two
# Scroll the canvas down a little so the top block is not under the toolbar.
adb shell input swipe $(( W * 50 / 100 )) $(( H * 22 / 100 )) $(( W * 50 / 100 )) $(( H * 40 / 100 )) 500 || true
sleep 2
shot 05-both-blocks
# The person-shaped path: the editor saves its blocks in onSaveInstanceState, so backgrounding the
# app with HOME is what makes a real save happen. Then the logic file is pulled and decrypted.
adb shell input keyevent 3 || true
sleep 4
shot 06-home-pressed
adb pull /sdcard/.sketchware/data/700/logic ev/logic.bin 2>/dev/null || true
ls -la ev/logic.bin 2>/dev/null || true

# The on-disk path: a block with two known values is saved through the app's own project data and
# the encrypted logic file is read back and decrypted inside the app.
adb shell am force-stop pro.sketchware || true
adb logcat -c || true
adb shell am start -W -n pro.sketchware/pro.sketchware.blocksample.BindingTestActivity >/dev/null 2>&1 || true
sleep 8
adb logcat -d -v brief > ev/file-layer-log.txt || true
grep -a 'file-layer' ev/file-layer-log.txt | tee ev/file-layer.txt || true
adb pull /sdcard/.sketchware/data/700/logic ev/logic.bin 2>/dev/null || true
adb pull /sdcard/.sketchware/bak/700/logic ev/bak-logic.bin 2>/dev/null || true
adb logcat -d -v threadtime > ev/logcat.txt || true
exit 0
