"""Draws the launcher icons from the AmbiBack icon (ambiback-ui, public/icon.svg):
a TV on a dark tile with the LED glow behind it.

Run once after changing the design:  python tools/make_launcher_icons.py
Needs Pillow. Writes app/src/main/res/mipmap-*/ic_launcher*.png.
"""
from pathlib import Path
from PIL import Image, ImageDraw, ImageFilter

RES = Path(__file__).resolve().parent.parent / "app/src/main/res"
BG = (0x0E, 0x10, 0x14, 255)
SCREEN = (0x05, 0x06, 0x08, 255)
BEZEL = (0x2A, 0x2E, 0x38, 255)
GLOW = [(0.0, (0xFF, 0xB4, 0x6B)), (0.45, (0xFF, 0x5F, 0x8F)), (1.0, (0x5B, 0x8C, 0xFF))]
SS = 4  # supersampling


def glow_color(t):
    for (t0, c0), (t1, c1) in zip(GLOW, GLOW[1:]):
        if t <= t1:
            f = (t - t0) / (t1 - t0)
            return tuple(round(a + (b - a) * f) for a, b in zip(c0, c1))
    return GLOW[-1][1]


def render(size, scale, background):
    """size: output pixels. scale: output pixels per unit of the 512 design grid,
    the design is centered. background: None, "square" or "circle"."""
    n = size * SS
    k = scale * SS
    off = (n - 512 * k) / 2

    def box(x, y, w, h):
        return [off + x * k, off + y * k, off + (x + w) * k, off + (y + h) * k]

    img = Image.new("RGBA", (n, n), (0, 0, 0, 0))
    if background:
        d = ImageDraw.Draw(img)
        if background == "circle":
            d.ellipse([0, 0, n - 1, n - 1], fill=BG)
        else:
            d.rounded_rectangle([0, 0, n - 1, n - 1], radius=n * 112 / 512, fill=BG)

    # Glow: diagonal gradient in a rounded rectangle, blurred. The color runs on beyond the
    # rectangle and only the shape is blurred, so the soft edge keeps the gradient colors.
    gx0, gy0, gx1, gy1 = box(92, 138, 328, 206)
    small = Image.new("RGB", (64, 64))
    px = small.load()
    for y in range(64):
        for x in range(64):
            tx = (x / 63 * n - gx0) / (gx1 - gx0)
            ty = (y / 63 * n - gy0) / (gy1 - gy0)
            px[x, y] = glow_color(min(1.0, max(0.0, (tx + ty) / 2)))
    layer = small.resize((n, n), Image.BICUBIC).convert("RGBA")
    mask = Image.new("L", (n, n), 0)
    ImageDraw.Draw(mask).rounded_rectangle([gx0, gy0, gx1, gy1], radius=34 * k, fill=242)
    layer.putalpha(mask.filter(ImageFilter.GaussianBlur(22 * k)))
    img.alpha_composite(layer)

    d = ImageDraw.Draw(img)
    d.rounded_rectangle(box(107, 151, 298, 182), radius=23 * k, fill=BEZEL)
    d.rounded_rectangle(box(117, 161, 278, 162), radius=13 * k, fill=SCREEN)
    d.rounded_rectangle(box(212, 356, 88, 14), radius=7 * k, fill=BEZEL)

    out = img.resize((size, size), Image.LANCZOS)
    if background:  # keep the glow inside the tile
        shape = Image.new("L", (n, n), 0)
        sd = ImageDraw.Draw(shape)
        if background == "circle":
            sd.ellipse([0, 0, n - 1, n - 1], fill=255)
        else:
            sd.rounded_rectangle([0, 0, n - 1, n - 1], radius=n * 112 / 512, fill=255)
        out.putalpha(shape.resize((size, size), Image.LANCZOS))
    return out


DENSITIES = {"mdpi": 1, "hdpi": 1.5, "xhdpi": 2, "xxhdpi": 3, "xxxhdpi": 4}
for name, f in DENSITIES.items():
    folder = RES / f"mipmap-{name}"
    # Adaptive foreground: 108 dp, the TV (64 % of the design grid) fills 52 % of it,
    # inside the 66 dp circle every launcher shape keeps.
    fg = round(108 * f)
    render(fg, fg * 0.81 / 512, None).save(folder / "ic_launcher_foreground.png")
    # Fallback icons (not used from Android 8 on, kept so every launcher has one)
    legacy = round(48 * f)
    render(legacy, legacy / 512, "square").save(folder / "ic_launcher.png")
    render(legacy, legacy * 0.86 / 512, "circle").save(folder / "ic_launcher_round.png")
print("icons written")
