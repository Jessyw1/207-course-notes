# Chapter 12: Design Patterns

[← Clean Architecture](11-clean-architecture.md) · [Index](README.md) · [Original notes](../12-design-patterns.md) · [Next: Refactoring →](13-refactoring.md)

## Summary

### 12.1 What's a design pattern?
- A **design pattern** is a named, well-known solution *structure* to a common design problem. It's language-independent, usually shown as UML.
- An **anti-pattern** is the worse solution people commonly write instead. Refactor anti-pattern code *toward* the pattern.
- **Analogy:** principles (SOLID) are **axioms**; patterns are **theorems** derived from them. You could re-derive each pattern from the principles, but knowing them gives a **shared vocabulary** ("let's use a Strategy here").
- History: the "Gang of Four" book (Gamma, Helm, Johnson, Vlissides, 1994) described 23 patterns in three categories.

### 🧠 The six patterns at a glance

| Category | Key question | Pattern | Problem | Solution in one line |
|---|---|---|---|---|
| **Creational** | *Who creates each object?* (where do the `new` calls go?) | **Factory** | Client shouldn't depend on concrete classes or creation details | A factory method/object decides which class to instantiate and returns it as the abstraction |
| | | **Builder** | Constructing an object with many parts/options is messy | Builder collects parts step by step, then `build()` returns the product |
| **Behavioural** | *How do objects divide responsibilities and communicate?* | **Strategy** | Several interchangeable algorithms for one task | Each algorithm in its own class behind an interface; the context holds one and delegates |
| | | **Observer** | Many objects must react when one object changes, without tight coupling | Observable keeps a list of observers and notifies them all (one-to-many) |
| **Structural** | *How are objects/classes connected and organized?* | **Façade** | Clients must deal with many subsystem classes | One simple class with methods for common tasks that delegates to the subsystem |
| | | **Adapter** | An existing class has the wrong interface for your client | A wrapper implements the expected interface and translates calls to the existing class |

---

### 12.2.1 Factory (creational)

**Simple Factory:** one (often `static`) method with conditional logic picks the class.
```java
public class SimpleShapeFactory {
    public static Shape getShape(String type) {
        switch (type) {
            case "Rectangle": return new Rectangle();
            case "Circle":    return new Circle();
            case "Square":    return new Square();
            default: throw new IllegalArgumentException("Wrong shape type: " + type);
        }
    }
}
Shape s = SimpleShapeFactory.getShape(userInput);   // client only knows Shape
```

**Abstract Factory:** an abstract factory type with one concrete factory per product (or per *family* of related products). The client is handed a factory and never sees a concrete product class.
```java
public abstract class ShapeFactory { public abstract Shape getShape(); }
public class CircleFactory extends ShapeFactory { public Shape getShape() { return new Circle(); } }
public class SquareFactory extends ShapeFactory { public Shape getShape() { return new Square(); } }

ShapeFactory factory = new CircleFactory();   // chosen once (e.g. from input/config)
Shape s = factory.getShape();                 // no conditionals from here on
```

| | Simple Factory | Abstract Factory |
|---|---|---|
| Creation logic | all in one class | spread across factory subclasses |
| Add a new type | **modify** the switch (violates OCP) | **add** a factory subclass (OCP ✔) |
| Client chooses by | passing a String/enum | choosing a factory object |

- The conditional doesn't vanish entirely with Abstract Factory; it moves to the **one place** that picks the factory (often `main`).
- A real Abstract Factory usually makes a **family** (e.g. `DarkThemeFactory` makes matching buttons *and* checkboxes).
- **Factory Method** (third variant, mentioned only): subclasses decide what to instantiate via an overridden method; the client and factory roles are combined.

### 12.2.2 Builder (creational)
Recipe: **create builder → add parts step by step → get final product.**
```java
Pizza p = new PizzaBuilder()
        .setSize("Large")
        .addCheese()
        .addPepperoni()
        .build();
```
```java
public class PizzaBuilder {
    private String size;
    private boolean cheese = false, pepperoni = false;
    public PizzaBuilder setSize(String s) { this.size = s; return this; }   // return this → chaining
    public PizzaBuilder addCheese()       { this.cheese = true; return this; }
    public PizzaBuilder addPepperoni()    { this.pepperoni = true; return this; }
    public Pizza build() { return new Pizza(size, cheese, pepperoni); }
}
```
You've already used builders: `StringBuilder` (`append...` then `toString()`) and OkHttp's `new Request.Builder().url(...).addHeader(...).build()`. The alternative it fixes is a long constructor like `new Pizza("Large", true, false, true, false)` (which boolean is which?). IntelliJ can "Replace Constructor with Builder".

