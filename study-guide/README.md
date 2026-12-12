# CSC207 Study Guide (Chapters 00–14)

A condensed, self-test version of the course notes. Each chapter file has:

1. **Summary**: the notes with repetition removed and the trickier ideas explained more directly.
2. **Quiz**: a mix of question styles (theory, fill-in-the-code, predict-the-output, spot-the-bug, design questions).
3. **Answer key**: at the bottom of each file, folded inside `<details>` blocks so you can test yourself first.

### Legend

| Marker | Meaning |
|---|---|
| ➕ **Extra** | Content I added beyond the course notes (an example, an explanation, or a related fact). Useful, but not guaranteed to be on a test. |
| ⚠️ **Heads-up** | A spot where the original notes are misleading, incomplete or slightly wrong. The correction is explained. |
| 🧠 **Key idea** | Something worth memorizing. |

All "predict the output" answers were checked by compiling and running the code with Java 21.

## Chapters

| # | Chapter | Quiz focus |
|---|---|---|
| 00 | [Git](00-git.md) | mental model, workflow |
| 01 | [Introduction to Java](01-intro-to-java.md) | types, memory model, aliasing, strings, arrays, parameters |
| 02 | [Classes in Java](02-classes.md) | constructors, static, overloading, `equals`/`hashCode`, `final` |
| 03 | [Relationships between Classes](03-relationships.md) | inheritance, interfaces, polymorphism, casting, `Comparable`/`Comparator`, UML |
| 04 | [GUIs with Swing](04-swing.md) | components, layout, event listeners, testing UI |
| 05 | [Java Gotchas](05-gotchas.md) | shadowing, `clone`, autoboxing, `Integer` caching |
| 06 | [Generics](06-generics.md) | generic classes, bounded types, wildcards, erasure |
| 07 | [Collections](07-collections.md) | `List`/`Set`/`Map`, implementations, iterators |
| 08 | [Program Specification](08-program-specification.md) | noun–verb analysis, user stories, use cases, sequence diagrams |
| 09 | [Design Principles (SOLID)](09-solid.md) | identifying and fixing SOLID violations |
| 10 | [Layered Architectures](10-layered-architectures.md) | policies, MVC vs MVP, layers |
| 11 | [Clean Architecture](11-clean-architecture.md) | dependency rule, CA engine, flow of control |
| 12 | [Design Patterns](12-design-patterns.md) | Factory, Builder, Strategy, Observer, Façade, Adapter |
| 13 | [Refactoring](13-refactoring.md) | naming and applying refactorings |
| 14 | [Regular Expressions](14-regex.md) | reading/writing regex, Java `Pattern`/`Matcher` |

Plus a [cumulative mixed review](99-mixed-review.md) that combines ideas across chapters, the way exam questions tend to.

> The non-numbered notes (`apis-json-and-files.md`, `code-style-and-documentation.md`, `embedded-ethics.md`, `developer-roles.md`, `QUICKSTART.md`) are not covered here, since the request was for chapters 00–14.

## How to study with this

1. Read a chapter summary (10–15 min).
2. Close it and do the quiz on paper. For code questions, actually write the code by hand; that's what tests ask for.
3. Open the answer key and mark yourself. For anything you missed, re-read that part of the summary **and** the original chapter.
4. A day or two later, do the [mixed review](99-mixed-review.md) without looking at anything.
