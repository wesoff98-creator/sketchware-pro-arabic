#!/usr/bin/env bash
# Watches what an app built by Sketchware does when the permission it asked for is denied.
#
# The project dropped by ci/make_calculator_template.py as 703 carries the permission block and a
# call that opens the camera. This script opens it, builds it with the app's own compiler, installs
# the result, starts it, answers the permission dialog with «deny» twice, and keeps the logcat slice
# and a frame. A crash is a FATAL EXCEPTION line for the generated package; that line is the finding.
set -u
mkdir -p permcrash
UI="python3 ci/ui.py"
PKG=pro.sketchware
ACT=pro.sketchware.activities.main.activities.MainActivity
GEN=com.my.permsample
shot() { $UI dismiss >/dev/null 2>&1 || true; $UI shot "permcrash/$1.png"; $UI dump "permcrash/$1.xml" > "permcrash/$1.txt" 2>&1 || true; }

adb shell settings put global window_animation_scale 0 || true
adb shell settings put global transition_animation_scale 0 || true
adb shell settings put global animator_duration_scale 0 || true
adb install -r apk/*.apk
adb shell appops set $PKG MANAGE_EXTERNAL_STORAGE allow || true
adb shell am force-stop $PKG || true
# The project files are pushed once, by ci/tap_block.sh, which then adds the block in the app.
# Pushing again here would wipe the logic the app wrote.
adb shell am start -W -n $PKG/$ACT
sleep 8
shot 01-home
$UI tap 'تمام، يلا نبدأ' >/dev/null 2>&1 || true
sleep 2

# Open the permission project by its Arabic name.
$UI tap 'مشروع صلاحية' || $UI tapin 'projects_list' || true
sleep 6
$UI tap 'لأ' >/dev/null 2>&1 || true
sleep 2
shot 02-project-opened
# What the app is holding for this project when it is opened fresh: the logic file it reads must
# still be the one the seed wrote, or the build would compile a project with no blocks.
adb logcat -c || true
adb shell am start -W -n $PKG/pro.sketchware.blocksample.LogicProbeActivity >/dev/null 2>&1 || true
sleep 5
adb logcat -d -v brief > permcrash/probe-logcat.txt 2>&1 || true
grep -a 'LOGICPROBE' permcrash/probe-logcat.txt | sed -e 's/.*LOGICPROBE *: *//' > permcrash/probe.txt || true
cat permcrash/probe.txt
# The probe activity finishes back into the design editor, so the build button is still one tap away.
adb pull /sdcard/.sketchware/data/703/logic permcrash/logic-at-build.bin >> permcrash/build-files.txt 2>&1 || true
python3 ci/sk_decrypt.py d permcrash/logic-at-build.bin > permcrash/logic-at-build.txt 2>> permcrash/build-files.txt || true
grep -a -c "addPermission" permcrash/logic-at-build.txt >> permcrash/build-files.txt 2>&1 || true
cat permcrash/logic-at-build.txt || true

# Build it the way a person does: the design editor's run button.
adb logcat -c || true
$UI tap 'تشغيل' >/dev/null 2>&1 || true
sleep 8
shot 03-build-confirm
$UI tap 'كمّل' >/dev/null 2>&1 || true
# The build takes a couple of minutes on the emulator; poll for the APK instead of guessing.
for i in $(seq 1 18); do
  sleep 20
  if adb shell "ls /sdcard/.sketchware/mysc/703/bin/*.apk" 2>/dev/null | grep -q apk; then
    echo "build produced an apk after $((i * 20))s"
    break
  fi
done
shot 04-build-done
# The app writes its own compile log; it says why a build produced nothing.
adb pull /sdcard/.sketchware/data/703/compile_log permcrash/compile-log.txt >/dev/null 2>&1 || true
if [ -s permcrash/compile-log.txt ]; then
  echo "--- the app's own compile log"
  tail -40 permcrash/compile-log.txt
fi
adb shell "ls -R /sdcard/.sketchware/mysc/703/bin" >> permcrash/build-files.txt 2>&1 || true
adb shell "ls -R /sdcard/.sketchware/mysc/703" > permcrash/build-files.txt 2>&1 || true
adb pull "/storage/emulated/0/.sketchware/mysc/703/bin" permcrash/apk-out 2>/dev/null || true

