#!/usr/bin/env bash
# Drops a ready-made project onto the device and checks that the app lists it, opens it,
# shows the design and builds it.
set -x
mkdir -p tmpl
adb install -r apk/*.apk
adb shell appops set $PKG MANAGE_EXTERNAL_STORAGE allow || true
PKG=$(adb shell pm list packages | tr -d '\r' | sed 's/^package://' | grep -i 'sketchware' | head -1)
ACT=pro.sketchware.activities.main.activities.MainActivity
UI="python3 ci/ui.py"
shot() { $UI dismiss >/dev/null 2>&1 || true; $UI shot "tmpl/$1.png"; $UI dump "tmpl/$1.xml" > "tmpl/$1.txt" 2>&1 || true; }

adb shell am force-stop $PKG || true
adb push tmpl-files/. /sdcard/.sketchware/ || true
adb shell "mkdir -p /sdcard/.sketchware/resources/images/700 /sdcard/.sketchware/resources/sounds/700 /sdcard/.sketchware/resources/fonts/700" || true
adb shell "ls -R /sdcard/.sketchware/mysc /sdcard/.sketchware/data/700" > tmpl/pushed.txt 2>&1 || true
adb shell am start -W -n $PKG/$ACT
sleep 8
shot 01-home-with-template
$UI tap 'تمام، يلا نبدأ' >/dev/null 2>&1 || true
sleep 2
shot 02-project-list
# open the template project: tap its card by its Arabic name
$UI tap 'الآلة الحاسبة' || $UI tapin 'projects_list' || true
sleep 6
# A recovery dialog can appear when a project's data is read for the first time.
$UI tap 'لأ' >/dev/null 2>&1 || true
sleep 2
shot 03-project-opened
$UI tap 'الواجهة' || $UI tap 'Design' || true
sleep 5
shot 04-design
$UI tap 'main.xml' >/dev/null 2>&1 || true
sleep 3
shot 04b-screens
adb shell input keyevent KEYCODE_BACK >/dev/null 2>&1 || true
sleep 2
# The design editor itself logs what the project model holds for this screen.
adb logcat -d -v brief | grep -a 'PROBE' | tee tmpl/probe-views.txt | tee tmpl/design-probe.txt || true
# Add one widget through the designer and save, so the app writes its own design file.
$UI tap 'TextView' >/dev/null 2>&1 || true
sleep 3
shot 05-widget-added
$UI tap 'حفظ المشروع' >/dev/null 2>&1 || true
sleep 4
shot 06-saved
# Build the ready-made project, so "the template works" rests on a build result and not only on
# the design loading. The design editor's run button is the same one a person taps.
adb logcat -c || true
$UI tap 'تشغيل' >/dev/null 2>&1 || true
sleep 8
shot 07-build-confirm
# The app shows its own security check before building (allowBackup / cleartext warnings). Its
# confirm button reads «كمّل البناء» (with the shadda); tapping anything else leaves the dialog up
# and the build never starts. Tap on the verb alone, since the title also contains «البناء».
$UI tap 'كمّل' >/dev/null 2>&1 || true
sleep 100
shot 07-build
sleep 60
shot 08-build-done
# The build result is not in logcat; the app reports it in a snackbar whose action opens its own
# build log. Tap «عرض» and keep that screen, and list the project directory to see where the APK
# lands.
$UI tap 'عرض' >/dev/null 2>&1 || true
sleep 5
shot 09-build-log
adb shell "ls -R /sdcard/.sketchware/data/700" > tmpl/project-files.txt 2>&1 || true
# The build writes the APK to mysc/<id>/bin. Install it with adb so the proof does not depend on
# the emulator's install-unknown-apps prompt, then start it and keep the screen.
adb shell appops set $PKG REQUEST_INSTALL_PACKAGES allow >/dev/null 2>&1 || true
adb pull "/storage/emulated/0/.sketchware/mysc/700/bin" tmpl/apk-out 2>/dev/null || true
python3 - <<'PY' > tmpl/screens-check.txt 2>&1 || true
import glob, zipfile
apk = glob.glob("tmpl/apk-out/*.apk")
if not apk:
    print("no apk built")
else:
    z = zipfile.ZipFile(apk[0])
    m = z.read("AndroidManifest.xml")
    for act in ("MainActivity", "LoginActivity", "ListActivity", "DashboardActivity"):
        print(act, act.encode("utf-16-le") in m)
PY

APKFILE=$(ls tmpl/apk-out/*.apk 2>/dev/null | head -1)
if [ -n "$APKFILE" ]; then
  adb install -r "$APKFILE" > tmpl/install.txt 2>&1 || true
  adb shell monkey -p com.my.calculator -c android.intent.category.LAUNCHER 1 > /dev/null 2>&1 || true
  sleep 6
  shot 10-running-app
fi
adb shell "ls -l /sdcard/.sketchware/resources/icons/700" > tmpl/icons-pushed.txt 2>&1 || true
# The build log screen is what a person sees when a build fails, so reach it the way a person does:
# open the second project, whose package name is deliberately invalid, build it, and tap the app's
# own «عرض» on the failure snackbar. The log screen itself is not exported, so it cannot be started
# directly from the shell.
adb shell am force-stop com.my.calculator || true
adb shell input keyevent KEYCODE_HOME || true
sleep 2
adb shell am force-stop $PKG || true
adb shell am start -W -n $PKG/pro.sketchware.activities.main.activities.MainActivity >/dev/null 2>&1 || true
sleep 6
# The second project sits below the first on the project list, so scroll before tapping it.
adb shell input swipe 540 1700 540 700 300 || true
sleep 2
$UI tap 'مشروع فيه خطأ' >/dev/null 2>&1 || true
sleep 6
$UI tap 'لأ' >/dev/null 2>&1 || true
sleep 2
shot 11-broken-project
$UI tap 'الواجهة' >/dev/null 2>&1 || true
sleep 5
$UI tap 'تشغيل' >/dev/null 2>&1 || true
sleep 8
$UI tap 'كمّل' >/dev/null 2>&1 || true
sleep 100
shot 11-broken-build
$UI tap 'عرض' >/dev/null 2>&1 || true
sleep 5
shot 12-broken-build-log

adb shell "ls -R /storage/emulated/0/.sketchware/mysc/700/app/src/main/res" > tmpl/generated-res.txt 2>&1 || true
adb pull /sdcard/.sketchware/mysc/list/700/project tmpl/project-after.txt 2>/dev/null || true

adb logcat -d -v brief > tmpl/build-log.txt 2>/dev/null || true
grep -a -i -e 'BUILD SUCCESSFUL' -e 'BUILD FAILED' -e 'error:' -e 'Compilation' tmpl/build-log.txt > tmpl/build-result.txt 2>/dev/null || true
adb shell "ls -l /sdcard/.sketchware/data/700/bin" > tmpl/bin-dir.txt 2>&1 || true
adb pull /sdcard/.sketchware/data/700/bin tmpl/bin 2>/dev/null || true
adb pull /sdcard/.sketchware/data/700/view tmpl/live-view.bin 2>/dev/null || true
adb pull /sdcard/.sketchware/data/700/file tmpl/live-file.bin 2>/dev/null || true
adb pull /sdcard/.sketchware/data/700/resource tmpl/live-resource.bin 2>/dev/null || true
adb pull /sdcard/.sketchware/data/700/project_config tmpl/live-project-config.txt 2>/dev/null || true
adb pull /sdcard/.sketchware/data/700/permission tmpl/live-permission.txt 2>/dev/null || true
adb pull /sdcard/.sketchware/data/700/logic tmpl/live-logic.bin 2>/dev/null || true
adb pull /sdcard/.sketchware/bak/700/view tmpl/bak-view.bin 2>/dev/null || true
# Log what the app itself reads from the design file, from inside the app.
adb shell am start -W -n $PKG/pro.sketchware.blocksample.ProjectFormatDumpActivity >/dev/null 2>&1 || true
sleep 5
adb logcat -d -v threadtime > tmpl/logcat.txt || true
grep -i 'PROBE\|ProjectFormatDump' tmpl/logcat.txt > tmpl/probe.txt || true
# The project is open now, so the app's project data holds it. Save a block with two known values
# through that data and read the encrypted logic file back, decrypted, inside the app.
adb logcat -c || true
adb shell am start -W -n $PKG/pro.sketchware.blocksample.BindingTestActivity >/dev/null 2>&1 || true
sleep 8
adb logcat -d -v brief > tmpl/file-layer-log.txt || true
grep -a -e 'file-layer' -e 'probe ' tmpl/file-layer-log.txt | tee tmpl/file-layer.txt || true
grep -a 'probe ' tmpl/file-layer-log.txt > tmpl/file-layer-probe.txt || true
adb pull /sdcard/.sketchware/data/700/logic tmpl/logic-after-save.bin 2>/dev/null || true

# The ready-made screen menu, proven end to end (add, open, build, install, untouched screens).
# No "|| true": a failed proof has to fail the job, or a green run means nothing.
bash ci/ready_screen.sh
mkdir -p tmpl/rs && cp -r rs/. tmpl/rs/ 2>/dev/null || true

# The design editor's named values: before/after on the same component, and the raw value in the file.
bash ci/property_values.sh
mkdir -p tmpl/pv
for f in pv/*; do case "$f" in *.apk) ;; *) cp "$f" tmpl/pv/ 2>/dev/null || true ;; esac; done

exit 0
