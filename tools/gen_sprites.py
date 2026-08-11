#!/usr/bin/env python3
"""Procedural sprite generator for the Fission mod.

Mindustry sprites are 32px per world tile, so a size-N block is N*32 px.
Everything here is drawn from scratch with PIL so the mod has no binary
assets checked in that can't be regenerated.
"""

import math
import os
import random

from PIL import Image, ImageDraw, ImageFilter

OUT = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "assets", "sprites")

# palette
DARK = (38, 41, 48)
METAL = (79, 85, 97)
METAL_LIT = (109, 117, 132)
METAL_HI = (140, 149, 166)
URAN = (143, 191, 106)
URAN_DK = (94, 130, 66)
URAN_HI = (183, 224, 141)
FISS = (166, 255, 122)
FISS_HI = (214, 255, 190)
HAZARD = (232, 190, 62)
RED = (214, 74, 62)


def canvas(size):
    return Image.new("RGBA", (size, size), (0, 0, 0, 0))


def save(img, name):
    os.makedirs(OUT, exist_ok=True)
    img.save(os.path.join(OUT, name + ".png"))
    print("  " + name + ".png " + str(img.size[0]) + "x" + str(img.size[1]))


def plate(size, inset=1, fill=METAL, edge=DARK, radius=None):
    """Rounded metal block base with a dark outline, the vanilla block look."""
    img = canvas(size)
    d = ImageDraw.Draw(img)
    r = radius if radius is not None else max(3, size // 10)
    d.rounded_rectangle([inset, inset, size - 1 - inset, size - 1 - inset], radius=r, fill=edge)
    d.rounded_rectangle([inset + 2, inset + 2, size - 3 - inset, size - 3 - inset], radius=max(2, r - 1), fill=fill)
    # top-left light bevel
    d.line([(inset + 3, size - 4 - inset), (inset + 3, inset + 3), (size - 4 - inset, inset + 3)],
           fill=METAL_LIT, width=1)
    return img


def bolts(img, size, margin=None, color=METAL_HI):
    d = ImageDraw.Draw(img)
    m = margin if margin is not None else max(6, size // 8)
    for x, y in [(m, m), (size - m - 1, m), (m, size - m - 1), (size - m - 1, size - m - 1)]:
        d.ellipse([x - 1, y - 1, x + 1, y + 1], fill=color)


def trefoil(d, cx, cy, r, color, rot=0.0):
    """Radiation trefoil: three 60-degree blades around a hub."""
    for i in range(3):
        a0 = rot + i * 120 - 30
        d.pieslice([cx - r, cy - r, cx + r, cy + r], a0, a0 + 60, fill=color)
    hub = max(1, r // 4)
    d.ellipse([cx - hub, cy - hub, cx + hub, cy + hub], fill=color)


def glow(img, radius=2, strength=0.55):
    """Additive-ish bloom so the green cores read as emissive."""
    blur = img.filter(ImageFilter.GaussianBlur(radius))
    a = blur.split()[3].point(lambda v: int(v * strength))
    blur.putalpha(a)
    out = Image.alpha_composite(blur, img)
    return out


# ---------------------------------------------------------------- items

def item_uranium():
    size = 32
    img = canvas(size)
    d = ImageDraw.Draw(img)
    lump = [(6, 25), (2, 15), (8, 6), (19, 3), (28, 11), (27, 23), (17, 29)]
    d.polygon(lump, fill=URAN_DK)
    d.polygon([(9, 23), (6, 15), (11, 8), (19, 7), (24, 14), (21, 23)], fill=URAN)
    d.polygon([(12, 18), (13, 12), (19, 10), (21, 16), (17, 20)], fill=URAN_HI)
    return img


def item_fissile():
    size = 32
    img = canvas(size)
    d = ImageDraw.Draw(img)
    # a fuel pellet: dark casing, glowing core
    d.rounded_rectangle([6, 2, 25, 30], radius=5, fill=DARK)
    d.rounded_rectangle([8, 4, 23, 28], radius=4, fill=METAL)
    d.rounded_rectangle([11, 8, 20, 24], radius=3, fill=FISS)
    d.rectangle([13, 11, 17, 21], fill=FISS_HI)
    d.line([(9, 6), (9, 26)], fill=METAL_LIT)
    return glow(img, 2, 0.5)


def item_ore_variants():
    """Ore overlay: scattered specks on transparent ground."""
    out = []
    for v in range(3):
        rnd = random.Random(1000 + v)
        img = canvas(32)
        d = ImageDraw.Draw(img)
        for _ in range(5 + v):
            cx = rnd.randint(6, 25)
            cy = rnd.randint(6, 25)
            r = rnd.choice([2, 2, 3])
            d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=URAN_DK)
            d.ellipse([cx - r + 1, cy - r + 1, cx + r - 1, cy + r - 1], fill=URAN)
            d.point((cx - 1, cy - 1), fill=URAN_HI)
        out.append(img)
    return out


def status_irradiated():
    size = 32
    img = canvas(size)
    d = ImageDraw.Draw(img)
    d.ellipse([2, 2, 29, 29], fill=DARK)
    d.ellipse([4, 4, 27, 27], fill=(28, 46, 26))
    trefoil(d, 15.5, 15.5, 11, FISS)
    return glow(img, 2, 0.45)


# ---------------------------------------------------------------- blocks

def block_extractor():
    size = 64  # size 2
    img = plate(size)
    d = ImageDraw.Draw(img)
    # drill head
    d.ellipse([18, 18, 45, 45], fill=DARK)
    d.ellipse([21, 21, 42, 42], fill=METAL_LIT)
    for i in range(6):
        a = math.radians(i * 60)
        x = 32 + math.cos(a) * 8
        y = 32 + math.sin(a) * 8
        d.ellipse([x - 3, y - 3, x + 3, y + 3], fill=URAN_DK)
    d.ellipse([28, 28, 35, 35], fill=URAN)
    bolts(img, size)
    return img


def block_centrifuge():
    size = 96  # size 3
    img = plate(size)
    d = ImageDraw.Draw(img)
    c = size / 2
    # centrifuge drum
    d.ellipse([c - 32, c - 32, c + 32, c + 32], fill=DARK)
    d.ellipse([c - 29, c - 29, c + 29, c + 29], fill=METAL_LIT)
    d.ellipse([c - 22, c - 22, c + 22, c + 22], fill=METAL)
    # rotor vanes
    for i in range(4):
        a = math.radians(i * 90 + 20)
        x0 = c + math.cos(a) * 9
        y0 = c + math.sin(a) * 9
        x1 = c + math.cos(a) * 21
        y1 = c + math.sin(a) * 21
        d.line([(x0, y0), (x1, y1)], fill=METAL_HI, width=3)
    d.ellipse([c - 10, c - 10, c + 10, c + 10], fill=URAN_DK)
    d.ellipse([c - 7, c - 7, c + 7, c + 7], fill=FISS)
    bolts(img, size, margin=11)
    return glow(img, 2, 0.35)


def block_silo():
    size = 160  # size 5
    img = plate(size, radius=14)
    d = ImageDraw.Draw(img)
    c = size / 2
    # silo mouth
    d.ellipse([c - 52, c - 52, c + 52, c + 52], fill=DARK)
    d.ellipse([c - 48, c - 48, c + 48, c + 48], fill=METAL)
    d.ellipse([c - 40, c - 40, c + 40, c + 40], fill=DARK)
    # blast doors, split down the middle
    d.pieslice([c - 38, c - 38, c + 38, c + 38], 95, 265, fill=METAL_LIT)
    d.pieslice([c - 38, c - 38, c + 38, c + 38], -85, 85, fill=METAL_LIT)
    d.line([(c, c - 39), (c, c + 39)], fill=DARK, width=3)
    # hazard chevrons on the doors
    for i in range(3):
        off = 10 + i * 9
        d.arc([c - off, c - off, c + off, c + off], 100, 260, fill=HAZARD, width=2)
        d.arc([c - off, c - off, c + off, c + off], -80, 80, fill=HAZARD, width=2)
    trefoil(d, c, c, 15, FISS)
    # corner reinforcement
    for x, y in [(20, 20), (size - 20, 20), (20, size - 20), (size - 20, size - 20)]:
        d.ellipse([x - 7, y - 7, x + 7, y + 7], fill=DARK)
        d.ellipse([x - 5, y - 5, x + 5, y + 5], fill=METAL_HI)
    return glow(img, 3, 0.4)


def block_nimbus_factory():
    size = 96  # size 3
    img = plate(size)
    d = ImageDraw.Draw(img)
    c = size / 2
    # assembly bay
    d.rounded_rectangle([c - 30, c - 30, c + 30, c + 30], radius=6, fill=DARK)
    d.rounded_rectangle([c - 27, c - 27, c + 27, c + 27], radius=5, fill=METAL_LIT)
    # cradle rails
    for off in (-16, 16):
        d.rectangle([c + off - 2, c - 24, c + off + 2, c + 24], fill=DARK)
    # airframe silhouette under construction
    body = [(c, c - 22), (c + 13, c + 4), (c + 8, c + 18), (c - 8, c + 18), (c - 13, c + 4)]
    d.polygon(body, fill=METAL)
    d.polygon([(c, c - 16), (c + 8, c + 3), (c + 5, c + 13), (c - 5, c + 13), (c - 8, c + 3)], fill=METAL_HI)
    d.rounded_rectangle([c - 4, c - 2, c + 4, c + 10], radius=3, fill=FISS)
    bolts(img, size, margin=11)
    return glow(img, 2, 0.35)


def block_detonator():
    size = 64  # size 2
    img = plate(size)
    d = ImageDraw.Draw(img)
    # hazard stripes across the top band
    for i in range(-6, 10):
        x = i * 9
        d.polygon([(x, 8), (x + 5, 8), (x + 5 - 10, 22), (x - 10, 22)], fill=HAZARD)
    d.rectangle([0, 0, size, 7], fill=(0, 0, 0, 0))
    img2 = plate(size)
    img2.alpha_composite(img.crop((6, 8, 58, 23)), (6, 8))
    d = ImageDraw.Draw(img2)
    d.rectangle([6, 8, 57, 22], outline=DARK)
    # the button
    d.ellipse([21, 28, 42, 49], fill=DARK)
    d.ellipse([23, 30, 40, 47], fill=RED)
    d.ellipse([26, 32, 34, 39], fill=(255, 150, 140))
    bolts(img2, size)
    return img2


# ---------------------------------------------------------------- unit

def unit_nimbus():
    size = 48
    img = canvas(size)
    d = ImageDraw.Draw(img)
    c = size / 2
    # units face up (-y). delta airframe.
    body = [(c, 3), (c + 9, 20), (c + 15, 33), (c + 6, 40), (c - 6, 40), (c - 15, 33), (c - 9, 20)]
    d.polygon(body, fill=DARK)
    inner = [(c, 7), (c + 7, 21), (c + 11, 31), (c + 5, 37), (c - 5, 37), (c - 11, 31), (c - 7, 21)]
    d.polygon(inner, fill=METAL)
    d.polygon([(c, 10), (c + 4, 22), (c + 3, 33), (c - 3, 33), (c - 4, 22)], fill=METAL_LIT)
    # payload bay glow
    d.rounded_rectangle([c - 4, 24, c + 4, 34], radius=3, fill=URAN_DK)
    d.rounded_rectangle([c - 3, 25, c + 3, 33], radius=2, fill=FISS)
    # engines
    d.rectangle([c - 12, 34, c - 8, 39], fill=DARK)
    d.rectangle([c + 8, 34, c + 12, 39], fill=DARK)
    return glow(img, 2, 0.4)


def unit_nimbus_cell():
    size = 12
    img = canvas(size)
    d = ImageDraw.Draw(img)
    d.ellipse([2, 1, 9, 10], fill=(255, 255, 255, 255))
    return img


def main():
    print("writing sprites to " + OUT)
    save(item_uranium(), "uranium")
    save(item_fissile(), "fissile")
    for i, im in enumerate(item_ore_variants()):
        save(im, "ore-uranium" + str(i + 1))
    save(status_irradiated(), "irradiated")
    save(block_extractor(), "uranium-extractor")
    save(block_centrifuge(), "enrichment-centrifuge")
    save(block_silo(), "fission-silo")
    save(block_nimbus_factory(), "nimbus-factory")
    save(block_detonator(), "detonator")
    save(unit_nimbus(), "nimbus")
    save(unit_nimbus_cell(), "nimbus-cell")


if __name__ == "__main__":
    main()
