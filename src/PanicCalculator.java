import java.time.LocalDate;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Functional programming: only static, pure methods.
 * Same input always gives the same output, and nothing is changed or printed.
 * "today" is passed in (not read from the clock) so the functions are easy to test.
 */
public final class PanicCalculator {
    public static final double STUDY_HOURS_PER_DAY = 4.0;   // assumption: 4 useful study hours a day

    private PanicCalculator() { }

    /** Panic % = hours still needed / hours available, capped at 100. */
    public static int score(Exam exam, LocalDate today) {
        double pending = exam.pendingHours();
        if (pending == 0) return 0;
        double available = Math.max(exam.daysLeft(today), 0.5) * STUDY_HOURS_PER_DAY;
        return (int) Math.min(100, Math.round(pending / available * 100));
    }

    public static PanicLevel level(int score) {
        return Arrays.stream(PanicLevel.values())
                .filter(l -> score >= l.getFromScore())
                .reduce((first, second) -> second)      // last level whose start is <= score
                .orElse(PanicLevel.CALM);
    }

    public static List<Exam> upcoming(List<Exam> exams, LocalDate today) {
        return exams.stream().filter(e -> e.daysLeft(today) >= 0).collect(Collectors.toList());
    }

    public static List<Exam> byPanic(List<Exam> exams, LocalDate today) {
        return exams.stream()
                .sorted(Comparator.comparingInt((Exam e) -> score(e, today)).reversed())
                .collect(Collectors.toList());
    }

    /** Overall panic = the worst single exam. */
    public static int overall(List<Exam> exams, LocalDate today) {
        return upcoming(exams, today).stream().mapToInt(e -> score(e, today)).max().orElse(0);
    }

    public static Map<PanicLevel, Long> countByLevel(List<Exam> exams, LocalDate today) {
        return upcoming(exams, today).stream()
                .collect(Collectors.groupingBy(e -> level(score(e, today)),
                        () -> new EnumMap<>(PanicLevel.class), Collectors.counting()));
    }
}
