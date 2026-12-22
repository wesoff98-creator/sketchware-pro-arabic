#!/usr/bin/env bash
# Screenshots one Arabic block view rendered inside an LTR container and inside an RTL one.
# The activity is debug-only, in the app module, so it can build a real block view.
set -x
mkdir -p blocks
adb install -r blocksample-apk/app-debug.apk
# The app's language is applied on its own first run, which this debug activity bypasses, so pin the
# per-app locale to Arabic here. Without it the block words come out in the English fallback strings.
adb shell cmd locale set-app-locales pro.sketchware --locales ar || true
adb shell am force-stop pro.sketchware
adb logcat -c || true
adb shell am start -W -n pro.sketchware/pro.sketchware.blocksample.BlockSampleActivity
sleep 8
# The launcher ANRs on a software-rendered emulator and its dialog covers the app.
adb shell uiautomator dump /sdcard/a.xml >/dev/null 2>&1 || true
adb pull /sdcard/a.xml /tmp/a.xml >/dev/null 2>&1 || true
if grep -q "isn.t responding" /tmp/a.xml 2>/dev/null; then
  if C=$(python3 ci/tap.py /tmp/a.xml "Close app"); then
    adb shell input tap $C
    sleep 3
  fi
fi
adb shell am start -W -n pro.sketchware/pro.sketchware.blocksample.BlockSampleActivity
sleep 6
adb exec-out screencap -p > blocks/01-block-rtl-vs-ltr.png
# The pilot screen lists every pilot block twice (before and after), so scroll to see the rest.
adb shell input swipe 540 1900 540 500 400 || true
sleep 2
adb shell input swipe 540 1900 540 500 400 || true
sleep 2
adb exec-out screencap -p > blocks/01b-block-pilot-lower.png
adb shell uiautomator dump /sdcard/b.xml >/dev/null 2>&1 || true
adb pull /sdcard/b.xml blocks/01-block.xml >/dev/null 2>&1 || true
adb logcat -d -v threadtime > blocks/01-logcat-full.txt || true
grep -i -E 'AndroidRuntime|FATAL' blocks/01-logcat-full.txt > blocks/01-log.txt || true
adb shell dumpsys window | grep mCurrentFocus > blocks/01-focus.txt || true

# The compile log screen with a sample failing build, to see the Arabic explanation on the real UI.
adb shell appops set pro.sketchware MANAGE_EXTERNAL_STORAGE allow || true
adb shell am force-stop pro.sketchware
adb shell am start -W -n pro.sketchware/pro.sketchware.blocksample.CompileLogSampleActivity
sleep 6
adb shell uiautomator dump /sdcard/c.xml >/dev/null 2>&1 || true
adb pull /sdcard/c.xml /tmp/c.xml >/dev/null 2>&1 || true
if grep -q "isn.t responding" /tmp/c.xml 2>/dev/null; then
  if C=$(python3 ci/tap.py /tmp/c.xml "Close app"); then adb shell input tap $C; sleep 3; fi
fi
adb logcat -d -v threadtime > blocks/02-logcat.txt || true
grep -i -A 20 'FATAL EXCEPTION' blocks/02-logcat.txt | tail -40 > blocks/02-crash.txt || true
adb exec-out screencap -p > blocks/02-compile-log.png
adb shell uiautomator dump /sdcard/d.xml >/dev/null 2>&1 || true
adb pull /sdcard/d.xml blocks/02-compile-log.xml >/dev/null 2>&1 || true

# Parameter binding: the display-order spec must not swap which value each field saves.
adb shell am force-stop pro.sketchware || true
adb logcat -c || true
adb shell am start -W -n pro.sketchware/pro.sketchware.blocksample.BindingTestActivity >/dev/null 2>&1 || true
sleep 8
adb logcat -d -v brief > blocks/03-binding-log.txt || true
grep -a 'BINDING' blocks/03-binding-log.txt > blocks/03-binding.txt || true
cat blocks/03-binding.txt
# The spec-order map the repo keeps as documentation.
adb pull /sdcard/Android/data/pro.sketchware/files/spec-order.json blocks/spec-order.json 2>/dev/null || true
wc -c blocks/spec-order.json 2>/dev/null || true
grep -aq 'RESULT PASS' blocks/03-binding.txt || { echo "BINDING CHECK FAILED"; exit 1; }

exit 0

# Create a project through the UI, then dump its decrypted on-disk format.
adb shell appops set pro.sketchware MANAGE_EXTERNAL_STORAGE allow || true
adb shell am force-stop pro.sketchware
adb shell am start -W -n pro.sketchware/pro.sketchware.activities.main.activities.MainActivity
sleep 8
python3 ci/ui.py dismiss >/dev/null 2>&1 || true
python3 ci/ui.py tap 'create_new_project' >/dev/null 2>&1 || true
sleep 4
python3 ci/ui.py tap 'et_app_name' >/dev/null 2>&1 || true
sleep 1
python3 ci/ui.py type 'TemplateProbe' >/dev/null 2>&1 || true
python3 ci/ui.py key 4 >/dev/null 2>&1 || true
sleep 2
python3 ci/ui.py tap 'ok_button' >/dev/null 2>&1 || true
sleep 15
adb shell am start -W -n pro.sketchware/pro.sketchware.blocksample.ProjectFormatDumpActivity
sleep 6
adb logcat -d -v threadtime > blocks/03-logcat.txt || true
grep -i ProjectFormatDump blocks/03-logcat.txt > blocks/03-format.txt || true
adb shell "tar -czf /sdcard/formatdump.tgz -C /sdcard/.sketchware formatdump" 2>/dev/null || true
adb pull /sdcard/formatdump.tgz blocks/formatdump.tgz 2>/dev/null || true
exit 0