APKFILE=$(ls permcrash/apk-out/*.apk 2>/dev/null | head -1)
if [ -z "$APKFILE" ]; then
  echo "FAIL  the project did not build, so nothing could be run"
  adb logcat -d -v brief > permcrash/logcat.txt 2>&1 || true
# The crash buffer keeps the FATAL line even after the app is gone.
adb logcat -d -b crash -v brief > permcrash/crash-buffer.txt 2>&1 || true
grep -a -A 20 "FATAL EXCEPTION" permcrash/crash-buffer.txt | head -30 || true
  grep -a -i -e 'BUILD FAILED' -e 'error:' permcrash/logcat.txt | head -20
  exit 1
fi
echo "PASS  the project built: $APKFILE"

adb install -r "$APKFILE" > permcrash/install.txt 2>&1 || true
# Answer the permission the way a person who already refused twice would: the system then hands
# the app its answer without showing the dialog again, so the callback runs on a refusal.
# The permission controller on this image shows its dialog and closes it without delivering an
# answer. A refusal is therefore set the way the platform sets one, and the app is started twice:
# the first launch is what the person sees, the second is the state after they have refused.
adb shell pm revoke --user 0 $GEN android.permission.READ_CONTACTS >> permcrash/install.txt 2>&1 || true
adb shell pm set-permission-flags --user 0 $GEN android.permission.READ_CONTACTS user-set user-fixed >> permcrash/install.txt 2>&1 || true
# The generated source the app's own compiler produced for this project, kept as evidence.
adb pull /sdcard/.sketchware/mysc/703/app/src/main/java/com/my/permsample/MainActivity.java permcrash/MainActivity.java >/dev/null 2>&1 || true
if [ -s permcrash/MainActivity.java ]; then
  echo "--- the generated MainActivity.java, from the app's own compiler"
  grep -n -e Permission -e permission -e Camera -e initializeLogic permcrash/MainActivity.java
fi
echo "--- the permission state the system holds for this app" >> permcrash/install.txt
adb shell "dumpsys package $GEN" 2>/dev/null | grep -A 6 "runtime permissions" >> permcrash/install.txt || true
# The permission controller caches what it knows about installed packages; it answered «package not
# found» for an app that had just been installed, and closed the dialog without an answer. Restart
# it before the app asks.
adb shell am force-stop com.google.android.permissioncontroller || true
sleep 2
adb logcat -c || true
# Launch it the way a person does, from its launcher icon, and then a second time: the second
# launch is the state after a refusal.
adb shell monkey -p $GEN -c android.intent.category.LAUNCHER 1 > permcrash/start.txt 2>&1 || true
sleep 4
adb logcat -d -v brief > permcrash/logcat-launch1.txt 2>&1 || true
adb shell am force-stop $GEN || true
sleep 2
adb logcat -c || true
adb shell monkey -p $GEN -c android.intent.category.LAUNCHER 1 >> permcrash/start.txt 2>&1 || true
sleep 3
shot 05-permission-dialog
echo "focus: $(adb shell dumpsys window 2>/dev/null | grep -m1 mCurrentFocus)" >> permcrash/start.txt
# The dialog is the system's own screen; answer it by its button id, never by text.
for _ in 1 2; do
  $UI taprid 'permission_deny_and_dont_ask_again_button' >/dev/null 2>&1 \
    || $UI taprid 'permission_deny_button' >/dev/null 2>&1 \
    || $UI taprid 'android:id/button2' >/dev/null 2>&1 || true
  sleep 3
done
sleep 5
shot 06-after-deny
adb logcat -d -v brief > permcrash/logcat.txt 2>&1 || true
adb shell dumpsys activity processes > permcrash/processes.txt 2>&1 || true

FATAL=$(grep -a -c "FATAL EXCEPTION" permcrash/logcat.txt || true)
if [ "${FATAL:-0}" -gt 0 ]; then
  echo "OBSERVED  the generated app crashed after the refusal:"
  grep -a -A 12 "FATAL EXCEPTION" permcrash/logcat.txt | head -20 | tee permcrash/fatal.txt
  exit 0
fi
echo "OBSERVED  the generated app survived the refusal"
grep -a -e "PERM" -e "$GEN" permcrash/logcat.txt | tail -20 | tee permcrash/survived.txt
exit 0
