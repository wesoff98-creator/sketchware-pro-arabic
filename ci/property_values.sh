#!/usr/bin/env bash
# Proves the design editor shows named Arabic choices instead of raw values, and that the raw value
# is still what gets written.
#
#   1. the released build (ar-v8) is installed on a clean app, so the "before" frame is the app as
#      it is today and not a description of it;
#   2. the build under test is installed the same way, the same component is opened, and its
#      property list is dumped again: the raw words must be gone and the Arabic names must be there;
#   3. one choice is picked by hand («عريض» for the text style), the project is saved, and the
#      design file pulled off the device must hold the raw value (textType 1) with no Arabic in it.
#
# Each build is installed after an uninstall, so nothing from the other build and no queued install
# session can sit in the way. The projects live on external storage and survive the uninstall.
set -x
mkdir -p pv
UI="python3 ci/ui.py"
# The released APK is built with applicationId pro.sketchware.ar so it can sit next to a debug
# build; the classes keep their names, so only the package half of the component changes.
PKG=pro.sketchware
OLD_PKG=pro.sketchware.ar
ACT=pro.sketchware.activities.main.activities.MainActivity
K=$(printf 'sketchwaresecure' | xxd -p)
OLDAPK_URL=https://github.com/wesoff98-creator/sketchware-pro-arabic/releases/download/ar-v8/Sketchware-Pro-7.1.0-arabic-ar-v8.apk
shot() { $UI dismiss >/dev/null 2>&1 || true; $UI shot "pv/$1.png"; $UI dump "pv/$1.xml" > "pv/$1.txt" 2>&1 || true; }
pass() { echo "PASS: $*" | tee -a pv/verdict.txt; }
fail() { echo "FAIL: $*" | tee -a pv/verdict.txt; keep_evidence; exit 1; }
# The APK we downloaded is not evidence and it is 126 MB, so it stays out of the artifact.
tap_or_scroll() {
  for _ in 1 2 3 4 5; do
    $UI tap "$1" >/dev/null 2>&1 && return 0
    adb shell input swipe 360 1300 360 700 300 >/dev/null 2>&1 || true
    sleep 2
  done
  return 1
}
keep_evidence() {
  mkdir -p tmpl/pv
  for f in pv/*; do
    case "$f" in
      *.apk) ;;
      *) cp "$f" tmpl/pv/ 2>/dev/null || true ;;
    esac
  done
}

: > pv/verdict.txt

install_clean() {
  local pkg=$1
  adb shell am force-stop "$pkg" >/dev/null 2>&1 || true
  adb uninstall "$pkg" > "pv/uninstall-$2.txt" 2>&1 || true
  sleep 2
  adb install "$3" > "pv/install-$2.txt" 2>&1 || fail "the $2 build did not install"
  adb shell appops set "$pkg" MANAGE_EXTERNAL_STORAGE allow >/dev/null 2>&1 || true
  adb shell appops set "$pkg" REQUEST_INSTALL_PACKAGES allow >/dev/null 2>&1 || true
  pass "the $2 build installed on a clean app"
}

open_props() {
  local pkg=$2
  adb logcat -c >/dev/null 2>&1 || true
  adb shell am start -W -n "$pkg/$ACT" > "pv/$1-start-log.txt" 2>&1 || true
  sleep 8
  adb shell pidof "$pkg" > "pv/$1-pid.txt" 2>&1 || true
  shot "$1-start"
  # On a clean install the first-run guide covers the projects screen, so either the toolbar or
  # the guide proves the app is in front.
  if ! grep -qE 'Sketchware Pro|أهلاً بيك في سكتشوير' "pv/$1-start.txt"; then
    adb logcat -d > "pv/$1-logcat.txt" 2>&1 || true
    adb shell monkey -p "$pkg" -c android.intent.category.LAUNCHER 1 > "pv/$1-monkey.txt" 2>&1 || true
    sleep 8
    shot "$1-start2"
    grep -qE 'Sketchware Pro|أهلاً بيك في سكتشوير' "pv/$1-start2.txt" || fail "the app did not come to the front ($1)"
  fi
  $UI tap 'تمام، يلا نبدأ' >/dev/null 2>&1 || true
  sleep 2
  $UI tap 'الآلة الحاسبة' >/dev/null 2>&1 || true
  sleep 6
  $UI tap 'لأ' >/dev/null 2>&1 || true
  sleep 2
  $UI tap 'الواجهة' >/dev/null 2>&1 || true
  sleep 5
  shot "$1-design"
  # Tapping the widget on the canvas opens a short sheet of quick actions for it; its text is "0"
  # in this project, anchored so it cannot match the project id in the header.
  $UI tap '^0$' >/dev/null 2>&1 || true
  sleep 4
  shot "$1-sheet"
  # «شوف الكل» on that sheet opens the full property list.
  tap_or_scroll 'شوف الكل' || fail "the widget sheet has no «شوف الكل» ($1)"
  sleep 4
  shot "$1"
  # The list is longer than the screen: scroll once and read both frames together, so a value that
  # sits below the fold still counts as shown.
  adb shell input swipe 360 1300 360 800 300 >/dev/null 2>&1 || true
  sleep 2
  shot "$1-scroll"
  cat "pv/$1.txt" "pv/$1-scroll.txt" > "pv/$1-all.txt"
  PANEL_TXT="pv/$1-all.txt"
  if ! grep -q 'العرض' "$PANEL_TXT"; then
    tap_or_scroll 'مكو' >/dev/null 2>&1 || true
    sleep 3
    tap_or_scroll 'textview1' >/dev/null 2>&1 || true
    sleep 4
    shot "$1-list"
    cat "pv/$1.txt" "pv/$1-scroll.txt" "pv/$1-list.txt" > "pv/$1-all.txt"
    PANEL_TXT="pv/$1-all.txt"
  fi
  grep -q 'العرض' "$PANEL_TXT" || fail "the property list of the component did not open ($1)"
}

# 1. the app as it is today
if [ ! -f pv/old.apk ]; then
  curl -sL "$OLDAPK_URL" -o pv/old.apk || fail "could not download the released APK"
fi
install_clean "$OLD_PKG" old pv/old.apk
open_props 01-before "$OLD_PKG"
BEFORE_TXT=$PANEL_TXT
grep -q 'match_parent' "$BEFORE_TXT" || fail "the before frame does not show the raw value match_parent, so the comparison proves nothing"
pass "before: the property list shows the raw value match_parent"
grep -q 'normal' "$BEFORE_TXT" || fail "the before frame does not show the raw value normal"
pass "before: the property list shows the raw value normal"

# 2. the build under test
install_clean "$PKG" new apk/*.apk
open_props 02-after "$PKG"
AFTER_TXT=$PANEL_TXT
grep -q 'match_parent' "$AFTER_TXT" && fail "the raw value match_parent is still on screen"
pass "after: no raw match_parent on screen"
grep -q 'على قد الشاشة' "$AFTER_TXT" || fail "the Arabic name for match_parent is not on screen"
pass "after: match_parent reads «على قد الشاشة»"
grep -q 'على قد المحتوى' "$AFTER_TXT" || fail "the Arabic name for wrap_content is not on screen"
pass "after: wrap_content reads «على قد المحتوى»"
grep -q 'عادي' "$AFTER_TXT" || fail "the Arabic name for the normal text style is not on screen"
pass "after: the normal text style reads «عادي»"
grep -q 'الخط الافتراضي' "$AFTER_TXT" || fail "the font row does not read «الخط الافتراضي»"
pass "after: the empty font reads «الخط الافتراضي» instead of none"

# 3. pick a choice and check the file keeps the raw value
tap_or_scroll 'نمط النص' || fail "the property list has no «نمط النص» row"
sleep 3
shot 03-style-dialog
grep -q 'عريض' pv/03-style-dialog.txt || fail "the text style dialog does not offer «عريض»"
pass "the text style dialog offers Arabic choices"
tap_or_scroll 'عريض' || fail "the text style dialog does not offer «عريض» to tap"
sleep 2
# The dialog's confirm button reads «اختار».
$UI tap 'اختا' >/dev/null 2>&1 || fail "the text style dialog has no confirm button"
sleep 3
shot 04-picked
# The dialog is gone when its title (alertTitle) is gone; «نمط النص» also names a row in the list.
grep -q 'alertTitle' pv/04-picked.txt && fail "the text style dialog did not close after confirming"
# The property list is its own screen; go back to the design editor, then save the project.
$UI tap 'التنقل إلى أعلى' >/dev/null 2>&1 || true
sleep 3
shot 04b-back
$UI tap 'حفظ المشروع' >/dev/null 2>&1 || true
sleep 4
shot 05-saved
adb pull /sdcard/.sketchware/data/700/view pv/view-after.bin >/dev/null 2>&1 || true
# If the editor did not write on save, leaving the project writes it; try that before judging.
if [ -f pv/view-after.bin ]; then
  openssl enc -d -aes-128-cbc -K "$K" -iv "$K" -in pv/view-after.bin 2>/dev/null > pv/view-after.txt || true
fi
if ! grep -q '"textType":1' pv/view-after.txt 2>/dev/null; then
  adb shell input keyevent KEYCODE_BACK >/dev/null 2>&1 || true
  sleep 4
  shot 05b-left
  adb pull /sdcard/.sketchware/data/700/view pv/view-after.bin >/dev/null 2>&1 || true
fi
[ -f pv/view-after.bin ] || fail "the design file could not be pulled after saving"
openssl enc -d -aes-128-cbc -K "$K" -iv "$K" -in pv/view-after.bin 2>/dev/null > pv/view-after.txt || true
[ -s pv/view-after.txt ] || fail "the design file did not decrypt after saving"
grep -q '"textType":1' pv/view-after.txt || fail "the design file does not hold the raw textType 1 after picking «عريض»"
pass "the design file holds the raw value textType 1 after picking «عريض»"
grep -q 'عريض' pv/view-after.txt && fail "an Arabic label leaked into the design file"
pass "no Arabic label leaked into the design file"

keep_evidence
echo "ALL PROOFS PASSED" | tee -a pv/verdict.txt
exit 0
