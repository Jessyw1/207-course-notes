# Chapter 6: Generics

[← Gotchas](05-gotchas.md) · [Index](README.md) · [Original notes](../06-generics.md) · [Next: Collections →](07-collections.md)

## Summary

**Generics** let a class or method work with a type you specify later, with the compiler checking it. You get reuse **without casts** and with **compile-time type safety**.

```java
ArrayList<Integer> nums = new ArrayList<>();   // <> "diamond": type inferred from the left
nums.add(1);                                   // autoboxed
Integer x = nums.get(0) + 5;                   // no cast needed
nums.add("hi");                                // COMPILE error, caught early
```
➕ **Extra (why it matters):** before generics you'd use a raw `ArrayList` of `Object`, and every `get` needed a cast like `(Integer) list.get(0)`. A wrong type only failed at **runtime** with `ClassCastException`. Generics move that error to **compile time**.

- Type arguments must be **reference types**: `List<Integer>`, never `List<int>`. That's why wrapper classes exist (Ch. 5).
- In this course you'll mostly *use* generic classes (`ArrayList<T>`, `Comparable<T>`, `Map<K, V>`) rather than write them.

### 6.1 Writing a generic class

```java
public class Box<T> {          // T is a type parameter
    private T item;
    public void set(T item) { this.item = item; }
    public T get() { return item; }
}

Box<String> b = new Box<>();
b.set("Hello");
String s = b.get();            // no cast
b.set(42);                     // compile error: Box<String> only takes Strings
```
Multiple type parameters are fine: `class Pair<K, V> { ... }`.

### 6.2 Bounded type parameters 🧠

Restrict `T` so you can call methods on it:
```java
public static <T extends Comparable<T>> T max(T a, T b) {
    return a.compareTo(b) >= 0 ? a : b;    // allowed: T is guaranteed to have compareTo
}
```
- `<T ...>` **before the return type** declares a **generic method**.
- `T extends X` means "T is X or a subtype of X". `extends` is used for **both** classes and interfaces here.
- Calling `max` with a type that isn't `Comparable` is a **compile-time** error.

#### Wildcards: `?` and `? super T`
`Collections.sort` is declared as:
```java
public static <T extends Comparable<? super T>> void sort(List<T> list)
```
`? super T` = "some type that is `T` **or a supertype of** `T`". Why bother?
```java
class Animal implements Comparable<Animal> { ... }
class Dog extends Animal { ... }
List<Dog> dogs = ...;
Collections.sort(dogs);
```
`Dog` is `Comparable<Animal>`, **not** `Comparable<Dog>`. A bound of `T extends Comparable<T>` would reject `List<Dog>`; `Comparable<? super T>` accepts it, because comparing as `Animal`s is good enough to order `Dog`s.

> ➕ **Extra:** `? extends T` is the other wildcard: "T or a subtype". Rule of thumb: use `? extends T` when you only **read** T's out of a structure, and `? super T` when you **pass T's in** (to it or its methods). `compareTo` *takes* a T, hence `super`.
>
> ➕ **Extra:** `List<Dog>` is **not** a subtype of `List<Animal>`, even though `Dog` is a subtype of `Animal`. Otherwise you could add a `Cat` to a list of dogs through the `List<Animal>` reference. Wildcards are how you write a method that accepts either.

### Type erasure
Generics are a **compile-time** feature. The compiler checks types, then **erases** type parameters and inserts casts. At runtime the JVM doesn't know what `T` was. Consequences:
- ❌ `new T()`
- ❌ `x instanceof T`
- ❌ `new T[10]`
- `List<String>` and `List<Integer>` are the **same class** at runtime.

> ⚠️ **Heads-up:** the notes say type parameters are "replaced with `Object`". That's true for an unbounded `T`. A bounded parameter is erased to its **bound**: `T extends Comparable<T>` becomes `Comparable`.

---

## Quiz

### Part A: Concepts
1. Give two benefits of generics over storing everything as `Object`.
2. Why is `ArrayList<int>` illegal, and what do you use instead?
3. What does `<T extends Comparable<T>>` guarantee, and what does it let you do inside the method?
4. In `<T extends Comparable<? super T>>`, what does `? super T` mean? Give an example class hierarchy where it matters.
5. What is type erasure? Name two things you can't do because of it.
6. In a generic **method** declaration, where does the `<T>` go?

