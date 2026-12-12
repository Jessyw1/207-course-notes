# Chapter 10: Introduction to Layered Architectures

[← SOLID](09-solid.md) · [Index](README.md) · [Original notes](../10-introduction-to-layered-architectures.md) · [Next: Clean Architecture →](11-clean-architecture.md)

## Summary

Goal: **low coupling, high cohesion** at the scale of a whole program, achieved by organizing code into **layers**, each with one role (UI, persistence, core logic...).

### Policies and levels 🧠
- A program is a set of **policies**: rules for how inputs become outputs (formally: invariants, preconditions, postconditions; informally: "what data must look like at each point").
- A policy's **level** = its **distance from input/output**.

| | High-level policy | Low-level policy |
|---|---|---|
| Distance from I/O | far | close |
| What it is | core rules of the problem domain | *how* the program talks to the world |
| Examples | "A book on hold by another user can't be renewed." "Fancy accounts may overdraw up to $1000." | which button triggers renew; how data is stored in a database; parsing a network response |
| Volatility | stable | changes often (new UI, new DB...) |

🧠 **Keep high-level policies independent of low-level ones.** The "can't renew a held book" rule is the same whether the user clicks a button or types a command, and whether data lives in a file or a database. This improves testability and reduces coupling.

### 10.1 Event-driven programs as a network of objects
- User action → **event** → Java calls an **event listener** with an **event object** (Ch. 4) → the listener calls other methods → a **chain of method calls** across objects.
- At runtime: the **call stack** holds the chain (the listener is at the bottom); the **heap** holds the objects.
- New interaction = write a new listener and connect it to the logic.
- *Review Q from the notes, answered:* an event listener is a **low-level** policy (closest to input).

### 10.2 Why layers?
- Changes in one layer rarely ripple into others → fewer bugs, easier maintenance.
- Related code lives together → fewer Git merge conflicts, fewer files touched per change.
- Each layer has consistent patterns (e.g. UI classes are full of listeners).

**Model / entities:** how you represent the domain's data (e.g. `Book`). 🧠 Entities must **not depend on the UI or database layers** (they can't mention classes from them). *Review Q answered:* entities represent the **highest-level** policies.

Architecture patterns, roughly in historical order: MVC → MVP → MVVM → ports & adapters → onion → hexagonal → **Clean Architecture** (this course). All aim for low coupling and high cohesion, and all keep a "model" for domain data. They differ in what "model" covers and how events flow.

Common to all: an **event listener in the UI layer** → calls the **controller/presenter/viewmodel** → which manipulates **domain data** → somewhere, code **saves/loads** data (DB, file, network).

### 10.3 MVC vs 10.4 MVP 🧠

**MVC flow:** user acts on View → listener in View → **Controller** handles event → Controller updates **Model** → Model loads data from DB → **Model notifies the View** → Controller picks the screen → **View calls getters on the Model** to redraw.

**MVP flow:** user acts on View → listener in View → **Presenter** handles event → Presenter updates Model → Model loads data → **Model notifies the Presenter** → **Presenter updates the View**.

| | MVC | MVP |
|---|---|---|
| Middle piece | Controller | Presenter |
| Do View and Model know each other? | **Yes**: View reads the Model; Model notifies the View (circular dependency) | **No**: everything goes through the Presenter |
| Testability | harder (tight View–Model coupling) | easier (View is "dumb"; Presenter logic testable) |

MVP was created to fix MVC's circular dependencies and tight View–Model coupling.

### 10.5 Clean Architecture preview: four layers (innermost first)

| Layer | Contents | Policy level |
|---|---|---|
| 1. **Entities** ("Enterprise Business Rules") | domain data + rules | highest |
| 2. **Use Cases** ("Application Business Rules") | one interactor per user goal | medium |
| 3. **Interface Adapters** | Controllers, Presenters, ViewModels: convert data between use-case format and UI/DB format | lower |
| 4. **Frameworks & Drivers** | Views (Swing), database, web, external APIs | lowest |

Mapping from MVC/MVP: **Model → Entities**, **Controller/Presenter/ViewModel → Interface Adapters**, **View and DB → Frameworks & Drivers**, plus a new **Use Case** layer that holds as much of each interaction's logic as possible.

