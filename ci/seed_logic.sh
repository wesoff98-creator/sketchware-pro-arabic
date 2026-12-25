#!/usr/bin/env bash
# Puts the camera permission block and the camera call into project 703 through the app itself,
# then shows what the app wrote. The project starts with no logic, so the file this leaves behind
# is the app's own output: the same save path the logic editor takes.
set -u
mkdir -p seed
PKG=pro.sketchware
ACT=pro.sketchware.activities.main.activities.MainActivity
UI="python3 ci/ui.py"
shot() { $UI dismiss >/dev/null 2>&1 || true; $UI shot "seed/$1.png"; $UI dump "seed/$1.xml" > "seed/$1.txt" 2>&1 || true; }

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
shot 02-project-open
# The project is open, so the app holds its data in memory; the seed activity saves through it.
adb logcat -c || true
adb shell am start -W -n $PKG/pro.sketchware.blocksample.LogicSeedActivity >/dev/null 2>&1 || true
sleep 8
adb logcat -d -v brief > seed/logcat.txt 2>&1 || true
grep -a 'SEED' seed/logcat.txt | sed -e 's/.*SEED *: *//' > seed/result.txt || true
cat seed/result.txt
shot 03-after-seed
# The project keeps a second copy under bak/; put the same bytes there so either one the app
# reads on open holds the blocks.
adb shell "mkdir -p /sdcard/.sketchware/bak/703 && cp /sdcard/.sketchware/data/703/logic /sdcard/.sketchware/bak/703/logic" >> seed/files.txt 2>&1 || true
# Stop the app so nothing it still holds in memory can be written over the seeded file.
adb shell am force-stop $PKG || true
sleep 3
adb shell "ls -la /sdcard/.sketchware/data/703" > seed/files.txt 2>&1 || true
adb pull /sdcard/.sketchware/data/703/logic seed/logic.bin >> seed/files.txt 2>&1 || true
if [ -s seed/logic.bin ]; then
  python3 ci/sk_decrypt.py d seed/logic.bin > seed/logic.txt 2>> seed/files.txt || true
  wc -c seed/logic.bin seed/logic.txt >> seed/files.txt
  head -c 2000 seed/logic.txt > seed/logic-head.txt
fi
if grep -a -q "hasCameraPermissionBlock=true" seed/result.txt; then
  echo "PASS  the app saved the permission block into project 703"
else
  echo "FAIL  the app did not save the permission block; see seed/result.txt"
fi
