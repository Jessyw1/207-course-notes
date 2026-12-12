# Chapter 7: Collections

[← Generics](06-generics.md) · [Index](README.md) · [Original notes](../07-collections.md) · [Next: Program Specification →](08-program-specification.md)

## Summary

A **collection** is an object that holds a group of objects. The **Java Collections Framework (JCF)** = the collection **interfaces** + their **implementations** + utility static methods (e.g. `Collections.sort`).

### 7.1 Interfaces vs. implementations 🧠

```
Iterable<T>
  └─ Collection<T>            add, remove, size, contains, ...
       ├─ List<T>             ordered, indexed, duplicates OK      → ArrayList, LinkedList
       ├─ Set<T>              no duplicates                        → HashSet, TreeSet
       └─ Queue<T>            ordering for removal (FIFO, priority) → LinkedList, PriorityQueue
Map<K, V>                     key → value (NOT a Collection)       → HashMap, TreeMap
```
`Collection` itself is very general: it doesn't say whether order matters or duplicates are allowed. The sub-interfaces pin that down.

Choose an implementation by reading its documented guarantees:

| Implementation | Backed by | Core ops | Iteration order |
|---|---|---|---|
| `ArrayList` | resizable array | fast `get(i)` by index | insertion order |
| `HashSet` / `HashMap` | hash table | **O(1)** `add`/`remove`/`contains` / `get`/`put` | **no guarantee** |
| `TreeSet` / `TreeMap` | balanced tree | **O(log n)** | **sorted** (natural order or a `Comparator`) |

🧠 **Declare with the interface, construct with the implementation:**
```java
List<String> names = new ArrayList<>();
Map<String, Integer> ages = new HashMap<>();
```
You can switch implementations later by changing one line. This is "program to an interface" (Ch. 3), and it's the DIP in miniature (Ch. 9).

### 7.2.1 `List`
Like Python's `list`: grows and shrinks.
```java
List<String> team = new ArrayList<>();
team.add("Juanita");                 // append
team.add(0, "Amelie");               // insert at index
team.get(0);                         // "Amelie" (already a String, no cast)
team.size();
team.contains("alex");               // uses equals
team.set(1, "Abhinav");
team.remove("Abhinav");              // by value
System.out.println(team);            // [Amelie]  (nice toString)
```
- Elements must be **objects**: `List<Integer>`, with autoboxing on `add` and unboxing on `int x = list.get(0);`.
- `List<Object>` allows mixed types (with the casting downsides from Ch. 1).

> ➕ **Extra gotcha:** on a `List<Integer>`, `list.remove(1)` removes the element at **index** 1 (the `remove(int)` overload wins). To remove the value 1, write `list.remove(Integer.valueOf(1))`.

### 7.2.2 `Set`
No duplicates, no positions.
```java
Set<String> s = new TreeSet<>();
s.add("hello");
s.add("silly");
s.add("goodbye!");      // returns true  (added)
s.add("silly");         // returns false (already there)
System.out.println(s);  // [goodbye!, hello, silly]
```
> ⚠️ **Heads-up:** the notes' comment says the elements of the `TreeSet` "could come out in any order." That's true of a **`HashSet`**, but a **`TreeSet` is always sorted** (here alphabetically: `[goodbye!, hello, silly]`).

### Iteration: `Iterable` and `Iterator`
```java
Iterator<String> it = s.iterator();
while (it.hasNext()) {
    String word = it.next();
}
for (String word : s) { ... }   // enhanced for: same thing, shorter
```
> ⚠️ **Heads-up:** the notes say `Iterable` "guarantees that it provides a `hasNext` and a `next` method." More precisely there are **two** interfaces:
> - `Iterable<T>` requires **one** method, `Iterator<T> iterator()`. Anything `Iterable` works in a for-each loop.
> - `Iterator<T>` is the object that requires `hasNext()` and `next()`.

To make your own class work in a for-each loop, implement `Iterable<T>` and return an `Iterator<T>`:
```java
public class Week implements Iterable<String> {
    private final String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};

    @Override
    public Iterator<String> iterator() {
        return new Iterator<String>() {          // anonymous class, as in Ch. 4
            private int index = 0;
            @Override public boolean hasNext() { return index < days.length; }
            @Override public String next()     { return days[index++]; }
        };
    }
}
for (String d : new Week()) { ... }
```
➕ **Extra:** don't add/remove from a collection while for-each-ing over it; you'll get a `ConcurrentModificationException`. Use `it.remove()` on an explicit iterator, or `removeIf(...)`.

### 7.2.3 `Map`
Like Python's `dict`: each key maps to one value.
```java
Map<String, Integer> codes = new HashMap<>();
codes.put("csc", 207);
codes.put("csc", 209);        // replaces: one value per key
codes.get("csc");             // 209
codes.get("mat");             // null: missing key (not an exception like Python's KeyError)
codes.containsKey("bio");
codes.getOrDefault("mat", 0);
for (String k : codes.keySet()) { ... }
for (Map.Entry<String, Integer> e : codes.entrySet()) { e.getKey(); e.getValue(); }
```
- `HashMap`: O(1) `get`/`put` (if the hash table stays healthy), with **no order** guarantee. `TreeMap` keeps keys sorted.
- Keys don't have to be immutable (unlike Python), but **mutating a key after inserting it breaks the map**, because its hash code changes.
- Keys of a `HashMap`/elements of a `HashSet` need correct `equals` **and** `hashCode` (Ch. 2).

---

## Quiz

