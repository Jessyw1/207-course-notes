# Chapter 14: Regular Expressions

[← Refactoring](13-refactoring.md) · [Index](README.md) · [Original notes](../14-regular-expressions.md) · [Next: Mixed review →](99-mixed-review.md)

## Summary

A **regular expression (regex)** is a pattern describing a set of strings. A string **matches** if it fits the pattern. A short regex can describe infinitely many strings: `.*o` matches every string ending in `o` ("hello", "ceo", "o").

### Cheat sheet 🧠

**Character classes (each matches exactly ONE character)**

| Syntax | Matches |
|---|---|
| `abc` (plain characters) | literally `abc` |
| `[abc]` | one of `a`, `b`, `c` |
| `[a-z]`, `[A-Z]`, `[0-9]`, `[a-zA-Z0-9]` | one character in the range(s) |
| `[^aeiou]` | any one character **except** those (`^` *first inside brackets* = NOT) |
| `[a-t&&r-z]` | intersection → `r`, `s` or `t` (Java) |
| `.` | any character except newline |
| `\d` / `\D` | digit `[0-9]` / non-digit |
| `\w` / `\W` | word char `[a-zA-Z_0-9]` (**includes `_`**) / non-word |
| `\s` / `\S` | whitespace / non-whitespace |
| `\.` `\*` `\+` `\?` `\(` `\[` `\\` | the literal character (escape removes the special meaning) |

**Quantifiers (apply to the element just before them)**

| Syntax | Meaning | Example → matches |
|---|---|---|
| `*` | 0 or more | `a*` → "", "a", "aa", ... |
| `+` | 1 or more | `a+` → "a", "aa", ... |
| `?` | 0 or 1 (optional) | `a?b` → "b", "ab" |
| `{n}` | exactly n | `[ab]{2}` → "aa", "ab", "ba", "bb" |
| `{n,}` | n or more | `a{2,}` → "aa", "aaa", ... |
| `{n,m}` | n to m | `a{2,4}` → "aa", "aaa", "aaaa" |

**Other**

| Syntax | Meaning |
|---|---|
| `^` (outside brackets) | **anchor**: start of string |
| `$` | **anchor**: end of string |
| `( ... )` | **group**: also lets a quantifier apply to several characters, e.g. `(ab)+` |
| `\1`, `\2` | **backreference**: the *exact text* matched by group 1, 2 |
| `a|b` | alternation: `a` or `b` |

### Groups and backreferences
- Groups are numbered by the position of their **opening parenthesis**, left to right.
- A backreference repeats the **same characters** that matched, not the pattern:
  - `([0-9])\1\1-[0-9]{3}-[0-9]{4}` → phone numbers starting with a triple like "**222**-987-5406".
  - `(([de])f)\2\1`: group 1 = `[de]f`, group 2 = `[de]`. Matches only "df·d·df" = "dfddf" and "ef·e·ef" = "efeef".

### Anchors and "match" vs "find" 🧠
- So far, "matches" meant the **whole** string fits.
- Many tools instead **search for any substring** that fits, unless you anchor with `^...$`.
  - `[abc]C[a-e][24680]*[A-Z]` (no anchors) is found in "ABC**cCcA**a1A23" (substring "cCcA"), but not in "cCa1A" (the `1` breaks it).
- **In Java:**
  - `String.matches(regex)`, `Pattern.matches(regex, s)` and `Matcher.matches()` require the **entire** string to match (as if anchored).
  - `Matcher.find()` searches for the **next substring** match. Use it in a `while` loop to extract every match.

Worked example, Java variable naming convention: `^[a-z][a-zA-Z0-9]*$`
- Matches "x", "numStudents", "obj1", "z3333", "aBcB041".
- Doesn't match "Alphabet" (capital first), "2ab" (digit first), "next_value" (`_` isn't in the class), "78a".
- (Java itself allows `_` and `$`; the convention is stricter than the language.)

### Regex in Java
**Double every backslash** in a Java string literal: the regex `\d` is written `"\\d"`; the regex `\.` is `"\\."`; a regex that matches one literal backslash (`\\`) is `"\\\\"`.

