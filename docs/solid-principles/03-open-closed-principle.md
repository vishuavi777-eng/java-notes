# Open Closed Principle

## Definition

Software components should allow new behavior through stable extension points without repeatedly changing existing core behavior.

## Why It Matters

When allocation policies vary, each change should not force editing and retesting every existing branch.

## Core Example

~~~java
interface AllocationPolicy {
    Employee choose(List<Employee> candidates);
}
final class LeastLoadedPolicy implements AllocationPolicy {
    public Employee choose(List<Employee> candidates) {
        return candidates.stream()
            .min(Comparator.comparingInt(Employee::openTasks)
                .thenComparingLong(Employee::id)).orElseThrow();
    }
}
~~~
Add a highest-skill policy behind the same contract; the assignment workflow still delegates to AllocationPolicy.

## Common Traps

- OCP does not forbid modifying existing code or fixing defects.
- Use extension points at actual variation, not speculative abstractions.
- A registry/composition root may need configuration changes.

## Interview Answer

I isolate variation behind contracts. Adding a new allocation policy should not require changing stable assignment workflow, but I avoid abstractions when a simple switch is enough.

## Quick Revision

- Stable core + known extension points.
- Strategy and composition help.
- Changes are not prohibited.

## Deep Dive

### Practical extension

A Strategy implementation adds business behavior; a factory or injected registry selects it. A new registration can change composition without touching use-case logic. Apply OCP with contract tests; adding an implementation that violates existing expectations breaks LSP even if no existing class was edited. See [Strategy](../design-patterns/04-strategy-pattern.md) and [Factory Method](../design-patterns/02-factory-method-pattern.md).
