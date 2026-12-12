# Mixed Review (Chapters 0–14)

[← Regex](14-regex.md) · [Index](README.md)

Exam-style questions that combine ideas from several chapters. Try it a day or two after finishing the chapters, closed-book.

---

## Questions

### 1. Trace it (Ch. 1, 2, 3, 5)
```java
class Counter {
    static int created = 0;
    protected int value;
    Counter(int start) { value = start; created++; }
    void tick() { value++; }
    public String toString() { return "C" + value; }
}
class DoubleCounter extends Counter {
    DoubleCounter(int start) { super(start * 2); }
    @Override void tick() { super.tick(); super.tick(); }
}
public class Main {
    static void bump(Counter c, int n) { c.tick(); n++; c = new Counter(100); }
    public static void main(String[] args) {
        Counter a = new Counter(1);
        Counter b = new DoubleCounter(1);
        Counter c = b;
        int n = 5;
        bump(a, n);
        bump(b, n);
        c.tick();
        Integer x = 127, y = 127, z = 1000, w = 1000;
        System.out.println(a + " " + b + " " + c + " " + n + " " + Counter.created);
        System.out.println((x == y) + " " + (z == w) + " " + z.equals(w));
    }
}
```
What's printed?

### 2. Design critique (Ch. 9, 11, 12)
```java
public class LoginPanel extends JPanel {
    private final JTextField user = new JTextField(10);
    private final JPasswordField pass = new JPasswordField(10);
    private final JLabel status = new JLabel();

    public LoginPanel() {
        JButton login = new JButton("Log in");
        login.addActionListener(e -> {
            try (BufferedReader r = new BufferedReader(new FileReader("users.csv"))) {
                String line;
                while ((line = r.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts[0].equals(user.getText()) && parts[1].equals(new String(pass.getPassword()))) {
                        status.setText("Welcome " + parts[0]);
                        return;
                    }
                }
                status.setText("Invalid login");
            } catch (IOException ex) { status.setText("Error"); }
        });
        add(user); add(pass); add(login); add(status);
    }
}
```
(a) Name two SOLID principles this violates and explain.
(b) Redesign it with Clean Architecture: list each class/interface you'd create, its layer, and what it does.
(c) Which design pattern connects your Presenter's output back to `LoginPanel`?
(d) Which class would you swap to make the login logic unit-testable without a file?

### 3. Fill in: generic + Comparable + Collections (Ch. 3, 6, 7)
Write a generic static method `topN` that takes a `List<T>` and an `int n`, and returns a new `List<T>` with the `n` largest elements in **descending** order. `T` must be comparable to itself. Don't modify the input list.

### 4. Spot all the bugs (Ch. 1, 2, 5, 7)
```java
public class Inventory {
    private Map<String, Integer> stock;

    public void Inventory() {
        stock = new HashMap<>();
    }

    public void add(String item, int qty) {
        int current = stock.get(item);
        stock.put(item, current + qty);
    }

    public boolean sameStock(String a, String b) {
        return stock.get(a) == stock.get(b);
    }

    public String[] items() {
        String[] result = new String[stock.size()];
        int i = 0;
        for (String key : stock.keySet()) {
            result[i] = key;
        }
        return result;
    }
}
```

### 5. Which pattern, which principle? (Ch. 9, 12)
For each, name the most fitting pattern **and** the main SOLID principle it supports.
(a) A `PaymentProcessor` that can use `CreditCardPayment`, `PayPalPayment` or `CryptoPayment`, chosen at checkout.
(b) Wrapping an old `LegacyCsvExporter` so it can be used where the code expects a `DataExporter` interface.
(c) Several `Chart` objects that must redraw when a `DataSet` changes.
(d) A single `SmartHome` class offering `leaveHome()`, which turns off lights, locks doors and sets the thermostat via three subsystems.

### 6. Regex + Java (Ch. 1, 7, 14)
Write `Map<String, Integer> countCourses(String text)` that counts how many times each course code (3 capital letters followed by 3 digits, e.g. `CSC207`) appears in `text`. Use a `Pattern`/`Matcher` and a `TreeMap`.

