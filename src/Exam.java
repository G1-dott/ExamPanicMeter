import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** OOP: an Exam owns its list of study items and hides it behind methods. */
public class Exam {
    private final String subject;
    private final LocalDate date;
    private final List<StudyItem> items = new ArrayList<>();

    public Exam(String subject, LocalDate date) {
        if (subject == null || subject.isBlank()) throw new IllegalArgumentException("Subject is required");
        if (date == null) throw new IllegalArgumentException("Date is required");
        this.subject = subject.trim();
        this.date = date;
    }

    public String getSubject() { return subject; }
    public LocalDate getDate() { return date; }

    public void addItem(StudyItem item) { items.add(item); }

    /** Read-only view, so outside code cannot change the list directly. */
    public List<StudyItem> getItems() { return Collections.unmodifiableList(items); }

    public long daysLeft(LocalDate today) { return ChronoUnit.DAYS.between(today, date); }

    /** Functional style: stream pipeline, no loops, original list untouched. */
    public double pendingHours() {
        return items.stream()
                .filter(i -> !i.isDone())
                .mapToDouble(StudyItem::hoursNeeded)
                .sum();
    }
}
