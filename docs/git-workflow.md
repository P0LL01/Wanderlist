# Git workflow for the course

How to get the code, which branch to work on, how to save and share your work, and how to continue on day 2, 3, 4, 5, 6 and 7.
Every step is explained in words first, then with the terminal commands. If you prefer clicking, there is an Android Studio version at the end.

The examples use the name `anna`. Always type your own first name instead. Copy the commands exactly as they are, one line at a time.

## The short version

1. Clone the repository once.
2. On day 1 start from the branch **`day1/start`** and create **your own branch** from it, named **`intern/<your-first-name>`**.
3. Work and commit on **your own branch** only, with messages like **`Day 1: show destinations in a list`**.
4. **Push your own branch** to the shared repository (at the end of every session and after each big step).
5. On day 2, 3, 4, 5, 6 and 7 **start a new branch from that day's start branch** (`day2/start` to `day7/start`), named `intern/<your-first-name>-day2`, `-day3`, `-day4`, `-day5`, `-day6` and `-day7`.

Never commit or push to `main` or to the `dayN/...` branches. They belong to the instructor.

## The branches

| Branch | Who writes to it | What it is for |
|---|---|---|
| `day1/start` | Instructor | **Where you start on day 1.** The project with `TODO` comments. A clone opens this branch |
| `day1/solution` | Instructor | Day 1 finished. Compare with it |
| `day2/start` | Instructor | **Where you start on day 2.** Day 1 finished, plus `TODO` comments for day 2 |
| `day2/solution` | Instructor | Day 2 finished. Compare with it |
| `day3/start` | Instructor | **Where you start on day 3.** Day 2 finished, plus `TODO` comments for day 3 |
| `day3/solution` | Instructor | Day 3 finished. Compare with it |
| `day4/start` | Instructor | **Where you start on day 4.** Day 3 finished, plus `TODO` comments for day 4 |
| `day4/solution` | Instructor | Day 4 finished. Compare with it |
| `day5/start` | Instructor | **Where you start on day 5.** Day 4 finished, plus `TODO` comments for day 5 |
| `day5/solution` | Instructor | Day 5 finished. Compare with it |
| `day6/start` | Instructor | **Where you start on day 6.** Day 5 finished, plus `TODO` comments for day 6 |
| `day6/solution` | Instructor | Day 6 finished. Compare with it |
| `day7/start` | Instructor | **Where you start on day 7.** Day 6 finished, plus the test files with `TODO` comments for day 7 |
| `day7/solution` | Instructor | The finished app, with all tests |
| `main` | Instructor | Instructor material. No app code, so there is nothing to run on it |
| `intern/<name>` | **You** | Your own work. This is the only branch you commit and push to |

The branches build on each other: `day1/start` → `day1/solution` → `day2/start` → `day2/solution` → `day3/start` → `day3/solution` → `day4/start` → `day4/solution` → `day5/start` → `day5/solution` → `day6/start` → `day6/solution` → `day7/start` → `day7/solution`. Each start branch is the previous day's solution with empty `TODO`s for the new day.

## One-time setup (before day 1)

Tell Git who you are. This name appears next to your commits:

```bash
git config --global user.name "Your Name"
git config --global user.email "your.name@etraveligroup.com"
```

Clone the repository on the branch `day1/start` (`-b day1/start`) and go into the folder:

```bash
git clone -b day1/start ssh://git@git.etraveli.net:7999/mapp/android-intern-course.git
cd android-intern-course
```

Check that you can reach the server and see the branches:

```bash
git branch -r
```

You should see `origin/day1/start`, `origin/day1/solution`, `origin/day2/start`, and so on. The address starts with `ssh://`, so you need an SSH key that is added to your Bitbucket account. If cloning asks for a password or fails with "Permission denied (publickey)", ask the instructor to help you set it up.

## Day 1: start your own branch

**In words.** You create your own branch starting from `day1/start`. A branch is your private copy of the project where you can change anything without disturbing others. Use your first name, in lower case, after `intern/`. If two people have the same first name, add the first letter of the last name (`intern/anna-k`).

```bash
git checkout day1/start
git checkout -b intern/anna
```

Check where you are at any time. The first command prints the branch you are on (`intern/anna`), the second shows what you changed:

```bash
git branch --show-current
git status
```

Now open the project in Android Studio and do the exercises.

## Save your work: commits

**In words.** A commit is a saved snapshot with a message. Commit when a piece of work is done and the app still compiles: for example after each exercise or TODO. Small commits are better than one big commit at the end.

**Commit message format**

```
Day <number>: <what you did, starting with a verb, no full stop>
```

Examples:

```
Day 1: change the title to Wanderlist
Day 1: add three destinations and describe()
Day 2: add DestinationCard with preview
Day 2: move search and favourites to a ViewModel
Day 3: load countries with Ktor
Day 3: save favourites with DataStore
```

Rules: start with `Day N:`, keep it under about 60 characters, write what you *did* (add, change, fix, move, show), and write in English.

See the changed files, include all of them in the next commit, and commit:

```bash
git status
git add -A
git commit -m "Day 1: show destinations in a list"
```

## Share your work: push

**In words.** Push uploads your branch to the shared repository, so the instructor can see it and help you, and so you have a backup. Push **your own branch only**. The first push of a new branch needs `-u` so Git remembers where it goes. After that a plain `git push` is enough.

Push at the end of every session, and also after each bigger step (for example before a break).

First time on this branch:

```bash
git push -u origin intern/anna
```

Every time after that:

```bash
git push
```

