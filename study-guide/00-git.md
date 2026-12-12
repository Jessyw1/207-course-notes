# Chapter 0: Git

[← Index](README.md) · [Original notes](../00-introduction-to-git.md) · [Next: Intro to Java →](01-intro-to-java.md)

## Summary

### Git vs. GitHub
- **Git** is a version-control system: it records the history of a project as a series of commits and lets people work on separate lines of development (branches).
- **GitHub** hosts a shared copy of a Git repository and adds collaboration tools: issues, pull requests (PRs), code review.
- Course setup: **fork** the course repo on GitHub, then **clone your fork**. You push to your fork, not to the upstream `CSC207-UofT` repo.

### 🧠 The four places a change can live

| Location | What it is | How a change gets *into* it |
|---|---|---|
| **Working tree** | Files you can see and edit on disk | You edit a file |
| **Staging area** (index) | Changes you've selected for the next commit | `git add <file>` |
| **Local repository** | Commits and branches on *your* machine | `git commit` |
| **Remote repository** | Shared copy (e.g. on GitHub) | `git push` |

Things people mix up:
- **Committing is local.** `git commit` does *not* send anything to GitHub. `git push` publishes commits that already exist.
- **Staging is not publishing.** `git add` only marks a change for the next commit.
- `git pull` = fetch others' published work **and** integrate it into your current branch.
- `main` is just the usual name of the default *branch*; `origin` is just the usual name of the *remote* you cloned from. Neither name is mandatory, and a branch is not a remote.

### Everyday commands

| Command | Purpose |
|---|---|
| `git clone <url>` | Make a local repo from a remote (usually done once) |
| `git status` | Show current branch + state of working tree and staging area. Run it whenever unsure. |
| `git pull` | Download and integrate remote changes into the current branch |
| `git switch -c <name>` | Create a new branch **and** switch to it |
| `git switch <name>` | Switch to an existing branch |
| `git add <file>` | Stage a file's current changes |
| `git commit -m "<msg>"` | Record staged changes as a commit (locally) |
| `git push` | Publish local commits to the remote (first push of a new branch may need `-u origin <branch>`) |
| `git log` | View commit history |
| `git merge <branch>` | Merge another branch into the current one (on the project, usually done via a reviewed PR instead) |

Typical cycle: **update `main` → create branch → edit → `status`/inspect → `add` → `commit` (repeat) → `push` → open PR.**

### Team-project expectations
- Track work with GitHub issues.
- One focused feature or bug fix per branch; don't commit straight to `main`.
- Small commits; each message describes **one** change. (A message with "and" in it may be two commits.)
- Inspect what's staged before committing. Never commit build output, IDE files, credentials, API keys.
- Use PRs for review.
- Don't force-push or rewrite history on shared branches without coordinating.

### Feature workflow (7 steps)
1. **Pick a focused issue**; assign it to yourself.
2. **Update `main`, create a feature branch** (e.g. `feature/upload-file`, `bugfix/save-likes`).
3. **Decide how you'll verify it**: write a test for the new behaviour, or a test that *reproduces* the bug first.
4. **Implement in small steps**: signatures + Javadoc first, then logic; focused commits.
5. **Test at several levels**: focused tests, edge cases, full suite, and actually run the app.
6. **Push and open a PR**: say what changed, how it was tested, open questions; respond to review with more commits on the same branch.
7. **Finish cleanly**: after merge, update `main`, delete old branches, check nothing is left uncommitted.

### When something goes wrong
1. Stop and figure out *where* the affected change is: uncommitted, staged, committed locally, or pushed.
2. Look up the relevant lesson (Learn Git site: "Correcting Mistakes" / "Working with a Team").
3. Back up anything you're unsure about before running a command that discards work or rewrites history.
4. If the commits were already shared, prefer a **new commit that reverses** the change (e.g. `git revert`) over rewriting published history.

A merge conflict or a rejected push is Git *protecting* work, not an emergency to override.

> ➕ **Extra:** a push is usually rejected because the remote branch has commits you don't have. The safe fix is `git pull` (integrate their work), resolve any conflicts, then push again. `git push --force` would overwrite their commits.

---

## Quiz

### Part A: Concepts
1. In one sentence each, distinguish Git from GitHub.
2. You ran `git add Main.java` and `git commit -m "Fix bug"`. Your teammate says they can't see your fix on GitHub. Why not, and what do you run?
3. True or false: `origin` is the name of the default branch.
4. What's the difference between `git switch feature/login` and `git switch -c feature/login`?
5. List the four locations a change can exist in, in the order a change usually travels through them.
6. A teammate's commit on the shared `main` branch introduced a bug, and others have already pulled it. Which is safer: rewriting history to delete the commit, or making a new commit that undoes it? Why?

### Part B: Order the steps
7. Put these in the correct order for adding a feature:
   (a) `git push -u origin feature/search` (b) `git switch -c feature/search` (c) open a pull request (d) `git pull` on `main` (e) `git commit -m "Add search by title"` (f) `git add SearchView.java`

### Part C: Critique
8. What's wrong with each commit message, and how would you fix it?
   - (a) `"stuff"`
   - (b) `"Add login button and fix crash on save and rename User fields"`
9. Your teammate commits `config.properties` containing an API key, plus the `target/` build folder. Name two problems.
10. In the feature workflow, why should you write a test that reproduces a bug *before* fixing it?

### Part D: Scenario
11. You run `git push` and get *"Updates were rejected because the remote contains work that you do not have locally."* A classmate suggests `git push --force`. What should you do instead, and why?

---

## Answer key

<details>
<summary>Part A</summary>

1. Git is the version-control tool that records history locally; GitHub is a hosting service that stores a shared copy of a Git repo and adds issues, PRs and code review.
2. Committing only records the change in the **local** repository. They need to `git push` to publish it to the remote.
3. **False.** `origin` is the conventional name of the **remote** you cloned from. The default branch is usually `main`.
4. `git switch feature/login` switches to a branch that already exists; `git switch -c feature/login` **creates** the branch and switches to it.
5. Working tree → staging area → local repository → remote repository.
6. A new commit that undoes the change. Rewriting published history breaks everyone who already has that commit; a reversing commit just becomes more history that everyone can pull.

</details>

<details>
<summary>Part B</summary>

7. (d) → (b) → (f) → (e) → (a) → (c)

</details>

<details>
<summary>Part C</summary>

8. (a) Says nothing about what changed. Use something like `"Fix NullPointerException when saving empty profile"`.
   (b) Three unrelated changes in one commit (notice the "and"s). Split into three commits, one per change.
9. Committing secrets (the API key is now in history, even if deleted later, and should be revoked). Committing generated build output (`target/`), which bloats the repo and causes pointless conflicts. Both belong in `.gitignore`.
10. It proves the bug exists and that you understand it (the test fails), and then proves your fix works (the test passes). It also stops the bug from coming back later (regression test).

</details>

<details>
<summary>Part D</summary>

11. Run `git pull` to integrate the remote commits, resolve any conflicts, re-run tests, then `git push`. `--force` would overwrite and **delete** your teammates' published commits from the remote branch.

</details>
