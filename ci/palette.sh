#!/usr/bin/env bash
# Captures the nine block-palette categories inside the Logic Editor on API 35.
# Creates a throw-away project, opens an event, opens the palette, then screenshots
# every category. Everything is logged; a step that fails does not abort the run so
# the artifacts still show where it stopped.
set -x
mkdir -p shots
UI="python3 ci/ui.py"

shot() { $UI dismiss >/dev/null 2>&1 || true; $UI shot "shots/$1.png"; $UI dump "shots/$1.xml" > "shots/$1.txt" 2>&1 || true; }

adb shell settings put global window_animation_scale 0 || true
adb shell settings put global transition_animation_scale 0 || true
adb shell settings put global animator_duration_scale 0 || true

adb install -r apk/*.apk
PKG=$(adb shell pm list packages | tr -d '\r' | sed 's/^package://' | grep -i 'sketchware' | head -1)
ACT=pro.sketchware.activities.main.activities.MainActivity

# Storage gate, granted the way an Android 11+ user would.
adb shell appops set $PKG MANAGE_EXTERNAL_STORAGE allow || true
adb shell am force-stop $PKG
adb shell am start -W -n $PKG/$ACT
sleep 8
shot 01-home
# A one-time welcome guide sits on top of the home screen until it is dismissed.
$UI tap 'تمام، يلا نبدأ|Got it, let us start' || true
sleep 2
shot 01b-home-after-guide

# 1. New project
$UI dismiss >/dev/null 2>&1 || true
$UI tap 'create_new_project' || $UI tap 'مشروع جديد|New project' || true
sleep 4
shot 02-new-project

# 2. The app-name field starts empty and blocks creation, so fill it. The project-name
#    field already holds "NewProject" and is capped at 20 characters, so leave it alone.
$UI tap 'et_app_name' || true
sleep 1
$UI type 'ArabicPalette'
$UI key 4   # hide the keyboard before tapping the button
sleep 2
shot 03-name-filled
$UI tap 'ok_button' || $UI tap 'إنشاء|Create' || true
sleep 15
shot 04-project-opened

# 3. Event tab
$UI tap 'حدث|property_group_event' || true
sleep 3
shot 05-events-tab

# 4. Open the first event -> Logic Editor
$UI tap 'onCreate' || $UI tapin 'event_list' || true
sleep 5
shot 06-logic-editor

# 5. Show the palette
$UI tap 'fab_toggle_palette' || true
sleep 3
shot 07-palette

# 6. Screenshot each category
CATS=('الواجهة' 'الصلاحيات' 'التخزين' 'الشبكة' 'الربط بخدمات' 'المنطق' 'الوسائط' 'الجهاز' 'الوقت' 'الأمن')
i=0
for cat in "${CATS[@]}"; do
  i=$((i + 1))
  if ! $UI tap "$cat"; then
    # The category column scrolls; the later categories sit below the fold.
    adb shell input swipe 950 2200 950 1800 300 || true
    sleep 1
    if ! $UI tap "$cat"; then
      adb shell input swipe 950 2200 950 1800 300 || true
      sleep 1
      $UI tap "$cat" || true
    fi
  fi
  sleep 2
  shot "08-cat-$i"
done

adb logcat -d -v threadtime > shots/logcat.txt
# The app prints every block's built text (tag BLOCKSPEC) when the palette opens, so the proof can
# read what each block actually says instead of guessing from a screenshot.
grep -a 'BLOCKSPEC' shots/logcat.txt | sed -e 's/.*BLOCKSPEC *: *//' > shots/specs.txt || true
# The app also writes the same list to a file, which survives a rotated log buffer.
adb pull /sdcard/.sketchware/ci-block-specs.txt shots/specs-file.txt >/dev/null 2>&1 || true
if [ -s shots/specs-file.txt ]; then cp shots/specs-file.txt shots/specs.txt; fi
wc -l shots/specs.txt

