# Chapter 2: Classes in Java

[← Intro to Java](01-intro-to-java.md) · [Index](README.md) · [Original notes](../02-classes-in-java.md) · [Next: Relationships →](03-relationships.md)

## Summary

### 2.1–2.2 Instance vs. class (static) variables 🧠

| | Instance variable | Class (`static`) variable |
|---|---|---|
| How many copies | One **per object** | **One shared** by all objects of the class |
| Created when | the object is constructed (`new`) | the class is loaded |
| Lives in | the object (heap) | static space |
| Accessed via | `obj.field` / `this.field` | `ClassName.field` |
| Typical use | each object's own state (`name`, `size`) | shared counters, constants |

```java
public class Robot {
    private static int count = 0;   // shared by every Robot
    private final int id;           // each Robot has its own

    public Robot() {
        count++;
        this.id = count;
    }
    public static int getCount() { return count; }
    public int getId() { return id; }
}
```

### 2.3 Access modifiers 🧠

Python only has the `_name` convention. Java enforces access at compile time:

| Modifier | Same class | Same package | Subclass in another package | Everywhere else |
|---|:-:|:-:|:-:|:-:|
| `public` | ✅ | ✅ | ✅ | ✅ |
| `protected` | ✅ | ✅ | ✅ | ❌ |
| *(none)* "package-private" | ✅ | ✅ | ❌ | ❌ |
| `private` | ✅ | ❌ | ❌ | ❌ |

> ⚠️ **Heads-up:** the notes call the no-modifier level "package-protected". The standard Java name is **package-private** (or "default access").

Convention: fields `private`, plus public getters/setters only where needed (see Encapsulate Fields in Ch. 13).

### 2.4 Constructors

- Same name as the class, **no return type** (not even `void`). Run on `new`.
- `this` is a reference to the current object. You don't list it as a parameter like Python's `self`.
- `this.name = name;` is needed when a parameter **shadows** a field with the same name.
- You can have several constructors (overloading). One can call another with `this(...)`, which must be the **first** statement:

```java
public Something(String name, int size) {
    this.name = name;
    this.size = size;
}
public Something(String name) {
    this(name, 1);       // delegate to the 2-arg constructor
}
```

> ➕ **Extra:** if you write **no** constructor at all, Java gives you a default no-arg one. As soon as you write any constructor, that free one disappears.

#### Object creation order

> ⚠️ **Heads-up:** the notes list "superclass constructor is called *first*" as step 5, which reads as if it happens last. The real order when you call `new B(...)` (where `B extends A`) is:
> 1. Memory allocated; **all fields set to defaults** (`0`, `false`, `null`).
> 2. `B`'s constructor starts, and its **first** action is `super(...)` (explicit or implicit), so **`A` is fully initialized first**: A's field initializers, then the rest of A's constructor body.
> 3. **B's field initializers** (`int x = 5;`) run, in the order they appear.
> 4. The **rest of B's constructor body** runs.
>
> So: parent before child, and within a class, field initializers before the constructor body.

### 2.5 Overloading

Same method name, **different parameter lists** (number and/or types). The compiler picks the version at compile time from the argument types. Java's replacement for Python default arguments:

```java
public int add(int a, int b) { return a + b; }
public int add(int a)        { return add(a, 1); }   // "default" b = 1
```
> ➕ **Extra:** only the parameter list counts. Two methods differing **only in return type** is a compile error.

### 2.6 Overriding

Redefine an inherited method with the **same signature** in a subclass, and mark it `@Override`. The annotation makes the compiler check that you really are overriding (it catches typos and wrong parameter types).

