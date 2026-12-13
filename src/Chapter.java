/** OOP: inheritance. A chapter needs exactly the hours the student estimates. */
public class Chapter extends StudyItem {
    private final double hours;

    public Chapter(String name, double hours) {
        super(name);
        if (hours <= 0) throw new IllegalArgumentException("Hours must be more than 0");
        this.hours = hours;
    }

    @Override public double hoursNeeded() { return hours; }
    @Override public String type() { return "Chapter"; }
}
