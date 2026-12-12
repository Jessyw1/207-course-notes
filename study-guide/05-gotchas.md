# Chapter 5: Java Gotchas and Subtleties

[← Swing](04-swing.md) · [Index](README.md) · [Original notes](../05-java-gotchas-and-subtleties.md) · [Next: Generics →](06-generics.md)

## Summary

### 5.1 Shadowing
A **local variable or parameter with the same name as a field hides (shadows) the field** inside that scope.
```java
public class ShadowExample {
    private int value = 10;
    public void show() {
        int value = 20;
        System.out.println(value);        // 20: the local
        System.out.println(this.value);   // 10: the field
    }
}
```
- Use `this.` to reach the field.
- 🧠 Classic bug: `name = name;` in a constructor assigns the parameter to itself and leaves the field unset. Must be `this.name = name;`.

### 5.2 Copying arrays with `clone()`
| Python | Java | Result |
|---|---|---|
| `copy = lst[:]` | `int[] copy = lst.clone();` | new outer array (shallow copy) |
| `alias = lst` | `int[] alias = lst;` | same array |

- `clone()` copies **one level** only. For an `int[][]`, the outer array is new, but the inner row arrays are **shared**.
- For a deep copy, clone each inner array too: `for (i...) copy[i] = original[i].clone();`
- For a 1-D array of primitives (or immutable objects like `String`), `clone()` is all you need.

### 5.3 Autoboxing and unboxing 🧠
Every primitive has a **wrapper class**: `int ↔ Integer`, `double ↔ Double`, `char ↔ Character`, `boolean ↔ Boolean` (also `Long`, `Short`, `Byte`, `Float`).
- **Autoboxing:** the compiler converts primitive → wrapper automatically (`Integer y = 4;`).
- **Unboxing:** wrapper → primitive (`int z = y;` really becomes `y.intValue()`).
- Wrappers exist because generics and collections only hold **objects** (`ArrayList<Integer>`, never `ArrayList<int>`). See Ch. 6–7.

> ⚠️ **Heads-up:** the notes use `new Integer(x)`. That constructor has been **deprecated since Java 9** (marked for removal), and current compilers warn about it. Use autoboxing (`Integer y = x;`) or `Integer.valueOf(x)`. The point about `new` creating distinct objects is still right.

#### The four rules for `==` with wrappers

| Situation | What `==` does | Example | Result |
|---|---|---|---|
| one side primitive | **unboxes**, compares values | `Integer a = 100; int b = 100; a == b` | `true` |
| both wrappers, made with `new` | compares **references** | `new Integer(100) == new Integer(100)` | `false` |
| both autoboxed, value in **-128..127** | same **cached** object | `Integer a = 100, b = 100; a == b` | `true` |
| both autoboxed, value outside cache | different objects | `Integer c = 200, d = 200; c == d` | `false` |

> 🧠 **Rule:** compare wrapper objects with `.equals(...)` (like Strings). `==` working for small numbers is a caching accident, the same idea as string interning.

#### Null unboxing
```java
Integer a = null;
int b = 100;
a == b;          // NullPointerException: unboxing calls a.intValue() on null
int c = a;       // NullPointerException too
```
➕ **Extra:** this commonly bites with maps: `int n = map.get("missing");` throws an NPE, because `get` returns `null` for a missing key (Ch. 7).

---

## Quiz

### Part A: Concepts
1. What is shadowing? Give an example where it causes a bug.
2. What exactly does `arr.clone()` copy for an `int[][]`? Is the result a shallow or a deep copy?
3. Define autoboxing and unboxing. Why does Java need wrapper classes at all?
4. Why is `a == b` `true` for two autoboxed `Integer`s holding `127` but `false` for two holding `128`?
5. What does `Integer x = null; int y = x;` do, and why?

### Part B: Predict the output (or the exception)
6. ```java
   Integer a = 127, b = 127;
   Integer c = 128, d = 128;
   System.out.println((a == b) + " " + (c == d) + " " + c.equals(d));
   ```
7. ```java
   Integer x = 500;
   int y = 500;
   Integer z = 500;
   System.out.println((x == y) + " " + (x == z) + " " + x.equals(z));
   ```
