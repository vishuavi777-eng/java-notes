# Iterator Pattern

**Intent:** traverse elements without exposing collection representation. Java Iterable produces an Iterator; enhanced for uses it.

~~~java
Iterator<String> iterator = tasks.iterator();
while (iterator.hasNext()) {
    String title = iterator.next();
    if (title.isBlank()) iterator.remove(); // only if iterator supports it
}
~~~

next throws NoSuchElementException when exhausted. remove is optional; fail-fast behavior in many collections is best-effort bug detection, not concurrent synchronization. Concurrent collections can offer weakly consistent/snapshot traversal. For remote paginated queries expose cursor or page semantics rather than pretending all elements fit memory.

**Interview answer:** Iterator separates traversal from storage and preserves a uniform contract; verify mutation and concurrency semantics.
