"""Build standalone portable package for TuxGuitar Purple Edition v1.2.0 with bundled JRE and native EXE launcher."""
from pathlib import Path
import shutil
import subprocess
import sys
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
SRC_PKG = ROOT / ".work" / "releases" / "v1.2-final-windows-swt-x86_64"
OUT_DIR = Path(sys.argv[1]) if len(sys.argv) > 1 else Path(r"C:\Users\ASUS\TuxGuitar-Purple-v1.2.0")

JBR_HOME = Path(r"C:\Users\ASUS\.jdks\jbr-21.0.11")
JLINK = JBR_HOME / "bin" / "jlink.exe"
MINGW_BIN = ROOT / ".work" / "tools" / "mingw64" / "bin"
GCC = MINGW_BIN / "gcc.exe"
WINDRES = MINGW_BIN / "windres.exe"

LAUNCHER_DIR = ROOT / "tools" / "launcher"
ICON_PNG = ROOT / "desktop" / "TuxGuitar" / "share" / "skins" / "Purple" / "icon.png"
ICON_ICO = LAUNCHER_DIR / "tuxguitar-purple.ico"

JRE_MODULES = ",".join([
    "java.base",
    "java.datatransfer",
    "java.desktop",
    "java.instrument",
    "java.logging",
    "java.management",
    "java.naming",
    "java.net.http",
    "java.prefs",
    "java.scripting",
    "java.sql",
    "java.xml",
    "jdk.charsets",
    "jdk.crypto.ec",
    "jdk.localedata",
    "jdk.unsupported",
    "jdk.zipfs",
])


def build_icon() -> None:
    im = Image.open(ICON_PNG).convert("RGBA")
    im.save(ICON_ICO, format="ICO", sizes=[(16, 16), (24, 24), (32, 32), (48, 48), (64, 64), (96, 96)])
    print(f"Generated icon: {ICON_ICO}")


def build_launcher(out_exe: Path) -> None:
    rc_file = LAUNCHER_DIR / "tuxguitar_purple_launcher.rc"
    res_obj = ROOT / ".work" / "tmp" / "tuxguitar_purple_launcher.res.o"
    c_file = LAUNCHER_DIR / "tuxguitar_purple_launcher.c"
    res_obj.parent.mkdir(parents=True, exist_ok=True)

    subprocess.run([str(WINDRES), str(rc_file), "-O", "coff", "-o", str(res_obj)], cwd=LAUNCHER_DIR, check=True)
    subprocess.run([
        str(GCC),
        "-O2",
        "-Wall",
        "-mwindows",
        "-municode",
        str(c_file),
        str(res_obj),
        "-o",
        str(out_exe),
        "-lshell32",
        "-luser32",
    ], cwd=LAUNCHER_DIR, check=True)
    print(f"Built native GUI launcher: {out_exe} ({out_exe.stat().st_size} bytes)")


def build_jre(jre_dir: Path) -> None:
    if jre_dir.exists():
        shutil.rmtree(jre_dir)
    subprocess.run([
        str(JLINK),
        "--add-modules", JRE_MODULES,
        "--output", str(jre_dir),
        "--strip-debug",
        "--no-header-files",
        "--no-man-pages",
        "--compress=zip-6",
    ], check=True)
    print(f"Bundled self-contained JRE at: {jre_dir}")


def main() -> None:
    if not SRC_PKG.exists():
        sys.exit(f"Source v1.2 build not found: {SRC_PKG}")
    if OUT_DIR.exists():
        shutil.rmtree(OUT_DIR)
    shutil.copytree(SRC_PKG, OUT_DIR)

    # Remove stock un-isolated launchers so TuxGuitar-Purple.exe is the clean entry point
    for legacy in ("tuxguitar.exe", "tuxguitar.bat"):
        p = OUT_DIR / legacy
        if p.exists():
            p.unlink()

    build_icon()
    build_jre(OUT_DIR / "jre")
    build_launcher(OUT_DIR / "TuxGuitar-Purple.exe")

    # Pre-create isolated profile folders
    for sub in ("config", "user-share", "tmp", "home"):
        (OUT_DIR / "profile" / sub).mkdir(parents=True, exist_ok=True)

    print(f"Standalone portable package ready: {OUT_DIR}")


if __name__ == "__main__":
    main()
