import java.util.*;
import java.util.stream.Collectors;

/**
 * Core service: holds all topics, builds the study schedule, tracks progress,
 * and exposes reporting methods.
 *
 * Data structures:
 *   topicMap      – HashMap<String, Topic>  for O(1) lookup by name
 *   schedule      – ArrayList<Topic>        priority-sorted study order
 *   dailyPlan     – HashMap<Integer, List<Topic>>  day-number → topics
 */
public class PlannerService {

    private static final int DAILY_STUDY_HOURS = 4; // configurable cap per day

    private final HashMap<String, Topic>          topicMap;
    private final ArrayList<Topic>                schedule;
    private final HashMap<Integer, List<Topic>>   dailyPlan;
    private boolean scheduledBuilt = false;

    // ── Constructor ───────────────────────────────────────────────────────────

    public PlannerService() {
        this.topicMap  = new HashMap<>();
        this.schedule  = new ArrayList<>();
        this.dailyPlan = new HashMap<>();
    }

    // ── Topic Management ──────────────────────────────────────────────────────

    public void addTopic(Topic topic) {
        if (topic == null)
            throw new IllegalArgumentException("Topic cannot be null.");
        if (topicMap.containsKey(topic.getName().toLowerCase()))
            throw new IllegalStateException("Topic already exists: " + topic.getName());

        topic.computeAllocatedHours();  // set hours before scheduling
        topicMap.put(topic.getName().toLowerCase(), topic);
        scheduledBuilt = false;         // invalidate old schedule
    }

    public Topic getTopic(String name) {
        Topic t = topicMap.get(name.toLowerCase().trim());
        if (t == null)
            throw new NoSuchElementException("Topic not found: " + name);
        return t;
    }

    public boolean topicExists(String name) {
        return topicMap.containsKey(name.toLowerCase().trim());
    }

    public int totalTopics() { return topicMap.size(); }

    // ── Scheduling Algorithm ──────────────────────────────────────────────────

    /**
     * Builds the priority-sorted schedule and lays out the daily plan.
     *
     * Sorting key (multi-level):
     *  1. priorityScore DESC  (weak + hard topics first)
     *  2. allocatedHours DESC  (heavier topics earlier in the week)
     *  3. name ASC             (tie-break for determinism)
     *
     * Daily plan packing (greedy bin-packing):
     *  Fill each day up to DAILY_STUDY_HOURS; overflow spills to next day.
     */
    public void buildSchedule() {
        if (topicMap.isEmpty())
            throw new IllegalStateException("No topics added. Please add at least one topic.");

        schedule.clear();
        schedule.addAll(topicMap.values());

        // ── Sort by priority ──────────────────────────────────────────────────
        schedule.sort(
            Comparator.comparingInt(Topic::getPriorityScore).reversed()
                      .thenComparingInt(Topic::getAllocatedHours).reversed()
                      .thenComparing(Topic::getName)
        );

        // ── Greedy daily packing ──────────────────────────────────────────────
        dailyPlan.clear();
        int day          = 1;
        int hoursUsed    = 0;

        for (Topic topic : schedule) {
            int remaining = topic.getAllocatedHours();

            while (remaining > 0) {
                int capacity = DAILY_STUDY_HOURS - hoursUsed;

                if (capacity <= 0) {
                    day++;
                    hoursUsed = 0;
                    capacity  = DAILY_STUDY_HOURS;
                }

                int chunk = Math.min(remaining, capacity);
                dailyPlan.computeIfAbsent(day, k -> new ArrayList<>()).add(topic);
                hoursUsed += chunk;
                remaining -= chunk;
            }
        }

        scheduledBuilt = true;
    }

    // ── Progress Tracking ─────────────────────────────────────────────────────

    /** Log hours for a topic by name. */
    public void logHours(String topicName, int hours) {
        getTopic(topicName).logHours(hours);
    }

    /** Mark a topic fully complete by name. */
    public void markComplete(String topicName) {
        getTopic(topicName).markComplete();
    }

    /**
     * Overall progress = (sum of completedHours across all topics)
     *                  / (sum of allocatedHours)  × 100
     */
    public double overallProgressPercent() {
        int totalAllocated  = topicMap.values().stream().mapToInt(Topic::getAllocatedHours).sum();
        int totalCompleted  = topicMap.values().stream().mapToInt(Topic::getCompletedHours).sum();
        if (totalAllocated == 0) return 0;
        return (totalCompleted * 100.0) / totalAllocated;
    }

    public long completedCount() {
        return topicMap.values().stream().filter(Topic::isCompleted).count();
    }

    public long pendingCount() {
        return topicMap.values().stream().filter(t -> !t.isCompleted()).count();
    }

    // ── Reporting ─────────────────────────────────────────────────────────────

    /** Sorted list of topics in priority order (schedule order). */
    public List<Topic> getPrioritizedTopics() {
        ensureScheduleBuilt();
        return Collections.unmodifiableList(schedule);
    }

    /** Returns topics that are still pending, highest priority first. */
    public List<Topic> getPendingTopics() {
        ensureScheduleBuilt();
        return schedule.stream()
                       .filter(t -> !t.isCompleted())
                       .collect(Collectors.toList());
    }

    /** Returns topics classified as "weak" (skill level ≤ 2). */
    public List<Topic> getWeakTopics() {
        return topicMap.values().stream()
                       .filter(t -> t.getSkillLevel() <= 2)
                       .sorted(Comparator.comparingInt(Topic::getSkillLevel))
                       .collect(Collectors.toList());
    }

    /** Returns the full daily plan map (day → list of topics). */
    public Map<Integer, List<Topic>> getDailyPlan() {
        ensureScheduleBuilt();
        return Collections.unmodifiableMap(dailyPlan);
    }

    public int getTotalDays() {
        ensureScheduleBuilt();
        return dailyPlan.size();
    }

    public int getTotalAllocatedHours() {
        return topicMap.values().stream().mapToInt(Topic::getAllocatedHours).sum();
    }

    /** Category breakdown: maps difficulty → count. */
    public Map<Topic.Difficulty, Long> difficultyBreakdown() {
        return topicMap.values().stream()
                       .collect(Collectors.groupingBy(Topic::getDifficulty, Collectors.counting()));
    }

    // ── Utility ───────────────────────────────────────────────────────────────

    private void ensureScheduleBuilt() {
        if (!scheduledBuilt) buildSchedule();
    }

    public boolean isScheduleBuilt() { return scheduledBuilt; }
}
