import java.util.List;
import java.util.Map;

/**
 * Pure display utility – no business logic here.
 * Keeps Main clean by centralising all console formatting.
 */
public class DisplayHelper {

    private static final int WIDTH = 70;

    // ── Structural ────────────────────────────────────────────────────────────

    public static void banner(String title) {
        printLine('=');
        System.out.printf("  %s%n", title);
        printLine('=');
    }

    public static void sectionHeader(String title) {
        System.out.println();
        printLine('-');
        System.out.printf("  %s%n", title);
        printLine('-');
    }

    private static void printLine(char ch) {
        System.out.println(String.valueOf(ch).repeat(WIDTH));
    }

    // ── Main Menu ─────────────────────────────────────────────────────────────

    public static void showMenu() {
        sectionHeader("MAIN MENU");
        System.out.println("  1. Add DSA Topic");
        System.out.println("  2. Build / Rebuild Study Schedule");
        System.out.println("  3. View Full Schedule (Priority Order)");
        System.out.println("  4. View Daily Plan");
        System.out.println("  5. Log Study Hours for a Topic");
        System.out.println("  6. Mark Topic as Complete");
        System.out.println("  7. View Progress Dashboard");
        System.out.println("  8. View Weak Topics");
        System.out.println("  9. Load Sample Topics (Demo)");
        System.out.println("  0. Exit");
        printLine('-');
        System.out.print("  Enter choice: ");
    }

    // ── Schedule View ─────────────────────────────────────────────────────────

    public static void showSchedule(List<Topic> topics) {
        sectionHeader("STUDY SCHEDULE (Priority Order)");
        System.out.printf("  %-4s %-28s %-8s %-8s %-10s %-12s%n",
            "#", "Topic", "Skill", "Hours", "Priority", "Status");
        printLine('-');
        int i = 1;
        for (Topic t : topics) {
            String status = t.isCompleted()
                ? "✔ DONE"
                : String.format("%5.1f%% done", t.getProgressPercent());
            System.out.printf("  %-4d %-28s %-8s %-8s %-10d %-12s%n",
                i++, t.getName(),
                "★".repeat(t.getSkillLevel()) + "☆".repeat(5 - t.getSkillLevel()),
                t.getCompletedHours() + "/" + t.getAllocatedHours() + "h",
                t.getPriorityScore(),
                status);
        }
    }

    // ── Daily Plan ────────────────────────────────────────────────────────────

    public static void showDailyPlan(Map<Integer, List<Topic>> plan, int totalDays) {
        sectionHeader("DAILY STUDY PLAN  (" + totalDays + " days total)");
        for (int day = 1; day <= totalDays; day++) {
            List<Topic> dayTopics = plan.get(day);
            if (dayTopics == null) continue;

            // deduplicate (a multi-hour topic may appear multiple times)
            List<String> names = dayTopics.stream()
                .map(Topic::getName)
                .distinct()
                .toList();

            System.out.printf("  Day %2d : %s%n", day, String.join(", ", names));
        }
    }

    // ── Progress Dashboard ────────────────────────────────────────────────────

    public static void showDashboard(PlannerService service) {
        sectionHeader("PROGRESS DASHBOARD");

        double overall = service.overallProgressPercent();
        long   done    = service.completedCount();
        long   pending = service.pendingCount();
        int    total   = service.totalTopics();

        System.out.printf("  Overall Progress  : %s  %.1f%%%n",
            progressBar(overall, 30), overall);
        System.out.printf("  Completed Topics  : %d / %d%n", done, total);
        System.out.printf("  Pending Topics    : %d%n", pending);
        System.out.printf("  Total Study Hours : %d h%n", service.getTotalAllocatedHours());
        System.out.printf("  Study Days Needed : %d days%n", service.getTotalDays());

        // Per-topic breakdown
        System.out.println();
        System.out.printf("  %-28s %-20s %-8s%n", "Topic", "Progress", "Hours");
        printLine('-');
        for (Topic t : service.getPrioritizedTopics()) {
            System.out.printf("  %-28s %s %5.1f%%  %d/%dh%n",
                t.getName(),
                progressBar(t.getProgressPercent(), 20),
                t.getProgressPercent(),
                t.getCompletedHours(),
                t.getAllocatedHours());
        }

        // Difficulty breakdown
        System.out.println();
        Map<Topic.Difficulty, Long> breakdown = service.difficultyBreakdown();
        System.out.printf("  Difficulty mix → HARD: %d | MEDIUM: %d | EASY: %d%n",
            breakdown.getOrDefault(Topic.Difficulty.HARD,   0L),
            breakdown.getOrDefault(Topic.Difficulty.MEDIUM, 0L),
            breakdown.getOrDefault(Topic.Difficulty.EASY,   0L));
    }

    // ── Weak Topics ───────────────────────────────────────────────────────────

    public static void showWeakTopics(List<Topic> weak) {
        sectionHeader("WEAK TOPICS (Skill Level ≤ 2)");
        if (weak.isEmpty()) {
            System.out.println("  🎉 No weak topics – great skill distribution!");
            return;
        }
        System.out.printf("  %-28s %-8s %-10s %-8s%n",
            "Topic", "Skill", "Priority", "Hours");
        printLine('-');
        for (Topic t : weak) {
            System.out.printf("  %-28s %-8s %-10d %-8d%n",
                t.getName(),
                "★".repeat(t.getSkillLevel()) + "☆".repeat(5 - t.getSkillLevel()),
                t.getPriorityScore(),
                t.getAllocatedHours());
        }
        System.out.println();
        System.out.println("  ⚠ Weak topics receive more hours and appear first in the schedule.");
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private static String progressBar(double percent, int width) {
        int filled = (int) (percent / 100 * width);
        return "[" + "█".repeat(filled) + "░".repeat(width - filled) + "]";
    }

    public static void success(String msg) { System.out.println("  ✔ " + msg); }
    public static void error(String msg)   { System.out.println("  ✘ ERROR: " + msg); }
    public static void info(String msg)    { System.out.println("  ℹ " + msg); }
}
