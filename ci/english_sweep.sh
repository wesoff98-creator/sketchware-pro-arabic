#!/usr/bin/env bash
# Walks the app's main screens and dumps each one, so the English left in the chrome is counted
# from the app's own text instead of from an impression. The count itself is done by
# ci/sweep_check.py, and the dumps stay in the artifact for anyone to recount.
set -u
mkdir -p sweep
UI="python3 ci/ui.py"

dump() { $UI dismiss >/dev/null 2>&1 || true; $UI shot "sweep/$1.png" >/dev/null 2>&1 || true; $UI dump "sweep/$1.xml" > "sweep/$1.txt" 2>&1 || true; }

adb shell settings put global window_animation_scale 0 || true
adb shell settings put global transition_animation_scale 0 || true
adb shell settings put global animator_duration_scale 0 || true

adb install -r apk/*.apk
PKG=$(adb shell pm list packages | tr -d '\r' | sed 's/^package://' | grep -i 'sketchware' | head -1)
ACT=$(adb shell cmd package resolve-activity --brief "$PKG" | tr -d '\r' | tail -1)
adb shell appops set $PKG MANAGE_EXTERNAL_STORAGE allow || true
adb shell am force-stop $PKG
adb shell am start -W -n "$ACT"
sleep 8
dump 01-first-screen
$UI tap 'تمام، يلا نبدأ|Got it, let us start' || true
sleep 2
dump 02-projects

# New project dialog
$UI tap 'create_new_project' || $UI tap 'مشروع جديد|New project' || true
sleep 4
dump 03-new-project-dialog
$UI tap 'et_app_name' || true
sleep 1
$UI type 'Sweep'
$UI key 4
sleep 2
$UI tap 'ok_button' || $UI tap 'إنشاء|Create' || true
sleep 14
dump 04-project-opened

# The project's own tabs. The event tab is reached by its resource id, the way the palette proof
# does it, because the tab labels also appear inside the panel and a text tap lands on the wrong one.
$UI tap 'property_group_design|تصميم' >/dev/null 2>&1 || true
sleep 3
dump 05-tab-design
$UI tap 'property_group_event|حدث' >/dev/null 2>&1 || true
sleep 3
dump 05-tab-event
$UI tap 'property_group_component|مكوّن' >/dev/null 2>&1 || true
sleep 3
dump 05-tab-component
$UI tap 'property_group_resource|الموارد' >/dev/null 2>&1 || true
sleep 3
dump 05-tab-resource

# The logic editor, and the library from it
$UI tap 'property_group_event|حدث' >/dev/null 2>&1 || true
sleep 2
$UI tap 'onCreate' || $UI tapin 'event_list' || true
sleep 6
dump 06-logic-editor
$UI tap 'fab_toggle_palette' >/dev/null 2>&1 || true
sleep 3
dump 07-palette
$UI taprid 'overflow' >/dev/null 2>&1 || $UI tap 'More options|المزيد من الخيارات|المزيد' >/dev/null 2>&1
sleep 2
$UI tap 'مكتبة البلوكات|Block library' >/dev/null 2>&1 || true
sleep 3
dump 08-library
adb shell input keyevent KEYCODE_BACK || true
sleep 2

# Back out to the projects screen. Leaving the editor raises «تحب تحفظ التغييرات قبل الخروج؟»,
# which otherwise sits on top of every later tap, so it is answered by name and the result checked.
adb shell input keyevent KEYCODE_BACK || true
sleep 3
$UI tap 'خروج|Exit|حفظ وخروج' >/dev/null 2>&1 || true
sleep 3
adb shell input keyevent KEYCODE_BACK || true
sleep 3
dump 09-projects-again
$UI taprid 'overflow' >/dev/null 2>&1 || $UI tap 'More options|المزيد من الخيارات|المزيد' >/dev/null 2>&1
sleep 2
dump 10-home-menu
$UI tap 'الإعدادات|Settings' >/dev/null 2>&1 || true
sleep 3
dump 11-settings
$UI tap 'حول|About|عن التطبيق' >/dev/null 2>&1 || true
sleep 3
dump 12-about

adb logcat -d -v threadtime > sweep/logcat.txt || true
python3 ci/sweep_check.py sweep/*.xml | tee sweep/count.txt
