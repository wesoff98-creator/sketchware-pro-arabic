#!/usr/bin/env bash
set -x
mkdir -p perms
PKG=com.sample.perms
adb install -r permsample-apk/*.apk 2>&1 | tee perms/install.txt
adb shell pm clear $PKG >/dev/null 2>&1
adb logcat -c
adb shell am start -W -n $PKG/.MainActivity
sleep 5
adb logcat -d -v brief | grep 'PERM ' | sed 's/.*PERM /BEFORE /' | sort -u > perms/1-before.txt
adb exec-out screencap -p > perms/1-before.png

# ask the platform to grant each one, the same way a user tap would
for p in CAMERA RECORD_AUDIO ACCESS_FINE_LOCATION ACCESS_COARSE_LOCATION READ_CONTACTS WRITE_CONTACTS \
         READ_SMS SEND_SMS READ_PHONE_STATE CALL_PHONE BLUETOOTH BLUETOOTH_ADMIN BLUETOOTH_CONNECT \
         BLUETOOTH_SCAN POST_NOTIFICATIONS READ_EXTERNAL_STORAGE WRITE_EXTERNAL_STORAGE \
         READ_MEDIA_IMAGES READ_MEDIA_AUDIO READ_MEDIA_VIDEO; do
  OUT=$(adb shell pm grant $PKG android.permission.$p 2>&1 | tr -d '\r')
  if [ -z "$OUT" ]; then echo "$p GRANT_ACCEPTED" >> perms/2-grant.txt; else echo "$p GRANT_REFUSED: $OUT" >> perms/2-grant.txt; fi
done

adb shell am force-stop $PKG
adb logcat -c
adb shell am start -W -n $PKG/.MainActivity
sleep 5
adb logcat -d -v brief | grep 'PERM ' | sed 's/.*PERM /AFTER /' | sort -u > perms/3-after.txt
adb exec-out screencap -p > perms/3-after.png
adb shell dumpsys package $PKG | grep -E 'android.permission.[A-Z_]+: granted' | sort -u > perms/4-dumpsys.txt
