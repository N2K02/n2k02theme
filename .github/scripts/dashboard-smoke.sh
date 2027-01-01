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
# AOSP Monet overlay settings on the disposable signed consumer emulator.
original_palette=$("$adb" shell settings get secure theme_customization_overlay_packages | tr -d '\r')
original_motion=$("$adb" shell settings get global animator_duration_scale | tr -d '\r')
restore_fixture() {
  if [[ "$original_palette" == null ]]; then
    "$adb" shell settings delete secure theme_customization_overlay_packages >/dev/null
  else
    "$adb" shell "settings put secure theme_customization_overlay_packages '$original_palette'" >/dev/null
  fi
  if [[ "$original_motion" == null ]]; then
    "$adb" shell settings delete global animator_duration_scale >/dev/null
  else
    "$adb" shell settings put global animator_duration_scale "$original_motion" >/dev/null
  fi
  if [[ -n "${switched_navigation:-}" ]]; then
    "$adb" shell cmd overlay enable-exclusive --category "$switched_navigation" >/dev/null
  fi
  "$adb" shell cmd uimode night no >/dev/null
}
trap restore_fixture EXIT
apply_seed() {
  local json="{\"android.theme.customization.system_palette\":\"$1\",\"android.theme.customization.theme_style\":\"TONAL_SPOT\"}"
  "$adb" shell "settings put secure theme_customization_overlay_packages '$json'"
}
palette_signature() {
  python3 - "$1" "$2" <<'PYPALETTE'
import re,sys,xml.etree.ElementTree as ET
root=ET.parse(sys.argv[1]).getroot()
texts=[n.get("text","") for n in root.iter("node")]
if "System palette verified" not in texts: sys.exit(1)
pattern=r"Palette "+sys.argv[2]+r" primary=([0-9A-F]{6}) selected=([0-9A-F]{6}) onPrimary=([0-9A-F]{6}) onSelected=([0-9A-F]{6})"
for text in texts:
    match=re.fullmatch(pattern,text)
    if match:
        print(" ".join(match.groups()))
        sys.exit(0)
sys.exit(1)
PYPALETTE
}
wait_palette() {
  local layout="$1" mode="$2" previous="$3" signature
  for _ in $(seq 24); do
    if dump_settings "$out/$layout.xml" && signature=$(palette_signature "$out/$layout.xml" "$mode") &&
        [[ -n "$signature" && "$signature" != "$previous" ]]; then
      "$adb" exec-out screencap -p > "$out/$layout.png"
      printf '%s\n' "$signature"
      return
    fi
    sleep 2
  done
  cat "$out/$layout.xml" >&2 || :
  "$adb" logcat -d -s AndroidRuntime:E | tail -50 >&2
  return 1
}
# No global animation required to complete interactive states.
"$adb" shell settings put global animator_duration_scale 0
"$adb" shell cmd uimode night yes
apply_seed 006E3C
"$adb" shell am force-stop "$package"
"$adb" shell am start -W -n "$package/.SmokeActivity" --ez settings true --ez system true
dark_a=$(wait_palette system-dark-a dark "")
apply_seed B3261E
dark_b=$(wait_palette system-dark-b dark "$dark_a")
"$adb" shell cmd uimode night no
light_b=$(wait_palette system-light-b light "")
apply_seed 006E3C
light_a=$(wait_palette system-light-a light "$light_b")
for pair in "$dark_a|$dark_b" "$light_a|$light_b"; do
  first=${pair%|*}; second=${pair#*|}
  read -r p1 s1 _ <<< "$first"
  read -r p2 s2 _ <<< "$second"
  [[ "$p1" != "$p2" && "$s1" != "$s2" ]]
done
read -r x y < <(settings_control "$out/system-light-a.xml" "Sample switch" switch true)
"$adb" shell input tap "$x" "$y"
sleep 1; dump_settings "$out/system-switch-after.xml"
settings_control "$out/system-switch-after.xml" "Sample switch" switch false >/dev/null
read -r x y < <(settings_control "$out/system-switch-after.xml" "Updates" nav none)
"$adb" shell input tap "$x" "$y"
sleep 1; dump_settings "$out/system-updates.xml"
"$adb" exec-out screencap -p > "$out/system-updates.png"
read -r x y < <(settings_control "$out/system-updates.xml" "Download update" nav none)
"$adb" shell input tap "$x" "$y"
sleep 1; dump_settings "$out/system-install.xml"
read -r x y < <(settings_control "$out/system-install.xml" "Install 2.0-test" nav none)
"$adb" shell input tap "$x" "$y"
sleep 1; dump_settings "$out/system-updated.xml"
grep -q "up to date" "$out/system-updated.xml"
read -r x y < <(settings_control "$out/system-updated.xml" "Return to settings" nav none)
"$adb" shell input tap "$x" "$y"
sleep 1; dump_settings "$out/system-return.xml"
settings_control "$out/system-return.xml" "Sample switch" switch false >/dev/null
echo "Two real Android palettes and live day/night, reduced-motion switch and update controls verified"
# Test the alternate navbar mode when the AOSP runner actually exposes it.
# Detect installed and currently active overlays rather than changing real settings.
navigation_overlays=$("$adb" shell cmd overlay list | tr -d '\r')
if grep -q '^\[x\] com.android.internal.systemui.navbar.threebutton$' <<< "$navigation_overlays" &&
   grep -q '^\[ \] com.android.internal.systemui.navbar.gestural$' <<< "$navigation_overlays"; then
  switched_navigation=com.android.internal.systemui.navbar.threebutton
  "$adb" shell cmd overlay enable-exclusive --category com.android.internal.systemui.navbar.gestural
  "$adb" shell cmd overlay list | tr -d '\r' | grep -q '^\[x\] com.android.internal.systemui.navbar.gestural$'
  "$adb" shell cmd uimode night yes
  "$adb" shell am force-stop "$package"
  "$adb" shell am start -W -n "$package/.SmokeActivity" --ez settings true --ez system true
  gesture=$(wait_palette system-gesture-dark dark "")
  echo "Alternate gesture navigation screenshot verified: $gesture"
else
  echo "Emulator does not expose an installed alternate gesture-navbar overlay; default navbar mode tested"
fi
"$adb" shell am force-stop "$package"
python3 .github/scripts/verify-neutral-palette.py "$out"
echo "Signed minified staged Theme dashboard and settings consumer rendered all layouts with neutral dark roles"