### Part B: Compile error or OK?
7. `Box<String> b = new Box<>(); b.set("x"); String s = b.get();`
8. `Box<String> b = new Box<>(); b.set(5);`
9. `Box<Integer> b = new Box<>(); b.set(5); int n = b.get();`
10. `List<Double> ds = new ArrayList<>(); ds.add(3);`
11. Inside `class Box<T>`: `T fresh = new T();`
12. Given `static <T extends Comparable<T>> T max(T a, T b)`: `max(new Object(), new Object())`
13. Given the same `max`: `max("pear", "apple")`

### Part C: Predict the output
14. ```java
    static <T extends Comparable<T>> T max(T a, T b) {
        return a.compareTo(b) >= 0 ? a : b;
    }
    // main:
    System.out.println(max(3, 7) + " " + max("pear", "apple") + " " + max(2.5, 2.5));
    ```
15. ```java
    List<String> a = new ArrayList<>();
    List<Integer> b = new ArrayList<>();
    System.out.println(a.getClass() == b.getClass());
    ```

### Part D: Fill in the code
16. Write a generic class `Pair<A, B>` with a constructor, `getFirst()`, `getSecond()`, and a method `swap()` that returns a **new** `Pair<B, A>`.
17. Write a generic static method `count` that returns how many elements of a `List<T>` equal a given `T target` (using `equals`).
18. Write a generic static method `largest` that returns the largest element of a non-empty `List<T>`, where `T` must be comparable to itself.

### Part E: Read the code
19. What's wrong with this "generic" code, and what error does the caller hit?
    ```java
    ArrayList list = new ArrayList();   // raw type, no <>
    list.add("hello");
    list.add(42);
    for (Object o : list) {
        String s = (String) o;
        System.out.println(s.length());
    }
    ```

---

## Answer key

<details>
<summary>Part A</summary>

1. Type errors are caught at **compile time** instead of as runtime `ClassCastException`s; no casts needed when reading values; the same code can be reused for many types.
2. Type arguments must be reference types. Use the wrapper: `ArrayList<Integer>` (autoboxing handles conversion).
3. `T` implements `Comparable<T>`, so you can call `a.compareTo(b)` on values of type `T`.
4. "Some type that is T or a superclass of T." Example: `Animal implements Comparable<Animal>`, `Dog extends Animal`. `Dog` is only `Comparable<Animal>`, so `sort(List<Dog>)` needs `? super T` to be accepted.
5. The compiler checks generic types and then removes them (replacing with the bound/`Object` plus casts), so the runtime doesn't know `T`. You can't do `new T()`, `instanceof T`, or `new T[n]`.
6. Before the return type: `public static <T> void f(T x)`.

</details>

<details>
<summary>Part B</summary>

7. OK.
8. Compile error (an `int` can't go in a `Box<String>`).
9. OK (autobox on `set`, unbox on `get`).
10. Compile error: `3` is an `int`, which autoboxes to `Integer`, not `Double`. Use `3.0` (or `3d`).
11. Compile error (erasure: `T` is unknown at runtime).
12. Compile error: `Object` doesn't implement `Comparable`.
13. OK, returns `"pear"`.

</details>

<details>
<summary>Part C</summary>

14. ```
    7 pear 2.5
    ```
15. `true`: erasure means both are just `ArrayList` at runtime.

</details>

<details>
<summary>Part D</summary>

16. ```java
    public class Pair<A, B> {
        private final A first;
        private final B second;

        public Pair(A first, B second) {
            this.first = first;
            this.second = second;
        }
        public A getFirst()  { return first; }
        public B getSecond() { return second; }
        public Pair<B, A> swap() { return new Pair<>(second, first); }
    }
    ```
17. ```java
    public static <T> int count(List<T> list, T target) {
        int n = 0;
        for (T item : list) {
            if (item.equals(target)) {
                n++;
            }
        }
        return n;
    }
    ```
18. ```java
    public static <T extends Comparable<T>> T largest(List<T> list) {
        T best = list.get(0);
        for (T item : list) {
            if (item.compareTo(best) > 0) {
                best = item;
            }
        }
        return best;
    }
    ```
    (The fully general signature is `<T extends Comparable<? super T>>`.)

</details>

<details>
<summary>Part E</summary>

19. It uses a **raw type**, so the compiler can't stop `42` from being added. The cast `(String) o` fails at **runtime** with a `ClassCastException` on the second element (after printing `5` for `"hello"`). With `ArrayList<String>`, `list.add(42)` would be a compile error and no cast would be needed.

</details>
