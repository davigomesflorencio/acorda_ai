"""Gera as imagens de apresentação para a Play Store (1080x1920, proporção 9:16)
e o recurso gráfico (1024x500) a partir das capturas em screenshots/.

Baseado no script store/make.py do projeto face_detector_mlkit.
Uso: python3 store/make.py (requer Pillow).
"""
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter, ImageFont

HERE = Path(__file__).parent
REPO = HERE.parent
SHOTS_PLAYSTORE = REPO / 'screenshots/playstore'
SHOTS_V163 = REPO / 'screenshots/fix-wear-ui-guidelines'
FONTS = HERE / 'fonts'
ICON = REPO / 'app/ic_launcher-playstore.png'
PLAY_OUT = HERE / 'playstore'

# Play Store smartphone aspect ratio: 9:16 (1080x1920), PNG < 8 MB
W, H = 1080, 1920
INK = '#073b3a'
NAVY = '#062c2b'
TEAL = '#006863'
ACCENT_TEXT = '#005f5a'
MINT_CYAN = '#80f3eb'

# (arquivo_saida, caminho_screenshot, bg, titulo, bullets)
SLIDES = [
    (
        '01_acordai',
        SHOTS_PLAYSTORE / '01-ringing.png',
        '#dff3ef',
        None,
        None,
    ),
    (
        '02_alarmes',
        SHOTS_PLAYSTORE / '02-alarms.png',
        '#e6f4ea',
        'Seus alarmes\nno pulso',
        ['Liga e desliga com um toque', 'Os dias de cada alarme à vista', 'Funciona sem o celular'],
    ),
    (
        '03_tocando',
        SHOTS_PLAYSTORE / '01-ringing.png',
        '#e0eff8',
        'Hora de\nacordar',
        ['A tela abre sozinha', 'Parar ou soneca com um toque', 'Toca mesmo com o app fechado'],
    ),
    (
        '04_dias',
        SHOTS_PLAYSTORE / '05-days.png',
        '#fff2dd',
        'Repita nos\ndias certos',
        ['Escolha os dias da semana', 'Volta a tocar toda semana', 'Continua após reiniciar'],
    ),
    (
        '05_toque',
        SHOTS_V163 / '03-ringtone-picker-selected.png',
        '#eeeaf8',
        'Escolha o\nseu toque',
        ['Ouça antes de escolher', 'Toques do próprio relógio', 'Opção silenciosa disponível'],
    ),
    (
        '06_soneca',
        SHOTS_PLAYSTORE / '07-snooze.png',
        '#062c2b',
        'Soneca e\nvibração',
        ['Soneca de 5 minutos', 'Até 3 vezes por alarme', 'Vibração opcional'],
    ),
]


def font(weight, size):
    if weight == 'display':
        return ImageFont.truetype(str(FONTS / 'CalSans-Regular.ttf'), size)
    return ImageFont.truetype(str(FONTS / f'onest_{weight}.ttf'), size)


def rounded(size, radius):
    mask = Image.new('L', (size[0] * 4, size[1] * 4), 0)
    ImageDraw.Draw(mask).rounded_rectangle(
        (0, 0, mask.width - 1, mask.height - 1), radius * 4, fill=255
    )
    return mask.resize(size, Image.Resampling.LANCZOS)


def circle(size):
    mask = Image.new('L', (size * 4, size * 4), 0)
    ImageDraw.Draw(mask).ellipse((0, 0, size * 4 - 1, size * 4 - 1), fill=255)
    return mask.resize((size, size), Image.Resampling.LANCZOS)