> ➕ **Extra (answering the notes' thought question):** layers show up everywhere (hardware/OS/JVM/app, network stacks, CA) because each layer only needs to know the interface of the layer it uses. That lets you understand, replace or test one layer without the others: abstraction plus low coupling at system scale.

---

## Quiz

### Part A: Concepts
1. What is a "policy", and what determines its level?
2. Why should high-level policies not depend on low-level ones? Give a concrete example.
3. Is an event listener a high- or low-level policy? What about an entity?
4. Give three benefits of organizing code into layers.
5. What problem with MVC did MVP set out to fix?
6. List the four Clean Architecture layers from innermost to outermost, with one example class for each.
7. Why must entities not reference any UI or database classes?

### Part B: Classify (high-level or low-level policy?)
8. "A student can't enrol in more than 7 courses per term."
9. "When the user presses Enter in the search box, run the search."
10. "Save each order as one row in the `orders` SQL table."
11. "An overdue item's fine is $0.25 per day, capped at $10."
12. "Parse the JSON returned by the weather API into Java objects."

### Part C: MVC vs. MVP
13. For each statement, say MVC, MVP, or both:
    - (a) The View calls getters on the Model to redraw itself.
    - (b) The View's listener immediately hands the event to another object.
    - (c) The Model notifies the Presenter that it changed.
    - (d) The View and the Model have no dependency on each other.
    - (e) The Model fetches data from the database.

### Part D: Layer placement
14. Which Clean Architecture layer does each belong to?
    - (a) `LoginView extends JPanel`
    - (b) `class Student` that enforces the max-courses rule
    - (c) `EnrolInteractor` that runs the "enrol in course" user goal
    - (d) `EnrolController` that turns text-field input into an input-data object
    - (e) `FileStudentDataAccess` that reads students from a CSV file
    - (f) `EnrolPresenter` that formats the result for display

### Part E: Spot the design problem
15. ```java
    public class Book {           // entity
        private String title;
        private JLabel titleLabel; // so the book can update its own label
        public void setTitle(String t) {
            title = t;
            titleLabel.setText(t);
        }
    }
    ```

---

## Answer key

<details>
<summary>Part A</summary>

1. A rule for how inputs are transformed into outputs (invariants/pre/postconditions). Its level is its distance from input/output: far = high, close = low.
2. Low-level details are volatile. If core rules depend on them, every UI or DB change risks breaking the core logic, and the core can't be tested without the UI/DB. Example: a "can't renew held books" rule shouldn't care whether the request came from a Swing button or a web page.
3. An event listener is **low-level** (right at input). An entity is **highest-level**.
4. Any three: changes are localized to one layer; fewer merge conflicts; fewer files touched per change; consistent patterns per layer; easier testing of the core.
5. Circular dependencies and tight coupling between the View and the Model, which made MVC hard to test and maintain.
6. Entities (`Student`), Use Cases (`EnrolInteractor`), Interface Adapters (`EnrolController`/`EnrolPresenter`/`EnrolViewModel`), Frameworks & Drivers (`EnrolView` Swing panel, a database/file data access class).
7. Entities are the highest-level, most stable policies. Depending on UI/DB would make them change whenever those details change, and make them hard to test.

</details>

<details>
<summary>Part B</summary>

8. High. 9. Low. 10. Low. 11. High. 12. Low.

</details>

<details>
<summary>Part C</summary>

13. (a) MVC. (b) Both. (c) MVP. (d) MVP. (e) Both.

</details>

<details>
<summary>Part D</summary>

14. (a) Frameworks & Drivers. (b) Entities. (c) Use Cases. (d) Interface Adapters. (e) Frameworks & Drivers (it implements a data-access interface defined in the Use Case layer). (f) Interface Adapters.

</details>

<details>
<summary>Part E</summary>

15. The entity depends on a Swing class (`JLabel`), so the highest-level policy depends on the lowest-level detail. You can't test or reuse `Book` without Swing, and changing the UI means changing the entity. Remove the UI reference; let the presenter/view layer display the title (e.g. via a ViewModel + Observer).

</details>