```java
// Validation: whole string
boolean ok = "416-555-1234".matches("\\d{3}-\\d{3}-\\d{4}");   // true

// Same thing via Pattern/Matcher
Pattern p = Pattern.compile("a*b");
Matcher m = p.matcher("aaaaab");
boolean b = m.matches();                     // true
boolean b2 = Pattern.matches("a*b", "aaaaab");   // convenient one-liner (recompiles every call)

// Extraction: find every match + capture a group
Pattern course = Pattern.compile("[A-Z]{3}(\\d{3})");
Matcher cm = course.matcher("Take CSC207 then CSC209.");
while (cm.find()) {
    System.out.println(cm.group() + " " + cm.group(1));   // CSC207 207, then CSC209 209
}

// String helpers that take a regex
"a1b22c333".split("\\d+");               // ["a", "b", "c"]
"x  y   z".replaceAll("\\s+", " ");      // "x y z"
"cat cat".replaceFirst("cat", "dog");    // "dog cat"
```
- Compile patterns you reuse **once**, as `private static final Pattern`, since compiling is real work.
- `group()` / `group(0)` = the whole match; `group(n)` = capture group n.

> ➕ **Extra gotcha:** `split` takes a **regex**, so `"a.b.c".split(".")` returns an **empty array** (`.` matches every character, so everything is a separator). Use `split("\\.")`.

