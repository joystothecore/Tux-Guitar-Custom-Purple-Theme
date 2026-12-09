"""Generate the TuxGuitar Purple skin and Windows default CFG from design/tokens.json."""
from pathlib import Path
import json
import shutil
import subprocess
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
TOKENS_FILE = ROOT / "design" / "tokens.json"
SRC_SKIN = ROOT / "desktop" / "TuxGuitar" / "share" / "skins" / "Symbolic-dark"
DST_SKIN = ROOT / "desktop" / "TuxGuitar" / "share" / "skins" / "Purple"
DIST_CFG = ROOT / "desktop" / "build-scripts" / "tuxguitar-windows-swt-x86_64" / "dist" / "tuxguitar.cfg"

# Non-monochrome brand/preview images copied as-is
PRESERVE_ORIGINAL = {"icon.png", "skin-preview.png", "splash.png"}


def hex_to_rgb(h: str) -> tuple[int, int, int]:
    h = h.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16))


def rgb_str(h: str) -> str:
    r, g, b = hex_to_rgb(h)
    return f"{r},{g},{b}"


def get_skin_symlinks() -> set[str]:
    out = subprocess.check_output(
        ["git", "ls-files", "-s", "desktop/TuxGuitar/share/skins/Symbolic-dark"],
        cwd=ROOT,
        text=True,
    )
    links = set()
    for line in out.splitlines():
        if line.startswith("120000 "):
            links.add(Path(line.split("\t", 1)[1]).name)
    return links


def resolve_symlink_image(src_file: Path) -> Path:
    current = src_file
    seen = set()
    while current not in seen:
        seen.add(current)
        data = current.read_bytes()
        if data[:8] == b"\x89PNG\r\n\x1a\n":
            return current
        target = data.decode("utf-8").strip()
        current = (current.parent / target).resolve()
    raise ValueError(f"Could not resolve PNG symlink: {src_file}")


def recolor_monochrome_png(src_path: Path, dst_path: Path, target_rgb: tuple[int, int, int]) -> None:
    im = Image.open(src_path).convert("RGBA")
    pixels = list(im.getdata())
    # Find max luminance among visible pixels to preserve relative shading (e.g., muted/disabled/hover variants)
    visible_lums = [
        (0.299 * r + 0.587 * g + 0.114 * b)
        for (r, g, b, a) in pixels
        if a > 10
    ]
    max_lum = max(visible_lums) if visible_lums else 255.0
    if max_lum < 1.0:
        max_lum = 255.0

    tr, tg, tb = target_rgb
    new_pixels = []
    for r, g, b, a in pixels:
        if a == 0:
            new_pixels.append((0, 0, 0, 0))
        else:
            lum = 0.299 * r + 0.587 * g + 0.114 * b
            scale = min(1.0, lum / max_lum)
            # Keep very dark pixels proportional while mapping bright icon strokes to exact target_rgb
            nr = int(round(tr * scale))
            ng = int(round(tg * scale))
            nb = int(round(tb * scale))
            new_pixels.append((nr, ng, nb, a))

    out = Image.new("RGBA", im.size)
    out.putdata(new_pixels)
    out.save(dst_path, "PNG")


def write_skin_info() -> None:
    info = """name=Purple
author=TuxGuitar Purple Edition (based on Symbolic-dark by GNOME / TuxGuitar contributors)
version=1.0
date=2026-12-09
description=VS Code style purple dark theme for TuxGuitar Windows x64 SWT
"""
    (DST_SKIN / "skin.info").write_text(info, encoding="utf-8")


def write_skin_prop(t: dict[str, str]) -> None:
    prop = f"""# TuxGuitar Purple Edition v1.2 skin properties (generated from design/tokens.json)
# tracks table configurable colors: R,G,B
table.even-line.background={rgb_str(t['toolbar_background'])}
table.even-line.foreground={rgb_str(t['primary_text'])}
table.odd-line.background={rgb_str(t['sidebar_background'])}
table.odd-line.foreground={rgb_str(t['primary_text'])}
table.cell.background={rgb_str(t['sidebar_background'])}
table.cell.rest-measure={rgb_str(t['rest_measure_fill'])}
table.measure.separator={rgb_str(t['measure_separator'])}
#
widget.sidebar.backgroundColor={rgb_str(t['sidebar_background'])}
widget.sidebar.cardBackgroundColor={rgb_str(t['sidebar_card_background'])}
widget.sidebar.foregroundColor={rgb_str(t['secondary_text'])}
#
widget.mixer.backgroundColor={rgb_str(t['mixer_background'])}
widget.mixer.foregroundColor={rgb_str(t['primary_text'])}
widget.mixer.valueForegroundColor={rgb_str(t['secondary_text'])}
widget.mixer.trackInactiveColor={rgb_str(t['mixer_track_inactive'])}
widget.mixer.trackActiveColor={rgb_str(t['mixer_track_active'])}
widget.mixer.handleColor={rgb_str(t['mixer_handle'])}
#
widget.chordEditor.backgroundColor={rgb_str(t['sidebar_background'])}
widget.chordEditor.foregroundColor={rgb_str(t['primary_text'])}
widget.chordEditor.selectionColor={rgb_str(t['selected_surface'])}
widget.chordEditor.tonicColor={rgb_str(t['accent'])}
#
widget.bendEditor.backgroundColor={rgb_str(t['sidebar_background'])}
widget.bendEditor.border={rgb_str(t['border'])}
widget.bendEditor.bendPoint={rgb_str(t['accent'])}
widget.bendEditor.bendLine={rgb_str(t['score_line'])}
#
widget.bendEditor.line.1={rgb_str(t['score_line'])}
widget.bendEditor.line.2={rgb_str(t['active_note'])}
widget.bendEditor.line.3={rgb_str(t['accent'])}
#
widget.printPreview.backgroundColor=${{uiWidgetBackground}}
#
widget.transport.backgroundColor={rgb_str(t['toolbar_background'])}
widget.transport.foregroundColor={rgb_str(t['active_note'])}
widget.transport.pillBackgroundColor={rgb_str(t['sidebar_background'])}
widget.transport.pillBorderColor={rgb_str(t['border'])}
"""
    (DST_SKIN / "skin.prop").write_text(prop, encoding="utf-8")