### 12.3.1 Strategy (behavioural)
```java
public interface DirectionGenerator { String getDirections(String destination); }   // Strategy
public class DrivingDirections implements DirectionGenerator { ... }                 // Concrete strategies
public class TransitDirections implements DirectionGenerator { ... }

public class Navigator {                                                              // Context
    private DirectionGenerator generator;
    public Navigator(DirectionGenerator g) { this.generator = g; }
    public void setGenerator(DirectionGenerator g) { this.generator = g; }          // swap at runtime
    public String getDirections(String dest) { return generator.getDirections(dest); }
}
```
- The strategy is set via the **constructor** or a **setter**.
- Anti-pattern it replaces: one class per combination (`AuthorWithInsertionSortAndReverseOrderDisplay`, ...) or `if (mode == DRIVING) ... else ...`.
- It's DIP + OCP: the context depends on an interface; new algorithms are new classes. (`Comparator` from Ch. 3 is a strategy for sorting!)

### 12.3.2 Observer (behavioural)
One-to-many: when the **observable (subject)** changes, it notifies all registered **observers**, without knowing their concrete types.
- Already seen: `JButton` (observable) + `ActionListener`s (observers).
- In CA: the **ViewModel is observable**, the **View observes it**. The Presenter updates the ViewModel, which fires a change, and the View redraws (step 7 in Ch. 11).

Java's ready-made support: `java.beans.PropertyChangeSupport` manages the observer list.
```java
public class ViewModel<T> {
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private T state;

    public void addPropertyChangeListener(PropertyChangeListener l) {
        support.addPropertyChangeListener(l);              // register an observer
    }
    public void firePropertyChanged() {
        support.firePropertyChange("state", null, state);  // calls propertyChange(...) on every observer
    }
}

public class LoginView extends JPanel implements PropertyChangeListener {
    @Override
    public void propertyChange(PropertyChangeEvent evt) {  // the observer's "update" method
        LoginState state = (LoginState) evt.getNewValue();
        setFields(state);
    }
}
```
> ➕ **Extra:** `firePropertyChange(name, oldValue, newValue)` does **nothing** if `oldValue` and `newValue` are equal and non-null. That's why the ViewModel above passes `null` as the old value: to always notify.

### 12.4.1 Façade (structural)
SRP splits `Employee` into `PayCalculator`, `HourReporter`, `EmployeeSaver`, but now clients must know three classes. A **façade** gives one simple entry point and **delegates** (typically one line per method):
```java
public class EmployeeFacade {
    private PayCalculator payCalculator;
    private HourReporter hourReporter;
    private EmployeeSaver employeeSaver;

    public float calculatePay() { return payCalculator.calculatePay(); }
    public String reportHours() { return hourReporter.reportHours(); }
    public void save()          { employeeSaver.save(); }
}
```
It keeps SRP's benefits without burdening clients. (A Builder can help assemble the façade's parts.)

### 12.4.2 Adapter (structural)
Make an existing ("legacy") class fit the interface a client expects, like a USB-C → HDMI adapter.

| Role | Example |
|---|---|
| **Target** (interface the client expects) | `Sellable { void sellTo(String name); String getDescription(); }` |
| **Adaptee / legacy** | lottery `Ticket { void sell(); int getNumber(); }` |
| **Adapter** | `MovieTicket` |
| **Client** | box-office code using `Sellable` |

**Delegation (object adapter)**: holds a `Ticket`:
```java
public class MovieTicket implements Sellable {
    private final Ticket ticket = new Ticket();
    private final String seat;
    public MovieTicket(String seat) { this.seat = seat; }
    public void sellTo(String name) { ticket.sell(); System.out.println("Sold seat " + seat + " to " + name); }
    public String getDescription()  { return "Movie ticket #" + ticket.getNumber() + ", seat " + seat; }
}
```
**Inheritance (class adapter)**: `class MovieTicket extends Ticket implements Sellable`, calling inherited `sell()`/`getNumber()`.

| | Delegation | Inheritance |
|---|---|---|
| Relationship | has-a `Ticket` | is-a `Ticket` |
| Exposes adaptee's methods? | no (clean) | **yes**: clients can also call `sell()`/`getNumber()` directly |
| Uses up the single `extends`? | no | yes |

