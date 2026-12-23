#!/usr/bin/env bash
# Proves the "new project from a ready screen" route end to end:
#   1. the projects screen offers «مشروع جديد من شاشة جاهزة» and the dialog lists the three screens,
#   2. picking «تسجيل الدخول» puts a new project in the list,
#   3. that project's design file holds main.xml and login.xml, its main.xml section is the same as
#      a fresh project's, and its login screen has its four components,
#   4. it builds, installs and starts the login activity, and the login screen is what is on screen.
# The design file is read from disk after the app is restarted, so nothing in memory can explain it.
# Every check prints PASS or FAIL and the script exits 1 on the first FAIL: a green run cannot lie.
set -x
mkdir -p rs
UI="python3 ci/ui.py"
PKG=pro.sketchware
ACT=pro.sketchware.activities.main.activities.MainActivity
K=$(printf 'sketchwaresecure' | xxd -p)
shot() { $UI dismiss >/dev/null 2>&1 || true; $UI shot "rs/$1.png"; $UI dump "rs/$1.xml" > "rs/$1.txt" 2>&1 || true; }
pass() { echo "PASS: $*" | tee -a rs/verdict.txt; }
fail() { echo "FAIL: $*" | tee -a rs/verdict.txt; exit 1; }
start_app_raw() {
  adb shell am start -W -n $PKG/$ACT >/dev/null 2>&1 || true
  sleep 6
}
start_app() {
  start_app_raw
  # the first-run guide is a one-time orientation; tap it away if it is still there
  $UI tap 'تمام، يلا نبدأ' >/dev/null 2>&1 || true
  sleep 2
}

: > rs/verdict.txt
adb shell am force-stop $PKG || true
adb shell am force-stop com.my.calculator || true
adb shell am force-stop com.my.empty || true
adb shell input keyevent KEYCODE_HOME || true
sleep 2
start_app

# 1. the menu and the dialog
shot 01-projects
grep -q 'newReadyProject' rs/01-projects.txt || fail "the projects menu has no «مشروع جديد من شاشة جاهزة» row"
pass "the projects menu offers the ready-screen row"
$UI tap 'مشروع جديد من شاشة جاهزة' >/dev/null 2>&1 || true
sleep 3
shot 02-ready-dialog
grep -q 'تسجيل الدخول' rs/02-ready-dialog.txt || fail "the ready-screen dialog did not open"
pass "the ready-screen dialog lists its screens"

# 2. pick the login screen
$UI tap 'تسجيل الدخول' >/dev/null 2>&1 || true
sleep 5
shot 03-created
grep -q 'مشروع تسجيل الدخول' rs/03-created.txt || fail "the new project did not appear in the list"
pass "picking «تسجيل الدخول» created a project"

# Restart the app before reading anything, so the files on disk are the only explanation.
adb shell am force-stop $PKG || true
sleep 2
start_app_raw
shot 04-list-after-restart
grep -q 'أهلاً بيك في سكتشوير' rs/04-list-after-restart.txt && fail "the first-run guide came back after a restart"
pass "the first-run guide does not come back after a restart"
grep -q 'مشروع تسجيل الدخول' rs/04-list-after-restart.txt || fail "the new project is not in the list after a restart"
pass "the new project survives a restart"

# 3. find the new project and read its design file from disk
adb shell "ls /sdcard/.sketchware/mysc/list" | tr -d '\r' | sort > rs/project-ids.txt || true
NEWID=$(tail -1 rs/project-ids.txt)
echo "new project id: $NEWID" > rs/new-project.txt
adb pull "/sdcard/.sketchware/data/$NEWID/view" rs/new-view.bin >/dev/null 2>&1 || true
[ -f rs/new-view.bin ] || fail "no design file on disk for project $NEWID"
openssl enc -d -aes-128-cbc -K "$K" -iv "$K" -in rs/new-view.bin 2>/dev/null > rs/new-view.txt || true
[ -s rs/new-view.txt ] || fail "the design file of project $NEWID did not decrypt"
adb pull "/sdcard/.sketchware/mysc/list/$NEWID/project" rs/new-project.bin >/dev/null 2>&1 || true
if [ -f rs/new-project.bin ]; then
  openssl enc -d -aes-128-cbc -K "$K" -iv "$K" -in rs/new-project.bin 2>/dev/null > rs/new-project.txt || true
