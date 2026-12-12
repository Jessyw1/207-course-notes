# Chapter 11: The Clean Architecture

[← Layered Architectures](10-layered-architectures.md) · [Index](README.md) · [Original notes](../11-clean-architecture.md) · [Next: Design Patterns →](12-design-patterns.md)

## Summary

### 11.1 The Dependency Rule 🧠
> **Source-code dependencies must point inward**, from lower-level policies to higher-level policies.

```
 Frameworks & Drivers  →  Interface Adapters  →  Use Cases  →  Entities
   (View, DB, Web)        (Controller,            (Interactor,     (domain
                           Presenter, ViewModel)   boundaries)      objects)
```
An inner layer **never names** anything in an outer layer (no `import`, no field, no `new`).

**But how does data get back *out* to the UI if the inner layer can't depend on it?** With the **DIP**: the inner layer defines an **interface** (e.g. `OutputBoundary`), and the outer layer **implements** it (`Presenter implements OutputBoundary`). At runtime the interactor calls the presenter, so **control flows outward**, but in the source code the interactor only knows the interface, so the **dependency still points inward**.

🧠 *Flow of control ≠ direction of dependency.* That distinction is the heart of CA.

### 11.2–11.3 The pieces of the "CA engine" (one use case)

| Layer | Piece | Job |
|---|---|---|
| Frameworks & Drivers | **View** | Shows the ViewModel's data; on user events, calls the Controller. Observes the ViewModel to redraw when it changes. |
| | **Data Access** | Reads/writes the real DB/file/API. **Implements the Data Access Interface**. Builds Entity objects for the interactor. |
| Interface Adapters | **Controller** | Converts raw UI input (Strings) into useful types, packs it into **Input Data**, calls the **Input Boundary**. |
| | **Presenter** | **Implements the Output Boundary**. Turns **Output Data** into display-ready strings/numbers and updates the **ViewModel**. |
| | **ViewModel** | Holds what the View displays (e.g. the logged-in username, an error message). |
| Use Cases | **Use Case Interactor** | **Implements the Input Boundary.** Runs the use case: gets data via the Data Access Interface, uses Entities, saves, builds Output Data, calls the Output Boundary. |
| | **Input Data** | Created by the Controller; in the format most convenient for the interactor. |
| | **Output Data** | Created by the interactor; the use case's result. |
| | **Input Boundary** (interface) | What the Controller calls. |
| | **Output Boundary** (interface) | What the interactor calls to report the result. |
| | **Data Access Interface** | What the interactor needs from storage. |
| Entities | **Entity** | Domain data + enterprise-wide rules (e.g. `Student` enforces "max 7 courses"). |

🧠 The three interfaces **belong to the Use Case layer**. Together with the interactor and entities they fully specify the core logic; *everything else is a detail* that can be swapped.

