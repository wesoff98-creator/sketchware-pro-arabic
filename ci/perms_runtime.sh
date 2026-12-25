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
# fails when anything failed; the frames, the dialog dumps and the logcat slices are kept either way.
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

# The allow side of every dialog Android shows for these permissions, including the three-button
# photos dialog on 14+ and the location dialog's "while using" option.
ALLOW='Allow all|Allow limited access|^Allow$|^السماح$|السماح بالكل|السماح بالوصول المحدود|While using the app|أثناء استخدام التطبيق'
DENY='عدم السماح|Don.t allow|^Deny$|^رفض$'

has_res() {  # $1 = permission, $2 = attempt
  timeout 20 adb logcat -d -v brief 2>/dev/null | grep -q "RES $1 #$2"
}

# The permission dialog's buttons are picked by their id first. The photos dialog has three, and
# tapping the first one by text opens the photo picker instead of answering, which leaves the app
# waiting forever; "Allow all" is the button that answers it.
ALLOW_IDS="permission_allow_all_button permission_allow_foreground_only_button permission_allow_button"

# answer_until <allow|deny> <permission> <attempt> : taps the dialog until that attempt is answered
answer_until() {
  local want="$1" perm="$2" attempt="$3" i rid tapped
  for i in $(seq 1 12); do
    if has_res "$perm" "$attempt"; then echo "$i"; return 0; fi
    tapped=0
    if [ "$want" = "allow" ]; then
      for rid in $ALLOW_IDS; do
        if timeout 25 $UI taprid "$rid" >/dev/null 2>&1; then tapped=1; break; fi
      done
      if [ "$tapped" -eq 0 ]; then $UI tap "$ALLOW" >/dev/null 2>&1 || true; fi
    else
      if ! timeout 25 $UI taprid permission_deny_button >/dev/null 2>&1; then
        timeout 25 $UI tap "$DENY" >/dev/null 2>&1 || true
      fi
    fi
    sleep 2
  done
  echo 0
}

run_case() {  # $1 = permission, $2 = allow|deny
  local perm="$1" plan="$2" tag answered reqs res touch fatal
  tag="${perm//android.permission./}-$plan"
  adb shell pm clear $PKG >/dev/null 2>&1 || true
  adb shell am force-stop $PKG >/dev/null 2>&1 || true
  adb logcat -c >/dev/null 2>&1 || true
  adb shell am start -W -n $PKG/.MainActivity --es perm "$perm" >/dev/null 2>&1
  sleep 3
  timeout 40 $UI dump "perms-rt/$tag-dialog.xml" > "perms-rt/$tag-dialog.txt" 2>&1 || true
  if [ "$plan" = "allow" ]; then
    answered=$(answer_until allow "$perm" 1)
  else
    answered=$(answer_until deny "$perm" 1)
    answered=$((answered + $(answer_until deny "$perm" 2)))
  fi
  sleep 5
  timeout 25 $UI shot "perms-rt/$tag.png" >/dev/null 2>&1 || true
  timeout 30 adb logcat -d -v brief > "perms-rt/$tag.txt" 2>&1 || true
  reqs=$(grep -c "REQ $perm" "perms-rt/$tag.txt" || true)
  res=$(grep "RES $perm" "perms-rt/$tag.txt" | tail -1 || true)
  touch=$(grep "TOUCH $perm" "perms-rt/$tag.txt" | tail -1 || true)
  fatal=$(grep -c "FATAL EXCEPTION" "perms-rt/$tag.txt" || true)

  if [ "${fatal:-0}" -gt 0 ]; then
    fail "$tag: the app crashed"
    grep -m2 "FATAL EXCEPTION" "perms-rt/$tag.txt" | sed 's/^/      /'
  elif [ -z "$res" ]; then
    fail "$tag: the dialog was never answered (no RES line at all)"
  elif [ -z "$touch" ]; then
    fail "$tag: the app never reached the guarded resource"
  else
    pass "$tag: requests ${reqs:-0}, $res"
    echo "      $touch"
  fi
  if [ -n "$res" ]; then
    if [ "$plan" = "deny" ] && ! echo "$res" | grep -q "denied"; then
      fail "$tag: a refusal did not come back as denied"
    fi
    if [ "$plan" = "allow" ] && ! echo "$res" | grep -q "granted"; then
      fail "$tag: an allow did not come back as granted"
    fi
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
