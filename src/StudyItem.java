/**
 * OOP: abstraction + encapsulation.
 * Base class for anything a student has to study. Subclasses decide how many hours it needs.
 */
public abstract class StudyItem {
    private final String name;      // private state: changed only through methods
    private boolean done;

    protected StudyItem(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        this.name = name.trim();
    }

    public String getName() { return name; }
    public boolean isDone() { return done; }
    public void toggleDone() { done = !done; }

    /** Each subclass supplies its own rule (polymorphism). */
    public abstract double hoursNeeded();

    /** Short label such as "Chapter" or "Paper". */
    public abstract String type();

    @Override
    public String toString() {
        return (done ? "[x] " : "[ ] ") + type() + ": " + name + " (" + hoursNeeded() + " h)";
    }
}
