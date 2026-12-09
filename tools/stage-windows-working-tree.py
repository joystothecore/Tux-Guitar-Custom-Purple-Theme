"""Stage the current working tree into .work/src-working with Git symlinks resolved to real files."""
from pathlib import Path
import shutil
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
WORK = ROOT / ".work"
STAGE = WORK / (sys.argv[1] if len(sys.argv) > 1 else "src-working")

INCLUDE_ROOTS = [
    "common",
    "desktop",
    "docs",
    "misc/tuxguitar.tg",
    "AUTHORS",
    "CHANGES",
    "INSTALL.md",
    "README.md",
    "SECURITY.md",
]

EXCLUDE_PARTS = {"target", ".git", ".work", "src-skins"}


def get_git_symlinks() -> set[str]:
    out = subprocess.check_output(
        ["git", "ls-files", "-s"], cwd=ROOT, text=True
    )
    symlinks = set()
    for line in out.splitlines():
        if line.startswith("120000 "):
            path = line.split("\t", 1)[1]
            symlinks.add(path.replace("\\", "/"))
    return symlinks


def should_skip(rel_posix: str) -> bool:
    parts = rel_posix.split("/")
    if any(p in EXCLUDE_PARTS for p in parts):
        return True
    return False


def main() -> None:
    if STAGE.exists():
        shutil.rmtree(STAGE)
    STAGE.mkdir(parents=True)

    symlinks = get_git_symlinks()
    deferred_links: dict[Path, Path] = {}
    copied = 0

    for item in INCLUDE_ROOTS:
        src = ROOT / item
        if not src.exists():
            continue
        if src.is_file():
            dst = STAGE / item
            dst.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(src, dst)
            copied += 1
            continue
        for file_path in src.rglob("*"):
            if file_path.is_dir():
                continue
            rel = file_path.relative_to(ROOT)
            rel_posix = rel.as_posix()
            if should_skip(rel_posix):
                continue
            dst = STAGE / rel
            dst.parent.mkdir(parents=True, exist_ok=True)
            if rel_posix in symlinks:
                link_target_str = file_path.read_text(encoding="utf-8").strip()
                target = (dst.parent / link_target_str).resolve()
                deferred_links[dst] = target
            else:
                shutil.copy2(file_path, dst)
                copied += 1

    resolved = 0
    for dst, target in deferred_links.items():
        seen = {dst}
        while target in deferred_links and target not in seen:
            seen.add(target)
            target = deferred_links[target]
        if target in seen or not target.is_relative_to(STAGE) or not target.is_file():
            raise ValueError(f"Unresolved symlink: {dst} -> {target}")
        shutil.copy2(target, dst)
        resolved += 1

    print(f"{STAGE} ({copied} files copied, {resolved} symlinks resolved)")


if __name__ == "__main__":
    main()
