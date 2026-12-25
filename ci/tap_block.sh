#!/usr/bin/env bash
# Adds a block to a project the way a person does: tap it in the palette, no drag.
# The project starts with no logic at all, so whatever the app writes afterwards is the app's own
# file format, and the file it saves is pulled and decrypted for the record.
set -u
mkdir -p tapblk
PKG=pro.sketchware
ACT=pro.sketchware.activities.main.activities.MainActivity
UI="python3 ci/ui.py"
shot() { $UI dismiss >/dev/null 2>&1 || true; $UI shot "tapblk/$1.png"; $UI dump "tapblk/$1.xml" > "tapblk/$1.txt" 2>&1 || true; }

# Count the block nodes inside the logic editor's canvas, so "did it land" is a number.
canvas() {
  python3 - "tapblk/$1.xml" <<'PY'
import re, sys
try:
    x = open(sys.argv[1], encoding='utf-8').read()
except OSError:
    print(0); raise SystemExit
def b(t):
    m = re.search(r'bounds="\[(-?\d+),(-?\d+)\]\[(-?\d+),(-?\d+)\]"', t)
    return tuple(map(int, m.groups())) if m else None
ed = None
for m in re.finditer(r'<node[^>]*>', x):
    if 'id/editor' in m.group(0):
        ed = b(m.group(0)); break
if not ed:
    print(0); raise SystemExit
n = 0
for m in re.finditer(r'<node[^>]*>', x):
    t = m.group(0)
    r = b(t)
    if not r or 'id/editor' in t:
        continue
    if r[0] >= ed[0] and r[1] >= ed[1] and r[2] <= ed[2] and r[3] <= ed[3]:
        txt = re.search(r'text="([^"]*)"', t)
        if txt and txt.group(1).strip():
            n += 1
print(n)
PY
}

adb shell settings put global window_animation_scale 0 || true
adb shell settings put global transition_animation_scale 0 || true
adb shell settings put global animator_duration_scale 0 || true
adb install -r apk/*.apk
adb shell appops set $PKG MANAGE_EXTERNAL_STORAGE allow || true
adb shell am force-stop $PKG || true
adb push tmpl-files/. /sdcard/.sketchware/ || true
adb shell am start -W -n $PKG/$ACT
sleep 8
shot 01-home
$UI tap 'تمام، يلا نبدأ' >/dev/null 2>&1 || true
sleep 2
$UI tap 'مشروع صلاحية' || $UI tapin 'projects_list' || true
sleep 6
$UI tap 'لأ' >/dev/null 2>&1 || true
sleep 2
shot 02-project
$UI tap 'حدث' || true
sleep 3
shot 03-events
$UI tap 'onCreate' || $UI tapin 'event_list' || true
sleep 5
shot 04-logic-editor
echo "canvas before: $(canvas 04-logic-editor)"
$UI taprid 'fab_toggle_palette' || true
sleep 3
shot 05-palette
$UI tap 'الصلاحيات' || true
sleep 2
shot 06-permissions
# Attempt 1: a plain tap on the block's own words.
$UI tap '^ضيف$' || true
sleep 3
shot 07-after-tap
echo "canvas after tap: $(canvas 07-after-tap)"
# Attempt 2: a held press on the same block, in case the palette wants press-and-release.
adb shell input swipe 300 1900 300 1900 900 || true
sleep 3
shot 08-after-hold
echo "canvas after hold: $(canvas 08-after-hold)"
# Attempt 3: a tap on the block row's own centre, below its words.
adb shell input tap 540 2000 || true
sleep 3
shot 09-after-row-tap
echo "canvas after row tap: $(canvas 09-after-row-tap)"
# Close the palette so the canvas is visible on its own.
$UI taprid 'fab_toggle_palette' >/dev/null 2>&1 || true
sleep 2
shot 10-canvas
# Leave the editor; the app writes its logic file on the way out.
adb shell input keyevent KEYCODE_BACK || true
sleep 3
$UI taprid 'android:id/button2' >/dev/null 2>&1 || $UI taprid 'android:id/button1' >/dev/null 2>&1 || true
sleep 4
shot 11-after-exit
adb shell "ls -la /sdcard/.sketchware/data/703" > tapblk/logic-ls.txt 2>&1 || true
adb pull /sdcard/.sketchware/data/703/logic tapblk/logic.bin >> tapblk/logic-ls.txt 2>&1 || true
if [ -s tapblk/logic.bin ]; then
  python3 ci/sk_decrypt.py d tapblk/logic.bin > tapblk/logic.txt 2>> tapblk/logic-ls.txt || true
  wc -c tapblk/logic.bin tapblk/logic.txt >> tapblk/logic-ls.txt
  head -c 3000 tapblk/logic.txt > tapblk/logic-head.txt
  cat tapblk/logic-head.txt
fi
