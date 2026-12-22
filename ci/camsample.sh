#!/usr/bin/env bash
# Installs the generated-style camera sample and drives its permission flow on the emulator.
set -x
mkdir -p cams
PKG=com.sample.camera
ACT=$PKG/.MainActivity
adb install -r camsample-apk/*.apk
adb shell pm clear $PKG >/dev/null 2>&1
adb shell am start -W -n $ACT
sleep 5
adb exec-out screencap -p > cams/10-launch.png
adb shell uiautomator dump /sdcard/c1.xml >/dev/null 2>&1; adb pull /sdcard/c1.xml cams/ui-10-launch.xml 2>/dev/null
adb logcat -d -v threadtime | grep -i 'CamSample\|permission' > cams/log-10-launch.txt
adb shell dumpsys package $PKG | grep -Ei 'granted|CAMERA|STORAGE' | head -30 > cams/11-perms.txt

# tap the "Take picture" button if present
COORD=$(python3 - <<'PY'
import re,sys
try:
    x=open('/downloads/../cams/ui-10-launch.xml').read()
except Exception:
    x=open('cams/ui-10-launch.xml').read()
m=re.search(r'text="Take picture"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"',x)
if m:
    a,b,c,d=map(int,m.groups()); print((a+c)//2,(b+d)//2)
PY
)
if [ -n "$COORD" ]; then adb shell input tap $COORD; sleep 4; fi
adb exec-out screencap -p > cams/12-after-tap.png
adb shell uiautomator dump /sdcard/c2.xml >/dev/null 2>&1; adb pull /sdcard/c2.xml cams/ui-12-after-tap.xml 2>/dev/null

# if a system permission dialog is up, tap the allow button
COORD2=$(python3 - <<'PY'
import re
x=open('cams/ui-12-after-tap.xml').read()
for label in ("While using the app","Only this time","Allow","ALLOW"):
    m=re.search(r'text="%s"[^>]*bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"'%label,x)
    if m:
        a,b,c,d=map(int,m.groups()); print((a+c)//2,(b+d)//2); break
PY
)
if [ -n "$COORD2" ]; then adb shell input tap $COORD2; sleep 4; fi
adb exec-out screencap -p > cams/13-after-allow.png
adb shell uiautomator dump /sdcard/c3.xml >/dev/null 2>&1; adb pull /sdcard/c3.xml cams/ui-13-after-allow.xml 2>/dev/null
adb logcat -d -v threadtime | grep -i 'CamSample\|permission\|Camera\|ActivityTaskManager' > cams/log-13-final.txt
adb shell dumpsys package $PKG | grep -Ei 'granted' | head -30 > cams/14-perms-after.txt
