# Chapter 4: GUIs with Swing

[← Relationships](03-relationships.md) · [Index](README.md) · [Original notes](../04-GUIs-with-swing.md) · [Next: Gotchas →](05-gotchas.md)

## Summary

Swing (package `javax.swing`) is a Java GUI library. Classes mostly start with **J**. Everything visual is a **component**. GUI code is mostly **client code**: you create Swing objects and call their methods, so reading documentation is the core skill.

### 4.1 Windows: `JFrame`

```java
SwingUtilities.invokeLater(() -> {
    JFrame frame = new JFrame("Title");
    frame.setMinimumSize(new java.awt.Dimension(300, 200));
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);  // quit when window closed
    frame.setContentPane(mainPanel);   // or frame.add(mainPanel)
    frame.pack();                      // size/lay out contents
    frame.setVisible(true);            // show it (windows start hidden)
});
```
- Wrap GUI creation in `SwingUtilities.invokeLater(...)`. The notes defer the "why" (threading).
  > ➕ **Extra:** Swing is not thread-safe; all GUI work must run on one special thread, the **Event Dispatch Thread**. `invokeLater` queues your code to run there.

### 4.2 Components and nesting

| Class | What it is |
|---|---|
| `JFrame` | the window; its **content pane** holds your top-level panel |
| `JPanel` | a container that holds other components (including other `JPanel`s) |
| `JLabel` | static text |
| `JTextField` | single-line text input (`getText()`, `setText(...)`) |
| `JButton` | clickable button |
| `JOptionPane.showMessageDialog(null, msg)` | quick popup |

Layout via **nested panels**:
- A `JPanel` lays children out **left → right** by default (FlowLayout).
- `panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));` stacks them **top → bottom**.
- Example form: one row panel per (label + field), one panel for the buttons, all inside a vertical main panel in the frame's content pane.

```java
JPanel firstNamePanel = new JPanel();
firstNamePanel.add(new JLabel("First Name:"));
firstNamePanel.add(new JTextField(10));        // 10 columns wide

JPanel mainPanel = new JPanel();
mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
mainPanel.add(firstNamePanel);
mainPanel.add(lastNamePanel);
mainPanel.add(buttonPanel);
```

### 4.3 Events and listeners 🧠

GUIs are **event-driven**: you don't control the order things happen; you register methods to be called when an event occurs.
- User clicks → Java creates an **event object** (`ActionEvent`) → calls your **event listener** method.
- For buttons, the listener is an `ActionListener` and its method is always `actionPerformed(ActionEvent e)`.

```java
JButton submit = new JButton("Submit");
submit.addActionListener(new ActionListener() {      // anonymous class
    @Override
    public void actionPerformed(ActionEvent e) {
        String first = firstNameField.getText();     // can use enclosing method's locals
        JOptionPane.showMessageDialog(null, "Hello " + first);
    }
});
```
- `new ActionListener() { ... }` defines **and** instantiates a nameless class implementing the interface: an **anonymous class**.
- ➕ **Extra:** because `ActionListener` has a single abstract method, a lambda works too: `submit.addActionListener(e -> label.setText("Clicked"));`. Local variables used inside an anonymous class or lambda must be **effectively final** (never reassigned), which is why a click counter is usually stored in a field or a one-element array.
- ➕ **Extra:** this is the **Observer pattern** (Ch. 12): the button is the observable, listeners are observers.

### 4.5 Testing UI code
- Testing **logic** is easy and stable: `button.doClick()` fires the event without any window, then assert on the label's text.
- Testing **appearance** (pixel/screenshot comparisons) is **brittle**: fonts, OS, look-and-feel or resolution changes break tests without any real bug, and people start ignoring them.
- Takeaways: **keep logic out of the UI** (put it in ordinary, testable methods/classes, a preview of layered architecture), and **test behaviour and structure, not pixels.**

---

## Quiz

### Part A: Concepts
1. What is the role of each: `JFrame`, `JPanel`, `JLabel`, `JTextField`, `JButton`?
2. What does "event-driven" mean? Name the event object and listener method for a button click.
3. What does `new ActionListener() { ... }` actually create?
4. Why is a screenshot-comparison test of your GUI a bad idea? What should you test instead?
5. What does `frame.pack()` do, and what happens if you forget `frame.setVisible(true)`?
6. What's the default direction a `JPanel` lays out its children, and how do you make it vertical?

