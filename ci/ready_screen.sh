#!/usr/bin/env bash
# Proves the "new project from a ready screen" route end to end:
#   1. the projects screen offers «مشروع جديد من شاشة جاهزة» and the dialog lists the three screens,
#   2. picking «تسجيل الدخول» puts a new project in the list,
#   3. that project's design file holds main.xml and login.xml, and its main.xml section is the same
#      as a fresh project's,
#   4. it builds, installs and starts the login activity.
# The design file is read from disk after the app is restarted, so nothing in memory can explain it.
set -x
mkdir -p rs
UI="python3 ci/ui.py"
PKG=pro.sketchware
ACT=pro.sketchware.activities.main.activities.MainActivity
K=$(printf 'sketchwaresecure' | xxd -p)
shot() { $UI dismiss >/dev/null 2>&1 || true; $UI shot "rs/$1.png"; $UI dump "rs/$1.xml" > "rs/$1.txt" 2>&1 || true; }

adb shell am force-stop $PKG || true
adb shell am force-stop com.my.calculator || true
adb shell am force-stop com.my.empty || true
adb shell input keyevent KEYCODE_HOME || true
sleep 2
adb shell am start -W -n $PKG/$ACT >/dev/null 2>&1 || true
sleep 6
$UI tap 'تمام، يلا نبدأ' >/dev/null 2>&1 || true
sleep 2

# 1. the menu and the dialog
shot 01-projects
$UI tap 'مشروع جديد من شاشة جاهزة' >/dev/null 2>&1 || true
sleep 3
shot 02-ready-dialog

# 2. pick the login screen
$UI tap 'تسجيل الدخول' >/dev/null 2>&1 || true
sleep 5
shot 03-created

# Restart the app before reading anything, so the files on disk are the only explanation.
adb shell am force-stop $PKG || true
sleep 2
adb shell am start -W -n $PKG/$ACT >/dev/null 2>&1 || true
sleep 6
shot 04-list-after-restart

# 3. find the new project and read its design file from disk
adb shell "ls /sdcard/.sketchware/mysc/list" | tr -d '\r' | sort > rs/project-ids.txt || true
NEWID=$(tail -1 rs/project-ids.txt)
echo "new project id: $NEWID" > rs/new-project.txt
adb pull "/sdcard/.sketchware/data/$NEWID/view" rs/new-view.bin >/dev/null 2>&1 || true
if [ -f rs/new-view.bin ]; then
  openssl enc -d -aes-128-cbc -K "$K" -iv "$K" -in rs/new-view.bin 2>/dev/null > rs/new-view.txt || true
fi
adb pull "/sdcard/.sketchware/mysc/list/$NEWID/project" rs/new-project.bin >/dev/null 2>&1 || true
if [ -f rs/new-project.bin ]; then
  openssl enc -d -aes-128-cbc -K "$K" -iv "$K" -in rs/new-project.bin 2>/dev/null > rs/new-project.txt || true
fi
python3 - <<'PY' > rs/design-check.txt 2>&1 || true
import os


def sections(path):
    out, key = {}, None
    if not os.path.exists(path):
        return out
    for line in open(path, encoding='utf-8', errors='ignore'):
        line = line.rstrip('\n')
        if line.startswith('@'):
            key = line[1:]
            out[key] = []
        elif key and line.strip():
            out[key].append(line)
    return out


new = sections('rs/new-view.txt')
print('screens in the new project:', list(new.keys()))
print('login component count:', len(new.get('login.xml', [])))
print('main component count:', len(new.get('main.xml', [])))
fresh = sections('rs/view-before.txt')
same = new.get('main.xml') == fresh.get('main.xml')
print('main.xml identical to a fresh project main:', same)
PY

# 4. build, install and start the login screen
$UI tap 'مشروع تسجيل الدخول' >/dev/null 2>&1 || true
sleep 6
$UI tap 'لأ' >/dev/null 2>&1 || true
sleep 2
$UI tap 'الواجهة' >/dev/null 2>&1 || true
sleep 5
shot 05-design
adb logcat -c || true
$UI tap 'تشغيل' >/dev/null 2>&1 || true
sleep 8
$UI tap 'كمّل' >/dev/null 2>&1 || true
sleep 100
shot 06-built
adb shell appops set $PKG REQUEST_INSTALL_PACKAGES allow >/dev/null 2>&1 || true
APKPATH=$(adb shell "ls /storage/emulated/0/.sketchware/mysc/$NEWID/bin/*.apk 2>/dev/null" | tr -d '\r' | head -1)
if [ -n "$APKPATH" ]; then adb pull "$APKPATH" rs/built.apk >/dev/null 2>&1 || true; fi
if [ -f rs/built.apk ]; then
  adb install -r rs/built.apk > rs/install.txt 2>&1 || true
  PKGNAME=$(python3 -c "
import json,os
p='rs/new-project.txt'
print(json.load(open(p))['my_sc_pkg_name'] if os.path.exists(p) else 'com.my.app')
" 2>/dev/null)
  adb shell am start -n "$PKGNAME/.LoginActivity" > rs/start-login.txt 2>&1 || true
  sleep 6
  shot 07-login-running
fi

exit 0
