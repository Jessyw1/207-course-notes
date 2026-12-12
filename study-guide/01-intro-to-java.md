# Chapter 1: Introduction to Java

[← Git](00-git.md) · [Index](README.md) · [Original notes](../01-introduction-to-java.md) · [Next: Classes →](02-classes.md)

## Summary

### 1.0 How Java runs

| | Interpreted (Python) | Compiled (C) | **Java (hybrid)** |
|---|---|---|---|
| Translation | Line by line at runtime by an interpreter | Whole program → machine code ahead of time | `javac` compiles `.java` → **bytecode** (`.class`); the **JVM** runs/optimizes bytecode at runtime |
| Portable? | Yes (needs interpreter) | **No**: must recompile per OS | **Yes**: same `.class` runs on any OS with a JVM |

```
javac HelloWorld.java   # produces HelloWorld.class (bytecode)
java HelloWorld         # JVM runs the class (no ".class" suffix)
```

Build tools (**Maven**, Gradle) automate compiling, dependencies and running for big projects; IntelliJ uses them for you.

**Layers** (first appearance of an idea the whole course returns to):
```
Java Applications
Java Virtual Machine (JVM)   ← hides OS differences: "write once, run anywhere"
Operating System
Hardware
```
Each layer has its own responsibility; the app developer doesn't worry about OS details because the JVM does.

### 1.1 First program

