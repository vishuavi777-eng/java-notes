"""Repository-wide source audit. Does not replace a strict MkDocs build."""
from collections import Counter, defaultdict
from pathlib import Path
import re
import unicodedata
import xml.etree.ElementTree as ET
import yaml

ROOT = Path(__file__).resolve().parents[1]
DOCS = ROOT / "docs"
CONFIG = yaml.safe_load((ROOT / "mkdocs.yml").read_text())

def flatten(value):
    if isinstance(value, list):
        for item in value:
            yield from flatten(item)
    elif isinstance(value, dict):
        for item in value.values():
            yield from flatten(item)
    else:
        yield value

def strip_fences(text):
    return re.sub(r"(?ms)^ {0,3}(```+|~~~+)[^\n]*\n.*?^ {0,3}\1[ \t]*$", "", text)

def slug(text):
    text = re.sub(r"<[^>]+>", "", text)
    text = unicodedata.normalize("NFKD", text).encode("ascii", "ignore").decode()
    text = re.sub(r"[^\w\s-]", "", text).strip().lower()
    return re.sub(r"[-\s]+", "-", text)

def anchors(text):
    result = set(re.findall(r"""\bid=["']([^"']+)["']""", text))
    result.update(re.findall(r"\{#([^ }]+)", text))
    seen = Counter()
    for line in re.findall(r"^#{1,6}\s+(.+)$", text, re.M):
        anchor = slug(re.sub(r"\s+#+$", "", line))
        n = seen[anchor]
        result.add(anchor if not n else f"{anchor}_{n}")
        seen[anchor] += 1
    return result

def main():
    files = sorted(DOCS.rglob("*.md"))
    sources = {p.resolve(): strip_fences(p.read_text()) for p in files}
    refs = set(str(p.relative_to(DOCS)) for p in files)
    nav = list(flatten(CONFIG["nav"]))
    errors = []
    generated = {"chatgpt/index.md"}  # Existing hook removes entry when no archive files exist.
    errors += [f"Unlisted page: {p}" for p in sorted(refs-set(nav))]
    errors += [f"Missing nav target: {p}" for p in sorted(set(nav)-refs-generated)]
    errors += [f"Duplicate nav target: {p}" for p,n in Counter(nav).items() if n != 1]
    anchor_cache = {p: anchors(text) for p,text in sources.items()}
    links = 0
    for p,text in sources.items():
        for relative in re.findall(r"\]\(([^)\s]+)\)", text):
            if relative.startswith(("http:", "https:", "mailto:", "tel:")):
                continue
            links += 1
            target, _, fragment = relative.partition("#")
            dest = (p.parent/target).resolve() if target else p
            if not dest.exists():
                errors.append(f"Missing link: {p.relative_to(DOCS)} -> {relative}")
            elif fragment and dest in anchor_cache and fragment not in anchor_cache[dest]:
                errors.append(f"Check fragment: {p.relative_to(DOCS)} -> {relative}")
    by_content = defaultdict(list)
    for p in files:
        by_content[p.read_bytes()].append(p.relative_to(DOCS))
    for dupe in by_content.values():
        if len(dupe) > 1:
            errors.append(f"Exact duplicate pages: {dupe}")
    svgs = sorted(DOCS.rglob("*.svg"))
    for p in svgs:
        try: ET.parse(p)
        except ET.ParseError as e: errors.append(f"Invalid SVG {p}: {e}")
    checklist_targets = []
    for p in sorted((DOCS/"study-tracker").glob("*-progress.md")):
        checklist_targets.extend((p.parent/m).resolve() for m in re.findall(r"^- \[[ xX]\].*?\]\(([^)]+\.md)\)",p.read_text(),re.M))
    content_roots = ("java","spring","rest-api","sql-mysql","microservices","redis-caching","messaging","design-patterns","solid-principles","backend-system-design","dsa","java-coding-problems","genai","docker-ci-cd","interview-preparation","behavioral-interview")
    expected = {p.resolve() for p in files if p.relative_to(DOCS).parts[0] in content_roots and p.name != "index.md"}
    for p in sorted(expected-set(checklist_targets)):
        errors.append(f"Untracked topic: {p.relative_to(DOCS)}")
    print(f"{len(files)} Markdown files, {len(nav)} nav entries ({len(generated)} conditional), {links} relative links, {len(svgs)} SVGs")
    print(f"{len(checklist_targets)} checklist references, {len(set(checklist_targets))} unique targets; all {len(expected)} non-index curriculum/answer pages tracked")
    if errors:
        raise SystemExit("\n".join(errors))
    print("Source audit passed. Anchor calculation is approximate; rendered-site validation still required.")

if __name__ == "__main__":
    main()
