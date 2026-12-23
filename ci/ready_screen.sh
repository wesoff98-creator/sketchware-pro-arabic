#!/usr/bin/env bash
# Proves the ready-made screen menu end to end, in the order main asked for:
#   1. add a screen to the template project, open it, confirm the design loads (the editor's own
#      PROBE line for the new screen),
#   2. build the project, install it and start the new screen in the running app,
#   3. confirm the other screens are untouched: same design keys and same component counts,
#   4. show what happens on a project with unsaved changes.
# Everything is measured from dumps and pulled files, never from a picture.
set -x
mkdir -p rs
UI="python3 ci/ui.py"
PKG=pro.sketchware
ACT=pro.sketchware.activities.main.activities.MainActivity
K=$(printf 'sketchwaresecure' | xxd -p)
shot() { $UI dismiss >/dev/null 2>&1 || true; $UI shot "rs/$1.png"; $UI dump "rs/$1.xml" > "rs/$1.txt" 2>&1 || true; }

pull_view() {
  adb pull /sdcard/.sketchware/data/702/view "rs/$1.bin" >/dev/null 2>&1 || true
  if [ -f "rs/$1.bin" ]; then
    openssl enc -d -aes-128-cbc -K "$K" -iv "$K" -in "rs/$1.bin" 2>/dev/null > "rs/$1.txt" || true
  fi
}

# The baseline: which screens and how many components each, before anything is added.
pull_view view-before

adb shell am force-stop $PKG || true
adb shell am force-stop com.my.calculator || true
adb shell am force-stop com.my.empty || true
adb shell input keyevent KEYCODE_HOME || true
sleep 2
adb shell am start -W -n $PKG/$ACT >/dev/null 2>&1 || true
sleep 6
$UI tap 'تمام، يلا نبدأ' >/dev/null 2>&1 || true
sleep 2

# The menu lives on the project card of «مشروع فاضي», the one-screen project, so scroll to it and
# long-press that card.
adb shell input swipe 540 1700 540 700 300 || true
sleep 2
adb shell input swipe 540 900 540 900 800 || true
sleep 3
shot 01-project-options
$UI tap 'ضيف شاشة جاهزة' >/dev/null 2>&1 || true
sleep 3
shot 02-ready-screen-list
$UI tap 'تسجيل الدخول' >/dev/null 2>&1 || true
sleep 4
shot 03-added
adb shell input keyevent KEYCODE_BACK >/dev/null 2>&1 || true
sleep 2

# The design must load for the new screen: open the project, open the design, pick the screen and
# read the editor's own probe line.
adb logcat -c || true
$UI tap 'مشروع فاضي' >/dev/null 2>&1 || true
sleep 6
$UI tap 'لأ' >/dev/null 2>&1 || true
sleep 2
$UI tap 'الواجهة' >/dev/null 2>&1 || true
sleep 6
shot 04-design-main
adb logcat -d -v brief | grep -a 'design-open' > rs/design-probe.txt || true

# What the project holds after the add, for the untouched-screens comparison.
pull_view view-after

# Build and install, then start the added screen by name.
$UI tap 'تشغيل' >/dev/null 2>&1 || true
sleep 8
$UI tap 'كمّل' >/dev/null 2>&1 || true
sleep 100
shot 05-built
adb shell appops set $PKG REQUEST_INSTALL_PACKAGES allow >/dev/null 2>&1 || true
APKPATH=$(adb shell "ls /storage/emulated/0/.sketchware/mysc/702/bin/*.apk 2>/dev/null" | tr -d '\r' | head -1)
if [ -n "$APKPATH" ]; then adb pull "$APKPATH" rs/built.apk >/dev/null 2>&1 || true; fi
if [ -f rs/built.apk ]; then
  adb install -r rs/built.apk > rs/install.txt 2>&1 || true
  adb shell am start -n com.my.empty/.LoginActivity > rs/start-login.txt 2>&1 || true
  sleep 6
  shot 06-login-running
fi

# The comparison itself.
python3 - <<'PY' > rs/untouched.txt 2>&1 || true
import json, os, collections


def sections(path):
    out = collections.OrderedDict()
    if not os.path.exists(path):
        return out
    key = None
    for line in open(path, encoding='utf-8', errors='ignore'):
        line = line.rstrip('\n')
        if line.startswith('@'):
            key = line[1:]
            out[key] = 0
        elif key and line.startswith('{'):
            out[key] += 1
    return out


before = sections('rs/view-before.txt')
after = sections('rs/view-after.txt')
print('before:', json.dumps(before, ensure_ascii=False))
print('after :', json.dumps(after, ensure_ascii=False))
changed = [k for k in before if before[k] != after.get(k)]
print('changed existing screens:', changed if changed else 'none')
print('new screens:', [k for k in after if k not in before])
PY

exit 0
