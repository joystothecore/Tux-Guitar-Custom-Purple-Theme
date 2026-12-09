"""Export a pinned desktop build tree with real file contents for Git symlinks."""
from pathlib import Path
import shutil
import subprocess
import sys
import zipfile

ROOT = Path(__file__).resolve().parents[1]
ref = sys.argv[1] if len(sys.argv) > 1 else "2026-11-29-tuxguitar-next"
commit = subprocess.check_output(["git", "rev-parse", "--verify", f"{ref}^{{commit}}"], cwd=ROOT, text=True).strip()
work = ROOT / ".work"
stage = work / ("src-" + commit[:8])
if stage.exists():
    sys.exit(f"Use the existing stage or select a fresh commit: {stage}")
work.mkdir(exist_ok=True)
archive = work / f"source-{commit[:8]}.zip"
# The editor's SVG authoring tree is independent of the packaged runtime skins.
paths = ["common", "desktop", "docs", "misc/tuxguitar.tg", "AUTHORS", "CHANGES", "INSTALL.md", "README.md", "SECURITY.md",
         ":(exclude)desktop/TuxGuitar/src-skins"]
subprocess.run(["git", "archive", "--format=zip", "-o", str(archive), commit, "--", *paths], cwd=ROOT, check=True)
stage.mkdir()
links = {}
with zipfile.ZipFile(archive) as z:
    for entry in z.infolist():
        dest = (stage / entry.filename).resolve()
        if not dest.is_relative_to(stage):
            raise ValueError(entry.filename)
        if entry.is_dir():
            dest.mkdir(exist_ok=True, parents=True)
        elif (entry.external_attr >> 16) & 0o170000 == 0o120000:
            links[dest] = (dest.parent / z.read(entry).decode()).resolve()
        else:
            dest.parent.mkdir(exist_ok=True, parents=True)
            with z.open(entry) as source, dest.open("wb") as output:
                shutil.copyfileobj(source, output)
for dest, target in links.items():
    seen = {dest}
    while target in links and target not in seen:
        seen.add(target)
        target = links[target]
    if target in seen or not target.is_relative_to(stage) or not target.is_file():
        raise ValueError(f"Unresolved link {dest} -> {target}")
    shutil.copyfile(target, dest)
print(f"{stage} ({len(links)} resolved file links)")
