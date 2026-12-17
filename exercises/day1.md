# Day 1: Kotlin and your first run

Goal: write your first Kotlin, run the starter app, and change it.
Branch to use: start from `day1/start` and create your own branch `intern/<your-name>` from it (see [docs/git-workflow.md](../docs/git-workflow.md)).

## Part A: Kotlin in the browser (about 60 minutes)

Open <https://play.kotlinlang.org>. Every exercise is a small program. Paste the starting code, make it do what is asked, press **Run**.
Hints are in the [cheat sheet](../CHEATSHEET.md). Answers are at the bottom of this page. Try first.

### 1. Variables and templates

Make this print `Sweden has 10500000 people`. Use a string template.

```kotlin
fun main() {
    val country = "Sweden"
    val population = 10_500_000
    // TODO: print the sentence
}
```

Then try to change `country` to another value. What error do you get? Fix it by changing one word.

### 2. Functions

Write a function `capitalInfo(country: String, capital: String): String` that returns `"The capital of Sweden is Stockholm"`.
Give `capital` the default value `"unknown"` and call the function once without a capital.

### 3. if and when

Write `fun sizeOf(population: Int): String` that returns:
`"small"` below 1 million, `"medium"` below 20 million, otherwise `"large"`. First with `if`, then rewrite it with `when`.

### 4. Null safety

```kotlin
fun main() {
    val capital: String? = null
    // TODO 1: print the length of capital, or 0 if it is null (use ?. and ?:)
    // TODO 2: write a function shout(text: String?): String that returns the text in
    //         upper case plus "!" or "NOTHING!" when it is null
}
```

Why does `capital.length` not compile? Explain it to your neighbour in one sentence.

### 5. Lists and lambdas

```kotlin
val countries = listOf("Sweden", "Japan", "Brazil", "Portugal", "Greece", "Thailand", "Morocco")
```

Print:
1. How many countries have a name longer than 6 letters.
2. All names in upper case.
3. The names sorted alphabetically.
4. The first name that starts with `"P"` (what if there is none?).
5. All names joined with a comma, like `Sweden, Japan, ...`.

### 6. Data classes

```kotlin
data class Destination(val name: String, val capital: String, val region: String)
```

1. Create three destinations and put them in a list.
2. Print one destination (look at the output: you get a nice text for free).
3. Use `copy` to make a new destination with only the region changed.
4. Compare two destinations with the same values using `==`. Is the answer what you expected?
5. Print only the names of the destinations in the region `"Europe"`.

### 7. Group and count (a bit harder)

With the list from exercise 6, print how many destinations there are per region. (Hint: `groupBy`, then `mapValues`.)

### 8. Sealed interface (stretch)

```kotlin
sealed interface Status {
    data object Loading : Status
    data class Done(val items: List<String>) : Status
    data class Failed(val message: String) : Status
}
```

Write `fun describe(status: Status): String` using `when`. Then add a fourth case `Empty` to `Status`. What does the compiler tell you? Why is that useful?

---

## Part B: Run the app (about 25 minutes)

### 9. Open and run

1. Open the project (`File > Open`, choose the project folder). Wait for Gradle sync.
2. Select the emulator or your phone in the device list at the top.
3. Press **Run**. Find your app on the screen.

If sync or the emulator fails, use the troubleshooting table in [docs/pre-work.md](../docs/pre-work.md) and ask for help early.

### 10. Take a look around

Open these files and find out what each one does. Write one sentence each in your own notes.

| File | Question |
|---|---|
| `app/src/main/AndroidManifest.xml` | Which activity starts first? |
| `app/build.gradle.kts` | Where do you change the app name or the minimum Android version? |
| `MainActivity.kt` | What does `setContent { }` do? |
| `model/Destination.kt` | What do you recognise from part A? |

### 11. The TODOs

Open **View > Tool Windows > TODO**. Work through TODOs 1 to 5 in order. Run the app after every step.

| TODO | Where | What |
|---|---|---|
| 1 | `MainActivity.kt` | Change the title to "Wanderlist" |
| 2 | `SampleData.kt` | Add at least three more destinations |
| 3 | `Destination.kt` | Make `describe()` return text like `Sweden - capital Stockholm (Europe & Central Asia)` |
| 4 | `MainActivity.kt` | Show how many destinations there are |
| 5 | `MainActivity.kt` | Show one `Text` per destination |
| 6 (stretch) | `MainActivity.kt` | A second list that only shows `"Europe & Central Asia"` |
| 7 (stretch) | `MainActivity.kt` | Sort the list by name |

Commit and push when you are done (details in [docs/git-workflow.md](../docs/git-workflow.md)):

```bash
git add -A
git commit -m "Day 1: destinations list"
git push -u origin intern/anna
```

Use your own branch name instead of `intern/anna`. This is the first push of your branch; later a plain `git push` is enough.

### Homework (optional, 20 minutes)

- Add a `population: Int` to `Destination` and show it. What else must you change so the project still compiles?
- Show only the destinations with a population over 10 million.
- Read the first half of the [Kotlin tour](https://kotlinlang.org/docs/kotlin-tour-welcome.html).

---

## Answers (Part A)

<details>
<summary>1 to 3</summary>

```kotlin
// 1
println("$country has $population people")
// val -> var to reassign

// 2
fun capitalInfo(country: String, capital: String = "unknown") =
    "The capital of $country is $capital"

// 3
fun sizeOf(population: Int): String = when {
    population < 1_000_000 -> "small"
    population < 20_000_000 -> "medium"
    else -> "large"
}
```
</details>

<details>
<summary>4 and 5</summary>

```kotlin
// 4
println(capital?.length ?: 0)
fun shout(text: String?): String = if (text == null) "NOTHING!" else text.uppercase() + "!"

// 5
println(countries.count { it.length > 6 })
println(countries.map { it.uppercase() })
println(countries.sorted())
println(countries.firstOrNull { it.startsWith("P") })
println(countries.joinToString(", "))
```
</details>

<details>
<summary>6 to 8</summary>

```kotlin
// 6
val list = listOf(
    Destination("Sweden", "Stockholm", "Europe"),
    Destination("Japan", "Tokyo", "Asia"),
    Destination("Greece", "Athens", "Europe"),
)
println(list.first())
val moved = list.first().copy(region = "Nordics")
println(Destination("A", "B", "C") == Destination("A", "B", "C")) // true: data classes compare values
println(list.filter { it.region == "Europe" }.map { it.name })

// 7
list.groupBy { it.region }.mapValues { it.value.size }.forEach { (region, n) -> println("$region: $n") }

// 8
fun describe(status: Status): String = when (status) {
    Status.Loading -> "Loading..."
    is Status.Done -> "Got ${status.items.size} items"
    is Status.Failed -> "Error: ${status.message}"
}
// After adding Empty the `when` no longer compiles until you handle it.
```
</details>
