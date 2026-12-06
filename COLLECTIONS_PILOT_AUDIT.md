# Milestone 1 — Java Collections Framework: coverage audit and pilot

## Scope and inputs

- Existing Collections module on the refactoring branch: six pages under docs/java/collections-framework plus docs/java/15-collections-framework-part-2.md.
- Supplied docs.zip: baseline copy of those pages (13,302 whitespace-delimited words).
- Supplied gpt-notes.zip: Multithreading masterclass contains concurrent collections, CHM, copy-on-write and blocking queue explanations. No dedicated Collections transcript is present; the original Collections pages themselves contain the relevant extracted conversation. Preserve the concepts, not the dialogue.
- Java SE 17 API, Oracle generics tutorial and OpenJDK 17 implementation references cited throughout the revised pages.
- Scope is Collections and linked navigation/revision/tracker only. Duplicated explanations under Multithreading / Technical Interview Prep remain pending that module's audit.

## Concept-level coverage

Status refers to the old Collections pages, not to all site pages. "Covered" means the concept has an explanatory location in the revised pilot; it does not claim every API or implementation class is covered exhaustively.

| Concept | Baseline observation | Pilot status / canonical page |
|---|---|---|
| Interface hierarchy and Collection vs Map | Present; Iterator explanation omitted default methods | Covered — index |
| Ordering, nulls and duplicates | Present but generalized map equality | Covered — index, HashSet, HashMap, sorted |
| ArrayList backing storage and capacity | Present, dialogue and repeated dry runs | Covered — arraylist-internals |
| Lazy allocation, explicit zero, small capacity | Present with contradictory table labeling | Covered — arraylist-internals |
| Amortization, resize and shifting | Present | Covered — arraylist-internals |
| remove overloads, trim/ensure capacity, RandomAccess | Limited | Covered — arraylist-internals |
| Doubly linked nodes and first/last | Present | Covered — linkedlist-internals |
| Indexed traversal vs positioned iterator | Partial | Covered — linkedlist-internals |
| Vector / Stack / Hashtable | Listed, limited treatment | Covered — queues-and-deques, hashmap-internals |
| Queue/Deque API, circular array, min-heap | Listed in hierarchy; missing dedicated coverage | Covered — queues-and-deques |
| PriorityQueue comparator, top K | Missing dedicated example | Covered — queues-and-deques |
| HashSet backing map and dummy value | Present | Covered — hashset-internals |
| Equality/hash contract and collisions | Contradictory response on equal keys with unequal hash | Corrected — hashset-internals |
| Mutable key and identity | Limited | Covered with example — hashset-internals |
| LinkedHashSet insertion order | Listed, limited | Covered — hashset-internals |
| HashMap nodes, spread hash, bucket mask | Present | Covered — hashmap-internals |
| HashMap put/get and null | Present, repeated | Covered — hashmap-internals |
| Capacity, threshold, split during resize | Present | Covered with worked split — hashmap-internals |
| Treeification threshold and worst case | Contradictory 8/9 trigger and unconditional O(log n) | Corrected — hashmap-internals |
| Map methods compute, merge, conditional insert | Limited | Covered — hashmap-internals |
| LinkedHashMap access ordering and LRU | Mentioned without full implementation | Covered with runnable example — hashmap-internals |
| Fail-fast, modCount, iterator remove | Present | Covered — sorted/iteration page |
| Structural vs nonstructural and non-guaranteed CME | Needs qualification | Covered — sorted/iteration page |
| TreeMap/TreeSet, red-black rules | Present across pages | Consolidated — sorted/iteration page |
| Comparable/Comparator and comparison-zero equality | Present | Covered — sorted/iteration page |
| Comparator overflow, deterministic tie breaks | Partial | Covered — sorted/iteration page |
| Navigable range queries and backed views | Limited | Covered — sorted/iteration page |
| Complexities across core implementations | Present; Java 21 ArrayList methods unlabelled | Corrected — Part 2 |
| Collections utilities, arrays, binary search | Listed but shallow | Covered — collection-utilities-and-immutability |
| Mutable/fixed-size/unmodifiable/shallow copy | Listed but shallow | Covered with example — collection-utilities-and-immutability |
| Synchronized wrappers and traversal | Partial | Covered — collection-utilities-and-immutability |
| Specialized collections | Limited | Covered at reference depth — collection-utilities-and-immutability |
| ConcurrentHashMap Java 7 vs 8+, CAS/bin updates | Present, dialogue | Covered — concurrent-collections |
| Atomic per-key operations and resize assistance | Partial | Covered — concurrent-collections |
| Weak consistency vs snapshots | Limited | Covered — concurrent-collections, sorted/iteration |
| CopyOnWriteArrayList and concurrent queues | In separate multithreading topic | Covered — concurrent-collections |
| Type-safe generic classes/methods and boxing | Present | Covered — generics |
| Invariance, wildcard unknown type, PECS | Present, repetitive | Covered — generics |
| Erasure and bridge methods | Present; runtime metadata qualification needed | Covered — generics |
| Generic construction, arrays, heap pollution | Present; old example did not populate inner list | Corrected with expected ClassCastException — generics |

## Compatibility and verification

- Seven existing page paths preserved. Four new pages added under the existing Java Collections navigation; no URL renames, no changes to the JavaScript features or deployment settings.
- Existing tracker checkbox order preserved; four new items appended at the end to avoid shifting index-based storage keys.
- Java quick revision updated and links to the canonical pages.
- Two original vector diagrams for ArrayList growth and HashMap resizing; no Mermaid configuration added.
- Strict MkDocs build passed on a shallow clone of the actual refactoring branch, with its real configuration, hooks and static assets. The clone does not include the externally supplied transcripts under the hook's expected path; archived-transcript rendering was not independently tested. No archive hook changes.
- Thirty-three Java example snippets compiled using the JDK 21 compiler with source/target 17 and executed on JDK 21; fragments supplied with enclosing classes/imports and necessary context. Verified annotated stdout and expected ClassCastException. The runtime does not provide a full JDK 17 toolchain or release API signatures; JDK 17 implementation/API claims were checked against the cited documentation/source rather than asserted as native runtime tests.
- No internal Markdown links to old Collections heading anchors were found in the branch. Existing page URLs preserved; external deep links to rewritten headings may need updating.
- Existing cross-module duplicate notes and broader question bank content will be reviewed during later milestones. No browser/manual study tracker test claimed.

## Review status

Pilot ready for owner review; do not merge or deploy before approval. No other technical modules were refactored.
