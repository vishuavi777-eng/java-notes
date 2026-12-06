# Methods, Stack Frames and Pass-by-Value

## Definition

A method defines reusable behavior. The declaration includes its name, parameters, return type, optional modifiers and throws clause. Java method signatures for ordinary overload resolution use name and parameter types, not return type alone. A call evaluates arguments and transfers their values into parameters.

## Stack frames and call flow

At the JVM specification level, a method invocation creates a frame with local variables, an operand stack and a reference to its runtime constant pool. Frames are per thread. Normal return pops a frame; exceptional completion unwinds frames until a matching handler is found. A JIT may inline or otherwise optimize physical implementation without changing observable semantics.

```java
class Example {
    static int add(int value) { return value + 10; }
    public static void main(String[] args) {
        int n = 5;
        int result = add(n);
        System.out.println(result); // 15
    }
}
```

main's frame holds n and result; add's frame receives 5 and computes 15. After return, main receives the result. long and double occupy two local-variable slots at the bytecode level, not necessarily two physical machine locations.

## Java is always pass-by-value

```java
class Example {
    static class Person { int age = 20; }
    static void changeValue(int n) { n = 99; }
    static void changeReference(Person p) { p = new Person(); p.age = 99; }
    static void changeObject(Person p) { p.age = 50; }
    static void changeArray(int[] a) { a[0] = 100; }
    public static void main(String[] args) {
        int n = 10;
        Person p = new Person();
        int[] a = {1};
        changeValue(n);
        changeReference(p);
        System.out.println(n + " " + p.age); // 10 20
        changeObject(p);
        changeArray(a);
        System.out.println(p.age + " " + a[0]); // 50 100
    }
}
```

Both caller and callee initially refer to the same object; reassigning the local parameter does not update the caller's variable. Mutating the shared object's state is observable by the caller. Array references follow the same rule. Returning a new object and assigning it in the caller is how to replace a reference.

## Recursion and stack unwinding

```java
class Example {
    static void visit(int n) {
        if (n == 0) return;
        System.out.print(n + " ");
        visit(n - 1);
        System.out.print(n + " ");
    }
    static int sum(int n) {
        return n == 0 ? 0 : n + sum(n - 1);
    }
    public static void main(String[] args) {
        visit(3);
        System.out.println(); // 3 2 1 1 2 3
        System.out.println(sum(3)); // 6
    }
}
```

Each pending invocation keeps its own parameter n. Work before recursion occurs on descent; work after recursion occurs on return. If the print were only after recursion, output would be 1 2 3. Java does not guarantee tail-call elimination; deep recursion can cause StackOverflowError even with a valid base case. Prefer iterative solutions for unbounded depth.

## Varargs and overloads

A parameter T... must be last and is treated as an array inside the method. Calls can pass explicit arrays or separate arguments. Overload resolution prefers fixed-arity applicable methods before varargs (see [overloading](07-method-overloading-and-overriding.md)). Do not confuse a varargs declaration with arbitrary multiple parameters.

## Interview Answer

Each method call conceptually creates a stack frame with locals and operand stack. Java passes all parameters by value, including reference values. A callee can mutate the object shared with the caller but cannot replace the caller's reference itself. Recursion creates logical nested frames; deep calls risk stack overflow.

## References

[JVM frames](https://docs.oracle.com/javase/specs/jvms/se17/html/jvms-2.html) · [JLS method invocation](https://docs.oracle.com/javase/specs/jls/se17/html/jls-15.html)
