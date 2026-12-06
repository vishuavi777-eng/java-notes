# Technical Notes — repository instructions

## Objective
Maintain a senior Java backend interview knowledge base that teaches concepts before memorization. Prioritize completeness of interview-relevant concepts, technical correctness, clear English, practical implementation, and fast revision.

## Before editing
- Read mkdocs.yml, existing module pages, related quick revision pages and the coverage ledger.
- Read the relevant original learning conversations if available; extract concepts, not conversational filler. Do not publish raw transcripts or personal data.
- Identify canonical pages, missing topics, inaccurate statements and duplicate explanations before rewriting.
- Use Java 17 as the default examples baseline. Label Java 21+ features explicitly. Use the actual Spring Boot version of the sample project; verify compatibility rather than assuming all versions work together.
- Confirm version-sensitive details against official documentation or source code. Do not fabricate sources.

## Content standard
- Use a clear definition, problem, mechanism, worked example, trade-offs, common mistakes and a short spoken interview answer where useful.
- For important topics, explain execution flow step by step, failure handling, relevant configuration and realistic production scenarios.
- Avoid arbitrary word targets. Preserve meaningful concepts, not repeated text. Avoid generic templated filler and raw conversation fragments.
- Use simple English and explicit terminology. Separate API contract from implementation details and qualify complexity claims.
- Keep code practical, complete enough to understand, and consistent with the Employee/Task example project where applicable.
- Use diagrams for complex flows, tables for comparisons, and code blocks for examples. Verify diagram rendering in the actual MkDocs configuration before adopting a new diagram format.
- Each concept has one authoritative deep explanation. Compact notes summarize and link to it; tutorials demonstrate it rather than repeating theory.
- Keep existing URL paths and anchors where possible; do not remove a page until replacement content, links and tracker compatibility are verified.
- Preserve theme, search, study progress, question-bank and practice JavaScript, hooks and deployment behavior unless specifically requested.

## Workflow
1. Inventory module concepts and compare originals, existing pages and official references.
2. Record each concept as adequate, partial, missing, inaccurate, duplicate or not yet reviewed, with evidence and target path.
3. Refactor small coherent batches on a separate branch. Never merge or deploy without approval.
4. Validate examples where possible; run mkdocs build --strict, check internal links, navigation and study/interview features.
5. Report changes, remaining gaps, sources and validation results. Do not call a module complete until its checklist is satisfied.

## Acceptance criteria
All high-priority concepts explained accurately and practically; no unexplained jargon, needless duplication, broken links, incompatible code presented as working, or loss of meaningful source material. Quick notes remain useful for speaking aloud.
