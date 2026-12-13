import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** Plain-Java test runner (no libraries needed). Run: java TestRunner */
public class TestRunner {
    static final LocalDate TODAY = LocalDate.of(2026, 12, 12);
    static int passed = 0, total = 0;

    static void test(String id, String name, Supplier<Boolean> check) {
        total++;
        boolean ok;
        try { ok = check.get(); } catch (Exception e) { ok = false; }
        if (ok) passed++;
        System.out.printf("%-5s %-48s %s%n", id, name, ok ? "Pass" : "FAIL");
    }

    static boolean throwsIAE(Runnable r) {
        try { r.run(); return false; } catch (IllegalArgumentException e) { return true; }
    }

    static Exam exam(int days, double... chapterHours) {
        Exam e = new Exam("Test", TODAY.plusDays(days));
        for (double h : chapterHours) e.addItem(new Chapter("c" + h, h));
        return e;
    }

    public static void main(String[] args) {
        System.out.println("ID    Test case                                        Status");
        // ----- OOP -----
        test("TC01", "Chapter reports its own hours", () -> new Chapter("Trees", 3).hoursNeeded() == 3);
        test("TC02", "Paper needs 1.5x writing time (polymorphism)", () -> new PracticePaper("P", 2).hoursNeeded() == 3.0);
        test("TC03", "Blank name rejected", () -> throwsIAE(() -> new Chapter("  ", 2)));
        test("TC04", "Zero or negative hours rejected", () -> throwsIAE(() -> new Chapter("A", 0)));
        test("TC05", "Toggle done removes hours from pending", () -> {
            Exam e = exam(5, 3, 4);
            e.getItems().get(0).toggleDone();
            return e.pendingHours() == 4;
        });
        test("TC06", "Item list is read-only (encapsulation)", () -> {
            try { exam(5, 3).getItems().clear(); return false; }
            catch (UnsupportedOperationException ex) { return true; }
        });
        test("TC07", "Days left counted correctly", () -> exam(5, 3).daysLeft(TODAY) == 5);
        // ----- Functional -----
        test("TC08", "10 h in 5 days gives 50%", () -> PanicCalculator.score(exam(5, 10), TODAY) == 50);
        test("TC09", "Score is capped at 100", () -> PanicCalculator.score(exam(1, 8), TODAY) == 100);
        test("TC10", "All items done gives 0%", () -> {
            Exam e = exam(3, 4);
            e.getItems().get(0).toggleDone();
            return PanicCalculator.score(e, TODAY) == 0;
        });
        test("TC11", "Exam today uses half a day (1 h = 50%)", () -> PanicCalculator.score(exam(0, 1), TODAY) == 50);
        test("TC12", "Level boundaries 29/30/59/60/84/85", () ->
                PanicCalculator.level(29) == PanicLevel.CALM && PanicCalculator.level(30) == PanicLevel.NERVOUS
                && PanicCalculator.level(59) == PanicLevel.NERVOUS && PanicCalculator.level(60) == PanicLevel.PANICKING
                && PanicCalculator.level(84) == PanicLevel.PANICKING && PanicCalculator.level(85) == PanicLevel.MELTDOWN);
        test("TC13", "Past exams are filtered out", () ->
                PanicCalculator.upcoming(List.of(exam(-1, 2), exam(2, 2)), TODAY).size() == 1);
        test("TC14", "Exams sorted by panic, highest first", () -> {
            Exam low = exam(10, 2), high = exam(1, 6);
            return PanicCalculator.byPanic(List.of(low, high), TODAY).get(0) == high;
        });
        test("TC15", "Overall panic is the worst exam", () ->
                PanicCalculator.overall(List.of(exam(10, 2), exam(2, 6)), TODAY) == 75);
        test("TC16", "Count of exams per level", () -> {
            Map<PanicLevel, Long> m = PanicCalculator.countByLevel(List.of(exam(10, 2), exam(10, 3), exam(1, 8)), TODAY);
            return m.get(PanicLevel.CALM) == 2 && m.get(PanicLevel.MELTDOWN) == 1;
        });
        test("TC17", "Pure function: same result, exam unchanged", () -> {
            Exam e = exam(4, 6);
            int a = PanicCalculator.score(e, TODAY), b = PanicCalculator.score(e, TODAY);
            return a == b && e.pendingHours() == 6;
        });
        // ----- Event-driven GUI (buttons clicked in code) -----
        test("TC18", "Sample data shows 4 exams, worst first", () -> {
            PanicMeterPanel p = new PanicMeterPanel(TODAY);
            p.loadSampleData();
            return p.table.getRowCount() == 4 && "Data Structures".equals(p.table.getValueAt(0, 0));
        });
        test("TC19", "Meter shows the worst exam (100%)", () -> {
            PanicMeterPanel p = new PanicMeterPanel(TODAY);
            p.loadSampleData();
            return p.meter.getValue() == 100;
        });
        test("TC20", "Mark Done click updates the study plan", () -> {
            PanicMeterPanel p = new PanicMeterPanel(TODAY);
            p.loadSampleData();
            p.itemList.setSelectedIndex(0);
            p.toggleButton.doClick();
            return p.itemList.getModel().getElementAt(0).isDone();
        });
        test("TC21", "Adding an exam adds a table row", () -> {
            PanicMeterPanel p = new PanicMeterPanel(TODAY);
            p.addExam(new Exam("Physics", TODAY.plusDays(9)));
            return p.table.getRowCount() == 1;
        });
        test("TC22", "Delete Exam click removes the row", () -> {
            PanicMeterPanel p = new PanicMeterPanel(TODAY);
            p.loadSampleData();
            p.table.setRowSelectionInterval(0, 0);
            p.deleteExamButton.doClick();
            return p.table.getRowCount() == 3;
        });
        System.out.println("\nResult: " + passed + " of " + total + " test cases passed.");
        System.exit(passed == total ? 0 : 1);
    }
}
