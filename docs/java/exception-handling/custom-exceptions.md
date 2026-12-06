# Custom Exceptions

## When to create one

Create domain-specific exceptions when the type enables meaningful handling or communicates a business rule. Avoid creating a separate type for every message. Checked exceptions can express expected recoverable failures; unchecked exceptions are often used for violated invariants or service failures. The choice depends on the API contract, not simply whether the issue is serious.

```java
class InsufficientFundsException extends RuntimeException {
    InsufficientFundsException(String message) { super(message); }
    InsufficientFundsException(String message, Throwable cause) {
        super(message, cause);
    }
}
class Account {
    private int balance = 50;
    void withdraw(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("Invalid amount");
        if (amount > balance) throw new InsufficientFundsException("Insufficient funds");
        balance -= amount;
    }
}
class Example {
    public static void main(String[] args) {
        try {
            new Account().withdraw(100);
        } catch (InsufficientFundsException e) {
            System.out.println(e.getMessage());
        }
    }
}
```

Output: Insufficient funds.

## Checked custom exception

```java
class InvalidFileException extends Exception {
    InvalidFileException(String message, Throwable cause) {
        super(message, cause);
    }
}
```

Callers must handle or declare it. Preserve the original cause when translating IOException, SQLException or other infrastructure failures. Do not use a generic Exception if a meaningful type exists.

## Backend practice

- Map domain exceptions to stable API error codes and suitable HTTP statuses at the web boundary.
- Keep stack traces internal; avoid leaking credentials, SQL or sensitive personal data.
- Include useful context without excessive logging; do not catch Exception and return a success response.
- Retry only transient failures with an appropriate policy, not validation errors.

## Interview questions

- How do you make a custom exception unchecked? Extend RuntimeException.
- How can a custom exception preserve a cause? Call super(message, cause).
- Should every custom exception be checked? No; choose based on how callers can and should handle it.

## References

[JLS exceptions](https://docs.oracle.com/javase/specs/jls/se17/html/jls-11.html) · [RuntimeException API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/RuntimeException.html)
