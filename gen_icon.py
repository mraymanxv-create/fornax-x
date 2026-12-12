import math
import os
import struct
import zlib

def write_png(path, w, h, rgba):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    stride = w * 4
    raw = bytearray()
    for y in range(h):
        raw.append(0)
        start = y * stride
        raw.extend(rgba[start:start + stride])

    def chunk(tag, data):
        return (
            struct.pack(">I", len(data))
            + tag
            + data
            + struct.pack(">I", zlib.crc32(tag + data) & 0xFFFFFFFF)
        )

    ihdr = struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0)
    idat = zlib.compress(bytes(raw), 6)
    with open(path, "wb") as f:
        f.write(b"\x89PNG\r\n\x1a\n")
        f.write(chunk(b"IHDR", ihdr))
        f.write(chunk(b"IDAT", idat))
        f.write(chunk(b"IEND", b""))

def blend(buf, idx, r, g, b, a):
    if a <= 0.0:
        return
    if a > 1.0:
        a = 1.0
    inv = 1.0 - a
    oa = buf[idx + 3] / 255.0
    na = a + oa * inv
    if na <= 0.0:
        return
    buf[idx] = int((r * a + buf[idx] * oa * inv) / na)
    buf[idx + 1] = int((g * a + buf[idx + 1] * oa * inv) / na)
    buf[idx + 2] = int((b * a + buf[idx + 2] * oa * inv) / na)
    buf[idx + 3] = int(na * 255.0)

def main():
    size = 216
    cx = size / 2.0
    cy = size / 2.0

    # Background: deep obsidian with soft cyan core glow
    bg = bytearray(size * size * 4)
    for y in range(size):
        for x in range(size):
            d = math.hypot(x - cx, y - cy) / (size * 0.55)
            g = max(0.0, 1.0 - d)
            g = g * g
            idx = (y * size + x) * 4
            bg[idx] = int(7 + 16 * g)
            bg[idx + 1] = int(11 + 36 * g)
            bg[idx + 2] = int(20 + 58 * g)
            bg[idx + 3] = 255
    write_png("res/mipmap-xxxhdpi/fornax_bg.png", size, size, bg)

    # Foreground: glowing FORNAX core ring + dual tilted orbital arcs
    fg = bytearray(size * size * 4)
    ca = math.cos(math.radians(-34.0))
    sa = math.sin(math.radians(-34.0))

    for y in range(size):
        for x in range(size):
            dx = x - cx
            dy = y - cy
            r = math.hypot(dx, dy)
            idx = (y * size + x) * 4

            # Soft outer cyan halo
            halo = math.exp(-((r - 36.0) ** 2) / (2.0 * 14.0 * 14.0)) * 0.35
            if halo > 0.01:
                blend(fg, idx, 100, 210, 255, halo)

            # Main central ring (radius 34, thickness 5)
            ring_dist = abs(r - 34.0) - 2.4
            if ring_dist < 1.5:
                alpha = max(0.0, min(1.0, 1.0 - ring_dist / 1.5))
                t = max(0.0, min(1.0, (dy + 34.0) / 68.0))
                cr = int(255 * (1.0 - t) + 100 * t)
                cg = int(255 * (1.0 - t) + 210 * t)
                cb = 255
                blend(fg, idx, cr, cg, cb, alpha)

            # Tilted elliptical orbit arc
            rx = dx * ca - dy * sa
            ry = dx * sa + dy * ca
            ex = rx / 58.0
            ey = ry / 21.0
            er = math.hypot(ex, ey)
            if er > 0.01:
                # Approximate distance in pixels to ellipse
                edist = abs(er - 1.0) * 34.0 - 2.0
                if edist < 1.5:
                    ang = math.atan2(ey, ex)
                    # Leave sleek gaps on left/right ends
                    if abs(math.sin(ang)) > 0.22 or ry > 0:
                        alpha = max(0.0, min(1.0, 1.0 - edist / 1.5)) * 0.92
                        blend(fg, idx, 100, 210, 255, alpha)

    write_png("res/mipmap-xxxhdpi/fornax_fg.png", size, size, fg)

    os.makedirs("res/mipmap-anydpi-v26", exist_ok=True)
    with open("res/mipmap-anydpi-v26/fornax_icon.xml", "w", encoding="utf-8") as f:
        f.write(
            '<?xml version="1.0" encoding="utf-8"?>\n'
            '<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">\n'
            '  <background android:drawable="@mipmap/fornax_bg"/>\n'
            '  <foreground android:drawable="@mipmap/fornax_fg"/>\n'
            '</adaptive-icon>\n'
        )

if __name__ == "__main__":
    main()
