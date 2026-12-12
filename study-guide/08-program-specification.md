# Chapter 8: Program Specification

[← Collections](07-collections.md) · [Index](README.md) · [Original notes](../08-program-specification.md) · [Next: SOLID →](09-solid.md)

## Summary

The big picture: a written **specification** (in the domain's own words: "patient", "doctor", "insurance") → **classes** (what the program *is*) → **user stories / use cases** (what the program must *do*) → check the design with **walk-throughs** and **sequence diagrams**.

### 8.1 Noun–verb analysis 🧠

1. Read the spec (twice).
2. **Underline nouns** → candidate **classes** *or* **attributes**.
3. **Circle verb phrases** → candidate **responsibilities** (future methods).
4. Assign each responsibility and each piece of data to a class.

It's a starting point, not an algorithm. Most nouns **don't** become classes:

| Reject a noun because it's... | Example |
|---|---|
| just a **value/attribute** of something else | price range, neighbourhood, username, email |
| one of a few **fixed choices** (→ enum) | Thumbs Up / Thumbs Down |
| a **synonym** for another noun | "customer" vs "reviewer" (if they mean the same) |
| **irrelevant** to the program | |

The classes that model the domain's data are the **entities**. The result is usually a UML class diagram.

**Refining the design (restaurant example):**
- `Owner` and `Reviewer` share `username`, `email`, `logIn` → abstract superclass `User`.
- Only *some* restaurants have a liquor licence → subclass `LicensedRestaurant` with `renewLicense()` (so `Restaurant` doesn't carry meaningless members).
- Only *some* offer take-out, and a restaurant could be **both** licensed and take-out. Java has single inheritance, so make `Takeout` an **interface** with `getAvgWaitTime()`. 🧠 *"Independent optional features that can combine" → interfaces, not a subclass for every combination.*
- Some choices are legitimately debatable (does a `Review` know its `Restaurant`? its author? where are reviews stored?). Discuss the trade-offs: each choice makes some operations easy and others awkward.

### 8.2 Scenario walk-throughs
Check a design by "executing" a scenario by hand:
1. Find the class responsible for the first step.
2. Trace which classes it must collaborate with and what it asks them.
3. Hit a step no class can do, or info a class can't get? **Fix the design.**
4. Restart; repeat until it **stabilizes** (gets all the way through with no changes).

Example: "write a review" exposed that nothing was responsible for *storing* reviews ("store" was never a verb in the spec), so `Restaurant.addReview()` plus a reviews collection were added. (Idea from CRC cards.)

### 8.3 User stories
> **As a** [kind of user], **I want** [goal] **so that** [benefit].

- Short on purpose: a conversation starter, not a full spec. Teams often add **acceptance criteria** (observable conditions for "done").
- 🧠 **Scope:**

| Scope | Looks like | Example |
|---|---|---|
| Too broad (**epic**) | many goals bundled together | "...I want an online banking platform..." |
| Appropriate | **one** user goal, leads to about **one use case**, one person can make real progress | "...I want to view the transactions in my savings account so that I can review my spending." |
| Too narrow (**task**) | implementation detail; no user, no benefit | "Create a table component that displays transactions." |

Split stories with several goals; for a task, find the user goal that motivates it.

### 8.4 Use cases
A **use case** describes how an actor and the system interact to reach a goal. It adds behavioural detail to a story.

| Field | What it is | Watch out |
|---|---|---|
| **Name** | active verb phrase for the goal ("Send a Friend Request") | |
| **Primary actor** | external role that starts it | **the system is never the actor** |
| **Preconditions** | facts already true at the start | facts, **not** steps the use case performs |
| **Trigger** | event that starts it | |
| **Success outcome** | observable state after success | makes the use case **testable** |
| **Main success scenario** | numbered usual path, actor ↔ system | |
| **Extensions** | alternate/failure paths, **tied to a step number** (`2a`, `3a`) | say what the user sees and whether state changes |

Write steps as **intent + observable response**. Avoid class names, method calls, database operations and specific UI widgets ("the user asks to send a request", not "clicks the blue button which calls `FriendService.send()`"). Those are design decisions for later.

Keep goals separate: "Search for a person" and "Respond to a friend request" (different primary actor!) are their own use cases.

After a use case, the team can write acceptance tests for each path, sketch views (including error states), identify entities and data access needs, and design Clean Architecture classes. **One use case interactor per coherent user goal**, not one per click.

### 8.5 Sequence diagrams 🧠
- **Class diagram** = structure (types, responsibilities, relationships). **One** per program.
- **Sequence diagram** = one scenario: particular **objects** interacting over **time**. **Many** per program.

How to read one:
- Boxes at the top are **objects** (e.g. `sender : User`, `recipient : User`: two instances of the same class!).
- Vertical dashed lines are **lifelines**; time flows **downward**.
- Horizontal arrows are **messages** = **method calls** from one object to another.
- An object created mid-scenario (like `FriendRequest`) has its box/lifeline start at the point it's created.
- `Client` (or `System`) is a placeholder for whatever coordinates the interaction (later: a use case interactor).
- Like a call stack turned on its side.

**Checking a design:** every message to an object must match a method in its class on the class diagram. A missing one reveals a design gap. Sequence diagrams also expose open questions (e.g. "who notifies the recipient?").

---

## Quiz

### Part A: Concepts
1. In noun–verb analysis, what do nouns and verb phrases become? Give three reasons a noun might *not* become a class.
2. What does it mean for a scenario walk-through to "stabilize"?
3. In the restaurant example, why is `Takeout` an interface but `LicensedRestaurant` a subclass?
4. Name the seven parts of the lightweight use-case format.
5. Why should the system never be the primary actor?
6. What's the difference between a precondition and a step?
7. Class diagram vs. sequence diagram: what does each show, and how many of each does a program typically have?
8. In a sequence diagram, what do lifelines and horizontal arrows represent in Java terms?

### Part B: Classify the user story
Label each **epic**, **appropriate**, or **task**, and fix the ones that aren't appropriate.

9. "As a shopper, I want to manage my shopping experience so that shopping is easy."
10. "Add a `price` column to the products database table."
11. "As a shopper, I want to add an item to my wish list so that I can buy it later."
12. "As a student, I want to manage all of my room bookings."

### Part C: Noun–verb analysis
13. Spec: *"A gym has members and trainers. Members book classes; each class has a time, a room, and a maximum capacity. Trainers teach classes. Premium members can also book personal training sessions with a trainer. Everyone logs in with an email."*
    - (a) List candidate classes, and nouns you'd reject (with a reason).
    - (b) List responsibilities and assign each to a class.
    - (c) Where would you use inheritance? Is there a case for an interface?

### Part D: Critique the use case
14. Find at least **four** problems:
    > **Use Case: Booking**
    > **Primary actor:** The booking system
    > **Preconditions:** 1. The student logs in. 2. The student picks a room.
    > **Main success scenario:**
    > 1. Student clicks the green "Book" `JButton`.
    > 2. `BookingController.book()` calls `RoomDAO.save()`.
    > 3. Done.
    > **Extensions:** Sometimes it fails.

### Part E: Read the sequence diagram
15. Given this sequence diagram (text form):
    ```
    client        sender:User       req:FriendRequest       recipient:User
      |  sendRequest(recipient) |                                 |
      |------------------------>|                                 |
      |                         |  <<create>> (sender, recipient) |
      |                         |-------->X                       |
      |                         |  addIncoming(req)               |
      |                         |-------------------------------->|
    ```
    - (a) Which methods must exist, and in which classes?
    - (b) Which object is created during the scenario?
    - (c) The use case says the recipient must be *notified*. What question does this diagram leave open?

---

## Answer key

<details>
<summary>Part A</summary>

1. Nouns → candidate classes or attributes; verb phrases → responsibilities (methods). Rejected nouns: just an attribute value, a fixed choice (enum), a synonym, irrelevant.
2. You can walk all the way through the scenario without needing to change the design.
3. A restaurant can be licensed *and* offer take-out. With single inheritance, you can't have a class extend two subclasses, so the combinable feature (take-out) becomes an interface any restaurant class can implement.
4. Name, primary actor, preconditions, trigger, success outcome, main success scenario, extensions.
5. A use case describes how an external actor uses the system to achieve their goal. The system is what responds; it doesn't have goals of its own.
6. A precondition is a fact already true before the use case starts (e.g. "the user is logged in"). A step is something that happens during it. Putting setup actions in preconditions hides steps.
7. A class diagram shows classes and relationships (structure): usually one. A sequence diagram shows specific objects calling methods over time for one scenario: many (one per scenario).
8. Lifelines = objects existing over time; arrows = method calls.

</details>

<details>
<summary>Part B</summary>

9. **Epic.** Split into e.g. "As a shopper, I want to add an item to my cart so that I can buy it" / "...view my cart..." / "...update my wish list...".
10. **Task.** Find the goal: "As a shopper, I want to see each product's price so that I can compare options."
11. **Appropriate.**
12. **Epic.** E.g. "As a student, I want to cancel one of my room bookings so that others can use the room."

</details>

<details>
<summary>Part C</summary>

13. One reasonable answer:
    - (a) Classes: `Gym` (maybe), `Member`, `PremiumMember`, `Trainer`, `GymClass` (avoid the name `Class`), `PersonalSession`, maybe abstract `User`. Rejected: time, room, capacity (attributes of `GymClass`), email (attribute of `User`).
    - (b) `logIn` → `User`; `bookClass` → `Member` (or a booking use case) and `GymClass.addAttendee` / `isFull`; `teach` → `Trainer` (a `GymClass` knows its trainer); `bookPersonalSession` → `PremiumMember`.
    - (c) `Member` and `Trainer` extend abstract `User` (shared email/login). `PremiumMember extends Member`. An interface is defensible if "can book personal training" may apply to other kinds of users later (e.g. `PersonalTrainingEligible`). Alternatively a `membershipLevel` field, which is simpler if premium has little extra behaviour. Discussing the trade-off is the point.

</details>

<details>
<summary>Part D</summary>

14. Any four:
    - The primary actor is the system. It should be the student.
    - The name isn't an active verb phrase for the goal ("Reserve a Study Room").
    - The preconditions are written as steps ("logs in", "picks"); they should be facts ("The student is signed in", "A room, date and time are selected").
    - There's no trigger and no success outcome (so it isn't testable).
    - Step 1 commits to a UI widget (`JButton`, green).
    - Step 2 names classes/methods and a DAO, which is design detail.
    - Step 3 says "Done" without an observable response (e.g. "The system shows a confirmation").
    - The extension isn't tied to a step and doesn't say what the user sees or whether state changes (e.g. "2a. The room is no longer available: the system explains this, no reservation is made").

</details>

<details>
<summary>Part E</summary>

15. (a) `User.sendRequest(User recipient)`; a `FriendRequest(User sender, User recipient)` constructor; `User.addIncoming(FriendRequest req)`.
    (b) `req : FriendRequest`.
    (c) Which object is responsible for **notifying** the recipient (the `User`? a separate notification service? the coordinating use case?). Answering it may add a class or method to the design.

</details>
