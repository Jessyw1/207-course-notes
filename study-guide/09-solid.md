# Chapter 9: Design Principles (SOLID)

[← Program Specification](08-program-specification.md) · [Index](README.md) · [Original notes](../09-design-principles.md) · [Next: Layered Architectures →](10-layered-architectures.md)

## Summary

### Background in one paragraph
Software engineering grew out of decades of projects running late and over budget (Margaret Hamilton coined "software engineering" in the 1960s). In the 1970s **coupling** and **cohesion** were recognized as foundational. Over time, principles that make code understandable, maintainable and easy to extend were collected; Robert Martin ("Uncle Bob") bundled five of them as **SOLID**. All five serve the same goal: 🧠 **low coupling, high cohesion.**

> ➕ **Extra definitions:**
> **Coupling** = how much one module depends on the internals of another (low is good: change one without breaking the other).
> **Cohesion** = how closely the things inside one module belong together (high is good: a class does one well-defined job).

### The five principles 🧠

| | Principle | One-liner | Smell that it's violated | Typical fix |
|---|---|---|---|---|
| **S** | Single Responsibility | A class should have only **one reason to change** (one actor). | One class mixes UI + persistence + business rules; different departments ask for changes to the same class. | Split into classes per actor/reason. |
| **O** | Open/Closed | **Open for extension, closed for modification.** | Adding a new type means editing an `if`/`switch`/`instanceof` chain in existing code. | Abstraction (interface/abstract class) + new subclass/implementation, like a plugin. |
| **L** | Liskov Substitution | **Subtypes must be usable anywhere their base type is**, without breaking expected behaviour. | Subclass throws on, ignores, or changes the meaning of an inherited method (`Penguin.fly()` throws). | Redesign the hierarchy (`FlyingBird`), or don't inherit. |
| **I** | Interface Segregation | Don't force anyone to **implement or depend on methods they don't use**. | "Fat" interface; implementers write empty/throwing methods; clients recompile for unrelated changes. | Split into small, focused interfaces. |
| **D** | Dependency Inversion | **High-level modules shouldn't depend on low-level modules; both depend on abstractions.** | Core logic does `new MySQLDatabase()` / takes a concrete `Worker`. | Introduce an interface owned by the high-level side; low-level implements it. |

### S: SRP, more precisely
It is **not** "each class does one thing". It's: *gather together things that change for the same reasons; separate things that change for different reasons.* The "reason" is an **actor**: a user, stakeholder, group (e.g. accounting vs. HR vs. DBAs), or automated process.
- Example: `UserProfile` that displays **and** saves to a DB → UI changes and DB changes are two reasons → split into a display class and a persistence class.
- Martin: SRP is essentially high cohesion + low coupling.

### O: OCP
Add features by **adding** code, not editing working code. Plugins are the model: IntelliJ calls plugin code through an interface without its own code being edited.
**Why avoid modifying?** Bob edits a shared class for his feature and breaks Alice's. Modifying shared code risks regressions, obscures the original intent, and causes merge conflicts.

➕ **Extra example:**
```java
// Violates OCP: every new shape means editing this method
double area(Object s) {
    if (s instanceof Circle c) return Math.PI * c.r * c.r;
    else if (s instanceof Square q) return q.side * q.side;
    throw new IllegalArgumentException();
}
// OCP: new shapes just implement Shape; this code never changes
double total(List<Shape> shapes) {
    double t = 0;
    for (Shape s : shapes) t += s.area();
    return t;
}
```

### L: LSP
Formally: if S is a subtype of T, objects of type S can replace objects of type T without altering the program's desired properties. It requires T to be **well specified** (documented behaviour), so subtypes know what to honour.
- **Penguin/Bird:** `Penguin.fly()` throwing breaks callers expecting any `Bird` to fly → `Bird` ← `FlyingBird` ← `Sparrow`; `Penguin extends Bird`.
- **Square/Rectangle:** mathematically a square *is a* rectangle, but:
  ```java
  static void demo(Rectangle r) {
      r.setWidth(2);
      r.setHeight(5);
      System.out.println(r.area());   // caller expects 10
  }
  ```
  A `Square` that keeps sides equal prints 25. 🧠 **Real-world "is-a" doesn't automatically justify inheritance; behaviour does.**

