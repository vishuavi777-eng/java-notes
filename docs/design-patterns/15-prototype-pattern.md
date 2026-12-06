# Prototype Pattern

**Intent:** create new objects by copying a configured prototype rather than reconstructing it from scratch.

~~~java
record ReportOptions(String format, List<String> columns) {
    ReportOptions { columns = List.copyOf(columns); }
    ReportOptions copyWithFormat(String format) {
        return new ReportOptions(format, columns);
    }
}
~~~

Use a copy constructor/factory for explicit copy semantics. Object.clone has shallow-copy behavior unless implemented otherwise; mutable nested data needs defensive/deep copying. Java records are shallowly immutable by default. Share genuinely immutable data, but regenerate business identity, timestamps or version when a copy denotes a new entity.

**Interview answer:** Prototype creates a configured copy. I prefer explicit copy methods and define which state is copied, shared or regenerated.
