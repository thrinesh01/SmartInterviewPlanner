import java.util.ArrayList;
import java.util.List;

/**
 * Represents a DSA topic with skill level, priority, and scheduling metadata.
 */
public class Topic {

    public enum Difficulty { EASY, MEDIUM, HARD }

    private static final int MIN_SKILL = 1;
    private static final int MAX_SKILL = 5;

    private final String name;
    private int skillLevel;          // 1 (weakest) → 5 (strongest)
    private int priorityScore;       // computed: higher = studied sooner
    private int allocatedHours;      // hours assigned by scheduler
    private int completedHours;      // hours actually logged
    private boolean completed;
    private final Difficulty difficulty;
    private final List<String> subtopics;
    private final List<String> notes;

    // ── Constructors ──────────────────────────────────────────────────────────

    public Topic(String name, int skillLevel, Difficulty difficulty) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Topic name cannot be empty.");
        validateSkillLevel(skillLevel);

        this.name        = name.trim();
        this.skillLevel  = skillLevel;
        this.difficulty  = difficulty;
        this.subtopics   = new ArrayList<>();
        this.notes       = new ArrayList<>();
        computePriority();
    }

    /** Convenience constructor – defaults to MEDIUM difficulty. */
    public Topic(String name, int skillLevel) {
        this(name, skillLevel, Difficulty.MEDIUM);
    }

    // ── Priority / Scheduling Logic ───────────────────────────────────────────

    /**
     * Priority formula:
     *   base   = (MAX_SKILL - skillLevel) * 20   → weak topics score high
     *   bonus  = difficulty weight (HARD=15, MEDIUM=8, EASY=3)
     *   result clamped to [0, 100]
     */
    void computePriority() {
        int base  = (MAX_SKILL - skillLevel) * 20;
        int bonus = switch (difficulty) {
            case HARD   -> 15;
            case MEDIUM -> 8;
            case EASY   -> 3;
        };
        this.priorityScore = Math.min(100, base + bonus);
    }

    /**
     * Hour allocation formula:
     *   weak topics (skill 1-2) → 6-8 h
     *   average   (skill 3)    → 4 h
     *   strong    (skill 4-5)  → 1-2 h
     *   difficulty multiplier applied on top
     */
    void computeAllocatedHours() {
        int base = switch (skillLevel) {
            case 1 -> 8;
            case 2 -> 6;
            case 3 -> 4;
            case 4 -> 2;
            case 5 -> 1;
            default -> 4;
        };
        double multiplier = switch (difficulty) {
            case HARD   -> 1.5;
            case MEDIUM -> 1.0;
            case EASY   -> 0.75;
        };
        this.allocatedHours = (int) Math.ceil(base * multiplier);
    }

    // ── Public Actions ────────────────────────────────────────────────────────

    /** Log study hours. Automatically marks topic complete when hours met. */
    public void logHours(int hours) {
        if (hours <= 0)
            throw new IllegalArgumentException("Hours logged must be positive.");
        this.completedHours = Math.min(completedHours + hours, allocatedHours);
        if (this.completedHours >= allocatedHours) {
            this.completed = true;
        }
    }

    public void markComplete() {
        this.completed      = true;
        this.completedHours = allocatedHours;
    }

    public void addSubtopic(String subtopic) {
        if (subtopic != null && !subtopic.isBlank())
            subtopics.add(subtopic.trim());
    }

    public void addNote(String note) {
        if (note != null && !note.isBlank())
            notes.add(note.trim());
    }

    public void updateSkillLevel(int newLevel) {
        validateSkillLevel(newLevel);
        this.skillLevel = newLevel;
        computePriority();
        computeAllocatedHours();
    }

    // ── Progress ──────────────────────────────────────────────────────────────

    /** Returns completion percentage [0-100]. */
    public double getProgressPercent() {
        if (allocatedHours == 0) return 0;
        return Math.min(100.0, (completedHours * 100.0) / allocatedHours);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private static void validateSkillLevel(int level) {
        if (level < MIN_SKILL || level > MAX_SKILL)
            throw new IllegalArgumentException(
                "Skill level must be between " + MIN_SKILL + " and " + MAX_SKILL + ".");
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public String     getName()           { return name; }
    public int        getSkillLevel()     { return skillLevel; }
    public int        getPriorityScore()  { return priorityScore; }
    public int        getAllocatedHours() { return allocatedHours; }
    public int        getCompletedHours() { return completedHours; }
    public boolean    isCompleted()       { return completed; }
    public Difficulty getDifficulty()     { return difficulty; }
    public List<String> getSubtopics()   { return new ArrayList<>(subtopics); }
    public List<String> getNotes()       { return new ArrayList<>(notes); }

    @Override
    public String toString() {
        return String.format("%-28s | Skill: %d/5 | Difficulty: %-6s | Priority: %3d | Hours: %2d/%2d | %s",
            name, skillLevel, difficulty, priorityScore,
            completedHours, allocatedHours,
            completed ? "✔ DONE" : String.format("%.0f%% done", getProgressPercent()));
    }
}