| | Overloading | Overriding |
|---|---|---|
| Where | same class (or subclass) | subclass redefines parent's method |
| Signature | **different** parameters | **same** parameters |
| Chosen | at compile time (by argument types) | at runtime (by the object's actual class) |

#### `toString()`: Java's `__str__`
Called automatically by `println(obj)` and string concatenation `"x" + obj`.
```java
@Override
public String toString() { return "My name is " + this.name; }
```

#### `equals(Object)`: Java's `__eq__` 🧠
- `==` on objects checks **identity** (same object). `equals` checks whatever "equal" means for your class.
- `Object`'s default `equals` is just `==`, so override it.
- Must be **reflexive** (`a.equals(a)`), **symmetric** (`a.equals(b)` ⇔ `b.equals(a)`), **transitive**. (➕ Also: `a.equals(null)` must be `false`.)
- The parameter type **must be `Object`**. `equals(MyClass other)` is an *overload*, not an override; `@Override` would flag it.

```java
@Override
public boolean equals(Object obj) {
    if (this == obj) return true;                          // same object
    if (obj == null || getClass() != obj.getClass()) return false;
    Point other = (Point) obj;                             // safe cast now
    return this.x == other.x && this.y == other.y;         // primitives: ==
    // for object fields use: this.name.equals(other.name)  (or Objects.equals)
}
```
> ⚠️ **Heads-up:** the template in the notes compares `this.name != other.name`. If `name` is a `String`, that's an **identity** check, which is exactly the bug this section warns about. Compare object fields with `.equals` (or `java.util.Objects.equals(a, b)`, which also handles `null`).

#### `hashCode()` 🧠
- **Contract:** if `a.equals(b)` then `a.hashCode() == b.hashCode()`. (Not "iff": unequal objects *may* share a hash code.)
- **Override `hashCode` whenever you override `equals`.** `HashMap`/`HashSet` look objects up by hash first; if equal objects hash differently, `set.contains(equalObject)` returns `false`.
- `Object`'s default hash code is effectively arbitrary (based on identity).
- ➕ **Extra:** the easy correct implementation is `return Objects.hash(x, y);`, using the same fields as `equals`.

### 2.7 Static methods
- Declared `static`; called as `ClassName.method()`. (Calling through an instance compiles but is misleading.)
- 🧠 A static method has **no `this`**, so it **cannot** directly use instance variables or instance methods. It can only reach them through an object reference passed in.
- Instance methods *can* use static fields and methods.

### 2.8 `final`

| Applied to | Meaning |
|---|---|
| variable | can't be **reassigned** after initialization (`static final` → constants like `MAX_SIZE`) |
| method | can't be **overridden** |
| class | can't be **extended** (e.g. `String` is final) |

🧠 `final` on a reference freezes the **reference**, not the **object**:
```java
final List<String> names = new ArrayList<>();
names.add("Alice");          // OK: mutating the object
names = new ArrayList<>();   // compile error: reassigning
```

---

## Quiz

### Part A: Concepts
1. Explain the difference between an instance variable and a static variable, using a `BankAccount` class with `balance` and `interestRate` as the example. Which should be which?
2. Why can't a static method use `this`?
3. What's the difference between overloading and overriding? When is each one resolved (compile time vs. runtime)?
4. State the `equals`/`hashCode` contract. What goes wrong in a `HashSet` if you override `equals` but not `hashCode`?
5. A field is declared `protected`. Which classes can access it?
6. Why is it a good idea to add `@Override`?
7. Does `final StringBuilder sb = new StringBuilder();` make `sb` immutable? Explain.
8. Why does Java need overloading where Python uses default parameter values?

### Part B: Predict the output
9. ```java
   public class Counter {
       private static int total = 0;
       private int mine = 0;
       public void click() { total++; mine++; }
       public static void main(String[] args) {
           Counter a = new Counter();
           Counter b = new Counter();
           a.click(); a.click(); b.click();
           System.out.println(a.mine + " " + b.mine + " " + Counter.total);
       }
   }
   ```
10. ```java
    public class Pet {
        private String name;
        public Pet(String name) { name = name; }
        public String toString() { return "Pet " + name; }
        public static void main(String[] args) {
            System.out.println(new Pet("Rex"));
        }
    }
    ```
11. ```java
    class A {
        A() { System.out.println("A()"); }
    }
    class B extends A {
        private int x = setX();
        private int setX() { System.out.println("init x"); return 5; }
        B() { System.out.println("B() x=" + x); }
    }
    // in main:
    new B();
    ```
12. ```java
    public class Over {
        static String f(int x)    { return "int"; }
        static String f(double x) { return "double"; }
        static String f(String x) { return "String"; }
        public static void main(String[] args) {
            System.out.println(f(3) + " " + f(3.0) + " " + f("3") + " " + f('a'));
        }
    }
    ```
    *(Hint for the last one: a `char` can widen to `int`.)*
13. Assume `Point` overrides `equals` to compare `x` and `y`, but **not** `hashCode`.
    ```java
    Point p = new Point(1, 2);
    Point q = new Point(1, 2);
    System.out.println(p == q);
    System.out.println(p.equals(q));
    ```

### Part C: Fill in the code
14. Complete the class so that every `Ticket` gets a unique, increasing `number` starting at 1, and `Ticket.issued()` returns how many have been created.
    ```java
    public class Ticket {
        // fields

        public Ticket() {
            // ...
        }
        public int getNumber() { /* ... */ }
        public static int issued() { /* ... */ }
    }
    ```
15. Write a second constructor for `Rectangle` that takes one `side` and makes a square, **by calling the existing constructor**.
    ```java
    public class Rectangle {
        private final double width, height;
        public Rectangle(double width, double height) {
            this.width = width;
            this.height = height;
        }
        // your constructor here
    }
    ```
16. Write `equals` and `hashCode` for:
    ```java
    public class Student {
        private final String name;
        private final int number;
        // constructor omitted
    }
    ```
    Two students are equal if they have the same name and number.

### Part D: Spot the bug
17. ```java
    public class Book {
        private String title;
        public boolean equals(Book other) {
            return this.title.equals(other.title);
        }
    }
    ```
    Why does `List<Object> list = ...; list.contains(new Book("Dune"))` not use this method? How do you fix it?
18. ```java
    public class Util {
        private int calls = 0;
        public static int square(int x) {
            calls++;
            return x * x;
        }
    }
    ```
19. ```java
    public class Shape {
        public Shape(String name) { ... }
        public Shape(String n) { ... }
    }
    ```
20. ```java
    public class Temp {
        public int read()    { return 20; }
        public double read() { return 20.0; }
    }
    ```

---

## Answer key

<details>
<summary>Part A: Concepts</summary>

1. Each account has its own `balance`, so it's an **instance** variable. If all accounts share one rate, `interestRate` is **static**: one copy, and changing it changes it for every account.
2. A static method belongs to the class and runs without any particular object, so there is no current object for `this` to refer to.
3. **Overloading:** same name, different parameter lists, chosen at **compile time** from argument types. **Overriding:** subclass redefines a method with the same signature, chosen at **runtime** from the object's actual class.
4. If `a.equals(b)`, then `a.hashCode() == b.hashCode()`. Without overriding `hashCode`, two equal objects get different (identity-based) hash codes, so `HashSet` looks in the wrong bucket: `contains` returns false and duplicates can be added.
5. The class itself, every class in the **same package**, and **subclasses** (even in other packages).
6. The compiler checks that the method really overrides something. It catches misspelled names and wrong parameter types (like `equals(Book)`), and documents intent.
7. No. `final` prevents reassigning `sb`; the `StringBuilder` object can still be mutated (`sb.append(...)`).
8. Java has no default parameter values, so you write several versions of the method with different parameter lists, and the shorter ones call the full one with the "default" filled in.

</details>

<details>
<summary>Part B: Predict the output</summary>

9. `mine` is per object; `total` is shared.
   ```
   2 1 3
   ```
10. `name = name` assigns the parameter to itself (shadowing). The field stays `null`.
    ```
    Pet null
    ```
11. Parent constructor first, then B's field initializers, then B's constructor body.
    ```
    A()
    init x
    B() x=5
    ```
12. `'a'` has no `f(char)`, so it widens to `int`.
    ```
    int double String int
    ```
13. ```
    false
    true
    ```
    (`==` is identity; `equals` is overridden. The missing `hashCode` would only show up in hash-based collections.)

</details>

<details>
<summary>Part C: Fill in the code</summary>

14. ```java
    public class Ticket {
        private static int count = 0;
        private final int number;

        public Ticket() {
            count++;
            this.number = count;
        }
        public int getNumber() { return number; }
        public static int issued() { return count; }
    }
    ```
15. ```java
    public Rectangle(double side) {
        this(side, side);
    }
    ```
16. ```java
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Student other = (Student) obj;
        return number == other.number && name.equals(other.name);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(name, number);
    }
    ```

</details>

<details>
<summary>Part D: Spot the bug</summary>

17. `equals(Book)` **overloads** instead of overriding `equals(Object)`. Collections call `equals(Object)`, which is still `Object`'s identity check. Fix: change the parameter to `Object`, add `@Override`, check for null/class and cast. Also add `hashCode`.
18. A static method can't access the instance field `calls`. Make `calls` static (`private static int calls = 0;`), or make `square` an instance method.
19. Both constructors have the same parameter list `(String)`; parameter **names** don't matter, so it's a duplicate, and a compile error.
20. Methods can't differ only by return type, so it's a compile error.

</details>
