/**
 * OOP: inheritance + polymorphism.
 * A practice paper needs its writing time plus 50% extra to check the answers.
 */
public class PracticePaper extends StudyItem {
    private static final double REVIEW_FACTOR = 1.5;
    private final double writingHours;

    public PracticePaper(String name, double writingHours) {
        super(name);
        if (writingHours <= 0) throw new IllegalArgumentException("Hours must be more than 0");
        this.writingHours = writingHours;
    }

    @Override public double hoursNeeded() { return writingHours * REVIEW_FACTOR; }
    @Override public String type() { return "Paper"; }
}
