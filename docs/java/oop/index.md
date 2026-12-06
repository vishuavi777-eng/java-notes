# Object-Oriented Programming

## Why OOP?

OOP organizes code around objects with state, behavior and invariants. In a payment service, an account should enforce the rules of a withdrawal rather than expose its balance for arbitrary modification.

| Pillar | Meaning | Example |
|---|---|---|
| Encapsulation | Protect state and enforce invariants | Account validates withdrawals |
| Abstraction | Expose a meaningful contract, hide implementation | PaymentGateway |
| Inheritance | Model a substitutable is-a relationship | SavingsAccount is an Account |
| Polymorphism | Same contract, different behavior | CardPayment and UpiPayment |

## Encapsulation and abstraction

```java
class Account {
    private long balance;
    Account(long balance) {
        if (balance < 0) throw new IllegalArgumentException();
        this.balance = balance;
    }
    void withdraw(long amount) {
        if (amount <= 0 || amount > balance)
            throw new IllegalArgumentException();
        balance -= amount;
    }
    long balance() { return balance; }
}
```

A private field plus an unrestricted setter is not meaningful encapsulation. Expose operations that protect the invariant. Abstraction is about what callers need to know, not simply using the abstract keyword.

## Inheritance vs composition

Inheritance exposes a subtype contract and couples the subclass to the superclass. Prefer composition when a class needs another object's behavior without being its subtype.

```java
interface Gateway {
    String charge(int amount);
}
class CardGateway implements Gateway {
    public String charge(int amount) { return "Card: " + amount; }
}
class Checkout {
    private final Gateway gateway;
    Checkout(Gateway gateway) { this.gateway = gateway; }
    String pay(int amount) { return gateway.charge(amount); }
}
class Example {
    public static void main(String[] args) {
        System.out.println(new Checkout(new CardGateway()).pay(100));
    }
}
```

Output: Card: 100. Checkout uses dependency injection and can accept a fake gateway in tests.

## Polymorphism

Overloading chooses a signature at compile time using declared types; overriding chooses the instance implementation at runtime using the actual object. Fields and static methods do not participate in dynamic dispatch.

## SOLID in everyday Java

| Principle | Practical interpretation |
|---|---|
| Single responsibility | One reason to change (e.g. separate pricing and persistence) |
| Open/closed | Add a gateway implementation without editing checkout logic |
| Liskov substitution | Subtypes honor the parent contract, including invariants |
| Interface segregation | Clients depend on operations they actually need |
| Dependency inversion | Business logic depends on contracts, not concrete infrastructure |

Do not create interfaces or hierarchies merely to satisfy a slogan.

## Interview questions

- **Can a class implement multiple interfaces?** Yes; Java supports single class inheritance but multiple interface contracts.
- **Is inheritance required for polymorphism?** No; interface implementations are also polymorphic.
- **Encapsulation vs abstraction?** Protect state versus reduce exposed complexity.
- **Why favor composition?** Less coupling to parent internals, independent replacement and testing.

## Next steps

- [Dynamic dispatch](overriding-dispatch-super-and-constructors.md)
- [Initialization and constructor traps](initialization-and-constructor-traps.md)
- [Equality and identity](equals-hashcode-and-identity.md)
- [Object methods](object-methods-tostring-getclass-clone.md)

## References

[JLS classes](https://docs.oracle.com/javase/specs/jls/se17/html/jls-8.html) · [JLS interfaces](https://docs.oracle.com/javase/specs/jls/se17/html/jls-9.html)
