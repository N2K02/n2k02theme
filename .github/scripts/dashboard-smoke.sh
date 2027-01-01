#!/usr/bin/env bash
set -euo pipefail
apk="${1:?fixture APK}"
out="${RUNNER_TEMP:?}/theme-dashboard-device"
mkdir -p "$out"
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:?}}"
adb="$sdk/platform-tools/adb"
package=dev.n2k02.theme.smoke
"$sdk/build-tools/37.0.0/apksigner" verify "$apk"
"$adb" install -r "$apk"
for layout in dark-normal light-large; do
  "$adb" shell am force-stop "$package"
  "$adb" shell am start -W -n "$package/.SmokeActivity" --ez large "$([[ "$layout" == light-large ]] && echo true || echo false)"
  ready=0
  for _ in $(seq 12); do
    if "$adb" shell uiautomator dump /sdcard/theme-dashboard-fixture.xml >/dev/null 2>&1 &&
      "$adb" exec-out cat /sdcard/theme-dashboard-fixture.xml > "$out/$layout.xml" &&
      grep -q "Sample connection" "$out/$layout.xml" &&
      grep -q "Ready to use" "$out/$layout.xml"; then
      ready=1; break
    fi
    sleep 2
  done
  test "$ready" = 1 || { "$adb" logcat -d -s AndroidRuntime:E | tail -50; exit 1; }
  "$adb" exec-out screencap -p > "$out/$layout.png"
  test "$(wc -c < "$out/$layout.png")" -gt 10000
  if [[ "$layout" == dark-normal ]]; then
    # Test actual switch semantics from the minified separate consumer, not a mock.
    read -r x y < <(python3 - "$out/$layout.xml" <<'PY'
import re,sys,xml.etree.ElementTree as ET
root=ET.parse(sys.argv[1]).getroot()
controls=[n for n in root.iter("node") if n.get("checkable")=="true" and any(
    "Sample toggle" in child.get("content-desc","") and child.get("bounds")==n.get("bounds")
    for child in n.iter("node"))]
assert len(controls)==1, [n.attrib for n in root.iter("node") if n.get("checkable")=="true"]
node=controls[0]
assert node.get("checked")=="true",node.attrib
a,b,c,d=map(int,re.findall(r"\d+",node.attrib["bounds"]))
assert c>a and d>b
print((a+c)//2,(b+d)//2)
PY
)
    "$adb" shell input tap "$x" "$y"
    sleep 1
    "$adb" shell uiautomator dump /sdcard/theme-dashboard-fixture.xml >/dev/null
    "$adb" exec-out cat /sdcard/theme-dashboard-fixture.xml > "$out/toggle-after.xml"
    python3 - "$out/toggle-after.xml" <<'PY'
import sys,xml.etree.ElementTree as ET
root=ET.parse(sys.argv[1]).getroot()
controls=[n for n in root.iter("node") if n.get("checkable")=="true" and any(
    "Sample toggle" in child.get("content-desc","") and child.get("bounds")==n.get("bounds")
    for child in n.iter("node"))]
assert len(controls)==1 and controls[0].get("checked")=="false", [n.attrib for n in controls]
print("Signed minified dashboard consumer switch state verified")
PY
  fi
done
"$adb" shell am force-stop "$package"
echo "Signed minified staged Theme dashboard consumer rendered both layouts"
