# Chapter 13: Refactoring Techniques

[← Design Patterns](12-design-patterns.md) · [Index](README.md) · [Original notes](../13-refactoring-techniques.md) · [Next: Regex →](14-regex.md)

## Summary

**Refactoring** = a series of changes that **improve the design without changing behaviour**. Reasons: easier to understand/debug, easier to test, easier to add features. It ranges from style (naming, indentation) to structure (moving methods, changing parameters, regrouping code).

🧠 **The rule: refactored code must still pass the existing tests**, after every small step. (If a test needs changing, you're changing behaviour, not refactoring.)

### The seven techniques

| Technique | What you do | Why | IntelliJ |
|---|---|---|---|
| **Extract Method** | Move a chunk of a long method into a well-named helper (verb phrase); make it `private`, and `static` if it uses only its parameters (and static members). | Intention becomes obvious; details hidden but reachable; helper can be tested/reused. | Refactor → Extract Method (Ctrl+Alt+M / ⌥⌘M) |
| **Change Method Declaration** | Rename, add/remove/reorder parameters, change types. Update the body **and every caller**. | Signatures that match what the method really needs. | Change Signature |
| **Encapsulate Fields** | Make fields `private`; add getters/setters only where needed; update code that accessed fields directly. | Protects invariants; anyone could break a public field. Static analysers (SonarQube) flag public fields. | Refactor → Encapsulate Fields |
| **Split Loop** | One loop computing two independent things → two loops, one each. | Enables Extract Method on each computation. | manual (copy, paste, delete the halves) |
| **Slide Statements** | Move lines so related code sits together (e.g. each accumulator declared right before its loop). | Groups code so it can be extracted. | move-statement shortcuts |
| **Replace Constructor with Builder** | Introduce a builder that assembles the object step by step. | Readable construction with many/optional parts (Builder pattern, Ch. 12). | Replace Constructor with Builder |
| **Replace Constructor with Factory Method** | Add a `static` method that returns an instance; callers use it instead of `new`. | Descriptive names (`fromCelsius`), hides where instances come from. | Replace Constructor with Factory Method |

### 🧠 The classic sequence: Split Loop → Slide Statements → Extract Method
Before:
```java
double total = 0;
int premiumCount = 0;
// ... 10 unrelated lines ...
for (Item item : items) {
    total += item.getPrice() * item.getQty();
    if (item.getPrice() > 100) premiumCount++;
}
```
1. **Split Loop:**
   ```java
   double total = 0;
   int premiumCount = 0;
   // ...
   for (Item item : items) { total += item.getPrice() * item.getQty(); }
   for (Item item : items) { if (item.getPrice() > 100) premiumCount++; }
   ```
2. **Slide Statements** (each declaration next to its loop):
   ```java
   double total = 0;
   for (Item item : items) { total += item.getPrice() * item.getQty(); }

   int premiumCount = 0;
   for (Item item : items) { if (item.getPrice() > 100) premiumCount++; }
   ```
3. **Extract Method** (now each block is self-contained):
   ```java
   double total = subtotal(items);
   int premiumCount = countPremium(items);
   ```
➕ **Extra:** looping twice is technically slower, but for typical list sizes the clarity is worth far more. Optimize only if measurement shows it matters.

### Factory method example (Ex. 17a)
```java
// Before: is 100 Celsius or Fahrenheit?
Temperature t = new Temperature(100);

// After
public class Temperature {
    private final double celsius;
    private Temperature(double celsius) { this.celsius = celsius; }   // constructor hidden
    public static Temperature fromCelsius(double c)    { return new Temperature(c); }
    public static Temperature fromFahrenheit(double f) { return new Temperature((f - 32) * 5 / 9); }
}
Temperature t = Temperature.fromFahrenheit(212);
```
Two constructors couldn't do this: `Temperature(double)` twice would have the same signature. Named factory methods solve it.

➕ **Extra: magic numbers.** Ex. 17b also asks you to replace literal values like `100` or `0.13` with named constants (`private static final double PREMIUM_THRESHOLD = 100;`). That's another common refactoring ("Replace Magic Number with Symbolic Constant").

---

## Quiz

### Part A: Concepts
1. Define refactoring. What's the one rule that must hold throughout?
2. When can an extracted method be made `static`?
3. Why should you run the tests after *each* small refactoring step, not just at the end?
4. Why would you Split Loop even though it means iterating twice?
5. What problem does Replace Constructor with Factory Method solve that overloading constructors can't?
6. Why do static analysis tools flag public instance variables?

### Part B: Name the refactoring
7. `public double rate;` → `private double rate;` plus `getRate()`, and all `acct.rate` uses become `acct.getRate()`.
8. `new Color(255, 0, 0)` → `Color.fromRgb(255, 0, 0)` and `Color.fromHex("#FF0000")`.
9. Moving `int count = 0;` from the top of a 30-line method down to just above the loop that uses it.
10. `sendEmail(String to, String subject, String body, boolean html)` → `sendEmail(EmailMessage message)`, updating 12 callers.
11. Fifteen lines that validate a password inside `register()` → `if (!isValidPassword(pw)) { ... }`.
12. `new Pizza("L", true, false, true, false, "thin")` → `new PizzaBuilder().size("L").cheese().olives().crust("thin").build()`.

### Part C: Do the refactoring (write code)
13. Apply **Split Loop**, **Slide Statements** and **Extract Method** so that `report` becomes three short lines. Keep behaviour identical.
    ```java
    public static String report(int[] scores) {
        int max = Integer.MIN_VALUE;
        int sum = 0;
        for (int s : scores) {
            sum += s;
            if (s > max) {
                max = s;
            }
        }
        return "sum=" + sum + ", max=" + max;
    }
    ```
14. Encapsulate the fields of this class. `balance` should be readable by clients but only changed through `deposit(double)`, which rejects non-positive amounts. `owner` can be read and changed.
    ```java
    public class Account {
        public String owner;
        public double balance;
    }
    ```
15. Replace the magic numbers with named constants:
    ```java
    double shipping(double weightKg) {
        if (weightKg > 20) return 15.0 + (weightKg - 20) * 0.5;
        return 15.0;
    }
    ```

### Part D: Is it a refactoring?
16. For each change, is it a pure refactoring (behaviour preserved)? Answer yes/no with a reason.
    - (a) Renaming `calc()` to `calculateTotal()` everywhere.
    - (b) Fixing an off-by-one bug while extracting a method.
    - (c) Replacing a `for` loop that sums an array with an enhanced `for` loop.
    - (d) Changing a method to also log to a file.

---

## Answer key

<details>
<summary>Part A</summary>

1. Improving the design/structure of code without changing its behaviour. The existing tests must keep passing.
2. When it uses only its parameters (and possibly static variables/methods), not instance state.
3. If something breaks, you know exactly which small change caused it, and you never stray far from working code.
4. Each loop then computes one independent thing, so it can be extracted into a well-named method. The readability gain outweighs the usually negligible cost.
5. A descriptive **name** for each way of creating an object, even when the parameter lists are identical (e.g. `fromCelsius(double)` vs `fromFahrenheit(double)`). Two constructors can't share a signature.
6. Any code anywhere can change them and break the class's invariants. Encapsulation keeps changes going through methods that can validate them.

</details>

<details>
<summary>Part B</summary>

7. Encapsulate Fields. 8. Replace Constructor with Factory Method. 9. Slide Statements. 10. Change Method Declaration (Change Signature, here an "introduce parameter object" style change). 11. Extract Method. 12. Replace Constructor with Builder.

</details>

<details>
<summary>Part C</summary>

13. ```java
    public static String report(int[] scores) {
        int sum = sum(scores);
        int max = max(scores);
        return "sum=" + sum + ", max=" + max;
    }

    private static int sum(int[] scores) {
        int sum = 0;
        for (int s : scores) {
            sum += s;
        }
        return sum;
    }

    private static int max(int[] scores) {
        int max = Integer.MIN_VALUE;
        for (int s : scores) {
            if (s > max) {
                max = s;
            }
        }
        return max;
    }
    ```
14. ```java
    public class Account {
        private String owner;
        private double balance;

        public String getOwner() { return owner; }
        public void setOwner(String owner) { this.owner = owner; }
        public double getBalance() { return balance; }

        public void deposit(double amount) {
            if (amount <= 0) {
                throw new IllegalArgumentException("Deposit must be positive");
            }
            balance += amount;
        }
    }
    ```
    (No `setBalance`: clients can't set it arbitrarily.)
15. ```java
    private static final double BASE_RATE = 15.0;
    private static final double FREE_WEIGHT_KG = 20;
    private static final double EXTRA_PER_KG = 0.5;

    double shipping(double weightKg) {
        if (weightKg > FREE_WEIGHT_KG) {
            return BASE_RATE + (weightKg - FREE_WEIGHT_KG) * EXTRA_PER_KG;
        }
        return BASE_RATE;
    }
    ```

</details>

<details>
<summary>Part D</summary>

16. (a) Yes: same behaviour, clearer name. (b) **No**: fixing the bug changes behaviour; do it as a separate step with its own test. (c) Yes, as long as it still visits every element in the same order. (d) **No**: it adds behaviour (a new side effect).

</details>
