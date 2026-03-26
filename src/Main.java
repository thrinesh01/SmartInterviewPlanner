import java.util.*;

/**
 * Smart Interview Preparation Planner
 * ─────────────────────────────────────
 * Console-based application that:
 *   1. Accepts DSA topics + skill levels from the user
 *   2. Generates a priority-based study schedule
 *   3. Allocates more time to weak/hard topics
 *   4. Tracks completed topics and hours logged
 *   5. Reports overall progress with visual bars
 *
 * Classes: Topic, PlannerService, DisplayHelper, Main
 */
public class Main {

    private static final Scanner       scanner = new Scanner(System.in);
    private static final PlannerService planner = new PlannerService();

    // ── Entry Point ───────────────────────────────────────────────────────────

    public static void main(String[] args) {
        DisplayHelper.banner("Smart Interview Preparation Planner");
        DisplayHelper.info("Welcome! Plan your DSA interview prep intelligently.");

        boolean running = true;
        while (running) {
            DisplayHelper.showMenu();
            String input = scanner.nextLine().trim();

            try {
                running = handleChoice(input);
            } catch (InputMismatchException e) {
                DisplayHelper.error("Invalid numeric input. Please try again.");
                scanner.nextLine(); // clear buffer
            } catch (IllegalArgumentException | IllegalStateException | NoSuchElementException e) {
                DisplayHelper.error(e.getMessage());
            } catch (Exception e) {
                DisplayHelper.error("Unexpected error: " + e.getMessage());
            }
        }

        System.out.println();
        DisplayHelper.banner("Session ended. Good luck with your interview prep! 🚀");
        scanner.close();
    }

    // ── Menu Dispatch ─────────────────────────────────────────────────────────

    private static boolean handleChoice(String choice) {
        return switch (choice) {
            case "1" -> { addTopic();           yield true; }
            case "2" -> { buildSchedule();      yield true; }
            case "3" -> { viewSchedule();       yield true; }
            case "4" -> { viewDailyPlan();      yield true; }
            case "5" -> { logHours();           yield true; }
            case "6" -> { markComplete();       yield true; }
            case "7" -> { viewDashboard();      yield true; }
            case "8" -> { viewWeakTopics();     yield true; }
            case "9" -> { loadSampleTopics();   yield true; }
            case "0" -> false;
            default  -> { DisplayHelper.error("Invalid option. Enter 0-9."); yield true; }
        };
    }

    // ── Menu Handlers ─────────────────────────────────────────────────────────

    private static void addTopic() {
        System.out.print("\n  Topic name: ");
        String name = scanner.nextLine().trim();

        if (name.isEmpty()) {
            DisplayHelper.error("Topic name cannot be blank.");
            return;
        }
        if (planner.topicExists(name)) {
            DisplayHelper.error("Topic '" + name + "' already exists.");
            return;
        }

        int skillLevel = promptSkillLevel();

        Topic.Difficulty difficulty = promptDifficulty();

        Topic topic = new Topic(name, skillLevel, difficulty);
        planner.addTopic(topic);

        System.out.printf("  Optional: add subtopics for '%s'? (y/n): ", name);
        if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
            System.out.println("  Enter subtopics one per line (blank line to finish):");
            while (true) {
                System.out.print("    > ");
                String sub = scanner.nextLine().trim();
                if (sub.isEmpty()) break;
                topic.addSubtopic(sub);
            }
        }