def write_dist_cfg(t: dict[str, str], s: dict[str, object]) -> None:
    cfg = f"""# TuxGuitar Purple Edition default Windows SWT configuration
# Generated from design/tokens.json
font.main-toolbar.timestamp=Courier,18.0,false,false
display.exclude-scrollbars=true
skin=Purple
skin.dark-mode.auto=false
color.background={rgb_str(t['main_background'])}
color.background.playing={rgb_str(t['playback_highlight'])}
color.foreground={rgb_str(t['primary_text'])}
color.line={rgb_str(t['score_line'])}
color.score.note={rgb_str(t['primary_text'])}
color.tab.note={rgb_str(t['primary_text'])}
color.play.note={rgb_str(t['active_note'])}
color.selection={rgb_str(t['selection_fill'])}
color.measure.number={rgb_str(t['secondary_text'])}
color.caret.alpha={s['caret_alpha']}
color.caret.voice.current={rgb_str(str(s['caret_voice_current']))}
color.caret.voice.other={rgb_str(str(s['caret_voice_other']))}
color.invalid.entry={rgb_str(str(s['invalid_entry']))}
color.line.invalid={rgb_str(str(s['line_invalid']))}
color.loop.s.marker={rgb_str(str(s['loop_start_marker']))}
color.loop.e.marker={rgb_str(str(s['loop_end_marker']))}
fretboard.color.background={rgb_str(t['sidebar_background'])}
fretboard.color.fret-point={rgb_str(t['secondary_text'])}
fretboard.color.note={rgb_str(t['accent'])}
fretboard.color.scale={rgb_str(t['selected_surface'])}
fretboard.color.string={rgb_str(t['default_icon'])}
fretboard.color.tonic={rgb_str(t['active_note'])}
fretboard.preview-note-color={rgb_str(t['score_line'])}
matrix.color.border={rgb_str(t['border'])}
matrix.color.foreground={rgb_str(t['primary_text'])}
matrix.color.line-1={rgb_str(t['main_background'])}
matrix.color.line-2={rgb_str(t['sidebar_background'])}
matrix.color.line-3={rgb_str(t['secondary_surface'])}
matrix.color.note={rgb_str(t['accent'])}
matrix.color.play-note={rgb_str(t['active_note'])}
matrix.color.position={rgb_str(t['primary_text'])}
piano.color.natural-key={rgb_str(t['primary_text'])}
piano.color.not-natural-key={rgb_str(t['sidebar_background'])}
piano.color.not-playable={rgb_str(t['score_line'])}
piano.color.note={rgb_str(t['accent'])}
piano.color.octave-number={rgb_str(t['secondary_text'])}
piano.color.scale={rgb_str(t['selected_surface'])}
"""
    DIST_CFG.write_text(cfg, encoding="utf-8")


def main() -> None:
    data = json.loads(TOKENS_FILE.read_text(encoding="utf-8"))
    tokens = data["tokens"]
    semantic = data["semantic"]

    if DST_SKIN.exists():
        shutil.rmtree(DST_SKIN)
    DST_SKIN.mkdir(parents=True)

    icon_rgb = hex_to_rgb(tokens["default_icon"])
    clef_rgb = hex_to_rgb(tokens["primary_text"])
    symlinks = get_skin_symlinks()

    preserved = 0
    recolored = 0
    resolved_clefs = 0

    for src_file in sorted(SRC_SKIN.glob("*.png")):
        dst_file = DST_SKIN / src_file.name
        if src_file.name in PRESERVE_ORIGINAL:
            shutil.copy2(src_file, dst_file)
            preserved += 1
        elif src_file.name in symlinks:
            real_png = resolve_symlink_image(src_file)
            recolor_monochrome_png(real_png, dst_file, clef_rgb)
            resolved_clefs += 1
        else:
            recolor_monochrome_png(src_file, dst_file, icon_rgb)
            recolored += 1

    write_skin_info()
    write_skin_prop(tokens)
    write_dist_cfg(tokens, semantic)

    print(
        f"Purple skin generated at {DST_SKIN}: "
        f"{recolored} icons recolored to {tokens['default_icon']}, "
        f"{resolved_clefs} clefs resolved & recolored to {tokens['primary_text']}, "
        f"{preserved} original assets preserved. Total PNGs: {recolored + resolved_clefs + preserved}."
    )
    print(f"Updated Windows dist CFG: {DIST_CFG}")


if __name__ == "__main__":
    main()
