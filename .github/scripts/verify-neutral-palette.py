#!/usr/bin/env python3
"""Inspect real signed synthetic emulator screenshots; no external image dependencies."""
import collections
import pathlib
import re
import xml.etree.ElementTree as ET
import struct
import sys
import zlib


def read_rgb(path):
    data = pathlib.Path(path).read_bytes()
    assert data[:8] == b"\x89PNG\r\n\x1a\n", path
    pos, payload = 8, bytearray()
    while pos < len(data):
        size = struct.unpack_from(">I", data, pos)[0]
        name, chunk = data[pos + 4:pos + 8], data[pos + 8:pos + 8 + size]
        pos += size + 12
        if name == b"IHDR":
            w, h, depth, kind, compression, filtering, interlace = struct.unpack(">IIBBBBB", chunk)
            assert depth == 8 and kind in (2, 6) and not (compression or filtering or interlace), (path, kind, depth)
        elif name == b"IDAT":
            payload.extend(chunk)
        elif name == b"IEND":
            break
    channels = 3 if kind == 2 else 4
    stride = w * channels
    raw = zlib.decompress(payload)
    assert len(raw) == h * (stride + 1)
    rows, prior, off = [], bytearray(stride), 0
    for _ in range(h):
        mode = raw[off]
        off += 1
        row = bytearray(raw[off:off + stride])
        off += stride
        assert 0 <= mode <= 4
        for x in range(stride):
            a = row[x - channels] if x >= channels else 0
            b = prior[x]
            c = prior[x - channels] if x >= channels else 0
            if mode == 1:
                add = a
            elif mode == 2:
                add = b
            elif mode == 3:
                add = (a + b) // 2
            elif mode == 4:
                p = a + b - c
                pa, pb, pc = abs(p - a), abs(p - b), abs(p - c)
                add = a if pa <= pb and pa <= pc else (b if pb <= pc else c)
            else:
                add = 0
            row[x] = (row[x] + add) & 255
        rows.append([tuple(row[x:x + 3]) for x in range(0, stride, channels)])
        prior = row
    return rows


def gray(value):
    return (value, value, value)


def verify_dark(path, settings):
    rows = read_rgb(path)
    w, h = len(rows[0]), len(rows)
    histogram = collections.Counter(pixel for row in rows for pixel in row)
    expected = {0x10: w * 10, 0x1C: w * 10}
    if settings:
        # App header, app navigation and selected navigation indicator are real
        # Material surfaces, so verify their exact roles alongside body/card.
        expected.update({0x17: w * 20, 0x20: w * 20})
        edge = collections.Counter(row[2] for row in rows)
        assert edge[gray(0x17)] >= 20 and edge[gray(0x20)] >= 20, (path, edge)
    else:
        expected.update({0x25: w * 10})
    for value, minimum in expected.items():
        assert histogram[gray(value)] >= minimum, (path, hex(value), histogram[gray(value)], minimum)
    # Avoid icon/text positions in the Android system bars. Actual OS bar
    # backgrounds can be darker than app surfaces but must remain neutral.
    top, bottom = rows[5][w // 2], rows[-5][5]
    assert max(top) - min(top) <= 2 and max(top) <= 0x40, (path, "system status bar", top)
    assert max(bottom) - min(bottom) <= 2 and max(bottom) <= 0x40, (path, "system navigation bar", bottom)
    # Small true status badges are allowed, but ordinary dark surfaces/control
    # fills no longer carry a blue tint or any other substantial hue.
    colored = sum(count for rgb, count in histogram.items() if max(rgb) - min(rgb) > 5)
    assert colored <= w * h * 0.18, (path, colored, w * h)
    print(f"Neutral signed screenshot {path.name}: "
          f"roles={{{', '.join(f'#{value:02X}{value:02X}{value:02X}:{histogram[gray(value)]}' for value in expected)}}}, "
          f"statusBar={top}, navigationBar={bottom}, colored={100 * colored / (w * h):.2f}%")


def verify_light(path):
    rows = read_rgb(path)
    w, h = len(rows[0]), len(rows)
    bright = sum(1 for row in rows for rgb in row if min(rgb) > 190)
    assert bright > w * h * 0.40, (path, "light mode was replaced", bright)
    top, bottom = rows[5][w // 2], rows[-5][5]
    assert min(top) >= 180 and min(bottom) >= 180, (path, "light system bar contrast", top, bottom)
    print(f"Bright light screenshot {path.name}: {100 * bright / (w * h):.2f}% bright, bars={top}/{bottom}")


root = pathlib.Path(sys.argv[1])
verify_dark(root / "dark-normal.png", False)
for layout in ("settings-dark-normal", "settings-dark-large"):
    verify_dark(root / f"{layout}.png", True)
for layout in ("light-large", "settings-light-normal", "settings-light-large"):
    verify_light(root / f"{layout}.png")


# Read actual system-resolved role pairs from the signed consumer, then verify
# that real Material switch/action and selected navigation draw those colors.
def verify_system(layout):
    path = root / f"{layout}.png"
    if "dark" in layout:
        verify_dark(path, True)
    else:
        verify_light(path)
    xml = ET.parse(root / f"{layout}.xml")
    texts = [node.get("text", "") for node in xml.iter("node")]
    assert "System palette verified" in texts, (layout, texts)
    match = next(re.fullmatch(r"Palette (?:dark|light) primary=([0-9A-F]{6}) selected=([0-9A-F]{6}) onPrimary=([0-9A-F]{6}) onSelected=([0-9A-F]{6})", t) for t in texts if t.startswith("Palette "))
    assert match
    colors = [tuple(bytes.fromhex(value)) for value in match.groups()]
    histogram = collections.Counter(pixel for row in read_rgb(path) for pixel in row)
    for rgb, minimum in zip(colors, (20, 50, 5, 5)):
        assert histogram[rgb] >= minimum, (layout, rgb, histogram[rgb], minimum)
    print(f"Actual system accents rendered {layout}: {colors}")
    return colors
for mode in ("light", "dark"):
    first, second = verify_system(f"system-{mode}-a"), verify_system(f"system-{mode}-b")
    assert first[0] != second[0] and first[1] != second[1], (mode, first, second)

gesture = root / "system-gesture-dark.png"
if gesture.exists():
    verify_dark(gesture, True)
