#!/usr/bin/env bash
# Captures the nine block-palette categories inside the Logic Editor on API 35.
# Creates a throw-away project, opens an event, opens the palette, then screenshots
# every category. Everything is logged; a step that fails does not abort the run so
# the artifacts still show where it stopped.
set -x
mkdir -p shots
UI="python3 ci/ui.py"

shot() { $UI shot "shots/$1.png"; $UI dump "shots/$1.xml" > "shots/$1.txt" 2>&1 || true; }

adb shell settings put global window_animation_scale 0 || true
adb shell settings put global transition_animation_scale 0 || true
adb shell settings put global animator_duration_scale 0 || true

adb install -r apk/*.apk
PKG=pro.sketchware
ACT=pro.sketchware.activities.main.activities.MainActivity

# Storage gate, granted the way an Android 11+ user would.
adb shell appops set $PKG MANAGE_EXTERNAL_STORAGE allow || true
adb shell am force-stop $PKG
adb shell am start -W -n $PKG/$ACT
sleep 8
shot 01-home

# 1. New project
$UI tap 'create_new_project' || $UI tap 'مشروع جديد|New project' || true
sleep 4
shot 02-new-project

# 2. Name it and create
$UI tap 'et_project_name' || true
sleep 1
$UI type 'ArabicPalette'
$UI key 4   # hide the keyboard
sleep 1
shot 03-name-filled
$UI tap 'ok_button' || $UI tap 'إنشاء|Create' || true
sleep 10
shot 04-project-opened

# 3. Event tab
$UI tap 'حدث|property_group_event' || true
sleep 3
shot 05-events-tab

# 4. Open the first event -> Logic Editor
$UI tap 'onCreate' || $UI tap 'event_name|event_title' || true
sleep 5
shot 06-logic-editor

# 5. Show the palette
$UI tap 'fab_toggle_palette' || true
sleep 3
shot 07-palette

# 6. Screenshot each category
CATS=('الواجهة' 'الصلاحيات' 'التخزين' 'الشبكة' 'الربط بخدمات' 'المنطق' 'الوسائط' 'الجهاز' 'الوقت')
i=0
for cat in "${CATS[@]}"; do
  i=$((i + 1))
  if ! $UI tap "$cat"; then
    # category row may be below the fold: nudge the palette and retry once
    adb shell input swipe 200 700 200 400 300 || true
    sleep 1
    $UI tap "$cat" || true
  fi
  sleep 2
  shot "08-cat-$i"
done

adb logcat -d -v threadtime > shots/logcat.txt