### 7. User story → use case → CA (Ch. 8, 11)
*"As a library member, I want to renew a borrowed book so that I can keep reading it."*
(a) Write a use case: name, primary actor, preconditions, trigger, success outcome, 4–5 main steps, and one extension.
(b) Where does the rule "a book can't be renewed if another member has placed a hold" live in Clean Architecture, and why?
(c) Name the Input Data fields and Output Data fields you'd use.

### 8. Refactor (Ch. 13, 9)
```java
public double price(String type, double base) {
    double p = base;
    if (type.equals("student")) p = p * 0.8;
    if (type.equals("senior"))  p = p * 0.7;
    if (p < 5) p = 5;
    return p;
}
```
(a) Name two refactorings you'd apply to improve readability without changing behaviour.
(b) A new "child" type is coming, and more after that. Which principle does the current design violate, and which pattern fixes it?

### 9. True or false (justify briefly)
(a) `git commit` uploads your work to GitHub.
(b) An abstract class can have a constructor.
(c) `List<Dog>` is a subtype of `List<Animal>` when `Dog extends Animal`.
(d) In Clean Architecture, the Presenter implements an interface defined in the Use Case layer.
(e) A `TreeSet<String>` iterates in insertion order.
(f) `"abc".matches("b")` is `true` because `b` appears in the string.
(g) A static method can call an instance method of the same class directly.
(h) Overriding `equals` without `hashCode` can break `HashSet`.

---

## Answer key

<details>
<summary>1. Trace it</summary>

```
C2 C6 C6 5 4
true false true
```
- `a = Counter(1)`. `bump(a, ...)` ticks it to 2. Reassigning `c` inside `bump` only changes the local variable.
- `b = DoubleCounter(1)` starts at value 2. `bump(b, ...)` calls the overridden `tick` (dynamic dispatch) → 4. `c` aliases `b`, so `c.tick()` → 6.
- `n` is a primitive copy, so it stays 5.
- `created` counts **every** constructor run: `new Counter(1)` (1), `new DoubleCounter(1)` (2, via `super`), and the `new Counter(100)` inside each `bump` call (3, 4). The objects made in `bump` are thrown away, but they were still created.
- `127` is in the `Integer` cache (same object); `1000` isn't.

</details>

<details>
<summary>2. Design critique</summary>

(a) **SRP**: one class handles UI layout, input handling, file I/O/parsing and the login rule; it changes for UI reasons, storage reasons and business-rule reasons. **DIP**: UI code (low-level) directly depends on file reading (another low-level detail) and contains the high-level login policy; nothing depends on an abstraction, so you can't swap the CSV file for a database or test without a file. (OCP also applies: switching storage means modifying this class.)

(b) One possible design:
| Class / interface | Layer | Role |
|---|---|---|
| `User` | Entities | username + password; `passwordMatches(String)` |
| `LoginInputData` (username, password) | Use Cases | data from controller |
| `LoginOutputData` (username) | Use Cases | result for presenter |
| `LoginInputBoundary` | Use Cases | interface: `void execute(LoginInputData)` |
| `LoginOutputBoundary` | Use Cases | interface: `prepareSuccessView`, `prepareFailView` |
| `LoginUserDataAccessInterface` | Use Cases | interface: `User get(String username)` / `boolean exists(...)` |
| `LoginInteractor implements LoginInputBoundary` | Use Cases | looks up the user, checks the password, calls the presenter |
| `LoginController` | Interface Adapters | turns text-field strings into `LoginInputData`, calls the boundary |
| `LoginPresenter implements LoginOutputBoundary` | Interface Adapters | writes "Welcome X" / "Invalid login" into the ViewModel |
| `LoginViewModel` | Interface Adapters | holds the status message; observable |
| `LoginPanel` | Frameworks & Drivers | Swing view; calls the controller on click; observes the ViewModel |
| `CsvUserDataAccess implements LoginUserDataAccessInterface` | Frameworks & Drivers | reads `users.csv` |
| `Main` | outermost | constructs and wires everything |

(c) **Observer**: `LoginPanel` is a `PropertyChangeListener` on `LoginViewModel`.

(d) Swap `CsvUserDataAccess` for an in-memory implementation of `LoginUserDataAccessInterface` (and use a fake presenter) when constructing the interactor in the test.

</details>

<details>
<summary>3. topN</summary>

