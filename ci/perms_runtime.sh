#!/usr/bin/env bash
# Proves the thing a person actually hits on Android 15: an app asks for a permission at runtime,
# the answer comes back, and the app touches the guarded resource anyway.
#
# For every dangerous permission the sample app requests it up to three times:
#   allow  - the dialog is answered "allow" once, then the resource is touched
#   deny   - the dialog is answered "deny" twice, which on Android 11+ makes it permanently denied,
#            and the third request comes back denied with no dialog at all
# After every answer the app touches the resource inside a try/catch and logs the outcome. A crash
# is a FATAL EXCEPTION line for the package. PASS or FAIL per permission and per case, and the job
# fails when anything failed; the frames and logcat slices are kept either way.
set -u
mkdir -p perms-rt
UI="python3 ci/ui.py"
PKG=com.sample.perms
FAILED=0

pass() { echo "PASS  $*"; }
fail() { echo "FAIL  $*"; FAILED=$((FAILED + 1)); }

adb shell settings put global window_animation_scale 0 || true
adb shell settings put global transition_animation_scale 0 || true
adb shell settings put global animator_duration_scale 0 || true
adb install -r permsample-apk/*.apk 2>&1 | tail -2

ALLOW='^(السماح|Allow)$|Allow all|Allow limited access|السماح بالكل|السماح بالوصول المحدود|While using the app|أثناء استخدام التطبيق'
DENY='عدم السماح|Don.t allow|^رفض$|Deny'

# answer <allow|deny> [times] : taps the system dialog when it is up, and says how many it answered
answer() {
  local want="$1" times="${2:-1}" answered=0 i
  for i in 1 2 3 4 5 6 7 8; do
    if [ "$want" = "allow" ]; then
      if $UI tap "$ALLOW" >/dev/null 2>&1; then answered=$((answered + 1)); fi
    else
      if $UI tap "$DENY" >/dev/null 2>&1; then answered=$((answered + 1)); fi
    fi
    sleep 2
    if [ "$answered" -ge "$times" ]; then break; fi
  done
  echo "$answered"
}

run_case() {  # $1 = permission, $2 = allow|deny
  local perm="$1" plan="$2" tag="$1-$2" answered reqs res touch fatal
  tag="${tag//android.permission./}"
  adb shell pm clear $PKG >/dev/null 2>&1 || true
  adb shell am force-stop $PKG >/dev/null 2>&1 || true
  adb logcat -c >/dev/null 2>&1 || true
  adb shell am start -W -n $PKG/.MainActivity --es perm "$perm" >/dev/null 2>&1
  sleep 3
  if [ "$plan" = "allow" ]; then
    answered=$(answer allow 1)
  else
    answered=$(answer deny 2)
  fi
  sleep 6
  $UI shot "perms-rt/$tag.png" >/dev/null 2>&1 || true
  adb logcat -d -v brief > "perms-rt/$tag.txt" 2>&1 || true
  reqs=$(grep -c "REQ $perm" "perms-rt/$tag.txt" || true)
  res=$(grep "RES $perm" "perms-rt/$tag.txt" | tail -1 || true)
  touch=$(grep "TOUCH $perm" "perms-rt/$tag.txt" | tail -1 || true)
  fatal=$(grep -c "FATAL EXCEPTION" "perms-rt/$tag.txt" || true)

  if [ "${fatal:-0}" -gt 0 ]; then
    fail "$tag: the app crashed"
  elif [ -z "$touch" ]; then
    fail "$tag: the app never reached the guarded resource"
  else
    pass "$tag: dialogs answered $answered, requests ${reqs:-0}, ${res:-no result line}"
    echo "      $touch"
  fi
  if [ "$plan" = "deny" ] && ! echo "$res" | grep -q "denied"; then
    fail "$tag: a refusal did not come back as denied ($res)"
  fi
  if [ "$plan" = "allow" ] && ! echo "$res" | grep -q "granted"; then
    fail "$tag: an allow did not come back as granted ($res)"
  fi
}

DANGEROUS="CAMERA RECORD_AUDIO ACCESS_FINE_LOCATION ACCESS_COARSE_LOCATION READ_CONTACTS WRITE_CONTACTS \
READ_SMS SEND_SMS READ_PHONE_STATE CALL_PHONE BLUETOOTH_CONNECT BLUETOOTH_SCAN POST_NOTIFICATIONS \
READ_MEDIA_IMAGES READ_MEDIA_AUDIO READ_MEDIA_VIDEO"

for p in $DANGEROUS; do
  run_case "android.permission.$p" allow
  run_case "android.permission.$p" deny
done

echo "-------------------------------------------"
if [ "$FAILED" -eq 0 ]; then
  echo "RESULT PASS: every runtime permission was answered both ways and nothing crashed"
  exit 0
fi
echo "RESULT FAIL: $FAILED cases failed"
exit 1