8. ```java
   int[] a = {1, 2, 3};
   int[] b = a.clone();
   int[] c = a;
   b[0] = 10;
   c[1] = 20;
   System.out.println(a[0] + " " + a[1] + " " + b[1]);
   ```
9. ```java
   int[][] m = {{1, 2}, {3, 4}};
   int[][] n = m.clone();
   n[0][0] = 100;
   n[1] = new int[]{7, 8};
   System.out.println(m[0][0] + " " + m[1][0] + " " + n[1][0]);
   ```
10. ```java
    public class Box {
        private int size = 5;
        public void grow(int size) {
            size = size + 1;
        }
        public static void main(String[] args) {
            Box b = new Box();
            b.grow(10);
            System.out.println(b.size);
        }
    }
    ```
11. ```java
    Map<String, Integer> stock = new HashMap<>();
    stock.put("apple", 3);
    int bananas = stock.get("banana");
    System.out.println(bananas);
    ```

### Part C: Spot and fix the bug
12. ```java
    public class Account {
        private double balance;
        public Account(double balance) {
            balance = balance;
        }
    }
    ```
13. ```java
    public static boolean sameScore(Integer s1, Integer s2) {
        return s1 == s2;
    }
    // sameScore(250, 250) returns false. Why? Fix it.
    ```
14. ```java
    // Should return a copy of the board that the caller can modify freely
    public char[][] copyBoard(char[][] board) {
        return board.clone();
    }
    ```

### Part D: Fill in the code
15. Complete `grow` so it actually increases the field by `amount` (keep the parameter name `amount`). Then write a version where the parameter is called `size` and it still works.
    ```java
    public class Plant {
        private int size;
        public void grow(int amount) { ________ }
    }
    ```

---

## Answer key

<details>
<summary>Part A</summary>

1. A local variable/parameter with the same name as a field hides the field in that scope. Bug: `this.balance` stays 0 after `balance = balance;` in a constructor.
2. A new outer array whose slots hold the **same** row references, so it's a shallow copy: modifying `copy[i][j]` changes the original.
3. Autoboxing: automatic primitive → wrapper conversion. Unboxing: wrapper → primitive. Generics and collections only work with objects, so primitives need object wrappers to go in e.g. `ArrayList<Integer>`.
4. Java caches `Integer` objects for -128..127, so both autoboxed 127s are the same object. 128 is outside the cache, so two different objects are created, and `==` compares references.
5. A `NullPointerException`: unboxing calls `x.intValue()` on `null`.

</details>

<details>
<summary>Part B</summary>

6. `true false true`
7. `x == y` unboxes and compares values; `x == z` compares two different objects (500 isn't cached).
   ```
   true false true
   ```
8. `b` is a separate copy; `c` is an alias.
   ```
   1 20 2
   ```
9. `n[0]` is the same row as `m[0]`, so `m[0][0]` becomes 100; `n[1]` was re-pointed, so `m[1]` is untouched.
   ```
   100 3 7
   ```
10. The parameter `size` shadows the field; only the local changes.
    ```
    5
    ```
11. `NullPointerException`: `get("banana")` returns `null`, and unboxing it to `int` fails.

</details>

<details>
<summary>Part C</summary>

12. `balance = balance;` assigns the parameter to itself. Fix: `this.balance = balance;`.
13. `250` is outside the -128..127 cache, so the two autoboxed `Integer`s are different objects and `==` compares references. Fix: `return s1.equals(s2);` (or `Objects.equals(s1, s2)` if either could be `null`).
14. `clone()` is shallow, so the rows are shared and the caller's changes affect the original board. Fix:
    ```java
    char[][] copy = new char[board.length][];
    for (int i = 0; i < board.length; i++) {
        copy[i] = board[i].clone();
    }
    return copy;
    ```

</details>

<details>
<summary>Part D</summary>

15. ```java
    public void grow(int amount) { size += amount; }      // no shadowing, so `this.` is optional
    public void grow(int size)   { this.size += size; }   // `this.` needed to reach the field
    ```

</details>