### I: ISP
Two perspectives:
- **Implementer:** `Animal { eat(); sleep(); fly(); }` forces `Dog` to implement `fly`. Split into `Eater`, `Sleeper`, `Flyer`. (Default methods can soften this, but splitting is cleaner.)
- **Client:** if your class uses only `m1` of `Service { m1; m2; m3; }`, changes to `m2`/`m3` still force recompiling/retesting your code: needless coupling. Give clients narrow interfaces.

### D: DIP 🧠
- **High-level** = core logic, what the program is really about. **Low-level** = implementation details (DB, files, network, UI), which are volatile.
- Without DIP: `HighLevel → LowLevel` (direct dependency; changing or replacing LowLevel affects HighLevel).
- With DIP: `HighLevel → Interface ◁┄ LowLevel`. The arrow into LowLevel is **inverted**: nothing depends on LowLevel any more; LowLevel depends on the abstraction.
- The interface must be **stable**. A badly designed interface just moves the problem.

**Manager/Worker:**
```java
// Before: Manager is stuck with Worker; SuperWorker needs a second field, setter, and if
class Manager {
    private Worker worker;
    void setWorker(Worker w) { worker = w; }
    void manage() { worker.work(); }
}
// After
interface IWorker { void work(); }
class Worker implements IWorker { public void work() { ... } }
class SuperWorker implements IWorker { public void work() { ... } }
class Manager {
    private IWorker worker;
    void setWorker(IWorker w) { worker = w; }
    void manage() { worker.work(); }   // works for ANY future IWorker
}
```
Notice this also satisfies **OCP** (new worker types without modifying `Manager`).

