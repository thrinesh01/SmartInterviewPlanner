# Smart Interview Preparation Planner
### A Java OOP Console Application

---

## Project Structure

```
SmartInterviewPlanner/
├── src/
│   ├── Topic.java          # Domain model – topic entity + algorithmic formulas
│   ├── PlannerService.java # Business logic – scheduling, tracking, reporting
│   ├── DisplayHelper.java  # Console rendering – menus, tables, progress bars
│   └── Main.java           # Entry point – interactive menu loop
└── out/                    # Compiled .class files (after build)
```

---

## How to Compile & Run

```bash
# With javac available:
mkdir -p out
javac -d out src/*.java
java -cp out Main

# With only JRE (javax.tools bootstrapper):
java --source 21 Compile.java
java -cp out Main
```

---

## Class Overview

### `Topic.java`
- Fields: `name`, `skillLevel (1-5)`, `difficulty (EASY/MEDIUM/HARD)`,
  `priorityScore`, `allocatedHours`, `completedHours`, `completed`
- Data: uses `ArrayList<String>` for subtopics and notes

**Priority Formula:**
```
priorityScore = (5 - skillLevel) × 20  +  difficultyBonus
difficultyBonus: HARD=15, MEDIUM=8, EASY=3
Range: [0, 100]   — higher = studied sooner
```

**Hour Allocation Formula:**
```
baseHours: skill1→8h, skill2→6h, skill3→4h, skill4→2h, skill5→1h
multiplier: HARD×1.5, MEDIUM×1.0, EASY×0.75
allocatedHours = ceil(baseHours × multiplier)
```

### `PlannerService.java`
- `HashMap<String, Topic>` – O(1) topic lookup by name
- `ArrayList<Topic>` – priority-sorted schedule
- `HashMap<Integer, List<Topic>>` – daily plan (day# → topics)

**Scheduling Algorithm:**
1. Sort topics by `priorityScore DESC → allocatedHours DESC → name ASC`
2. Greedy bin-packing: fill each day up to `DAILY_STUDY_HOURS=4`, overflow to next day

**Progress Formula:**
```
overallProgress = (Σ completedHours / Σ allocatedHours) × 100
```

### `DisplayHelper.java`
- Pure display utility – no business logic
- Progress bars rendered as Unicode block characters (`█░`)
- Star ratings for skill levels (`★☆`)

### `Main.java`
- Scanner-based menu loop (choices 0–9)
- Full exception handling: `IllegalArgumentException`, `NoSuchElementException`,
  `NumberFormatException`, `IllegalStateException`

---

## Features

| # | Feature | Implementation |
|---|---------|---------------|
| 1 | Add DSA topics with skill level + difficulty | `Topic` constructor, `PlannerService.addTopic()` |
| 2 | Auto-generate study schedule | Priority sort + greedy bin-packing in `buildSchedule()` |
| 3 | Weak topics get more hours | Formula: skill 1 → 8–12h, skill 5 → 1–2h |
| 4 | Track completed topics / log hours | `logHours()`, `markComplete()` |
| 5 | Show progress percentage | Per-topic + overall in dashboard |

---

## Sample Output

```
======================================================================
  Smart Interview Preparation Planner
======================================================================

  STUDY SCHEDULE (Priority Order)
----------------------------------------------------------------------
  #    Topic                        Skill    Hours    Priority   Status
----------------------------------------------------------------------
  1    Dynamic Programming          ★☆☆☆☆   0/12h    95         0.0% done
  2    Graphs & BFS/DFS             ★☆☆☆☆   0/12h    95         0.0% done
  3    Binary Trees                 ★★☆☆☆   0/9h     75         0.0% done
  4    Heap & Priority Queue        ★★☆☆☆   0/9h     75         0.0% done
  5    Binary Search Trees          ★★☆☆☆   0/9h     75         0.0% done
  6    Linked Lists                 ★★★☆☆   0/4h     48         0.0% done
  7    Recursion & Backtracking     ★★★☆☆   0/4h     48         0.0% done
  8    Stacks & Queues              ★★★☆☆   0/4h     48         0.0% done
  9    Sorting Algorithms           ★★★★☆   0/2h     28         0.0% done
  10   Arrays & Strings             ★★★★☆   0/2h     23         0.0% done

  DAILY STUDY PLAN  (17 days total)
----------------------------------------------------------------------
  Day  1 : Dynamic Programming
  Day  2 : Dynamic Programming
  Day  3 : Dynamic Programming, Graphs & BFS/DFS
  Day  4 : Graphs & BFS/DFS
  ...

  PROGRESS DASHBOARD
----------------------------------------------------------------------
  Overall Progress  : [██████████░░░░░░░░░░░░░░░░░░░░]  35.0%
  Completed Topics  : 3 / 10
  Pending Topics    : 7
  Total Study Hours : 67 h

  Dynamic Programming   [████████████████████]  100%  12/12h  ✔ DONE
  Graphs & BFS/DFS      [██████░░░░░░░░░░░░░░]   30%   4/12h
  ...
```

---

## Exception Handling

| Scenario | Exception Handled |
|----------|------------------|
| Skill level outside 1-5 | `IllegalArgumentException` |
| Duplicate topic name | `IllegalStateException` |
| Topic not found | `NoSuchElementException` |
| Non-numeric input | `NumberFormatException` |
| No topics when building schedule | `IllegalStateException` |
| Negative hours logged | `IllegalArgumentException` |