Where the **DIP** is applied (the notes' thought question):
1. Controller → `InputBoundary` ◁┄ Interactor (the controller doesn't know the concrete interactor).
2. Interactor → `OutputBoundary` ◁┄ Presenter (this is what lets results flow outward).
3. Interactor → `DataAccessInterface` ◁┄ Data Access (the core doesn't depend on the DB).

### 11.4 Flow of control: the 7 steps 🧠

1. **View → Controller**: the user triggers an event; the View passes the raw input to the Controller.
2. **Controller → Input Boundary** (Interactor): builds **Input Data** and calls the boundary method.
3. **Interactor → Data Access Interface** (Data Access): e.g. "get the entity for this id".
4. **Data Access → Database**: actually reads storage.
5. **Interactor → Entities**: uses entity methods to do the work. *(Steps 3–5 can repeat/reorder, e.g. save afterwards.)*
6. **Interactor → Output Boundary** (Presenter): builds **Output Data** and passes it.
7. **Presenter → ViewModel**: updates it; the View (observing the ViewModel) redraws.

Nothing is ever **returned** to the Controller. The result travels Interactor → Presenter → ViewModel → View. So *(thought question)* the Input Boundary method's return type is **`void`**.

### 11.5 The main component ("driver")
Someone has to **create all the objects and wire them together**: that's `main` (or an app builder). It's the one place that knows every concrete class, which makes it the *dirtiest*, outermost component.
- Wiring follows the arrows: the View needs a Controller; the Controller needs an `InputBoundary`; the Interactor needs a `DataAccessInterface` and an `OutputBoundary`; the Presenter needs the ViewModel.
- Benefit: different `main`s for different purposes, e.g. a test driver that plugs in an **in-memory** data access object instead of the real database, without touching the core.

### ➕ Extra: a minimal CA engine in code
The notes stay at the diagram level, so here is a small "Sign up" example to make the pieces concrete (names are illustrative):

```java
// ===== Entities =====
public class User {
    private final String name, password;
    public User(String name, String password) { this.name = name; this.password = password; }
    public String getName() { return name; }
    public boolean passwordIsValid() { return password != null && password.length() >= 6; }
}

// ===== Use Case layer =====
public record SignupInputData(String username, String password) {}
public record SignupOutputData(String username) {}

public interface SignupInputBoundary  { void execute(SignupInputData input); }        // void!
public interface SignupOutputBoundary {
    void prepareSuccessView(SignupOutputData output);
    void prepareFailView(String error);
}
public interface SignupUserDataAccessInterface {
    boolean existsByName(String name);
    void save(User user);
}

public class SignupInteractor implements SignupInputBoundary {
    private final SignupUserDataAccessInterface userDataAccess;
    private final SignupOutputBoundary presenter;

    public SignupInteractor(SignupUserDataAccessInterface dao, SignupOutputBoundary presenter) {
        this.userDataAccess = dao;
        this.presenter = presenter;
    }

    @Override
    public void execute(SignupInputData input) {
        if (userDataAccess.existsByName(input.username())) {           // step 3
            presenter.prepareFailView("User already exists.");         // step 6 (failure)
            return;
        }
        User user = new User(input.username(), input.password());     // step 5 (entities)
        if (!user.passwordIsValid()) {
            presenter.prepareFailView("Password too short.");
            return;
        }
        userDataAccess.save(user);                                     // step 3 again
        presenter.prepareSuccessView(new SignupOutputData(user.getName()));  // step 6
    }
}

// ===== Interface Adapters =====
public class SignupController {
    private final SignupInputBoundary interactor;
    public SignupController(SignupInputBoundary interactor) { this.interactor = interactor; }
    public void execute(String username, String password) {           // called by the View (step 1)
        interactor.execute(new SignupInputData(username, password));   // step 2
    }
}

public class SignupPresenter implements SignupOutputBoundary {
    private final SignupViewModel viewModel;
    public SignupPresenter(SignupViewModel vm) { this.viewModel = vm; }
    public void prepareSuccessView(SignupOutputData out) {
        viewModel.setMessage("Welcome, " + out.username() + "!");     // step 7
        viewModel.firePropertyChanged();                               // View observes this (Ch. 12)
    }
    public void prepareFailView(String error) {
        viewModel.setMessage(error);
        viewModel.firePropertyChanged();
    }
}

// ===== Frameworks & Drivers =====
public class InMemoryUserDataAccess implements SignupUserDataAccessInterface {
    private final Map<String, User> users = new HashMap<>();
    public boolean existsByName(String name) { return users.containsKey(name); }
    public void save(User u) { users.put(u.getName(), u); }
}

// ===== Main: builds the engine =====
SignupViewModel vm = new SignupViewModel();
SignupOutputBoundary presenter = new SignupPresenter(vm);
SignupUserDataAccessInterface dao = new InMemoryUserDataAccess();   // swap for FileUserDataAccess in production
SignupInputBoundary interactor = new SignupInteractor(dao, presenter);
SignupController controller = new SignupController(interactor);
SignupView view = new SignupView(controller, vm);   // view calls controller; observes vm
```
Check the imports in your head: `SignupInteractor` mentions only `User`, the input/output data, and the three interfaces. It never mentions the presenter, the DAO class, the controller or Swing. Dependencies point inward ✔.

Because the interactor only needs interfaces, a **unit test** can pass a fake presenter that records what it was given, and an in-memory DAO, with no GUI or files.

---

## Quiz

### Part A: Concepts
1. State the Dependency Rule.
2. If inner layers can't depend on outer ones, how does the result of a use case reach the View? Name the interface and who implements it.
3. Which layer do the Input Boundary, Output Boundary and Data Access Interface belong to? Why does that matter?
4. Why is the Input Boundary's method usually `void`?
5. What's the job of the "main component"? Why is it the natural place to choose between a real database and a test double?
6. What's the difference between Input Data and the raw values the View collects?
7. Name the three places where the DIP is applied in the CA engine.
8. Which piece enforces "a student can't enrol in more than 7 courses": the Controller, the Interactor or the Entity? Why?

### Part B: Order the flow
9. Put these in order for one user interaction:
   (a) Presenter updates the ViewModel
   (b) Controller creates Input Data and calls the Input Boundary
   (c) Interactor gets entities through the Data Access Interface
   (d) User clicks a button; View calls the Controller
   (e) Interactor creates Output Data and calls the Output Boundary
   (f) Interactor calls entity methods
   (g) View redraws from the ViewModel

### Part C: Who depends on whom?
10. For each pair, is the dependency **allowed** under the Dependency Rule?
    - (a) `LoginInteractor` has a field of type `LoginPresenter`.
    - (b) `LoginController` has a field of type `LoginInputBoundary`.
    - (c) `User` (entity) imports `javax.swing.JPanel`.
    - (d) `FileUserDataAccess implements LoginUserDataAccessInterface`.
    - (e) `LoginInteractor` calls `new FileUserDataAccess()`.
    - (f) `LoginPresenter` has a field of type `LoginViewModel`.

### Part D: Fill in the code
11. Complete the controller:
    ```java
    public class AddNoteController {
        private final ______________ interactor;

        public AddNoteController(______________ interactor) {
            this.interactor = interactor;
        }

        public void execute(String title, String body) {
            ______________ input = new AddNoteInputData(title, body);
            ______________;
        }
    }
    ```
12. Complete the interactor's `execute`: if the title is empty, report failure `"Title required"`; otherwise create a `Note` entity, save it through `noteDataAccess`, and report success with an `AddNoteOutputData` holding the note's title.
    ```java
    public class AddNoteInteractor implements AddNoteInputBoundary {
        private final AddNoteDataAccessInterface noteDataAccess;
        private final AddNoteOutputBoundary presenter;
        // constructor omitted

        @Override
        public void execute(AddNoteInputData input) {
            // your code
        }
    }
    ```
13. Write the lines of `main` that build the engine for Q11–12, given classes `NoteViewModel`, `AddNotePresenter(NoteViewModel)`, `FileNoteDataAccess`, `AddNoteInteractor(dataAccess, presenter)`, `AddNoteController(interactor)`, `NoteView(controller, viewModel)`.

### Part E: Spot the violations
14. Find every Clean Architecture problem:
    ```java
    public class CheckoutInteractor implements CheckoutInputBoundary {
        private final MySQLCartRepository repo = new MySQLCartRepository();
        private final CheckoutView view;

        public CheckoutInteractor(CheckoutView view) { this.view = view; }

        public String execute(CheckoutInputData in) {
            Cart cart = repo.load(in.userId());
            double total = cart.total();
            view.showTotal(String.format("$%.2f", total));
            return "ok";
        }
    }
    ```

---

## Answer key

<details>
<summary>Part A</summary>

1. Source-code dependencies must point inward, from lower-level layers (outer) to higher-level policies (inner). Inner layers never refer to anything in outer layers.
2. Through the **Output Boundary**: an interface in the Use Case layer, implemented by the **Presenter**. The interactor calls the interface; at runtime that's the presenter, which updates the ViewModel, which the View observes.
3. The **Use Case** layer. The core then defines what it needs, and the outer layers conform to it (DIP), so the core never depends on details.
4. Results aren't returned to the Controller; they're sent to the Presenter through the Output Boundary.
5. It creates every object and wires them together. It's the only place that knows the concrete classes, so swapping the real DAO for an in-memory/test one is a one-line change there, and nothing in the core changes.
6. Raw values are what the UI has (usually Strings). The Controller converts them into the types the interactor needs (dates, numbers...) and packages them as Input Data.
7. Controller → Input Boundary ← Interactor; Interactor → Output Boundary ← Presenter; Interactor → Data Access Interface ← Data Access class.
8. The **Entity** (`Student`). It's an enterprise-wide business rule, the highest-level policy, so it lives in the innermost layer and holds no matter which use case or UI touches students.

</details>

<details>
<summary>Part B</summary>

9. (d) → (b) → (c) → (f) → (e) → (a) → (g)

</details>

<details>
<summary>Part C</summary>

10. (a) **Not allowed**: Use Case → Interface Adapter class; it should depend on `LoginOutputBoundary`. (b) Allowed (outer → inner interface). (c) **Not allowed**: entity → framework. (d) Allowed: the outer class implements an inner interface. (e) **Not allowed**: Use Case names a concrete Frameworks & Drivers class; it should receive a `LoginUserDataAccessInterface` via the constructor. (f) Allowed (same layer).

</details>

<details>
<summary>Part D</summary>

11. ```java
    public class AddNoteController {
        private final AddNoteInputBoundary interactor;

        public AddNoteController(AddNoteInputBoundary interactor) {
            this.interactor = interactor;
        }

        public void execute(String title, String body) {
            AddNoteInputData input = new AddNoteInputData(title, body);
            interactor.execute(input);
        }
    }
    ```
12. ```java
    @Override
    public void execute(AddNoteInputData input) {
        if (input.getTitle().isEmpty()) {
            presenter.prepareFailView("Title required");
            return;
        }
        Note note = new Note(input.getTitle(), input.getBody());
        noteDataAccess.save(note);
        presenter.prepareSuccessView(new AddNoteOutputData(note.getTitle()));
    }
    ```
13. ```java
    NoteViewModel viewModel = new NoteViewModel();
    AddNoteOutputBoundary presenter = new AddNotePresenter(viewModel);
    AddNoteDataAccessInterface dataAccess = new FileNoteDataAccess();
    AddNoteInputBoundary interactor = new AddNoteInteractor(dataAccess, presenter);
    AddNoteController controller = new AddNoteController(interactor);
    NoteView view = new NoteView(controller, viewModel);
    ```

</details>

<details>
<summary>Part E</summary>

14. - Depends on the concrete `MySQLCartRepository` and creates it itself. It should depend on a `CheckoutDataAccessInterface` passed in by `main` (DIP; also untestable without MySQL).
    - Depends on `CheckoutView` (Frameworks & Drivers) and calls it directly. It should call an `OutputBoundary` implemented by a Presenter.
    - Formats a display string (`"$%.2f"`), which is the Presenter's job. The interactor should put the raw `total` in Output Data.
    - Returns a value (`String`) to the Controller. Results should go through the Output Boundary; the method should be `void`.

</details>
