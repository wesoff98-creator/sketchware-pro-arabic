#!/usr/bin/env bash
# Proves the "new project from a ready screen" route end to end:
#   1. the projects screen offers «مشروع جديد من شاشة جاهزة» and the dialog lists the three screens,
#   2. picking «تسجيل الدخول» puts a new project in the list,
#   3. that project has exactly one screen, its key is main.xml, and it holds the four login
#      components - the ready screen is the project's own main screen,
#   4. it builds, installs and starts, and the login screen is what is on screen.
# The design file is read from disk after the app is restarted, so nothing in memory can explain it.
# Every check prints PASS or FAIL and the script exits 1 on the first FAIL: a green run cannot lie.
set -x
mkdir -p rs
UI="python3 ci/ui.py"
PKG=$(adb shell pm list packages | tr -d '\r' | sed 's/^package://' | grep -i 'sketchware' | head -1)
ACT=pro.sketchware.activities.main.activities.MainActivity
K=$(printf 'sketchwaresecure' | xxd -p)
shot() { $UI dismiss >/dev/null 2>&1 || true; $UI shot "rs/$1.png"; $UI dump "rs/$1.xml" > "rs/$1.txt" 2>&1 || true; }
pass() { echo "PASS: $*" | tee -a rs/verdict.txt; }
fail() { echo "FAIL: $*" | tee -a rs/verdict.txt; mkdir -p tmpl/rs && cp -r rs/. tmpl/rs/ 2>/dev/null || true; exit 1; }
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
HINTCOUNT=$(grep -c 'ابحث في المشاريع' rs/01-projects.txt || true)
[ "$HINTCOUNT" = "1" ] || fail "the projects header does not hold the search hint exactly once (found $HINTCOUNT)"
pass "the projects header holds the search hint alone, exactly once"
grep -q 'newReadyProject' rs/01-projects.txt && fail "the ready-screen entry is still drawn in the toolbar"
pass "the toolbar carries no ready-screen text over the search hint"
grep -q 'tv_ready_screen' rs/01-projects.txt || fail "the ready-screen row is not on the projects screen"
pass "the ready-screen row sits on the projects screen, under the restore card"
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
adb pull "/sdcard/.sketchware/data/$NEWID/file" rs/new-file.bin >/dev/null 2>&1 || true
if [ -f rs/new-file.bin ]; then
  openssl enc -d -aes-128-cbc -K "$K" -iv "$K" -in rs/new-file.bin 2>/dev/null > rs/new-file.txt || true
fi
python3 ci/ready_check.py > rs/design-check.txt 2>&1 || true
cat rs/design-check.txt
grep -q "screens in the new project: \['main.xml'\]" rs/design-check.txt || fail "the new project's single screen is not main.xml"
pass "the new project's single screen is keyed main.xml"
grep -q "screen count: 1" rs/design-check.txt || fail "the new project has more than one screen"
pass "the new project has exactly one screen and no second one"
grep -q "main component count: 4" rs/design-check.txt || fail "main.xml does not hold the login screen's four components"
pass "main.xml holds the login screen's four components"
grep -q "activity list: \['main'\]" rs/design-check.txt || fail "the project's screen list does not hold exactly main"
pass "the project's screen list holds exactly main"

# 4. build, install and start the app
$UI tap 'مشروع تسجيل الدخول' >/dev/null 2>&1 || true
sleep 6
$UI tap 'لأ' >/dev/null 2>&1 || true
sleep 2
$UI tap 'الواجهة' >/dev/null 2>&1 || true
sleep 5
shot 05-design
grep -q 'main.xml' rs/05-design.txt || fail "the design editor did not open on main.xml"
pass "the design editor opens on the project's main.xml"
grep -q 'دخول' rs/05-design.txt || fail "the design editor does not show the login components on main.xml"
pass "the design editor shows the login components on main.xml"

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
PKGNAME=$(python3 ci/ready_pkg.py 2>/dev/null)
[ -n "$PKGNAME" ] || fail "the project's package name could not be read"
adb shell am force-stop $PKGNAME >/dev/null 2>&1 || true
adb shell am start -W -n "$PKGNAME/.MainActivity" > rs/start-app.txt 2>&1 || true
sleep 8
shot 07-app-running
grep -q 'دخول' rs/07-app-running.txt || fail "$PKGNAME/.MainActivity did not show the login screen"
pass "the built app starts on $PKGNAME/.MainActivity and shows the login screen"

echo "ALL PROOFS PASSED" | tee -a rs/verdict.txt
exit 0