        DisplayHelper.success(String.format(
            "Added '%s' | Skill %d/5 | %s | %dh allocated | Priority score: %d",
            topic.getName(), topic.getSkillLevel(), topic.getDifficulty(),
            topic.getAllocatedHours(), topic.getPriorityScore()));
    }

    private static void buildSchedule() {
        if (planner.totalTopics() == 0) {
            DisplayHelper.error("No topics added yet. Use option 1 or 9 first.");
            return;
        }
        planner.buildSchedule();
        DisplayHelper.success("Schedule built for " + planner.totalTopics() + " topics over "
            + planner.getTotalDays() + " days (" + planner.getTotalAllocatedHours() + "h total).");
    }

    private static void viewSchedule() {
        if (planner.totalTopics() == 0) {
            DisplayHelper.error("No topics yet. Add topics first."); return;
        }
        DisplayHelper.showSchedule(planner.getPrioritizedTopics());
    }

    private static void viewDailyPlan() {
        if (planner.totalTopics() == 0) {
            DisplayHelper.error("No topics yet. Add topics first."); return;
        }
        DisplayHelper.showDailyPlan(planner.getDailyPlan(), planner.getTotalDays());
    }

    private static void logHours() {
        System.out.print("\n  Topic name: ");
        String name = scanner.nextLine().trim();

        System.out.print("  Hours studied: ");
        int hours;
        try {
            hours = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            DisplayHelper.error("Please enter a valid integer for hours.");
            return;
        }

        planner.logHours(name, hours);
        Topic t = planner.getTopic(name);
        DisplayHelper.success(String.format(
            "'%s' → %dh logged | Total: %d/%dh (%.1f%%)",
            t.getName(), hours, t.getCompletedHours(),
            t.getAllocatedHours(), t.getProgressPercent()));
        if (t.isCompleted())
            DisplayHelper.success("🎉 Topic '" + t.getName() + "' is now COMPLETE!");
    }

    private static void markComplete() {
        System.out.print("\n  Topic name: ");
        String name = scanner.nextLine().trim();
        planner.markComplete(name);
        DisplayHelper.success("'" + name + "' marked as complete.");
    }

    private static void viewDashboard() {
        if (planner.totalTopics() == 0) {
            DisplayHelper.error("No topics yet."); return;
        }
        DisplayHelper.showDashboard(planner);
    }

    private static void viewWeakTopics() {
        if (planner.totalTopics() == 0) {
            DisplayHelper.error("No topics yet."); return;
        }
        DisplayHelper.showWeakTopics(planner.getWeakTopics());
    }

    // ── Sample Data ───────────────────────────────────────────────────────────

    private static void loadSampleTopics() {
        System.out.println();
        DisplayHelper.info("Loading 10 sample DSA topics...");

        Object[][] samples = {
            // { name, skill, difficulty }
            { "Arrays & Strings",          4, Topic.Difficulty.EASY   },
            { "Linked Lists",              3, Topic.Difficulty.MEDIUM  },
            { "Stacks & Queues",           3, Topic.Difficulty.MEDIUM  },
            { "Binary Trees",              2, Topic.Difficulty.HARD    },
            { "Binary Search Trees",       2, Topic.Difficulty.HARD    },
            { "Graphs & BFS/DFS",          1, Topic.Difficulty.HARD    },
            { "Dynamic Programming",       1, Topic.Difficulty.HARD    },
            { "Sorting Algorithms",        4, Topic.Difficulty.MEDIUM  },
            { "Heap & Priority Queue",     2, Topic.Difficulty.HARD    },
            { "Recursion & Backtracking",  3, Topic.Difficulty.MEDIUM  },
        };

        int added = 0;
        for (Object[] row : samples) {
            String name = (String) row[0];
            if (planner.topicExists(name)) continue;   // skip duplicates
            try {
                planner.addTopic(new Topic(name, (int) row[1], (Topic.Difficulty) row[2]));
                added++;
            } catch (Exception e) {
                DisplayHelper.error("Could not add '" + name + "': " + e.getMessage());
            }
        }

        DisplayHelper.success(added + " topics loaded.");
        planner.buildSchedule();
        DisplayHelper.success("Schedule auto-built. Use options 3/4/7 to explore.");
    }

    // ── Input Helpers ─────────────────────────────────────────────────────────

    private static int promptSkillLevel() {
        while (true) {
            System.out.print("  Skill level (1=beginner … 5=expert): ");
            try {
                int level = Integer.parseInt(scanner.nextLine().trim());
                if (level >= 1 && level <= 5) return level;
                System.out.println("  Please enter a number between 1 and 5.");
            } catch (NumberFormatException e) {
                System.out.println("  Invalid input. Enter a digit 1-5.");
            }
        }
    }

    private static Topic.Difficulty promptDifficulty() {
        while (true) {
            System.out.print("  Difficulty (1=EASY, 2=MEDIUM, 3=HARD): ");
            try {
                int d = Integer.parseInt(scanner.nextLine().trim());
                return switch (d) {
                    case 1 -> Topic.Difficulty.EASY;
                    case 2 -> Topic.Difficulty.MEDIUM;
                    case 3 -> Topic.Difficulty.HARD;
                    default -> {
                        System.out.println("  Enter 1, 2, or 3.");
                        yield null;
                    }
                };
            } catch (NumberFormatException e) {
                System.out.println("  Invalid input. Enter 1, 2, or 3.");
            }
        }
    }
}