```java
public class Hello {
    public static void main(String[] args) {   // IntelliJ shortcut: psvm
        System.out.println(7 + 5);             // prints 12, then a newline
    }
}
```
- **No code outside a class.** No free functions, only methods.
- Running a class runs its `main` method (like Python's `if __name__ == '__main__':`).
- `{}` define blocks; indentation is only for humans. Statements end with `;`.
- `System.out.println`: `System` is a class, `out` is a static field of it (a `PrintStream`), `println` is a method on that object.

### 1.2 Variables and static typing

🧠 In Python, **objects** have types but variables don't. In Java, **every variable has a declared type that can never change**, and the compiler enforces it.

```java
int i;          // declaration: name + type, memory reserved
i = 42;         // assignment
int j = 42;     // both at once
```
Java tracks 4 things per variable: **name, type, memory location, value**. Only the value can change.

Compile errors Python could never give you:

| Code | Error |
|---|---|
| `i = 42;` (never declared) | cannot find symbol / cannot be resolved |
| `int i = 19.6;` | incompatible types: possible lossy conversion from double to int |
| `int i = 15; int i = 42;` | variable `i` is already defined |

`double d = 19;` is **fine**: widening `int → double` loses no information.

> ⚠️ **Heads-up (defaults):** the notes say that after `int i;` the variable gets the default value `0`. That's only true for **fields** (instance/static variables) and **array elements**. A **local variable** (declared inside a method) has *no* default. Using it before assigning is a compile error: `int i; System.out.println(i);` → *"variable i might not have been initialized"*. Defaults: numbers `0`/`0.0`, `boolean` `false`, `char` `'\u0000'`, any reference type `null`.

### 1.3 Primitive vs. reference types 🧠

| | Primitive | Reference |
|---|---|---|
| Examples | `int`, `double`, `boolean`, `char` (also `long`, `short`, `byte`, `float`) | `String`, `StringBuilder`, arrays, any class |
| Naming | lowercase | Uppercase |
| Variable holds | the **value itself** | a **reference** (id/address) to an object in the heap |
| Assigning `b = a` | copies the value; independent | copies the reference; now **aliases** |
| `==` compares | values | **identity** (same object?) |

Java literals differ from Python: `String` uses double quotes `"Jude"`, `char` uses single quotes `'x'`, booleans are `true`/`false` (lowercase), and `double` is Python's `float`.

**Memory model** (draw these, using made-up ids rather than arrows):
- **Call stack:** one *frame* per running method, holding its local variables and parameters.
- **Object space (heap):** all objects.
- **Static space:** static (class) variables.

```java
int age = 21;          // frame: age = 21            (value in the box)
String name = "Jude";  // frame: name = id7  → heap: id7: String "Jude"
```

### 1.4 Strings

- `String` is a **reference type** and **immutable**. Every "change" (`concat`, `replace`, `+`, `trim`, `substring`) returns a **new** String.
- Create with a literal `"Hello"` or `new String("Hello")`.

**String pool (interning):** literals are stored once in a pool and reused.
```java
String a = "Hello";
String b = "Hello";              // same pooled object as a
String c = new String("Hello");  // forces a brand-new object
a == b        // true  (same object)
a == c        // false (different objects)
a.equals(c)   // true  (same characters)
```
> 🧠 **Rule:** compare string *contents* with `.equals(...)`, never `==`. `==` "working" for literals is an implementation detail of the pool.

Python ↔ Java string methods:

| Python | Java |
|---|---|
| `s[2]` | `s.charAt(2)` (returns `char`) |
| `s[2:4]` | `s.substring(2, 4)` (end exclusive) |
| `s.strip()` | `s.trim()` |
| `len(s)` | `s.length()` (a method, with `()`) |
| `str(5)` | `String.valueOf(5)` (static, overloaded) |

**`StringBuilder`** is the **mutable** version, which is faster when building a string piece by piece (no new object per change):
```java
StringBuilder sb = new StringBuilder("ban");  // NOT: StringBuilder sb = "ban";  (compile error)
sb.append("phone");      // "banphone"
sb.insert(3, "ana");     // "bananaphone"
sb.setCharAt(3, 'o');    // "banonaphone"  (second arg is a char → single quotes)
sb.reverse();            // "enohpanonab"
String result = sb.toString();
```

### 1.5 Using classes (client code)

- **Abstraction** = a simplified view that keeps only the relevant details (a `Student` class has a name and number, not a height).
- **Instantiate** with `new`: `StringBuilder n = new StringBuilder("Ana");`. `new` (1) allocates memory, (2) evaluates the arguments, (3) runs the matching constructor (chosen by number/types of args), and (4) returns a reference.
- **API** (Application Programming Interface) = the documented *what* (methods, params, return values), not the *how*. Clients rely only on the API, so implementers can change internals freely. Same idea as a helper method.
- **Instance methods** are called on an object: `band.length()`.
- **Static (class) methods/fields** are called on the class: `Math.cos(48)`, `String.valueOf(12)`, `Integer.BYTES`.
- **Overloading** = same method name, different parameter lists (e.g. `valueOf(int)`, `valueOf(double)`, ...).
- **Garbage collection:** Java frees an object automatically once no variable can reach it. Setting a variable to `null` drops a reference (usually unnecessary).

### 1.6 Arrays

- **Fixed length**, set at construction. **All elements one type.** Arrays are **reference types**.
```java
int[] numbers;                 // declares a variable (no array yet)
numbers = new int[5];          // array object of 5 ints, all 0
int[] powers = {1, 2, 4, 8};   // initializer: makes the array with exactly these values
numbers.length                 // a field, NOT a method: no ()
numbers[1] = 512;
```
- Size is not part of the type: any `int[]` can be assigned to `numbers`.
- **No negative indices, no slicing.** Out of range → `ArrayIndexOutOfBoundsException` at runtime.
- Why have arrays when `ArrayList` exists? **Efficiency**: no overhead for growing/shrinking.

**Mixed types via `Object[]` and casting:**
```java
Object[] misc = new Object[3];
misc[0] = "Songbird";
misc[1] = new Monster("Fred");
String s = misc[0];            // COMPILE error: Object might not be a String
String s = (String) misc[0];   // OK: you promise it is
String t = (String) misc[1];   // compiles, but RUNTIME ClassCastException
```
The compiler only knows the **declared** type (`Object`). A cast is your promise about the **runtime** type, checked when the program runs.

**2D arrays are arrays of arrays:**
```java
int[][] table = new int[50][3];   // 50 rows, each an int[3]
table[49][2] = 123;               // OK
table[2][49] = 123;               // runtime ArrayIndexOutOfBoundsException

int[][] jagged = new int[3][];    // rows not created yet (all null)
jagged[0] = new int[6];
jagged[1] = new int[99];          // rows can have different lengths
```

### 1.7 Aliasing 🧠

Two variables that refer to the **same object** are **aliases**. Only reference types can alias; primitives can't.

```java
Monster one = new Monster(12);
Monster two = one;     // alias
two.grow();            // mutates the ONE shared object
one.size();            // 24: one sees the change
```

A side effect through an alias needs **both** of these: (1) an alias exists, (2) the object is **mutable**. With an immutable `String`, "changing" it makes a new object, so the other alias is unaffected:
```java
String name = "Justin";
String pm = name;
pm = pm.replace('u', 'U');   // pm now refers to a NEW String
// name is still "Justin"
```

**Copies:**
```java
String[] words = {"a", "b", "c"};
String[] copy1 = words;                  // NOT a copy: alias of the same array
String[] copy2 = new String[words.length];
for (int i = 0; i < words.length; i++) {
    copy2[i] = words[i];                 // shallow copy: new array, same element objects
}
```
- **Shallow copy:** a new outer container, but its elements reference the *same* objects as the original.
- **Deep copy:** copy at *every* level. Needed when the elements are themselves mutable (arrays, `Monster`s...).

```java
int[][] table = {{11, 22}, {5, 10}};
int[][] copy = new int[2][2];
for (int i = 0; i < table.length; i++) {
    copy[i] = table[i];        // copies the ROW REFERENCES (shallow)
}
copy[0] = new int[]{0, 0};     // re-points copy[0]; table unaffected
copy[1][1] = -99999;           // mutates the shared row → table[1][1] is now -99999 too!
```

### 1.8 Control structures

```java
if (x > 100) {                // parentheses REQUIRED
    ...
} else if (x > 50) {          // "else if", not elif
    ...
} else {
    ...
}
```
- `&&`, `||`, `!` replace Python's `and`, `or`, `not`.
- **Always use braces.** Without them, only the *first* statement belongs to the `if`, whatever the indentation:
  ```java
  if (size > 500)
      System.out.println("big");
      sections = 3;            // ALWAYS runs: not part of the if
  ```
- An `else` attaches according to the braces, not the indentation.

**Loops:**
```java
for (int i = 0; i < arr.length; i++) { ... }   // init; condition; update
for (int x : arr) { ... }                      // enhanced for (prefer when you don't need i)
while (cond) { ... }
do { ... } while (cond);                       // body runs at least once; note the ;
```
- Order of a classic `for`: init once → check condition → body → update → check → ...
- A variable declared in the `for` header only exists inside the loop (scope).

**`i++` vs `++i`:** both add 1, but inside an expression `i++` yields the **old** value and `++i` the **new** value.
```java
int i = 5;
int a = i++;   // a = 5, i = 6
int b = ++i;   // i = 7, b = 7
```

> ➕ **Extra:** integer division truncates: `7 / 2` is `3`, while `7 / 2.0` and `(double) 7 / 2` are `3.5`. That's why `classSize / 2` stays an `int`.

### 1.9 Parameters 🧠

Calling a method: push a new frame, create the parameters in it, then **assign each argument's value to its parameter** (`param = arg;`). When the method returns, the frame and all its locals disappear.

> 🧠 Java is always **pass-by-value**. For a reference type, "the value" *is the reference*, so the parameter becomes an **alias** of the argument's object.

| You pass... | Can the method change the caller's thing? |
|---|---|
| a primitive (`int`) | **No.** The method gets its own copy. |
| a reference to a **mutable** object (`StringBuilder`, array) | **Yes:** mutating through the alias changes the shared object. |
| a reference to an **immutable** object (`String`) | **No.** Reassigning the parameter only re-points the local alias. |
| any reference, but the method **reassigns** the parameter (`sb = new StringBuilder()`) | **No.** Only the local variable changes. |

```java
static void increase(int i)            { i = i + 1000; }          // caller's int unchanged
static void increase(StringBuilder sb) { sb.append(sb).append("!"); } // "rah" → "rahrah!"
static void increase(String s)         { s = s + s + "!"; }       // caller still "moo"
```
To "change" a primitive or immutable argument: **return** the new value and reassign in the caller: `cost = increased(cost);` (Name such methods with a noun/adjective like `increased`, since they return a value instead of doing an action.)

---

## Quiz

### Part A: Concepts
1. What does `javac` produce, and what runs it? Why does this make Java more portable than C?
2. Name the three areas of the memory model and what lives in each.
3. Give two differences between a primitive type and a reference type.
4. Why does Java have arrays when `ArrayList` exists?
5. What are the two conditions needed for a side effect through an alias?
6. Explain the difference between a shallow and a deep copy of a `Monster[]`.
7. "Java passes objects by reference." Is this accurate? Explain.
8. Why is `valueOf` a **static** method of `String` instead of an instance method?
9. True or false: a local variable declared as `int count;` has the value `0` until you assign it.

### Part B: Will it compile? (yes / compile error / runtime error)
10. `double d = 19;`
11. `int n = 19.6;`
12. `StringBuilder sb = "hello";`
13. `char c = "x";`
14. ```java
    Object[] stuff = {"a", Integer.valueOf(3)};
    String s = stuff[0];
    ```
15. ```java
    Object[] stuff = {"a", Integer.valueOf(3)};
    String s = (String) stuff[1];
    ```
16. ```java
    int[] arr = {1, 2, 3};
    System.out.println(arr[-1]);
    ```
17. ```java
    int[] arr = new int[3];
    int len = arr.length();
    ```

### Part C: Predict the output
18. ```java
    String a = "Hi";
    String b = "Hi";
    String c = new String("Hi");
    System.out.println(a == b);
    System.out.println(a == c);
    System.out.println(a.equals(c));
    ```
19. ```java
    StringBuilder sb = new StringBuilder("cat");
    sb.append("nap");
    sb.insert(0, "s");
    sb.setCharAt(1, 'C');
    System.out.println(sb);
    System.out.println(sb.reverse());
    ```
20. ```java
    int i = 3;
    int a = i++ + 10;
    int b = ++i + 10;
    System.out.println(i + " " + a + " " + b);
    ```
21. ```java
    int[] A = {2, 4, 6, 8, 10};
    int i = 0;
    while (A[i++] < 7);
    System.out.println(i);
    ```
22. ```java
    int x = 0;
    if (x > 5)
        System.out.println("big");
        System.out.println("done");
    ```
23. ```java
    static void change(int n, int[] arr, String s, StringBuilder sb) {
        n = 99;
        arr[0] = 99;
        s = s + "!";
        sb.append("!");
        arr = new int[]{-1};
    }
    public static void main(String[] args) {
        int n = 1;
        int[] arr = {1, 2};
        String s = "hi";
        StringBuilder sb = new StringBuilder("hey");
        change(n, arr, s, sb);
        System.out.println(n + " " + arr[0] + " " + s + " " + sb);
    }
    ```
24. ```java
    int[][] grid = {{1, 2}, {3, 4}};
    int[][] copy = grid.clone();     // (clone copies the outer array only)
    copy[0] = new int[]{9, 9};
    copy[1][0] = 7;
    System.out.println(grid[0][0] + " " + grid[1][0]);
    ```
25. ```java
    System.out.println(7 / 2 + " " + 7 / 2.0 + " " + (double) (7 / 2));
    ```

### Part D: Fill in the code
26. Complete the method so it returns the number of **even** values in `nums`, using an enhanced for-loop.
    ```java
    public static int countEvens(int[] nums) {
        // your code
    }
    ```
27. Complete `deepCopy` so the result shares **no** arrays with `original` (rows may have different lengths).
    ```java
    public static int[][] deepCopy(int[][] original) {
        // your code
    }
    ```
28. Complete `initials` so `initials(new String[]{"Grace", "Murray", "Hopper"})` returns `"GMH"`. Use a `StringBuilder`.
    ```java
    public static String initials(String[] names) {
        // your code
    }
    ```
29. The method below doesn't change the caller's `price`. Rewrite it (and the call) so it works.
    ```java
    static void addTax(double price) { price = price * 1.13; }
    // in main:
    double price = 100;
    addTax(price);
    ```

### Part E: Spot the bug
30. This is supposed to print the sum of all elements. Find **two** bugs.
    ```java
    int[] vals = {3, 5, 7};
    int sum;
    for (int i = 0; i <= vals.length; i++) {
        sum += vals[i];
    }
    System.out.println(sum);
    ```
31. The author wanted `backup` to keep the old scores after `scores` is modified. Why doesn't it?
    ```java
    int[] scores = {80, 90};
    int[] backup = scores;
    scores[0] = 0;
    ```

### Part F: Memory model
32. Draw the memory model (stack frame + heap, with ids) right after the last line runs:
    ```java
    String[] words = {"hi", "yo"};
    String[] alias = words;
    String[] copy = {words[0], words[1]};
    alias[1] = "hey";
    ```

---

## Answer key

<details>
<summary>Part A: Concepts</summary>

1. Bytecode (`.class` files), which the **JVM** runs. The same bytecode runs on any OS with a JVM; C compiles to OS/machine-specific code and must be recompiled per platform.
2. **Call stack** (one frame per active method, holding locals and parameters), **object space/heap** (objects), **static space** (static/class variables).
3. Any two: primitives store the value directly, references store an address/id; primitives can't be aliased; `==` compares values for primitives but identity for references; primitives are lowercase (`int`), reference types are classes (`String`); primitives can't be `null`.
4. Efficiency. A fixed-size array has no overhead for resizing, while `ArrayList` pays extra time/space to support growing.
5. (1) Two variables refer to the same object, and (2) the object is **mutable** (and gets mutated).
6. Shallow: a new array whose slots refer to the **same** `Monster` objects, so `copy[0].grow()` affects the original's monster. Deep: new array **and** new `Monster` objects, so nothing is shared.
7. Not accurate. Java is always pass-by-**value**; for objects, the value passed is the reference. So the method can mutate the shared object, but reassigning the parameter never affects the caller's variable.
8. Converting an `int` to a String doesn't depend on any particular String instance; there's no "this" to ask. It belongs to the class as a whole.
9. **False.** Local variables have no default, and reading it before assignment is a compile error. (Fields and array elements do default to `0`.)

</details>

<details>
<summary>Part B: Will it compile?</summary>

10. Yes (widening int → double; `d` is `19.0`).
11. Compile error (lossy double → int).
12. Compile error (a `String` is not a `StringBuilder`).
13. Compile error (`"x"` is a String; a `char` literal needs `'x'`).
14. Compile error (declared type of `stuff[0]` is `Object`; needs a cast).
15. Compiles, then **runtime** `ClassCastException` (an `Integer` is not a `String`).
16. Compiles, then **runtime** `ArrayIndexOutOfBoundsException`.
17. Compile error: `length` is a field for arrays, so it's `arr.length` (no parentheses).

</details>

<details>
<summary>Part C: Predict the output</summary>

18. ```
    true
    false
    true
    ```
19. `"cat"` → `"catnap"` → `"scatnap"` → index 1 becomes `'C'` → `"sCatnap"`.
    ```
    sCatnap
    pantaCs
    ```
20. `a = 3 + 10 = 13` (then i = 4); `++i` makes i = 5 so `b = 15`.
    ```
    5 13 15
    ```
21. Checks `A[0]=2` (i→1), `A[1]=4` (i→2), `A[2]=6` (i→3), `A[3]=8` fails (i→4 anyway, since the increment happens even when the test is false).
    ```
    4
    ```
22. Only the first statement is inside the `if`.
    ```
    done
    ```
23. `n` is a primitive copy, so 1. `arr[0] = 99` mutates the shared array, so 99 (the later `arr = new int[]{-1}` only re-points the local). `s` is immutable, so `"hi"`. `sb` is mutated, so `"hey!"`.
    ```
    1 99 hi hey!
    ```
24. `copy[0]` is re-pointed (grid unaffected) but `copy[1]` is the same row object as `grid[1]`.
    ```
    1 7
    ```
25. `7/2` is int division = 3; `7/2.0` = 3.5; `(double)(7/2)` divides first (3) then converts, giving 3.0.
    ```
    3 3.5 3.0
    ```

</details>

<details>
<summary>Part D: Fill in the code</summary>

26. ```java
    public static int countEvens(int[] nums) {
        int count = 0;
        for (int n : nums) {
            if (n % 2 == 0) {
                count++;
            }
        }
        return count;
    }
    ```
27. ```java
    public static int[][] deepCopy(int[][] original) {
        int[][] result = new int[original.length][];
        for (int i = 0; i < original.length; i++) {
            result[i] = new int[original[i].length];
            for (int j = 0; j < original[i].length; j++) {
                result[i][j] = original[i][j];
            }
        }
        return result;
    }
    ```
    (`result[i] = original[i].clone();` also works, because the rows hold primitives.)
28. ```java
    public static String initials(String[] names) {
        StringBuilder sb = new StringBuilder();
        for (String name : names) {
            sb.append(name.charAt(0));
        }
        return sb.toString();
    }
    ```
29. ```java
    static double withTax(double price) { return price * 1.13; }
    // in main:
    double price = 100;
    price = withTax(price);
    ```

</details>

<details>
<summary>Part E: Spot the bug</summary>

30. (1) `sum` is a local variable that's never initialized, so `sum += ...` is a compile error. Fix: `int sum = 0;`. (2) `i <= vals.length` runs one past the end, giving `ArrayIndexOutOfBoundsException`. Fix: `i < vals.length` (or use `for (int v : vals)`).
31. `backup = scores` copies the **reference**, so they're aliases of one array. Use `int[] backup = scores.clone();` (fine here because the elements are primitives).

</details>

<details>
<summary>Part F: Memory model</summary>

32. ```
    STACK (main)                 HEAP
    words = id1                  id1: String[] [id3, id5]
    alias = id1                  id2: String[] [id3, id4]
    copy  = id2                  id3: "hi"
                                 id4: "yo"
                                 id5: "hey"
    ```
    `words` and `alias` share array `id1`, so `alias[1] = "hey"` changes what `words[1]` shows. `copy` is a separate array still pointing at `"yo"`; `"hi"` is shared by both arrays (a shallow copy), which is harmless because Strings are immutable.

</details>