Either way the client depends only on `Sellable`.

> ➕ **Extra: Façade vs Adapter.** Both wrap other code. A **façade** *simplifies* (a new, smaller interface over many classes). An **adapter** *converts* (makes one class match an interface that already exists).

---

## Quiz

### Part A: Concepts
1. What's the difference between a design principle and a design pattern? Use the axiom/theorem analogy.
2. Name the three categories and the key question each answers. Put each of the six patterns in its category.
3. Why does adding a new shape violate OCP with a Simple Factory but not with an Abstract Factory?
4. In the Observer pattern as used in Clean Architecture, which class is the observable and which is the observer? Who triggers the notification?
5. Adapter via delegation vs. via inheritance: give one advantage of delegation.
6. How is a façade different from an adapter?
7. Why does each `PizzaBuilder` method `return this`?
8. Which principle(s) does the Strategy pattern apply?

### Part B: Name that pattern
9. Your app needs to send notifications by email, SMS or push, chosen by user preference at runtime; each has a different sending algorithm.
10. You're given a third-party `XmlWeatherService` with `getXml()`, but your code expects a `WeatherSource` interface with `getTemperature()`.
11. Creating a `HttpRequest` requires a URL, optional headers, optional body, timeout, retries... and most callers only set a few.
12. Several on-screen widgets must refresh whenever the shopping cart changes.
13. A video-conversion library has 15 classes; most clients just want `convert(file, "mp4")`.
14. A game must create matching sets of `Button`, `Menu` and `Icon` objects for "Retro" or "Modern" themes.
15. `Collections.sort(list, new LengthComparator())`

### Part C: Predict the output
16. ```java
    interface Greeting { String greet(String name); }
    class Formal implements Greeting { public String greet(String n) { return "Good day, " + n + "."; } }
    class Casual implements Greeting { public String greet(String n) { return "Hey " + n + "!"; } }
    class Greeter {
        private Greeting g;
        Greeter(Greeting g) { this.g = g; }
        void setGreeting(Greeting g) { this.g = g; }
        String run(String n) { return g.greet(n); }
    }
    // main:
    Greeter gr = new Greeter(new Formal());
    System.out.println(gr.run("Ada"));
    gr.setGreeting(new Casual());
    System.out.println(gr.run("Ada"));
    ```
17. ```java
    class Thermometer {
        private final PropertyChangeSupport pcs = new PropertyChangeSupport(this);
        private int temp = 20;
        void addObserver(PropertyChangeListener l) { pcs.addPropertyChangeListener(l); }
        void setTemp(int t) {
            int old = temp;
            temp = t;
            pcs.firePropertyChange("temp", old, t);
        }
    }
    // main:
    Thermometer th = new Thermometer();
    th.addObserver(e -> System.out.println("A: " + e.getOldValue() + "->" + e.getNewValue()));
    th.addObserver(e -> System.out.println("B sees " + e.getNewValue()));
    th.setTemp(25);
    th.setTemp(25);
    th.setTemp(18);
    ```
    *(Hint: read the ➕ Extra box in the Observer section.)*

### Part D: Fill in the code
18. Write a `CoffeeBuilder` so this works and prints `Coffee[size=L, shots=2, milk=oat]`:
    ```java
    Coffee c = new CoffeeBuilder().size("L").addShot().addShot().milk("oat").build();
    System.out.println(c);
    ```
    Assume `Coffee` has a constructor `Coffee(String size, int shots, String milk)` and a matching `toString`. Defaults: size `"M"`, 0 shots, milk `"none"`.
19. Complete an **object adapter** so `LegacyPrinter` can be used as a `Printer`:
    ```java
    interface Printer { void print(String text); }
    class LegacyPrinter { void printUpperCase(char[] chars) { ... } }

    class PrinterAdapter implements Printer {
        // your code
    }
    ```
20. Make `Stock` observable using `PropertyChangeSupport`: add `addObserver(PropertyChangeListener)` and make `setPrice(double)` notify observers with property name `"price"`.
21. Turn this into a Simple Factory method `static Notifier create(String channel)` and show the client code:
    ```java
    Notifier n;
    if (channel.equals("email")) n = new EmailNotifier();
    else if (channel.equals("sms")) n = new SmsNotifier();
    else n = new PushNotifier();
    ```

