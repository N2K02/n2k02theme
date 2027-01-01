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
# Distinct settings fixture, retaining the original dashboard gates.
dump_settings() {
  "$adb" shell uiautomator dump /sdcard/theme-settings-fixture.xml >/dev/null
  "$adb" exec-out cat /sdcard/theme-settings-fixture.xml > "$1"
}
settings_control() {
  python3 - "$1" "$2" "$3" "$4" <<'PYSETTINGS'
import re,sys,xml.etree.ElementTree as ET
path, label, kind, checked=sys.argv[1:]
root=ET.parse(path).getroot()
nodes=[n for n in root.iter("node") if n.get("clickable")=="true" and
       n.get("enabled")=="true" and
       n.get("checkable")==("true" if kind=="switch" else "false") and
       any(label in (child.get("text","")+" "+child.get("content-desc",""))
           for child in n.iter("node"))]
assert len(nodes)==1, (label,[n.attrib for n in nodes])
node=nodes[0]
if kind=="switch": assert node.get("checked")==checked,node.attrib
a,b,c,d=map(int,re.findall(r"\d+",node.attrib["bounds"]))
assert c>a and d>b, node.attrib
print((a+c)//2,(b+d)//2)
PYSETTINGS
}
for layout in settings-dark-normal settings-dark-large settings-light-normal settings-light-large; do
  large=false; light=false
  [[ "$layout" == *large ]] && large=true
  [[ "$layout" == *light* ]] && light=true
  "$adb" shell am force-stop "$package"
  "$adb" shell am start -W -n "$package/.SmokeActivity" --ez settings true --ez large "$large" --ez light "$light"
  ready=0
  for _ in $(seq 12); do
    if dump_settings "$out/$layout.xml" && grep -q "General" "$out/$layout.xml" &&
       grep -q "Sample switch" "$out/$layout.xml"; then ready=1; break; fi
    sleep 2
  done
  test "$ready" = 1
  "$adb" exec-out screencap -p > "$out/$layout.png"
  test "$(wc -c < "$out/$layout.png")" -gt 10000
  read -r x y < <(settings_control "$out/$layout.xml" "Sample switch" switch true)
  "$adb" shell input tap "$x" "$y"
  sleep 1; dump_settings "$out/$layout-switch-after.xml"
  settings_control "$out/$layout-switch-after.xml" "Sample switch" switch false >/dev/null
  read -r x y < <(settings_control "$out/$layout-switch-after.xml" "Open sample" nav none)
  "$adb" shell input tap "$x" "$y"
  sleep 1; dump_settings "$out/$layout-destination.xml"
  grep -q "Sample destination" "$out/$layout-destination.xml"
  read -r x y < <(settings_control "$out/$layout-destination.xml" "Return to settings" nav none)
  "$adb" shell input tap "$x" "$y"
  sleep 1; dump_settings "$out/$layout-return.xml"
  grep -q "Sample switch" "$out/$layout-return.xml"
  echo "Signed minified grouped-settings navigation and switch verified: $layout"
done
"$adb" shell am force-stop "$package"
python3 .github/scripts/verify-neutral-palette.py "$out"
echo "Signed minified staged Theme dashboard and settings consumer rendered all layouts with neutral dark roles"
