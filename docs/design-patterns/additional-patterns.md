# Additional GoF patterns

These are lower-priority for Java backend interviews but complete the 23-pattern catalog.

| Pattern | Category | Intent | Example |
| --- | --- | --- | --- |
| Flyweight | Structural | Share immutable intrinsic state among many objects; pass extrinsic state separately | Reuse immutable status metadata for thousands of task views |
| Mediator | Behavioral | Centralize interaction rules between peers rather than every peer calling every other | Allocation coordinator mediates task queue and capacity manager |
| Memento | Behavioral | Capture restorable private state without leaking representation | Immutable draft snapshot before editing |
| Visitor | Behavioral | Add operations to a stable element hierarchy through double dispatch | Export/count different task node types |
| Interpreter | Behavioral | Represent grammar rules as objects that evaluate expressions | Small validated boolean eligibility-rule tree |

## Flyweight

~~~java
record StatusStyle(String label, String color) {}
Map<String, StatusStyle> styles = Map.of("OPEN", new StatusStyle("Open", "blue"));
~~~

Each task references shared style; task ID and dates remain extrinsic. Shared mutable state would be unsafe; bound any cache of dynamic keys.

## Mediator

A coordinator receives an assignment request and decides interactions between queue, worker pool and audit. Avoid a God mediator; partition responsibility and enforce durable transactions at appropriate boundaries.

## Memento

~~~java
record DraftSnapshot(String title, List<String> tags) {
    DraftSnapshot { tags = List.copyOf(tags); }
}
~~~

Restore by creating a valid draft from snapshot. Keep history bounded and protect sensitive data. A memento is not a distributed rollback.

## Visitor

~~~java
interface Node { void accept(NodeVisitor visitor); }
interface NodeVisitor { void visit(TaskNode task); }
record TaskNode(String title) implements Node {
    public void accept(NodeVisitor visitor) { visitor.visit(this); }
}
~~~

Each concrete node calls the appropriate overloaded visit method. Adding a new operation is easy; a new element type requires updating visitors. This is useful when element types are stable.

## Interpreter

~~~java
interface Rule { boolean test(Employee employee); }
record And(Rule a, Rule b) implements Rule {
    public boolean test(Employee employee) { return a.test(employee) && b.test(employee); }
}
~~~

Model a small grammar as an expression tree; validate inputs, cap nesting, and never execute arbitrary user code. For large grammars use a tested parser rather than ad hoc interpretation.
