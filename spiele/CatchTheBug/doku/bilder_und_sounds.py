import math, random, struct, wave, sys, os
from PIL import Image, ImageDraw

OUT = sys.argv[1]
B = os.path.join(OUT, "bilder")
S = os.path.join(OUT, "sounds")
os.makedirs(B, exist_ok=True)
os.makedirs(S, exist_ok=True)

K = 4
ROT = (200, 50, 50)
LILA = (130, 60, 170)
GRUEN = (40, 180, 70)
BEIGE = (245, 245, 220)
DUNKEL = (40, 40, 40)
WEISS = (255, 255, 255)


def neu(w, h):
    img = Image.new("RGBA", (w * K, h * K), (0, 0, 0, 0))
    return img, ImageDraw.Draw(img)


def fertig(img, w, h, name):
    img.resize((w, h), Image.LANCZOS).save(os.path.join(B, name))


def s(*werte):
    return [v * K for v in werte]


def loch(d, w=120):
    d.ellipse(s(14, 84, 106, 114), fill=(25, 25, 25), outline=(95, 95, 95), width=3 * K)
    d.ellipse(s(22, 90, 98, 110), fill=(12, 12, 12))


def augen(d, cx, cy, abstand, boese):
    for x in (cx - abstand, cx + abstand):
        d.ellipse(s(x - 8, cy - 8, x + 8, cy + 8), fill=WEISS, outline=DUNKEL, width=K)
        d.ellipse(s(x - 3, cy - 2, x + 4, cy + 5), fill=DUNKEL)
    if boese:
        d.line(s(cx - abstand - 10, cy - 14, cx - abstand + 8, cy - 8), fill=DUNKEL, width=3 * K)
        d.line(s(cx + abstand + 10, cy - 14, cx + abstand - 8, cy - 8), fill=DUNKEL, width=3 * K)


def mund(d, cx, cy, boese):
    if boese:
        d.arc(s(cx - 12, cy, cx + 12, cy + 14), 200, 340, fill=DUNKEL, width=3 * K)
    else:
        d.arc(s(cx - 13, cy - 10, cx + 13, cy + 10), 20, 160, fill=DUNKEL, width=3 * K)


def bild_loch():
    img, d = neu(120, 120)
    loch(d)
    fertig(img, 120, 120, "loch.png")


def bild_virus(name="virus.png", groesse=120, mit_loch=True):
    img, d = neu(120, 120)
    if mit_loch:
        loch(d)
    cx, cy, r = 60, 58, 30
    for i in range(10):
        a = i * math.pi / 5
        x1, y1 = cx + math.cos(a) * r, cy + math.sin(a) * r
        x2, y2 = cx + math.cos(a) * (r + 13), cy + math.sin(a) * (r + 13)
        d.line(s(x1, y1, x2, y2), fill=(150, 30, 30), width=4 * K)
        d.ellipse(s(x2 - 5, y2 - 5, x2 + 5, y2 + 5), fill=ROT, outline=(150, 30, 30), width=K)
    d.ellipse(s(cx - r, cy - r, cx + r, cy + r), fill=ROT, outline=(150, 30, 30), width=3 * K)
    augen(d, cx, cy - 6, 11, True)
    mund(d, cx, cy + 8, True)
    fertig(img, groesse, groesse, name)


def bild_trojaner():
    img, d = neu(120, 120)
    loch(d)
    d.rounded_rectangle(s(26, 40, 94, 98), radius=6 * K, fill=LILA, outline=(80, 30, 110), width=3 * K)
    d.rectangle(s(55, 40, 65, 98), fill=(240, 200, 60))
    d.rounded_rectangle(s(22, 30, 98, 46), radius=4 * K, fill=(150, 75, 190), outline=(80, 30, 110), width=3 * K)
    d.rectangle(s(55, 30, 65, 46), fill=(240, 200, 60))
    d.ellipse(s(40, 12, 60, 32), outline=(240, 200, 60), width=5 * K)
    d.ellipse(s(60, 12, 80, 32), outline=(240, 200, 60), width=5 * K)
    for x in (42, 78):
        d.ellipse(s(x - 7, 62, x + 7, 76), fill=WEISS, outline=DUNKEL, width=K)
        d.ellipse(s(x - 3, 66, x + 3, 73), fill=DUNKEL)
    d.line(s(34, 56, 48, 61), fill=DUNKEL, width=3 * K)
    d.line(s(86, 56, 72, 61), fill=DUNKEL, width=3 * K)
    d.arc(s(36, 80, 84, 96), 200, 340, fill=DUNKEL, width=3 * K)
    fertig(img, 120, 120, "trojaner.png")


def bild_phishing():
    img, d = neu(120, 120)
    loch(d)
    d.line(s(60, 2, 60, 30), fill=(120, 120, 120), width=2 * K)
    d.arc(s(48, 22, 72, 46), 0, 180, fill=(170, 170, 170), width=4 * K)
    d.line(s(72, 34, 72, 26), fill=(170, 170, 170), width=4 * K)
    d.rounded_rectangle(s(22, 44, 98, 96), radius=5 * K, fill=(235, 110, 50), outline=(150, 60, 20), width=3 * K)
    d.line(s(22, 46, 60, 74), fill=(150, 60, 20), width=3 * K)
    d.line(s(98, 46, 60, 74), fill=(150, 60, 20), width=3 * K)
    d.text((48 * K, 76 * K), "@", fill=WEISS, font_size=16 * K)
    augen(d, 60, 60, 13, True)
    fertig(img, 120, 120, "phishing.png")