```java
public static <T extends Comparable<T>> List<T> topN(List<T> list, int n) {
    List<T> copy = new ArrayList<>(list);         // don't modify the input
    Collections.sort(copy);                        // ascending
    Collections.reverse(copy);                     // descending
    return new ArrayList<>(copy.subList(0, Math.min(n, copy.size())));
}
```
(`copy.sort(Comparator.reverseOrder())` also works for the two middle lines.)

</details>

<details>
<summary>4. Spot all the bugs</summary>

1. `public void Inventory()` has a return type, so it's an ordinary **method**, not a constructor. `stock` stays `null`, so `add` throws a `NullPointerException`. Fix: `public Inventory() { ... }` (or initialize the field inline).
2. `int current = stock.get(item);` unboxes `null` for a new item, giving an NPE. Fix: `stock.getOrDefault(item, 0)`.
3. `stock.get(a) == stock.get(b)` compares `Integer` **references**; it fails for values outside -128..127. Fix: `Objects.equals(stock.get(a), stock.get(b))`.
4. `items()` never increments `i`, so every key overwrites `result[0]` and the rest stay `null`. Fix: `result[i++] = key;`.

</details>

<details>
<summary>5. Which pattern, which principle?</summary>

(a) **Strategy**; OCP (new payment types without modifying the processor) and DIP.
(b) **Adapter**; OCP/DIP (client code keeps depending on `DataExporter`; the legacy class isn't modified).
(c) **Observer**; OCP/DIP (`DataSet` doesn't know concrete chart classes; add charts freely).
(d) **Façade**; SRP is preserved in the subsystems while clients get one simple interface (also reduces coupling and helps ISP for clients).

</details>

<details>
<summary>6. Regex + Java</summary>

```java
private static final Pattern COURSE = Pattern.compile("[A-Z]{3}\\d{3}");

public static Map<String, Integer> countCourses(String text) {
    Map<String, Integer> counts = new TreeMap<>();
    Matcher m = COURSE.matcher(text);
    while (m.find()) {
        String code = m.group();
        counts.put(code, counts.getOrDefault(code, 0) + 1);
    }
    return counts;
}
```

</details>

<details>
<summary>7. User story → use case → CA</summary>

(a) **Use case: Renew a Borrowed Book.** Primary actor: library member. Preconditions: the member is logged in; the member currently has the book on loan. Trigger: the member asks to renew the book. Success outcome: the loan's due date is extended and the member sees the new due date.
Main success scenario:
1. The member asks to renew a borrowed book.
2. The system checks that renewal is allowed (no hold by another member, renewal limit not reached).
3. The system extends the due date.
4. The system records the updated loan.
5. The system shows the member the new due date.

Extension, **2a.** Another member has a hold on the book: the system explains the book can't be renewed and shows the current due date; the loan is unchanged and the use case ends.

(b) In the **Entities** layer (e.g. a `Book`/`Loan` entity method like `canRenew()`). It's an enterprise business rule, the highest-level policy, independent of UI and storage, and it should hold in every use case.

(c) Input Data: `memberId`, `bookId` (or loan id). Output Data: `bookTitle`, `newDueDate` (plus a failure reason for the fail view).

</details>

<details>
<summary>8. Refactor</summary>

(a) Any two: replace magic numbers with named constants (`STUDENT_RATE = 0.8`, `MIN_PRICE = 5`); Extract Method (`applyDiscount`, `applyMinimum`); rename `p` to `price`; use `else if` (behaviour is the same since the types are exclusive).
(b) **OCP**: every new type means editing this method. Fix with **Strategy**: a `PricingPolicy` interface with `StudentPricing`, `SeniorPricing`, `ChildPricing`...; the caller gets the right policy (possibly from a **Simple Factory**), and `price` delegates to it.

</details>

<details>
<summary>9. True or false</summary>

(a) **False.** It records the commit locally; `git push` publishes it.
(b) **True.** Subclass constructors call it via `super(...)`; you just can't `new` the abstract class directly.
(c) **False.** Generics aren't covariant; otherwise you could add a `Cat` to it through the `List<Animal>` reference.
(d) **True.** The Output Boundary.
(e) **False.** A `TreeSet` iterates in sorted order.
(f) **False.** `String.matches` needs the **whole** string to match; you'd need `".*b.*"` or `Matcher.find()`.
(g) **False.** There's no `this` in a static method; it needs an object reference.
(h) **True.** Equal objects would land in different hash buckets.

</details>