If Git says the branch is rejected, you are probably not on your own branch. Check `git branch --show-current`. Never use `git push --force`.

## Day 2: start the day

**In words.** Everyone starts day 2 from the same place: the branch `day2/start`. It contains the finished day 1 app and empty `TODO`s for the day 2 exercises. It does not matter how far you got on day 1. Your day 1 branch stays as it is, nothing is lost.

First save what you have from day 1 and push it:

```bash
git add -A
git commit -m "Day 1: last changes"
git push
```

(If `git commit` says "nothing to commit", that is fine: go on.)

Then get the latest branches from the server, create your day 2 branch from `day2/start` and push it:

```bash
git fetch origin
git checkout -b intern/anna-day2 origin/day2/start
git push -u origin intern/anna-day2
```

From now on you work on `intern/anna-day2`, with commits like `Day 2: ...`. In Android Studio, wait for the Gradle sync to finish (today's libraries are already added) and press **Run**.

Added your own destinations on day 1? Copy them from your day 1 branch into `model/SampleData.kt` if you want them back:

```bash
git show intern/anna:app/src/main/java/com/etraveli/wanderlist/model/SampleData.kt
```

## Day 3: start the day

Exactly the same as day 2, with **`day3/start`**:

```bash
git add -A
git commit -m "Day 2: last changes"
git push
git fetch origin
git checkout -b intern/anna-day3 origin/day3/start
git push -u origin intern/anna-day3
```

Day 4, day 5, day 6 and day 7 work the same way, with `day4/start` and `intern/anna-day4`, `day5/start` and `intern/anna-day5`, `day6/start` and `intern/anna-day6`, and `day7/start` and `intern/anna-day7`.

## Compare your code with a solution

You never have to copy the solution. Look at the differences instead:

Get the latest branches, then list which files differ, then look at the differences in one file:

```bash
git fetch origin
git diff origin/day2/solution --stat
git diff origin/day2/solution -- app/src/main/java/com/etraveli/wanderlist/ui/list/DestinationCard.kt
```

To see a solution file without switching branches:

```bash
git show origin/day2/solution:app/src/main/java/com/etraveli/wanderlist/ui/list/DestinationCard.kt
```

(`q` closes the viewer.) In Android Studio you can also right-click a file, choose **Git > Compare with Branch...** and pick the solution branch.

## If the instructor changes something

Sometimes the instructor fixes a typo or updates a solution branch. Get the news without touching your own work:

```bash
git fetch origin
```

Then you can look at it as above. Do not merge the instructor's branches into your own branch unless you are asked to.

## Cheat sheet of the commands

| I want to... | Command |
|---|---|
| See which branch I am on | `git branch --show-current` |
| See what I changed | `git status` and `git diff` |
| Save my work | `git add -A` then `git commit -m "Day 2: add search field"` |
| Upload my work | `git push` (first time: `git push -u origin intern/anna`) |
| Switch to another branch | `git checkout <branch>` (commit or stash first) |
| Put changes aside for a moment | `git stash` and later `git stash pop` |
| Get the latest list of branches | `git fetch origin` |
| Start the day's branch | `git checkout -b intern/anna-day2 origin/day2/start` |
| Compare with today's solution | `git diff origin/day2/solution --stat` |
| See my commits | `git log --oneline` |

## Problems and fixes

| Problem | What to do |
|---|---|
| `Please commit your changes or stash them before you switch branches` | Commit (`git add -A && git commit -m "Day 2: work in progress"`) or put the changes aside with `git stash` |
| I made commits on `day1/start` or on `main` by mistake | Do **not** push. Create a new branch from where you are: `git checkout -b intern/anna-fix` (any name that does not exist yet). Your commits come with you. Then ask the instructor to look |
| `rejected ... (non-fast-forward)` when pushing | You are probably on the wrong branch, or the branch exists with different history. Check `git branch --show-current`, then ask the instructor. Never force push |
| `Permission denied` / authentication fails | Your SSH key is not set up or not added to Bitbucket. Ask the instructor |
| `You are in 'detached HEAD' state` | You checked out a remote branch directly (for example `git checkout origin/day2/start`). Create a branch from there: `git checkout -b intern/anna-day2` |
| I deleted or broke something | `git status` shows what changed. `git restore <file>` brings back the last committed version of a file |
| Android Studio shows the wrong files after a branch switch | **File > Sync Project with Gradle Files**, then **Build > Rebuild Project** |
| Merge conflict | Do not guess. Stop and ask the instructor |

## The same thing in Android Studio (no terminal)

| Task | How |
|---|---|
| Clone | **File > New > Project from Version Control**, paste the repository URL. If Android Studio then shows no `app` module and no Run button, the clone is on `main`: use the terminal clone above instead, or see "Open the project" in the README |
| Create your branch | Click the branch name at the top left, **New Branch...**, enter `intern/anna` |
| Switch branch | Click the branch name at the top left, choose the branch, **Checkout** |
| Commit | **Git > Commit** (`Cmd+K` on Mac, `Ctrl+K` on Windows/Linux). Tick the files, write the message `Day 1: ...`, click **Commit** |
| Push | **Git > Push** (`Cmd+Shift+K` / `Ctrl+Shift+K`). Check the branch is `intern/anna`, click **Push** |
| Fetch | **Git > Fetch** |
| Compare with a solution | Right-click a file, **Git > Compare with Branch...** |
| Start day 2 or day 3 | **Git > Fetch**, then in the branch menu select `origin/day2/start` (or `origin/day3/start`), **New Branch from Selected...**, name it `intern/anna-day2` (or `-day3`). Then push it |
