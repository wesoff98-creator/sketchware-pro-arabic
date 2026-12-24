#!/usr/bin/env bash
# Proves «مكتبة البلوكات» on a real device: it opens from the logic editor's own menu without
# leaving the editor, its category list holds the two finished categories, every block in them
# reads Arabic with an Arabic explanation, and the editor still works afterwards.
#
# PASS or FAIL per line, and the job fails when anything failed. The shots and dumps are
# uploaded either way, so a red run still shows where it stopped.
set -u
mkdir -p shots
UI="python3 ci/ui.py"
CHECK="python3 ci/library_check.py"
FAILED=0

pass() { echo "PASS  $*"; }
fail() { echo "FAIL  $*"; FAILED=$((FAILED + 1)); }
shot() { $UI dismiss >/dev/null 2>&1 || true; $UI shot "shots/$1.png"; $UI dump "shots/$1.xml" > "shots/$1.txt" 2>&1 || true; }

adb shell settings put global window_animation_scale 0 || true
adb shell settings put global transition_animation_scale 0 || true
adb shell settings put global animator_duration_scale 0 || true

adb install -r apk/*.apk
# The APK under test may be the release build retargeted to its own package, so read the package
# from the device instead of assuming one.
PKG=$(adb shell pm list packages | tr -d '\r' | sed 's/^package://' | grep -i 'sketchware' | head -1)
echo "package under test: $PKG"
ACT=$(adb shell cmd package resolve-activity --brief "$PKG" | tr -d '\r' | tail -1)
echo "activity under test: $ACT"
adb shell appops set $PKG MANAGE_EXTERNAL_STORAGE allow || true
adb shell am force-stop $PKG
# resolve-activity already answers "package/activity", so it is used as it comes.
adb shell am start -W -n "$ACT"
sleep 8
shot 01-home
if grep -q "$PKG" shots/01-home.txt 2>/dev/null; then
  pass "the app under test ($PKG) is on screen"
else
  fail "the app under test ($PKG) did not come to the screen, so nothing below can be checked"
  adb logcat -d -v threadtime > shots/logcat.txt || true
  echo "RESULT FAIL: the app never started"
  exit 1
fi
$UI tap 'تمام، يلا نبدأ|Got it, let us start' || true
sleep 2

# A throw-away project, so the editor is the real editor and not a sample.
$UI tap 'create_new_project' || $UI tap 'مشروع جديد|New project' || true
sleep 4
$UI tap 'et_app_name' || true
sleep 1
$UI type 'ArabicLibrary'
$UI key 4
sleep 2
$UI tap 'ok_button' || $UI tap 'إنشاء|Create' || true
sleep 15
shot 02-project-opened

$UI tap 'حدث|property_group_event' || true
sleep 3
$UI tap 'onCreate' || $UI tapin 'event_list' || true
sleep 6
shot 03-logic-editor

# The editor dumps every block's built text as soon as it opens; that is the name check.
sleep 5
adb pull /sdcard/.sketchware/ci-block-specs.txt shots/specs.txt >/dev/null 2>&1 || true
if [ -s shots/specs.txt ]; then
  pass "the app dumped the text of every block ($(wc -l < shots/specs.txt) lines)"
else
  fail "the app dumped no block text, so no block name can be checked"
fi

# The palette covers the editor, so close it before reaching for the menu.
$UI tap 'fab_toggle_palette' >/dev/null 2>&1 || true
sleep 2
shot 04-editor-before-menu

# 1. The library opens from the editor's overflow menu, and the editor is still underneath.
if $UI taprid 'overflow' >/dev/null 2>&1 || $UI tap 'More options|المزيد من الخيارات|المزيد' >/dev/null 2>&1; then
  sleep 2
  shot 05-overflow
  if $UI tap 'مكتبة البلوكات|Block library' >/dev/null 2>&1; then
    sleep 3
    shot 06-library
    if grep -q 'مكتبة البلوكات' shots/06-library.txt 2>/dev/null; then
      pass "the library opens from the editor menu, titled «مكتبة البلوكات»"
    else
      fail "the library dialog did not open with its title on screen"
    fi
    if grep -q 'المنطق (24)' shots/06-library.txt && grep -q 'التخزين (33)' shots/06-library.txt; then
      pass "the category list names المنطق (24) and التخزين (33)"
    else
      fail "the category list does not name both finished categories"
    fi
    # Every category carries its count, so a smaller number reads as progress, not as a gap.
    $CHECK categories shots/06-library.xml app/src/main/assets/block_library_categories.json || FAILED=$((FAILED + 1))
  else
    fail "the overflow menu has no «مكتبة البلوكات» item"
  fi
else
  fail "the editor's overflow menu could not be opened"
fi

# 2. المنطق: 24 rows, then the first block's explanation.
open_library() {
  $UI taprid 'overflow' >/dev/null 2>&1 || $UI tap 'More options|المزيد من الخيارات|المزيد' >/dev/null 2>&1
  sleep 2
  $UI tap 'مكتبة البلوكات|Block library' >/dev/null 2>&1
  sleep 3
}

category() {  # $1 = category label, $2 = shot prefix
  open_library
  if $UI tap "$1" >/dev/null 2>&1; then
    sleep 3
    shot "$2"
    return 0
  fi
  fail "the category «$1» could not be opened from the library"
  return 1
}

if category 'المنطق' 07-logic-list; then
  $CHECK list shots/07-logic-list.xml -1 "المنطق" || FAILED=$((FAILED + 1))
  # Row 0 is the dialog title, so row 1 is the first block.
  if $UI taprow shots/07-logic-list.xml 1 >/dev/null 2>&1; then
    sleep 3
    shot 08-logic-block
    $CHECK dialog shots/08-logic-block.xml "المنطق first block" || FAILED=$((FAILED + 1))
  else
    fail "no block row could be tapped in المنطق"
  fi
  adb shell input keyevent KEYCODE_BACK || true
  sleep 2
fi

# 3. التخزين: 33 rows, then two block explanations, the first and a later one.
if category 'التخزين' 09-storage-list; then
  $CHECK list shots/09-storage-list.xml -1 "التخزين" || FAILED=$((FAILED + 1))
  if $UI taprow shots/09-storage-list.xml 1 >/dev/null 2>&1; then
    sleep 3
    shot 10-storage-block
    $CHECK dialog shots/10-storage-block.xml "التخزين first block" || FAILED=$((FAILED + 1))
  else
    fail "no block row could be tapped in التخزين"
  fi
  adb shell input keyevent KEYCODE_BACK || true
  sleep 2
  if category 'التخزين' 11-storage-list-again; then
    if $UI taprow shots/11-storage-list-again.xml 12 >/dev/null 2>&1; then
      sleep 3
      shot 12-storage-block-later
      $CHECK dialog shots/12-storage-block-later.xml "التخزين later block" || FAILED=$((FAILED + 1))
    else
      fail "a later block row could not be tapped in التخزين"
    fi
    adb shell input keyevent KEYCODE_BACK || true
    sleep 2
  fi
fi

# 4. الواجهة: the big one. Its list opens and its rows read Arabic, and one block explains itself.
if category 'الواجهة' 13-ui-list; then
  $CHECK list shots/13-ui-list.xml -1 "الواجهة" || FAILED=$((FAILED + 1))
  if $UI taprow shots/13-ui-list.xml 1 >/dev/null 2>&1; then
    sleep 3
    shot 14-ui-block
    $CHECK dialog shots/14-ui-block.xml "الواجهة first block" || FAILED=$((FAILED + 1))
  else
    fail "no block row could be tapped in الواجهة"
  fi
  adb shell input keyevent KEYCODE_BACK || true
  sleep 2
fi

# 5. The names the app draws for every block in every category, from its own dump.
if [ -s shots/specs.txt ]; then
  $CHECK specs shots/specs.txt app/src/main/assets/block_library_categories.json || FAILED=$((FAILED + 1))
fi

# 6. Nothing was blocked: the editor is still there and still usable after using the library.
shot 15-editor-after
if grep -q 'onCreate\|منطق\|المنطق' shots/15-editor-after.txt 2>/dev/null; then
  pass "the editor is still open after using the library"
else
  fail "the editor is not on screen after using the library"
fi

adb logcat -d -v threadtime > shots/logcat.txt || true
if [ "$FAILED" -eq 0 ]; then
  echo "RESULT PASS: the library opens, both categories are complete, and every block reads Arabic"
  exit 0
fi
echo "RESULT FAIL: $FAILED checks failed"
exit 1