### Java features ↔ SOLID (the §9.3 exercise)
➕ My suggested mappings (the notes leave this as an exercise):
- `private` fields / encapsulation → low coupling; supports SRP and OCP (internals can change without breaking clients).
- Interfaces as reference types → DIP, OCP, ISP (small interfaces), LSP (any implementation substitutes).
- Mandatory `super(...)` call → LSP: the parent's invariants are established before the child adds its own.
- Generics with bounds → LSP/OCP: one method works for any type meeting a contract.
- `@Override` → helps LSP (you really are fulfilling the parent's contract).
- `final` classes/methods → explicitly *closing* things that must not be extended/changed.

---

## Quiz

### Part A: Concepts
1. Define coupling and cohesion. Which direction is "good" for each?
2. Why is "each class should do only one thing" an inaccurate statement of the SRP? What's the better phrasing, and what's an "actor"?
3. Explain why the Square/Rectangle hierarchy violates LSP even though a square "is a" rectangle.
4. What are the two perspectives of the ISP?
5. In the DIP, which direction does the dependency arrow point before and after, and why is it called "inversion"?
6. Why is modifying existing, working code risky (OCP motivation)?
7. Which **two** SOLID principles does the Manager/IWorker refactoring satisfy?

### Part B: Which principle is violated? (name it and justify)
8. ```java
   public class Invoice {
       public double total() { ... }
       public String toHtml() { ... }
       public void saveToDatabase() { ... }
   }
   ```
9. ```java
   public class DiscountCalculator {
       public double discount(Customer c) {
           if (c.getType().equals("REGULAR")) return 0.0;
           else if (c.getType().equals("STUDENT")) return 0.1;
           else if (c.getType().equals("SENIOR")) return 0.15;
           return 0;
       }
   }
   ```
10. ```java
    interface MultiFunctionDevice {
        void print(Document d);
        void scan(Document d);
        void fax(Document d);
    }
    class BasicPrinter implements MultiFunctionDevice {
        public void print(Document d) { ... }
        public void scan(Document d) { throw new UnsupportedOperationException(); }
        public void fax(Document d)  { throw new UnsupportedOperationException(); }
    }
    ```
11. ```java
    public class OrderService {
        private final MySQLOrderRepository repo = new MySQLOrderRepository();
        public void placeOrder(Order o) { ... repo.save(o); }
    }
    ```
12. ```java
    class ReadOnlyList extends ArrayList<String> {
        @Override
        public boolean add(String s) { throw new UnsupportedOperationException(); }
    }
    ```
    (Some method elsewhere takes an `ArrayList<String>` and adds to it.)

### Part C: Fix the design (write code)
13. Refactor Q9 so that adding a new customer type requires **no changes** to existing classes.
14. Refactor Q10 to satisfy ISP. Show the interfaces and what `BasicPrinter` and an `AllInOne` class would implement.
15. Refactor Q11 to follow DIP. Show the interface, the changed `OrderService` (constructor injection), and the line in `main` that wires it up.

### Part D: Predict the output (LSP in action)
16. ```java
    class Rectangle {
        protected int w, h;
        void setWidth(int w)  { this.w = w; }
        void setHeight(int h) { this.h = h; }
        int area() { return w * h; }
    }
    class Square extends Rectangle {
        @Override void setWidth(int w)  { this.w = w; this.h = w; }
        @Override void setHeight(int h) { this.w = h; this.h = h; }
    }
    // main:
    Rectangle r = new Square();
    r.setWidth(2);
    r.setHeight(5);
    System.out.println(r.area());
    ```
    What does it print, and what did the caller expect?

---

## Answer key

<details>
<summary>Part A</summary>

1. Coupling = degree one module depends on another (want **low**). Cohesion = how related the contents of one module are (want **high**).
2. A class can have several methods/tasks and still be fine. The SRP is about **reasons to change**: gather things that change for the same reasons, separate things that change for different reasons. An actor is the person/group/process whose needs cause a change (e.g. accounting vs. HR).
3. Code written against `Rectangle` assumes width and height can be set independently (set 2 and 5, expect area 10). `Square` must keep them equal, so it changes that behaviour and breaks the caller. It can't be substituted.
4. Implementer: don't force classes to implement methods they don't need. Client: don't make clients depend on methods they don't use (avoids needless recompilation and coupling).
5. Before: `HighLevel → LowLevel`. After: `HighLevel → Interface ← LowLevel` (LowLevel implements). The arrow that pointed *into* LowLevel now points *out of* it, toward the abstraction: inverted.
6. Other code depends on it; changes can break their functionality (regressions), obscure its original purpose, introduce subtle bugs, and cause merge conflicts.
7. **DIP** (Manager depends on the `IWorker` abstraction) and **OCP** (new worker types without modifying Manager). Arguably also LSP, since any `IWorker` substitutes.

</details>

<details>
<summary>Part B</summary>

8. **SRP.** Calculation (business/accounting), presentation (HTML/UI) and persistence (DB admins) are three reasons to change.
9. **OCP.** Each new customer type requires modifying the `if` chain.
10. **ISP.** `BasicPrinter` is forced to implement `scan`/`fax`. (Throwing also hints at an **LSP** problem: a `BasicPrinter` can't stand in for a `MultiFunctionDevice`.)
11. **DIP.** High-level `OrderService` depends directly on a low-level concrete DB class (and creates it itself), so it can't be swapped for tests or another DB.
12. **LSP.** `ReadOnlyList` can't be substituted where an `ArrayList` is expected, because `add` now throws.

</details>

<details>
<summary>Part C</summary>

13. ```java
    public interface DiscountPolicy {
        double discount();
    }
    public class RegularDiscount implements DiscountPolicy { public double discount() { return 0.0; } }
    public class StudentDiscount implements DiscountPolicy { public double discount() { return 0.10; } }
    public class SeniorDiscount  implements DiscountPolicy { public double discount() { return 0.15; } }

    public class Customer {
        private final DiscountPolicy policy;
        public Customer(DiscountPolicy policy) { this.policy = policy; }
        public double discount() { return policy.discount(); }
    }
    ```
    A new type is a new class. (This is also the Strategy pattern, Ch. 12.)
14. ```java
    interface Printer { void print(Document d); }
    interface Scanner { void scan(Document d); }
    interface Fax     { void fax(Document d); }

    class BasicPrinter implements Printer { public void print(Document d) { ... } }
    class AllInOne implements Printer, Scanner, Fax {
        public void print(Document d) { ... }
        public void scan(Document d)  { ... }
        public void fax(Document d)   { ... }
    }
    ```
15. ```java
    public interface OrderRepository {
        void save(Order o);
    }
    public class MySQLOrderRepository implements OrderRepository {
        public void save(Order o) { ... }
    }
    public class OrderService {
        private final OrderRepository repo;
        public OrderService(OrderRepository repo) { this.repo = repo; }
        public void placeOrder(Order o) { ... repo.save(o); }
    }
    // main:
    OrderService service = new OrderService(new MySQLOrderRepository());
    // a test could pass an InMemoryOrderRepository instead
    ```

</details>

<details>
<summary>Part D</summary>

16. Prints `25`. `setHeight(5)` on a `Square` also sets the width to 5. The caller, written for `Rectangle`, expected `10`. This is the LSP violation.

</details>
