"""Reject invalid UTF-8 and text already replaced by question marks."""
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
EXTENSIONS = {".java", ".json", ".md", ".py", ".gradle", ".kts", ".toml", ".yml", ".yaml", ".properties"}
files = set(p for p in ROOT.iterdir() if p.is_file() and (p.suffix in EXTENSIONS or p.name == ".editorconfig"))
for directory in ("src", "tools", "docs", "buildSrc/src", ".github"):
    files.update(p for p in (ROOT / directory).rglob("*") if p.is_file() and p.suffix in EXTENSIONS)

errors = []
for path in sorted(files):
    try:
        data = path.read_bytes()
        text = data.decode("utf-8")
        if data.startswith(b"\xef\xbb\xbf"):
            errors.append(f"{path.relative_to(ROOT)}: unexpected UTF-8 BOM")
        for number, line in enumerate(text.splitlines(), 1):
            if re.search(r"\?{3,}|\ufffd", line):
                errors.append(f"{path.relative_to(ROOT)}:{number}: damaged text")
    except UnicodeDecodeError as error:
        errors.append(f"{path.relative_to(ROOT)}: {error}")
if errors:
    raise SystemExit("\n".join(errors))
print(f"PASS UTF-8: {len(files)} text files")
