/** The four panic levels. Each level knows its own label and starting score. */
public enum PanicLevel {
    CALM("Calm", 0),
    NERVOUS("Nervous", 30),
    PANICKING("Panicking", 60),
    MELTDOWN("Meltdown", 85);

    private final String label;
    private final int fromScore;

    PanicLevel(String label, int fromScore) {
        this.label = label;
        this.fromScore = fromScore;
    }

    public String getLabel() { return label; }
    public int getFromScore() { return fromScore; }
}
