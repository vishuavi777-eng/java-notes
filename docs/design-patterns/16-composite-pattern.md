# Composite Pattern

**Intent:** represent part-whole trees so clients can treat a leaf and composite through one interface.

~~~java
interface WorkItem { int estimatedMinutes(); }
record TaskLeaf(int minutes) implements WorkItem {
    public int estimatedMinutes() { return minutes; }
}
record TaskGroup(List<WorkItem> children) implements WorkItem {
    TaskGroup { children = List.copyOf(children); }
    public int estimatedMinutes() {
        return children.stream().mapToInt(WorkItem::estimatedMinutes).sum();
    }
}
~~~

A report totals a leaf or a group recursively. Define tree ownership, avoid cycles (especially mutable graphs), distinguish leaf-only operations, and bound depth. Do not confuse aggregation of tree nodes with Decorator (one wrapped component).

**Interview answer:** Composite lets a tree of parts and groups expose one operation uniformly, e.g. folder size or task group effort.
