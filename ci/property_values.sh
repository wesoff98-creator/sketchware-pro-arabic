#!/usr/bin/env bash
# Proves the design editor shows named Arabic choices instead of raw values, and that the raw value
# is still what gets written.
#
#   1. the released build (ar-v8) is installed first, so the "before" frame is the app as it is
#      today and not a description of it;
#   2. the build under test is installed, the same component is opened, and its property list is
#      dumped again: the raw words must be gone and the Arabic names must be there;
#   3. one choice is picked by hand («عريض» for the text style), the project is saved, and the
#      design file pulled off the device must hold the raw value (textType 1) with no Arabic in it.
set -x
mkdir -p pv
UI="python3 ci/ui.py"
PKG=pro.sketchware
ACT=pro.sketchware.activities.main.activities.MainActivity
K=$(printf 'sketchwaresecure' | xxd -p)
OLDAPK_URL=https://github.com/wesoff98-creator/sketchware-pro-arabic/releases/download/ar-v8/Sketchware-Pro-7.1.0-arabic-ar-v8.apk
shot() { $UI dismiss >/dev/null 2>&1 || true; $UI shot "pv/$1.png"; $UI dump "pv/$1.xml" > "pv/$1.txt" 2>&1 || true; }
pass() { echo "PASS: $*" | tee -a pv/verdict.txt; }
fail() { echo "FAIL: $*" | tee -a pv/verdict.txt; keep_evidence; exit 1; }
# The APK we downloaded is not evidence and it is 126 MB, so it stays out of the artifact.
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

open_props() {
  # An install prompt from an earlier step can sit over everything; clear it before touching the app.
  adb shell am force-stop com.android.packageinstaller >/dev/null 2>&1 || true
  adb shell input keyevent KEYCODE_BACK >/dev/null 2>&1 || true
  sleep 1
  adb shell appops set $PKG REQUEST_INSTALL_PACKAGES allow >/dev/null 2>&1 || true
  adb shell am force-stop $PKG >/dev/null 2>&1 || true
  sleep 2
  adb shell am start -W -n $PKG/$ACT >/dev/null 2>&1 || true
  sleep 6
  # A build from an earlier proof leaves the app's own "update this app?" dialog queued, and it
  # comes back on top of the app every time the app is started. Cancel it until the app is in front.
  for _ in 1 2 3 4 5; do
    shot "$1-start"
    grep -q 'Sketchware Pro' "pv/$1-start.txt" && break
    $UI tap 'Cancel' >/dev/null 2>&1 || true
    $UI tap 'إلغاء' >/dev/null 2>&1 || true
    sleep 3
  done
  grep -q 'Sketchware Pro' "pv/$1-start.txt" || fail "the app did not come to the front ($1)"
  $UI tap 'تمام، يلا نبدأ' >/dev/null 2>&1 || true
  sleep 2
  $UI tap 'الآلة الحاسبة' >/dev/null 2>&1 || true
  sleep 6
  $UI tap 'لأ' >/dev/null 2>&1 || true
  sleep 2
  $UI tap 'الواجهة' >/dev/null 2>&1 || true
  sleep 5
  $UI tap 'مكون' >/dev/null 2>&1 || true
  sleep 3
  shot "$1-components"
  # The component list gives the widget by name; if that does not open its properties, tap the
  # widget on the canvas instead. Whichever works becomes the frame the proof reads.
  $UI tap 'textview1' >/dev/null 2>&1 || true
  sleep 4
  shot "$1"
  PANEL_TXT="pv/$1.txt"
  if ! grep -q 'العرض' "$PANEL_TXT"; then
    $UI tap '0' >/dev/null 2>&1 || true
    sleep 3
    shot "$1-canvas"
    PANEL_TXT="pv/$1-canvas.txt"
    grep -q 'العرض' "$PANEL_TXT" || fail "the property list of the component did not open ($1)"
  fi
}

# A build in an earlier proof leaves the system's own install prompt sitting on top of everything,
# and every tap lands on it instead of the app. Cancel it before anything else.
dismiss_install_prompt() {
  # Cancel only, and no BACK: BACK on the app itself walks out to the launcher.
  for label in 'Cancel' 'إلغاء'; do
    $UI tap "$label" >/dev/null 2>&1 && sleep 2
  done
}
dismiss_install_prompt

# 1. the app as it is today
if [ ! -f pv/old.apk ]; then
  curl -sL "$OLDAPK_URL" -o pv/old.apk || fail "could not download the released APK"
fi
adb install -r -d pv/old.apk > pv/install-old.txt 2>&1 || fail "the released APK did not install"
pass "the released build installed"
open_props 01-before
BEFORE_TXT=$PANEL_TXT
grep -q 'match_parent' "$BEFORE_TXT" || fail "the before frame does not show the raw value match_parent, so the comparison proves nothing"
pass "before: the property list shows the raw value match_parent"
grep -q 'normal' "$BEFORE_TXT" || fail "the before frame does not show the raw value normal"
pass "before: the property list shows the raw value normal"

# 2. the build under test
adb install -r apk/*.apk > pv/install-new.txt 2>&1 || fail "the build under test did not install"
pass "the build under test installed"
open_props 02-after
AFTER_TXT=$PANEL_TXT
grep -q 'match_parent' "$AFTER_TXT" && fail "the raw value match_parent is still on screen"
pass "after: no raw match_parent on screen"
grep -q 'على قد الشاشة' "$AFTER_TXT" || fail "the Arabic name for match_parent is not on screen"
pass "after: match_parent reads «على قد الشاشة»"
grep -q 'على قد المحتوى' "$AFTER_TXT" || fail "the Arabic name for wrap_content is not on screen"
pass "after: wrap_content reads «على قد المحتوى»"
grep -q 'عادي' "$AFTER_TXT" || fail "the Arabic name for the normal text style is not on screen"
pass "after: the normal text style reads «عادي»"

# 3. pick a choice and check the file keeps the raw value
$UI tap 'نمط النص' >/dev/null 2>&1 || true
sleep 3
shot 03-style-dialog
grep -q 'عريض' pv/03-style-dialog.txt || fail "the text style dialog does not offer «عريض»"
pass "the text style dialog offers Arabic choices"
$UI tap 'عريض' >/dev/null 2>&1 || true
sleep 2
$UI tap 'اختيار' >/dev/null 2>&1 || true
sleep 3
shot 04-picked
$UI tap 'حفظ المشروع' >/dev/null 2>&1 || true
sleep 4
shot 05-saved
adb pull /sdcard/.sketchware/data/700/view pv/view-after.bin >/dev/null 2>&1 || true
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