### What regex is for
- **Validation**: does the *whole* input fit? (variable names, passwords, phone numbers)
- **Extraction**: find substrings that fit (phone numbers in a file, emails on a page, course codes; IntelliJ's Find/Replace supports regex).

---

## Quiz

### Part A: Concepts
1. What's the difference between `^` at the start of a regex and `^` as the first character inside `[...]`?
2. What does `\w` match that people often forget?
3. What's the difference between a group `([0-9])` and a backreference `\1`?
4. `String.matches` vs. `Matcher.find`: which requires the whole string to match?
5. Why is the regex `\d+\.\d+` written as `"\\d+\\.\\d+"` in Java?
6. Why compile a `Pattern` once into a `static final` field?

### Part B: Does the WHOLE string match? (yes/no)
7. Regex `M[0-9][A-Z] [0-9][A-Z][0-9]`:
   (a) `"M5S 2E4"` (b) `"M5S2E4"` (c) `"m5s 2e4"` (d) `"L4K 1A1"`
8. Regex `([0-9])\1\1-[0-9]{3}-[0-9]{4}`:
   (a) `"777-123-4567"` (b) `"778-123-4567"` (c) `"777-1234-567"`
9. Regex `(([de])f)\2\1`:
   (a) `"dfddf"` (b) `"dfedf"` (c) `"efeef"` (d) `"dfdf"`
10. Regex `a+b?c*`:
    (a) `"a"` (b) `"aaacc"` (c) `"bc"` (d) `"abbc"`
11. Regex `[^aeiou]+`:
    (a) `"rhythm"` (b) `"sky"` (c) `"tree"` (d) `""`
12. Regex `[a-t&&r-z]+`:
    (a) `"rst"` (b) `"ru"` (c) `"tsr"`
13. Regex `\w+@\w+\.com`:
    (a) `"ada_l@mail.com"` (b) `"ada.l@mail.com"` (c) `"ada@mail.ca"`

### Part C: Substring search (no anchors, like `find()`)
14. Regex `[abc]C[a-e][24680]*[A-Z]`. Is a match **found** in:
    (a) `"xxbCe48Zyy"` (b) `"aCf2B"` (c) `"ccCa2222Q"` (d) `"CaA"`

### Part D: Predict the output (Java)
15. ```java
    System.out.println("2024-12-12".matches("\\d{4}-\\d{2}-\\d{2}"));
    System.out.println("abc123".matches("\\d+"));
    Matcher m = Pattern.compile("\\d+").matcher("abc123def45");
    System.out.println(m.find() + " " + m.group());
    System.out.println(m.find() + " " + m.group());
    System.out.println(m.find());
    ```
16. ```java
    System.out.println(Arrays.toString("one, two,three ,four".split("\\s*,\\s*")));
    System.out.println("a.b.c".split(".").length);
    System.out.println("hello world".replaceAll("[aeiou]", "*"));
    ```
17. ```java
    Pattern p = Pattern.compile("([A-Z]{3})(\\d{3})");
    Matcher m = p.matcher("CSC207, MAT137 and STA247");
    while (m.find()) {
        System.out.print(m.group(2) + m.group(1).charAt(0) + " ");
    }
    ```

### Part E: Write the regex
Write a regex (plain regex, not a Java string) that matches exactly:
18. A UofT-style course code: 3 capital letters, 3 digits, `H` or `Y`, then a digit 1–5 (e.g. `CSC207H1`).
19. A hex colour like `#1a2B3c` (`#` then exactly 6 hex digits, either case).
20. A 24-hour time `HH:MM` from `00:00` to `23:59`.
21. A decimal number with at least one digit before the dot and exactly two after (e.g. `3.14`, `120.00`).
22. A string that starts and ends with the **same** lowercase letter, with anything in between (at least 2 characters total), e.g. `"abca"`, `"xx"`.

### Part F: Fill in the Java
23. Complete `extractEmails` so it returns every email address in `text` (use the simple pattern `[\w.]+@\w+\.\w+`).
    ```java
    private static final Pattern EMAIL = Pattern.compile(______________);

    public static List<String> extractEmails(String text) {
        List<String> result = new ArrayList<>();
        Matcher m = ______________;
        while (______________) {
            result.add(______________);
        }
        return result;
    }
    ```
24. Write `isValidVariableName(String s)` using `String.matches` and the Java naming-convention regex.
25. Write one line that replaces every run of one or more digits in `s` with `#` (so `"a12b3"` → `"a#b#"`).

---

## Answer key

<details>
<summary>Part A</summary>

1. Outside brackets, `^` anchors to the start of the string. As the first character inside `[...]`, it negates the class (any character *except* those listed).
2. The underscore `_` (it's `[a-zA-Z_0-9]`).
3. A group captures whatever matched its sub-pattern; `\1` requires that **exact same text** to appear again.
4. `String.matches` (whole string). `find` looks for the next matching substring.
5. In a Java string literal `\` is itself an escape character, so each regex backslash has to be written as `\\`.
6. Compiling a regex is expensive; doing it once and reusing the `Pattern` avoids recompiling on every call.

</details>

<details>
<summary>Part B</summary>

7. (a) yes (b) no, missing space (c) no, lowercase (d) no, doesn't start with `M`
8. (a) yes (b) no, `8` ≠ `7` (c) no, wrong grouping of digits
9. (a) yes (b) no, group 2 was `d`, so the 3rd char must be `d` (c) yes (d) no, too short
10. (a) yes (b) yes (c) no, needs at least one `a` (d) no, at most one `b`
11. (a) yes (b) yes (c) no, contains `e` (d) no, `+` needs at least one character
12. (a) yes (b) no, `u` isn't in `a-t` (c) yes
13. (a) yes (`_` is a word character) (b) no, `.` isn't in `\w` (c) no, must end `.com`

</details>

<details>
<summary>Part C</summary>

14. (a) yes, `bCe48Z` (b) no, `f` isn't in `[a-e]` (c) yes, `cCa2222Q` (d) no, nothing in `[abc]` before the `C`

</details>

<details>
<summary>Part D</summary>

15. ```
    true
    false
    true 123
    true 45
    false
    ```
16. ```
    [one, two, three, four]
    0
    h*ll* w*rld
    ```
17. ```
    207C 137M 247S 
    ```

</details>

<details>
<summary>Part E</summary>

18. `[A-Z]{3}[0-9]{3}[HY][1-5]`
19. `#[0-9a-fA-F]{6}`
20. `([01][0-9]|2[0-3]):[0-5][0-9]`
21. `[0-9]+\.[0-9]{2}` (or `\d+\.\d{2}`)
22. `([a-z]).*\1`

</details>

<details>
<summary>Part F</summary>

23. ```java
    private static final Pattern EMAIL = Pattern.compile("[\\w.]+@\\w+\\.\\w+");

    public static List<String> extractEmails(String text) {
        List<String> result = new ArrayList<>();
        Matcher m = EMAIL.matcher(text);
        while (m.find()) {
            result.add(m.group());
        }
        return result;
    }
    ```
24. ```java
    public static boolean isValidVariableName(String s) {
        return s.matches("[a-z][a-zA-Z0-9]*");   // ^ and $ optional: matches() is whole-string
    }
    ```
25. `s = s.replaceAll("\\d+", "#");`

</details>