def watch(shot_path, d):
    """Relógio redondo com pulseira; d é o diâmetro da tela."""
    s = 4
    D, ring, strap = d * s, round(d * 0.07) * s, round(d * 0.6) * s
    case = D + 2 * ring
    w, h = case + 8 * s, round(case * 1.75)
    img = Image.new('RGBA', (w, h), (0, 0, 0, 0))
    g = ImageDraw.Draw(img)
    cx, cy = w // 2, h // 2
    g.rounded_rectangle((cx - strap // 2, 0, cx + strap // 2, h), strap // 5, fill='#1d2224')
    g.rectangle(
        (cx + case // 2 - 2 * s, cy - case // 9, cx + case // 2 + 7 * s, cy + case // 9),
        fill='#4b5357',
    )
    g.ellipse((cx - case // 2, cy - case // 2, cx + case // 2, cy + case // 2), fill='#2f3538')
    g.ellipse(
        (cx - case // 2 + 3 * s, cy - case // 2 + 3 * s, cx + case // 2 - 3 * s, cy + case // 2 - 3 * s),
        fill='#121516',
    )
    img = img.resize((w // s, h // s), Image.Resampling.LANCZOS)
    screen = Image.open(shot_path).convert('RGBA').resize((d, d), Image.Resampling.LANCZOS)
    img.paste(screen, (img.width // 2 - d // 2, img.height // 2 - d // 2), circle(d))
    return img


def put(canvas, device, center):
    xy = (center[0] - device.width // 2, center[1] - device.height // 2)
    shadow = Image.new('L', canvas.size, 0)
    shadow.paste(device.getchannel('A').point(lambda a: a * 90 // 255), (xy[0], xy[1] + 24))
    canvas.paste((0, 24, 24), mask=shadow.filter(ImageFilter.GaussianBlur(28)))
    canvas.paste(device, xy, device)


def text(draw, xy, value, face, color, right=None, anchor='lm'):
    limit = right or draw.im.size[0] - 60
    if anchor == 'lm':
        assert xy[0] + draw.textlength(value, font=face) <= limit, f'texto não cabe: {value}'
    draw.text(xy, value, font=face, fill=color, anchor=anchor)


def icon(canvas, xy, size):
    art = Image.open(ICON).convert('RGB').resize((size, size), Image.Resampling.LANCZOS)
    canvas.paste(art, xy, rounded((size, size), size // 4))


def play_slide(name, shot_path, bg, title, bullets):
    canvas = Image.new('RGB', (W, H), bg)
    draw = ImageDraw.Draw(canvas)
    dark = bg == '#062c2b'
    ink = '#f3fbff' if dark else INK

    if bullets:
        put(canvas, watch(shot_path, 580), (W // 2, 1270))
        for i, line in enumerate(title.split('\n')):
            text(draw, (90, 185 + i * 96), line, font('display', 82), ink)
        for i, line in enumerate(bullets):
            y = 408 + i * 66
            draw.ellipse((92, y - 6, 104, y + 6), fill=MINT_CYAN if dark else ACCENT_TEXT)
            text(draw, (126, y), line, font('medium', 40), ink)
    else:
        put(canvas, watch(shot_path, 640), (W // 2, 790))
        icon(canvas, (90, 1595), 190)
        text(draw, (312, 1650), 'Acordaí', font('display', 74), ink)
        text(draw, (314, 1742), 'Despertador para Wear OS.', font('medium', 36), ink)

    canvas.save(PLAY_OUT / f'{name}.png')


def feature_graphic():
    """Recurso gráfico da Play Store em 1024x500 a partir do layout 1600x800."""
    size = (1600, 800)
    ramp = Image.linear_gradient('L').resize((1800, 1800)).rotate(45).crop((100, 500, 1700, 1300)).resize(size)
    canvas = Image.composite(Image.new('RGB', size, TEAL), Image.new('RGB', size, NAVY), ramp)

    devices = (
        (SHOTS_PLAYSTORE / '02-alarms.png', 9, (985, 445), 520),
        (SHOTS_PLAYSTORE / '05-days.png', -9, (1445, 445), 520),
        (SHOTS_PLAYSTORE / '01-ringing.png', 0, (1215, 405), 640),
    )
    for shot_path, angle, center, height in devices:
        device = watch(shot_path, round(height * 0.52))
        device = device.resize((device.width * height // device.height, height), Image.Resampling.LANCZOS)
        if angle:
            device = device.rotate(angle, expand=True, resample=Image.Resampling.BICUBIC)
        xy = (center[0] - device.width // 2, center[1] - device.height // 2)
        shadow = Image.new('L', size, 0)
        shadow.paste(device.getchannel('A').point(lambda a: a * 115 // 255), (xy[0], xy[1] + 18))
        canvas.paste((0, 10, 18), mask=shadow.filter(ImageFilter.GaussianBlur(22)))
        canvas.paste(device, xy, device)

    draw = ImageDraw.Draw(canvas)
    icon(canvas, (90, 128), 150)
    text(draw, (270, 203), 'Acordaí', font('display', 84), '#ffffff', 840)
    text(draw, (90, 358), 'Despertador para Wear OS.', font('bold', 42), '#ffffff', 840)
    for i, line in enumerate(('Alarmes, soneca e toques direto no relógio,', 'sem precisar do celular.')):
        text(draw, (90, 418 + i * 38), line, font('regular', 26), '#d8f4fc', 840)

    chips_rows = (('Sem celular', 'Soneca', 'Toques'), ('Vibração', '100% local'))
    for row, chips in enumerate(chips_rows):
        x, y = 90, 535 + row * 70
        for chip in chips:
            width = int(draw.textlength(chip, font=font('semibold', 26))) + 44
            draw.rounded_rectangle((x, y, x + width, y + 52), 26, fill='#ffffff')
            text(draw, (x + 22, y + 26), chip, font('semibold', 26), ACCENT_TEXT, 840)
            x += width + 14

    canvas.resize((1024, 512), Image.Resampling.LANCZOS).crop((0, 6, 1024, 506)).save(
        PLAY_OUT / 'feature-graphic.png'
    )


def main():
    PLAY_OUT.mkdir(parents=True, exist_ok=True)
    for args in SLIDES:
        play_slide(*args)
    feature_graphic()
    print(f'Geradas {len(SLIDES)} capturas (1080x1920) e feature-graphic.png (1024x500) em {PLAY_OUT}/')


if __name__ == '__main__':
    main()