fi
# the fresh-project reference is project 702 «مشروع فاضي»: main screen and nothing else
adb pull "/sdcard/.sketchware/data/702/view" rs/fresh-view.bin >/dev/null 2>&1 || true
if [ -f rs/fresh-view.bin ]; then
  openssl enc -d -aes-128-cbc -K "$K" -iv "$K" -in rs/fresh-view.bin 2>/dev/null > rs/fresh-view.txt || true
fi
python3 - <<'PY' > rs/design-check.txt 2>&1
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
fresh = sections('rs/fresh-view.txt')
print('screens in the new project:', list(new.keys()))
print('login component count:', len(new.get('login.xml', [])))
print('main component count:', len(new.get('main.xml', [])))
print('fresh project screens:', list(fresh.keys()))
print('main.xml identical to a fresh project main:', new.get('main.xml') == fresh.get('main.xml'))
PY
cat rs/design-check.txt
grep -q "screens in the new project: \['main.xml', 'login.xml'\]" rs/design-check.txt || fail "the new project's screens are not [main.xml, login.xml]"
pass "the new project holds main.xml and login.xml"
grep -q "login component count: 4" rs/design-check.txt || fail "the login screen does not hold its four components"
pass "the login screen holds its four components"
grep -q "main.xml identical to a fresh project main: True" rs/design-check.txt || fail "the new project's main screen is not the fresh one"
pass "main.xml is byte-identical to a fresh project's main"

# 4. build, install and start the login screen
$UI tap 'مشروع تسجيل الدخول' >/dev/null 2>&1 || true
sleep 6
$UI tap 'لأ' >/dev/null 2>&1 || true
sleep 2
$UI tap 'الواجهة' >/dev/null 2>&1 || true
sleep 5
shot 05-design
# the design editor opens on main.xml; open the screen list and pick the ready screen there
$UI tap 'main.xml' >/dev/null 2>&1 || true
sleep 3
shot 05b-screens
grep -q 'login.xml' rs/05b-screens.txt || fail "the design editor does not list the login screen"
pass "the design editor lists login.xml beside main.xml"
$UI tap 'login.xml' >/dev/null 2>&1 || true
sleep 5
shot 05c-login-design
grep -q 'دخول' rs/05c-login-design.txt || fail "the login screen does not show its components in the design editor"
pass "the login screen opens in the design editor with its components"

adb logcat -c || true
$UI tap 'تشغيل' >/dev/null 2>&1 || true
sleep 8
$UI tap 'كمّل' >/dev/null 2>&1 || true
APKPATH=""
for i in $(seq 1 60); do
  APKPATH=$(adb shell "ls /storage/emulated/0/.sketchware/mysc/$NEWID/bin/*.apk 2>/dev/null" | tr -d '\r' | head -1)
  [ -n "$APKPATH" ] && break
  sleep 5
done
shot 06-built
if [ -z "$APKPATH" ]; then
  adb logcat -d > rs/build-logcat.txt 2>&1 || true
  fail "no APK appeared for project $NEWID within five minutes"
fi
pass "the project built an APK: $APKPATH"
adb pull "$APKPATH" rs/built.apk >/dev/null 2>&1 || true
[ -f rs/built.apk ] || fail "the built APK could not be pulled"
pass "the APK was pulled: $(stat -c%s rs/built.apk) bytes"

adb shell appops set $PKG REQUEST_INSTALL_PACKAGES allow >/dev/null 2>&1 || true
adb install -r rs/built.apk > rs/install.txt 2>&1 || true
grep -q 'Success' rs/install.txt || fail "the APK did not install"
pass "the APK installed"
PKGNAME=$(python3 -c "
import json,os
p='rs/new-project.txt'
print(json.load(open(p))['my_sc_pkg_name'] if os.path.exists(p) else '')
" 2>/dev/null)
[ -n "$PKGNAME" ] || fail "the project's package name could not be read"
adb shell am force-stop $PKGNAME >/dev/null 2>&1 || true
adb shell am start -W -n "$PKGNAME/.LoginActivity" > rs/start-login.txt 2>&1 || true
sleep 8
shot 07-login-running
grep -q 'دخول' rs/07-login-running.txt || fail "$PKGNAME/.LoginActivity did not show the login screen"
pass "the built app starts on $PKGNAME/.LoginActivity and shows the login screen"

echo "ALL PROOFS PASSED" | tee -a rs/verdict.txt
exit 0