### Part E: Anti-pattern spotting
22. What pattern would improve this, and why?
    ```java
    class ReportPrinter {
        void print(Report r, String format) {
            if (format.equals("pdf"))       { /* 40 lines of PDF code */ }
            else if (format.equals("html")) { /* 40 lines of HTML code */ }
            else if (format.equals("csv"))  { /* 40 lines of CSV code */ }
        }
    }
    ```
23. A `WeatherStation` holds direct references to `PhoneDisplay`, `WebDisplay` and `Logger`, and calls `phone.update(t); web.update(t); logger.log(t);` in `setTemperature`. Adding a new display means editing `WeatherStation`. Which pattern fixes this, and what does `WeatherStation` hold instead?

---

## Answer key

<details>
<summary>Part A</summary>

1. Principles (like axioms) are general foundational guidelines (e.g. SRP). Patterns (like theorems) are concrete, reusable solutions derived by applying principles to common problems. Using a pattern is like using a proven theorem instead of re-proving it.
2. **Creational** ("who creates each object?"): Factory, Builder. **Behavioural** ("how are responsibilities distributed and how do objects communicate?"): Strategy, Observer. **Structural** ("how are objects/classes connected and organized?"): Façade, Adapter.
3. Simple Factory: you must **modify** the existing switch. Abstract Factory: you **add** a new factory subclass and existing code is untouched.
4. The **ViewModel** is observable; the **View** is the observer. The **Presenter** updates the ViewModel and triggers `firePropertyChanged`.
5. It doesn't expose the legacy class's own methods to clients (and doesn't use up the single superclass slot).
6. A façade simplifies a complex subsystem behind a new, easier interface; an adapter converts one existing interface into another one the client already expects.
7. So calls can be **chained** (`.setSize(...).addCheese()...`): each call returns the same builder.
8. OCP (add strategies without changing the context), DIP (context depends on the strategy interface), SRP (each algorithm in its own class).

</details>

<details>
<summary>Part B</summary>

9. **Strategy.** 10. **Adapter.** 11. **Builder.** 12. **Observer.** 13. **Façade.** 14. **Abstract Factory** (a family of related products per theme). 15. **Strategy** (the comparator is a swappable comparison algorithm).

</details>

<details>
<summary>Part C</summary>

16. ```
    Good day, Ada.
    Hey Ada!
    ```
17. The second `setTemp(25)` has old == new, so no event is fired.
    ```
    A: 20->25
    B sees 25
    A: 25->18
    B sees 18
    ```

</details>

<details>
<summary>Part D</summary>

18. ```java
    public class CoffeeBuilder {
        private String size = "M";
        private int shots = 0;
        private String milk = "none";

        public CoffeeBuilder size(String size) { this.size = size; return this; }
        public CoffeeBuilder addShot()         { this.shots++; return this; }
        public CoffeeBuilder milk(String milk) { this.milk = milk; return this; }
        public Coffee build() { return new Coffee(size, shots, milk); }
    }
    ```
19. ```java
    class PrinterAdapter implements Printer {
        private final LegacyPrinter legacy;
        PrinterAdapter(LegacyPrinter legacy) { this.legacy = legacy; }

        @Override
        public void print(String text) {
            legacy.printUpperCase(text.toUpperCase().toCharArray());
        }
    }
    ```
20. ```java
    public class Stock {
        private final PropertyChangeSupport support = new PropertyChangeSupport(this);
        private double price;

        public void addObserver(PropertyChangeListener l) {
            support.addPropertyChangeListener(l);
        }
        public void setPrice(double newPrice) {
            double old = this.price;
            this.price = newPrice;
            support.firePropertyChange("price", old, newPrice);
        }
    }
    ```
21. ```java
    public class NotifierFactory {
        public static Notifier create(String channel) {
            switch (channel) {
                case "email": return new EmailNotifier();
                case "sms":   return new SmsNotifier();
                default:      return new PushNotifier();
            }
        }
    }
    // client:
    Notifier n = NotifierFactory.create(channel);
    ```

</details>

<details>
<summary>Part E</summary>

22. **Strategy.** Put each format in its own class behind a `ReportFormatter` interface; `ReportPrinter` holds/receives one and delegates. A new format is a new class (OCP), each class has one reason to change (SRP), and they're testable separately. A Simple Factory could then map the `"pdf"` string to the right strategy.
23. **Observer.** `WeatherStation` becomes the observable and holds a list of observers (e.g. via `PropertyChangeSupport`) that all implement a common listener interface. It just fires a change; new displays register themselves without `WeatherStation` changing.

</details>
