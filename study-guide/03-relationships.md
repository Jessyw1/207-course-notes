# Chapter 3: Relationships between Classes

[← Classes](02-classes.md) · [Index](README.md) · [Original notes](../03-relationships-between-classes.md) · [Next: Swing →](04-swing.md)

## Summary

### 3.1 Inheritance (`extends`)

```java
class Child extends Parent { ... }   // Python: class Child(Parent):
```
- The child inherits the parent's fields and methods, and **a `Child` is-a `Parent`**.
- **Single inheritance only:** a class extends exactly one class (implicitly `Object` if you don't say).
- Override parent methods with the same signature + `@Override`.

**Abstract classes**
```java
abstract class Shape {
    abstract double area();           // no body
    String describe() { return "Area: " + area(); }   // concrete methods allowed
}
```
- `abstract` class → **cannot be instantiated** (`new Shape()` is a compile error), even if it has no abstract methods.
- Any **non-abstract** subclass must implement **all** inherited abstract methods.
- Can have fields, constructors and concrete methods (unlike interfaces).
- Python equivalent: a method that raises `NotImplementedError` (but Java enforces it at compile time).

### 3.2 Interfaces (`implements`) 🧠

An interface is a **contract**: *what* a class can do, not *how*. Use it to share behaviour across classes that aren't otherwise related (e.g. `Edible` for `Corn` and `Basil` without an `EdiblePlant`/`EdibleFlower`/... explosion).

- Methods are implicitly **`public abstract`** (unless `default` or `static`).
- Fields are implicitly **`public static final`** (constants). **No instance variables.**
- Since Java 8: `default` methods (have a body; implementers may override) and `static` methods.
- A class can **implement many interfaces**; an interface can **extend** other interfaces.

```java
interface Edible { void eat(); }
interface Washable {
    default void wash() { System.out.println("Washing..."); }
}
interface Steamable extends Edible { void steam(); }   // implementers need steam() AND eat()

class Corn extends Plant implements Edible, Washable {
    @Override public void eat() { ... }
    @Override public void wash() { System.out.println("Thoroughly washing the corn..."); }
}
```
> ⚠️ **Heads-up:** the notes' `Corn` example writes `void eat() { ... }` without `public`. Because interface methods are implicitly `public`, an implementation can't be less visible, so that's a compile error (*"attempting to assign weaker access privileges"*). Implementations of interface methods must be `public`.

| | Abstract class | Interface |
|---|---|---|
| How many can a class use? | extend **one** | implement **many** |
| Instance fields | ✅ | ❌ (only constants) |
| Constructors | ✅ | ❌ |
| Concrete methods | ✅ | only `default`/`static` |
| Relationship | "is-a" with shared state/code | "can-do" capability |

### 3.3 `super`

| Python | Java |
|---|---|
| `super().__init__(a, b)` | `super(a, b);` (must be the **first** statement of the constructor) |
| `super().method()` | `super.method()` (no parentheses after `super`) |

🧠 **Every constructor calls a parent constructor first.** If you don't write `super(...)` (or `this(...)`), Java inserts `super();` (the **no-arg** parent constructor).

> ⚠️ **Heads-up:** the notes say Java only calls the parent constructor implicitly "when the only constructor that exists in the parent class takes no arguments." More precisely: Java **always** inserts `super()` when you don't write a call yourself. It compiles if the parent has an accessible **no-arg** constructor (it may have others too) and **fails** if it doesn't. So when the parent only has `Parent(int x)`, every child constructor must explicitly call `super(someInt)`.

### 3.4 Polymorphism 🧠

An object can be treated as its own class, **any ancestor class**, or **any interface it (or an ancestor) implements**. `class Dog extends Canine implements Domesticatable` means a `Dog` is a `Dog`, `Canine`, `Animal` (if `Canine extends Animal`), `Object` and `Domesticatable`; `instanceof` is `true` for all of them.

Two rules that explain almost every polymorphism question:

1. **The declared (compile-time) type decides which methods you're *allowed* to call.**
2. **The actual (runtime) object decides which *version* of an overridden method runs** (dynamic dispatch).

```java
Animal a = new Dog();
a.eat();      // compiles because Animal has eat(); runs Dog's eat() if Dog overrides it
a.bark();     // COMPILE error: Animal has no bark()
```
That's what makes this loop work for any mix of animals:
```java
for (Animal a : animals) { a.eat(); }
```
"Program to an interface/superclass, not an implementation": new kinds of `Animal` need no change to this loop.

### 3.5 Casting

| | Upcast | Downcast |
|---|---|---|
| Direction | subclass → superclass | superclass → subclass |
| Syntax | implicit: `Animal a = new Dog();` | explicit: `Dog d = (Dog) a;` |
| Safe? | always | only if the object **really is** a `Dog`; otherwise runtime `ClassCastException` |

Check first:
```java
if (a instanceof Dog) {
    ((Dog) a).bark();
}
```
> ➕ **Extra:** since Java 16 you can write `if (a instanceof Dog d) { d.bark(); }` (pattern matching).

Casting a **reference** doesn't change the object, only how the compiler lets you use it. Casting a **primitive** converts the value:
- Widening (`int → double`) is implicit and safe.
- Narrowing (`double → int`) must be explicit and **truncates toward zero**: `(int) 3.7 == 3`, `(int) -3.7 == -3`.

### 3.6 `Comparable<T>`: a class's natural order

```java
class Review implements Comparable<Review> {
    @Override
    public int compareTo(Review other) {   // negative: this < other, 0: equal, positive: this > other
        return Integer.compare(this.rating, other.rating);
    }
}
Arrays.sort(reviews);   // uses compareTo
```
- `Arrays.sort(Object[])` / `Collections.sort(list)` need elements that implement `Comparable` and are **mutually comparable**.
- Python analogue: `__lt__`, but returns an `int` sign instead of `True`/`False`.
- Sorting is **stable**: equal elements keep their original relative order (that's why Dunkirk stays before Spider-Man at 95 in the notes).
- Also lets objects go in ordered collections like `TreeSet`/`SortedSet`.

### 3.7 `Comparator<T>`: an outside, swappable order

```java
class LikesComparator implements Comparator<Review> {
    @Override
    public int compare(Review r1, Review r2) {
        return Integer.compare(r1.getLikes(), r2.getLikes());
    }
}
Arrays.sort(reviews, new LikesComparator());
```

| | `Comparable` | `Comparator` |
|---|---|---|
| Method | `compareTo(T other)` | `compare(T a, T b)` |
| Lives in | the class itself | a separate class |
| How many orderings | one ("natural order") | as many as you want |
| Need to own the class? | **yes** | **no** (works for `MonthDay`, `String`, ...) |

> ➕ **Extra:** the notes use `r1.getLikes() - r2.getLikes()`. Subtraction works for small numbers but can **overflow** for large/negative ints (e.g. `Integer.MIN_VALUE - 1`), giving the wrong sign. `Integer.compare(a, b)` is the safe habit. Also handy: `Comparator.comparing(Review::getLikes)` and `.reversed()`.

### 3.8 UML class diagrams 🧠

```
┌───────────────────────┐
│  ClassName            │  ← italic = abstract; «interface» above name for interfaces
├───────────────────────┤
│ - field : Type        │  ← attributes
├───────────────────────┤
│ + method(p : T) : R   │  ← operations
└───────────────────────┘
```
Visibility: `+` public, `-` private, `#` protected (➕ `~` package-private). **Static** members are underlined; **abstract** ones are italic.

| Arrow | Meaning | Java |
|---|---|---|
| solid line, hollow triangle ▷ | generalization (is-a) | `extends` |
| **dashed** line, hollow triangle ▷ | realization | `implements` |
| solid line / arrow → (with multiplicity `1`, `*`) | association (has-a) | a field: `private List<Shape> shapes;` |
| hollow diamond ◇ on the owner's end | aggregation (a kind of has-a) | a collection field |

Diagrams are deliberately abstract: they leave out bodies, often constructors and trivial getters.

PlantUML basics: `@startuml ... @enduml`; `class A { - x : int \n + f() : void }`; `A --|> B` (extends), `A ..|> I` (implements), `A o--> "*" B` (aggregation, many).

---

## Quiz

### Part A: Concepts
1. Give two differences between an abstract class and an interface. When would you pick each?
2. Why can't `Corn` just extend both `Plant` and `EdiblePlant`? What does Java offer instead?
3. What are the implicit modifiers on (a) a method and (b) a field declared in an interface?
4. State the two rules for which method gets called when a variable's declared type differs from the object's actual type.
5. What's the difference between upcasting and downcasting? Which can fail, and when?
6. You want to sort `String`s by length, but `String` already has a natural (alphabetical) order and you can't edit the class. Comparable or Comparator? Why?
7. What should `compareTo` return when `this` comes after `other`?
8. In UML, what do a dashed line with a hollow triangle, a solid line with a hollow triangle, and a `#` before a member mean?

### Part B: Predict the output (or "compile error" / "runtime error")
Use these classes:
```java
class Animal {
    String sound() { return "..."; }
    String speak() { return "I say " + sound(); }
}
class Dog extends Animal {
    @Override String sound() { return "Woof"; }
    String fetch() { return "fetching"; }
}
class Puppy extends Dog {
    @Override String sound() { return "Yip! " + super.sound(); }
}
class Cat extends Animal {
    @Override String sound() { return "Meow"; }
}
```
9. `Animal a = new Dog(); System.out.println(a.speak());`
10. `Animal a = new Puppy(); System.out.println(a.speak());`
11. `Animal a = new Dog(); System.out.println(a.fetch());`
12. `Animal a = new Dog(); System.out.println(((Dog) a).fetch());`
13. `Animal a = new Cat(); Dog d = (Dog) a; System.out.println(d.sound());`
14. ```java
    Animal a = new Puppy();
    System.out.println((a instanceof Dog) + " " + (a instanceof Puppy) + " " + (a instanceof Cat));
    ```
15. `System.out.println((int) 9.99 + " " + (int) -2.5 + " " + (double) 5 / 2);`
16. ```java
    abstract class Base {
        Base() { System.out.println("Base"); }
    }
    class Derived extends Base {
        Derived() { System.out.println("Derived"); }
    }
    // main: new Derived();
    ```

### Part C: Fill in the code
17. Make `Song` comparable by `length` (an `int`, seconds), shortest first:
    ```java
    public class Song ______________ {
        private final String title;
        private final int length;
        // constructor, getters omitted

        ______________ {
            ______________
        }
    }
    ```
18. Write a `Comparator<Song>` called `TitleComparator` that orders songs alphabetically by title. Then write the line that sorts `Song[] playlist` with it.
19. Given:
    ```java
    class Vehicle {
        private final String plate;
        public Vehicle(String plate) { this.plate = plate; }
    }
    ```
    Write `Truck extends Vehicle` with an extra `int capacity`, and a constructor `Truck(String plate, int capacity)`.
20. Write an interface `Shape` with `double area()` and a **default** method `String describe()` that returns `"Shape with area " + area()`. Then write `Circle` implementing it.

### Part D: Spot the bug
21. ```java
    class Parent {
        Parent(int x) { ... }
    }
    class Child extends Parent {
        Child() {
            System.out.println("making child");
        }
    }
    ```
22. ```java
    interface Greeter { void greet(); }
    class Friendly implements Greeter {
        void greet() { System.out.println("hi"); }
    }
    ```
23. ```java
    abstract class Shape { abstract double area(); }
    class Square extends Shape {
        double side;
        double getArea() { return side * side; }
    }
    ```
24. ```java
    class Child extends Parent {
        Child(int x) {
            this.x = x;
            super(x);
        }
    }
    ```

### Part E: UML ↔ Java
25. Translate this UML description into Java declarations (bodies can be `// ...`):
    - `«interface» Payable` with `+ pay(amount : double) : boolean`
    - *abstract* class `Employee` with `# name : String`, `+ Employee(name : String)`, and *abstract* `+ salary() : double`
    - `Contractor` extends `Employee`, implements `Payable`, has `- hourlyRate : double`
    - `Payroll` has an association to `*` `Payable` (field `- payees`)
26. Describe the UML arrows you'd draw for:
    ```java
    interface Playable { void play(); }
    abstract class Media { protected String title; }
    class Song extends Media implements Playable { public void play() {} }
    class Playlist { private List<Song> songs; }
    ```

---

## Answer key

<details>
<summary>Part A: Concepts</summary>

1. A class can extend only one (abstract) class but implement many interfaces; abstract classes can have instance fields and constructors, interfaces can't. Pick an abstract class for an "is-a" family that shares state/code; pick an interface for a capability shared by unrelated classes.
2. Java has single inheritance, so a class can't extend two classes. Use **interfaces**: `class Corn extends Plant implements Edible`.
3. (a) `public abstract` (unless `default`/`static`); (b) `public static final`.
4. The **declared type** decides which methods you can call (checked at compile time). The **actual object's class** decides which overriding version runs (at runtime).
5. Upcast: subclass → superclass, implicit, always safe. Downcast: superclass → subclass, explicit, throws `ClassCastException` at runtime if the object isn't actually that subclass.
6. **Comparator.** You can't change `String`'s `compareTo`, and you want a different ordering than the natural one.
7. A **positive** integer.
8. Dashed + hollow triangle = realization (`implements`). Solid + hollow triangle = generalization (`extends`). `#` = protected.

</details>

<details>
<summary>Part B: Predict the output</summary>

9. `I say Woof` (`speak` is inherited, but `sound()` dispatches to `Dog`'s version).
10. `I say Yip! Woof`
11. **Compile error**: the declared type `Animal` has no `fetch()`.
12. `fetching`
13. Compiles, then **runtime `ClassCastException`** (a `Cat` is not a `Dog`).
14. `true true false`
15. `9 -2 2.5`. The cast binds tighter than `/`, so `(double) 5 / 2` is `5.0 / 2`.
16. The implicit `super()` runs first.
    ```
    Base
    Derived
    ```

</details>

<details>
<summary>Part C: Fill in the code</summary>

17. ```java
    public class Song implements Comparable<Song> {
        ...
        @Override
        public int compareTo(Song other) {
            return Integer.compare(this.length, other.length);
        }
    }
    ```
18. ```java
    import java.util.Comparator;

    public class TitleComparator implements Comparator<Song> {
        @Override
        public int compare(Song s1, Song s2) {
            return s1.getTitle().compareTo(s2.getTitle());
        }
    }
    // usage:
    Arrays.sort(playlist, new TitleComparator());
    ```
19. ```java
    public class Truck extends Vehicle {
        private final int capacity;
        public Truck(String plate, int capacity) {
            super(plate);              // required: Vehicle has no no-arg constructor
            this.capacity = capacity;
        }
    }
    ```
20. ```java
    public interface Shape {
        double area();
        default String describe() {
            return "Shape with area " + area();
        }
    }

    public class Circle implements Shape {
        private final double radius;
        public Circle(double radius) { this.radius = radius; }
        @Override
        public double area() { return Math.PI * radius * radius; }
    }
    ```

</details>

<details>
<summary>Part D: Spot the bug</summary>

21. `Child()` implicitly calls `super()`, but `Parent` has no no-arg constructor, so it's a compile error. Fix: `super(someInt);` as the first line.
22. `greet()` must be `public`, because interface methods are public and you can't reduce visibility.
23. `getArea()` doesn't implement the abstract `area()`, so `Square` is still abstract and won't compile as a concrete class. Rename it to `double area()` and add `@Override`, which would have caught this.
24. `super(x)` must be the **first** statement in the constructor.

</details>

<details>
<summary>Part E: UML ↔ Java</summary>

25. ```java
    interface Payable {
        boolean pay(double amount);
    }

    abstract class Employee {
        protected String name;
        public Employee(String name) { this.name = name; }
        public abstract double salary();
    }

    class Contractor extends Employee implements Payable {
        private double hourlyRate;
        public Contractor(String name) { super(name); }
        public double salary() { /* ... */ }
        public boolean pay(double amount) { /* ... */ }
    }

    class Payroll {
        private List<Payable> payees;
    }
    ```
26. `Song` → `Media`: solid line, hollow triangle (extends). `Song` → `Playable`: dashed line, hollow triangle (implements). `Playlist` → `Song`: association arrow with multiplicity `*` (or an aggregation diamond at `Playlist`). `Media` is italic (abstract), and `title` is shown as `# title : String`.

</details>