### Part B: Fill in the code
7. Complete the listener so clicking **Cancel** clears both text fields.
   ```java
   JTextField first = new JTextField(10);
   JTextField last = new JTextField(10);
   JButton cancel = new JButton("Cancel");
   cancel.addActionListener(new ActionListener() {
       @Override
       public void ________________(ActionEvent e) {
           ________________
           ________________
       }
   });
   ```
8. Build a panel with a `JLabel` showing `"Count: 0"` and a `JButton` labelled `"+1"`. Each click should increment a counter and update the label to `"Count: N"`. (Hint: think about where the counter can live, since a local `int` can't be modified inside the listener.)
9. Write the code to create a vertical main panel containing three panels `rowA`, `rowB`, `buttons` (in that order) and show it in a `JFrame` titled `"Form"` that exits on close.

### Part C: Read the code
10. What does the user see after clicking the button **twice**?
    ```java
    JLabel label = new JLabel("ready");
    JButton b = new JButton("Go");
    StringBuilder log = new StringBuilder();
    b.addActionListener(e -> {
        log.append("x");
        label.setText(log.toString());
    });
    ```
11. A test does this. What does it check, and does it need a screen?
    ```java
    CounterPanel p = new CounterPanel();
    p.getButton().doClick();
    p.getButton().doClick();
    assertEquals("Count: 2", p.getLabel().getText());
    ```

### Part D: Design
12. Your teammate put the code that validates and saves a registration form (checks email format, writes to a file) directly inside `actionPerformed`. Give two reasons this is a poor design, based on §4.5.

---

## Answer key

<details>
<summary>Part A</summary>

1. `JFrame` = the window; `JPanel` = a container that groups/lays out components; `JLabel` = display text; `JTextField` = single-line text input; `JButton` = clickable button that fires action events.
2. The program waits and reacts to user events in whatever order they happen, calling registered listener methods. A button click creates an `ActionEvent` and calls `actionPerformed(ActionEvent e)` on each registered `ActionListener`.
3. An **anonymous class** (a class with no name) that implements `ActionListener`, plus a single instance of it.
4. It's brittle: it fails for harmless differences (fonts, OS, resolution, spacing). Test the behaviour/logic instead, e.g. fire `doClick()` and assert on resulting values or that components exist.
5. `pack()` sizes the window to fit its contents according to their layouts. Without `setVisible(true)` the window is never shown.
6. Left to right. Use `panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));`.

</details>

<details>
<summary>Part B</summary>

7. ```java
   public void actionPerformed(ActionEvent e) {
       first.setText("");
       last.setText("");
   }
   ```
8. One option, with the counter stored as a field:
   ```java
   public class CounterPanel extends JPanel {
       private int count = 0;
       private final JLabel label = new JLabel("Count: 0");
       private final JButton button = new JButton("+1");

       public CounterPanel() {
           add(label);
           add(button);
           button.addActionListener(e -> {
               count++;
               label.setText("Count: " + count);
           });
       }
   }
   ```
   (A local `int` would have to be effectively final, so it can't be incremented inside the listener. Fields, or a one-element `int[]`, work.)
9. ```java
   SwingUtilities.invokeLater(() -> {
       JPanel main = new JPanel();
       main.setLayout(new BoxLayout(main, BoxLayout.Y_AXIS));
       main.add(rowA);
       main.add(rowB);
       main.add(buttons);

       JFrame frame = new JFrame("Form");
       frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
       frame.setContentPane(main);
       frame.pack();
       frame.setVisible(true);
   });
   ```

</details>

<details>
<summary>Part C</summary>

10. The label reads `xx`. `log` is effectively final (never reassigned) but the `StringBuilder` object is mutated on each click.
11. It checks that two clicks update the label to `"Count: 2"`. No screen is needed: `doClick()` fires the action event programmatically, so it tests the logic, not the appearance.

</details>

<details>
<summary>Part D</summary>

12. Any two: the logic can only be tested by simulating GUI events (hard to test in isolation); changing the UI risks breaking validation/saving (they change for different reasons, which also previews the SRP); the validation can't be reused elsewhere (e.g. a different screen or a command-line version); file I/O in the UI mixes low-level details with the interface. Better: the listener just collects input and calls a separate class that does the validation and saving.

</details>
