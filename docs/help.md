# Help

<span data-hide-page-complete="true"></span>

## Study and interview workflow

- [Homepage](index.md) — choose a learning track.
- [Quick Revision](quick-revision/index.md) — concise answers.
- [Interview Practice](interview-practice/index.md) — active recall with confidence.
- [Study Tracker](study-tracker/index.md) — linked completion and progress backup.

Progress is stored in this browser. Export a backup before changing browser, device or site origin; import it from Study Tracker. Reorganizing navigation does not move topic URLs or change question IDs.

## Commands

From the source repository, use an isolated Python environment:

```sh
python3 -m venv .venv
. .venv/bin/activate
python -m pip install -r requirements.txt
mkdocs build --strict
mkdocs serve
```

Generated output is in site/. The project uses MkDocs Material, search, the existing archive hook and local study/practice scripts. The strict build should pass before any production publication.

After approval, the repository's established release process can publish the verified build. Do not execute gh-deploy merely to preview; it publishes to the deployment branch.