def bild_firewall():
    img, d = neu(120, 120)
    loch(d)
    d.rounded_rectangle(s(20, 30, 100, 98), radius=4 * K, fill=BEIGE, outline=GRUEN, width=4 * K)
    for reihe, y in enumerate(range(30, 98, 17)):
        d.line(s(22, y, 98, y), fill=(190, 180, 150), width=2 * K)
        start = 40 if reihe % 2 == 0 else 30
        for x in range(start, 100, 20):
            d.line(s(x, y, x, min(y + 17, 97)), fill=(190, 180, 150), width=2 * K)
    augen(d, 60, 56, 14, False)
    mund(d, 60, 78, False)
    fertig(img, 120, 120, "firewall.png")


def bild_scanner():
    img, d = neu(120, 120)
    loch(d)
    d.polygon(s(60, 14, 98, 28, 94, 66, 60, 100, 26, 66, 22, 28), fill=GRUEN, outline=(20, 110, 40))
    d.polygon(s(60, 24, 88, 34, 85, 63, 60, 89, 35, 63, 32, 34), fill=(90, 210, 110))
    augen(d, 60, 48, 12, False)
    mund(d, 60, 64, False)
    fertig(img, 120, 120, "virenscanner.png")


def bild_datei():
    img, d = neu(120, 120)
    loch(d)
    d.polygon(s(30, 16, 74, 16, 92, 34, 92, 100, 30, 100), fill=BEIGE, outline=(150, 140, 110))
    d.polygon(s(74, 16, 74, 34, 92, 34), fill=(215, 210, 180), outline=(150, 140, 110))
    for y in (82, 90):
        d.line(s(40, y, 82, y), fill=GRUEN, width=3 * K)
    augen(d, 61, 46, 12, False)
    mund(d, 61, 62, False)
    fertig(img, 120, 120, "datei.png")


def bild_treffer():
    img, d = neu(120, 120)
    loch(d)
    pkt = []
    for i in range(16):
        r = 46 if i % 2 == 0 else 22
        a = i * math.pi / 8
        pkt += [60 + math.cos(a) * r, 54 + math.sin(a) * r]
    d.polygon(s(*pkt), fill=(255, 215, 60), outline=(230, 140, 20))
    fertig(img, 120, 120, "treffer.png")


def bild_hammer():
    img, d = neu(32, 32)
    d.line(s(8, 8, 26, 26), fill=(120, 80, 40), width=4 * K)
    d.polygon(s(2, 9, 9, 2, 17, 10, 10, 17), fill=(150, 150, 160), outline=(60, 60, 70))
    fertig(img, 32, 32, "hammer.png")


def bild_herz(name, farbe):
    img, d = neu(28, 28)
    d.ellipse(s(2, 4, 15, 16), fill=farbe)
    d.ellipse(s(13, 4, 26, 16), fill=farbe)
    d.polygon(s(3, 12, 25, 12, 14, 25), fill=farbe)
    fertig(img, 28, 28, name)


def bild_crash():
    img, d = neu(120, 120)
    d.rounded_rectangle(s(10, 14, 110, 84), radius=6 * K, fill=(30, 30, 30), outline=(200, 200, 200), width=4 * K)
    d.rectangle(s(18, 22, 102, 76), fill=(30, 60, 160))
    d.line(s(44, 34, 76, 64), fill=WEISS, width=6 * K)
    d.line(s(76, 34, 44, 64), fill=WEISS, width=6 * K)
    d.rectangle(s(52, 84, 68, 98), fill=(200, 200, 200))
    d.rounded_rectangle(s(34, 96, 86, 104), radius=3 * K, fill=(200, 200, 200))
    fertig(img, 120, 120, "crash.png")


bild_loch()
bild_virus()
bild_virus("logo.png", 96, False)
bild_trojaner()
bild_phishing()
bild_firewall()
bild_scanner()
bild_datei()
bild_treffer()
bild_hammer()
bild_herz("herz.png", ROT)
bild_herz("herz_leer.png", (110, 110, 110))
bild_crash()

RATE = 22050


def schreibe(name, samples):
    with wave.open(os.path.join(S, name), "wb") as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(RATE)
        w.writeframes(b"".join(struct.pack("<h", int(max(-1, min(1, x)) * 20000)) for x in samples))


def ton(f_start, f_ende, dauer, form="sinus"):
    n = int(RATE * dauer)
    phase = 0.0
    out = []
    for i in range(n):
        t = i / n
        f = f_start + (f_ende - f_start) * t
        phase += 2 * math.pi * f / RATE
        if form == "sinus":
            v = math.sin(phase)
        else:
            v = 0.6 if math.sin(phase) > 0 else -0.6
        huelle = min(1, i / 200) * (1 - t) ** 1.5
        out.append(v * huelle)
    return out


random.seed(7)
schreibe("treffer.wav", ton(500, 1200, 0.12) + ton(1200, 1500, 0.08))
schreibe("fehler.wav", ton(300, 140, 0.35, "rechteck"))
rauschen = [random.uniform(-0.7, 0.7) * (1 - i / 9000) for i in range(9000)]
schreibe("crash.wav", [a + b for a, b in zip(rauschen, ton(180, 60, 9000 / RATE, "rechteck"))])
schreibe("ende.wav", ton(523, 523, 0.15) + ton(659, 659, 0.15) + ton(784, 784, 0.3))
schreibe("reboot.wav", ton(800, 900, 0.05))
print("ok")