# 7. Try to get one block onto the canvas. Three ways, because the palette's own scrolling
#    swallows a plain swipe: a held drag with small steps, then the block-helper dialog, which
#    renders blocks in a real view group and shows how a block reads outside the palette.
$UI tap 'الأمن' || true
sleep 2
shot 09-before-drag
adb shell input motionevent DOWN 400 1888 || true
sleep 2
for y in 1800 1700 1600 1500 1400 1300 1200 1100 1000; do
  adb shell input motionevent MOVE 400 $y || true
  sleep 0.4
done
adb shell input motionevent UP 400 1000 || true
sleep 4
shot 10-canvas-block
# Android's own drag-and-drop gesture, which holds before moving.
adb shell input draganddrop 400 1888 400 1000 900 || true
sleep 4
shot 10b-canvas-draganddrop
$UI tap 'menu_block_helper' || true
sleep 3
shot 11-block-helper
adb shell input keyevent KEYCODE_BACK || true
sleep 2
shot 12-after-helper

# 8. Capture the created project's files so the on-disk format of a project is known
#    (needed for ready-made templates).
SC=$(adb shell "find /sdcard/.sketchware/data -maxdepth 1 -type d" 2>/dev/null | tr -d '\r' | grep -v "/data$" | head -1 | sed 's#.*/##')
echo "project id: $SC" > shots/project-id.txt
adb shell "ls -R /sdcard/.sketchware/data/$SC" > shots/project-tree.txt 2>&1 || true
adb shell "tar -czf /sdcard/project.tgz -C /sdcard/.sketchware/data $SC" 2>/dev/null || true
adb pull /sdcard/project.tgz shots/project.tgz 2>/dev/null || true
adb pull /sdcard/.sketchware/data/settings.json shots/settings.json 2>/dev/null || true
adb shell "find /sdcard/.sketchware -type f" > shots/all-files.txt 2>&1 || true
adb shell "tar -czf /sdcard/project2.tgz -C /sdcard/.sketchware mysc data bak" 2>/dev/null || true
adb pull /sdcard/project2.tgz shots/project2.tgz 2>/dev/null || true

# 9. Learn the exact shape of the project's logic file, so a ready-made project can carry blocks
#    without a drag. A block is dragged from the palette onto the canvas with a held gesture, the
#    editor is left so the app saves, and the saved file is pulled and decrypted. If nothing lands
#    the dump still shows what the palette looked like, and the step says so instead of guessing.
shot 13-before-learn-drag
# A slow swipe is a real press-and-drag for the palette's touch listener; the motionevent sequence
# and draganddrop both failed before, and the block start point is on the first block, not below it.
adb shell input swipe 300 1200 300 700 2000 || true
sleep 3
shot 14-after-learn-drag
adb shell input draganddrop 300 1200 300 700 2000 || true
sleep 3
shot 14b-after-draganddrop
# Leave the editor so the app saves its logic file, answering the exit dialog by its button id.
adb shell input keyevent KEYCODE_BACK || true
sleep 3
$UI taprid 'android:id/button2' >/dev/null 2>&1 || $UI taprid 'android:id/button1' >/dev/null 2>&1 || true
sleep 4
SCID=$(adb shell "find /sdcard/.sketchware/data -maxdepth 1 -type d" 2>/dev/null | tr -d '\r' | grep -v "/data$" | head -1 | sed 's#.*/##')
echo "project id for the logic file: $SCID" > shots/logic-learn.txt
adb shell "ls -la /sdcard/.sketchware/data/$SCID" >> shots/logic-learn.txt 2>&1 || true
adb pull "/sdcard/.sketchware/data/$SCID/logic" shots/logic.bin >> shots/logic-learn.txt 2>&1 || true
if [ -s shots/logic.bin ]; then
  python3 ci/sk_decrypt.py shots/logic.bin > shots/logic.txt 2>> shots/logic-learn.txt || true
  wc -c shots/logic.txt >> shots/logic-learn.txt
  head -c 4000 shots/logic.txt >> shots/logic-learn.txt
fi