### Part A: Concepts
1. What's the difference between `Collection`, `List`, `Set` and `Map`? Which one is not a sub-interface of `Collection`?
2. `HashSet` vs `TreeSet`: compare running time of `add`/`contains` and iteration order.
3. Why write `List<String> x = new ArrayList<>();` instead of `ArrayList<String> x = new ArrayList<>();`?
4. What's the difference between `Iterable` and `Iterator`? Which methods does each require?
5. What does `map.get(key)` return for a missing key? What's the danger if the value type is `Integer` and you assign to an `int`?
6. Why is mutating an object that's being used as a `HashMap` key dangerous?
7. You override `equals` in `Point` but not `hashCode`, then add `new Point(1,2)` to a `HashSet`. What might `set.contains(new Point(1,2))` return, and why?

### Part B: Which collection?
For each, pick an interface and an implementation, and justify in one line.

8. Student numbers you'll look up to see if someone is enrolled; order doesn't matter.
9. Song titles in the order the user added them, duplicates allowed.
10. A dictionary from word → definition, printed in alphabetical order of word.
11. A leaderboard of unique usernames, always kept sorted.

### Part C: Predict the output
12. ```java
    Set<String> s = new TreeSet<>();
    System.out.println(s.add("pear"));
    System.out.println(s.add("apple"));
    System.out.println(s.add("pear"));
    s.add("fig");
    System.out.println(s + " " + s.size());
    ```
13. ```java
    List<Integer> nums = new ArrayList<>();
    nums.add(5); nums.add(1); nums.add(5); nums.add(3);
    nums.remove(1);
    System.out.println(nums + " " + nums.contains(5) + " " + nums.indexOf(3));
    ```
14. ```java
    Map<String, Integer> m = new HashMap<>();
    m.put("a", 1);
    m.put("b", 2);
    m.put("a", 3);
    System.out.println(m.get("a") + " " + m.get("z") + " " + m.size());
    ```
15. ```java
    Map<Character, Integer> counts = new TreeMap<>();
    for (char c : "banana".toCharArray()) {
        counts.put(c, counts.getOrDefault(c, 0) + 1);
    }
    System.out.println(counts);
    ```

### Part D: Fill in the code
16. Write `wordLengths(List<String> words)` returning a `Map<String, Integer>` from each word to its length.
17. Write `uniqueSorted(List<String> words)` that returns a `List<String>` of the distinct words in alphabetical order. (Hint: use a `TreeSet`.)
18. Complete `iterator()` so that `for (int x : new Countdown(3))` visits `3, 2, 1`.
    ```java
    public class Countdown implements Iterable<Integer> {
        private final int start;
        public Countdown(int start) { this.start = start; }

        @Override
        public Iterator<Integer> iterator() {
            // your code
        }
    }
    ```

### Part E: Spot the bug
19. ```java
    List<int> scores = new ArrayList<>();
    ```
20. ```java
    List<String> names = new ArrayList<>(List.of("Bo", "Ana", "Cy"));
    for (String n : names) {
        if (n.startsWith("B")) {
            names.remove(n);
        }
    }
    ```

---

## Answer key

<details>
<summary>Part A</summary>

1. `Collection` = any group of objects (general add/remove/size/contains). `List` = ordered and indexed, duplicates allowed. `Set` = no duplicates. `Map` = key → value pairs. **`Map`** is not a `Collection`.
2. `HashSet`: O(1) add/contains, no iteration-order guarantee. `TreeSet`: O(log n), iterates in sorted order.
3. Code depends only on the `List` interface, so you can swap implementations by changing one line, and you can't accidentally rely on `ArrayList`-only methods. ("Program to an interface.")
4. `Iterable<T>` requires `iterator()`, which lets an object be used in a for-each loop. `Iterator<T>` requires `hasNext()` and `next()` and does the actual stepping.
5. `null`. Assigning that to an `int` unboxes `null`, giving a `NullPointerException`.
6. The map stored it in a location based on its old hash code; after mutation it hashes elsewhere, so `get`/`containsKey` can't find it.
7. Probably **false**. The two equal points have different (identity-based) hash codes, so the set looks in the wrong bucket and never calls `equals`.

</details>

<details>
<summary>Part B</summary>

8. `Set<Integer>` → `HashSet`: fast membership test, no duplicates, order irrelevant.
9. `List<String>` → `ArrayList`: keeps insertion order and allows duplicates.
10. `Map<String, String>` → `TreeMap`: key lookup, iterates keys in sorted order.
11. `Set<String>` → `TreeSet`: unique and always sorted.

</details>

<details>
<summary>Part C</summary>

12. ```
    true
    true
    false
    [apple, fig, pear] 3
    ```
13. `remove(1)` removes **index** 1 (the value 1, by coincidence). List becomes `[5, 5, 3]`.
    ```
    [5, 5, 3] true 2
    ```
14. ```
    3 null 2
    ```
15. `TreeMap` sorts the keys.
    ```
    {a=3, b=1, n=2}
    ```

</details>

<details>
<summary>Part D</summary>

16. ```java
    public static Map<String, Integer> wordLengths(List<String> words) {
        Map<String, Integer> result = new HashMap<>();
        for (String w : words) {
            result.put(w, w.length());
        }
        return result;
    }
    ```
17. ```java
    public static List<String> uniqueSorted(List<String> words) {
        Set<String> set = new TreeSet<>(words);
        return new ArrayList<>(set);
    }
    ```
18. ```java
    @Override
    public Iterator<Integer> iterator() {
        return new Iterator<Integer>() {
            private int current = start;
            @Override public boolean hasNext() { return current >= 1; }
            @Override public Integer next()    { return current--; }
        };
    }
    ```

</details>

<details>
<summary>Part E</summary>

19. Generic type arguments must be reference types: `List<Integer>`.
20. Removing from a list while for-each-ing over it throws `ConcurrentModificationException`. Fix: `names.removeIf(n -> n.startsWith("B"));` or use an explicit `Iterator` and call `it.remove()`.

</details>
