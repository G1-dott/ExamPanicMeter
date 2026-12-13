import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Event-driven programming: the screen does nothing until the user clicks, selects or types.
 * Every button and table selection registers a listener (observer pattern).
 */
public class PanicMeterPanel extends JPanel {

    // Declarative style: messages and colours are described as data, not if-else chains.
    private static final Map<PanicLevel, String> MESSAGES = Map.of(
            PanicLevel.CALM, "All good. Keep a steady pace.",
            PanicLevel.NERVOUS, "Getting tight. Start today.",
            PanicLevel.PANICKING, "Time is short. Drop everything else.",
            PanicLevel.MELTDOWN, "Not enough hours left. Pick the most important topics.");
    private static final Map<PanicLevel, Color> COLORS = Map.of(
            PanicLevel.CALM, new Color(46, 160, 67),
            PanicLevel.NERVOUS, new Color(222, 170, 0),
            PanicLevel.PANICKING, new Color(240, 110, 30),
            PanicLevel.MELTDOWN, new Color(210, 40, 40));

    private final LocalDate today;
    private final List<Exam> exams = new ArrayList<>();
    private List<Exam> shown = new ArrayList<>();          // exams currently in the table, in row order

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Subject", "Exam date", "Days left", "Hours pending", "Panic %", "Level"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    final JTable table = new JTable(tableModel);
    private final DefaultListModel<StudyItem> itemModel = new DefaultListModel<>();
    final JList<StudyItem> itemList = new JList<>(itemModel);
    final JProgressBar meter = new JProgressBar(0, 100);
    private final JLabel message = new JLabel(" ", SwingConstants.CENTER);
    private final JLabel summary = new JLabel(" ", SwingConstants.CENTER);

    final JButton addExamButton = new JButton("Add Exam");
    final JButton deleteExamButton = new JButton("Delete Exam");
    final JButton addItemButton = new JButton("Add Chapter / Paper");
    final JButton toggleButton = new JButton("Mark Done / Undo");

    public PanicMeterPanel(LocalDate today) {
        this.today = today;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        add(buildMeterArea(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        wireEvents();
        refresh();
    }

    // ---------- screen layout ----------

    private JPanel buildMeterArea() {
        JLabel title = new JLabel("Exam Panic Meter", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        meter.setStringPainted(true);
        meter.setPreferredSize(new Dimension(100, 34));
        meter.setFont(meter.getFont().deriveFont(Font.BOLD, 14f));
        message.setFont(message.getFont().deriveFont(Font.BOLD, 14f));

        JPanel p = new JPanel(new GridLayout(0, 1, 0, 6));
        p.add(title);
        p.add(meter);
        p.add(message);
        p.add(summary);
        return p;
    }

    private JSplitPane buildCenter() {
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(5).setCellRenderer(new LevelRenderer());
        JScrollPane left = new JScrollPane(table);
        left.setBorder(BorderFactory.createTitledBorder("Upcoming exams (most panic first)"));

        itemList.setCellRenderer(new ItemRenderer());
        JScrollPane right = new JScrollPane(itemList);
        right.setBorder(BorderFactory.createTitledBorder("Study plan for selected exam"));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
        buttons.add(addExamButton);
        buttons.add(deleteExamButton);
        buttons.add(addItemButton);
        buttons.add(toggleButton);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(right, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, left, bottom);
        split.setResizeWeight(0.45);
        return split;
    }

    // ---------- events ----------

    private void wireEvents() {
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadItems();
        });
        addExamButton.addActionListener(e -> onAddExam());
        deleteExamButton.addActionListener(e -> onDeleteExam());
        addItemButton.addActionListener(e -> onAddItem());
        toggleButton.addActionListener(e -> onToggle());
    }

    private void onAddExam() {
        JTextField subject = new JTextField();
        JTextField date = new JTextField(today.plusDays(7).toString());
        Object[] form = {"Subject:", subject, "Exam date (yyyy-MM-dd):", date};
        if (JOptionPane.showConfirmDialog(this, form, "Add Exam", JOptionPane.OK_CANCEL_OPTION)
                != JOptionPane.OK_OPTION) return;
        try {
            addExam(new Exam(subject.getText(), LocalDate.parse(date.getText().trim())));
        } catch (DateTimeParseException ex) {
            showError("Please type the date like 2026-12-20");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void onDeleteExam() {
        Exam exam = selectedExam();
        if (exam == null) { showError("Select an exam first"); return; }
        exams.remove(exam);
        refresh();
    }

    private void onAddItem() {
        Exam exam = selectedExam();
        if (exam == null) { showError("Select an exam first"); return; }
        JComboBox<String> type = new JComboBox<>(new String[]{"Chapter", "Practice Paper"});
        JTextField name = new JTextField();
        JTextField hours = new JTextField("2");
        Object[] form = {"Type:", type, "Name:", name, "Hours (writing hours for a paper):", hours};
        if (JOptionPane.showConfirmDialog(this, form, "Add to " + exam.getSubject(),
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            double h = Double.parseDouble(hours.getText().trim());
            StudyItem item = type.getSelectedIndex() == 0
                    ? new Chapter(name.getText(), h)
                    : new PracticePaper(name.getText(), h);
            exam.addItem(item);
            refresh();
        } catch (NumberFormatException ex) {
            showError("Hours must be a number");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void onToggle() {
        int index = itemList.getSelectedIndex();
        if (index < 0) { showError("Select a chapter or paper first"); return; }
        itemModel.get(index).toggleDone();
        refresh();
        itemList.setSelectedIndex(index);
    }

    // ---------- updating the screen ----------

    public void addExam(Exam exam) {
        exams.add(exam);
        refresh();
    }

    private Exam selectedExam() {
        int row = table.getSelectedRow();
        return (row >= 0 && row < shown.size()) ? shown.get(row) : null;
    }

    private void loadItems() {
        itemModel.clear();
        Exam exam = selectedExam();
        if (exam != null) exam.getItems().forEach(itemModel::addElement);
    }

    private void refresh() {
        Exam selected = selectedExam();
        shown = PanicCalculator.byPanic(PanicCalculator.upcoming(exams, today), today);

        tableModel.setRowCount(0);
        shown.forEach(e -> {
            int score = PanicCalculator.score(e, today);
            tableModel.addRow(new Object[]{
                    e.getSubject(), e.getDate(), e.daysLeft(today),
                    String.format("%.1f h", e.pendingHours()),
                    score + "%", PanicCalculator.level(score).getLabel()});
        });

        int row = shown.indexOf(selected);
        if (row < 0 && !shown.isEmpty()) row = 0;
        if (row >= 0) table.setRowSelectionInterval(row, row);
        loadItems();
        updateMeter();
    }

    private void updateMeter() {
        int overall = PanicCalculator.overall(exams, today);
        PanicLevel level = PanicCalculator.level(overall);
        meter.setValue(overall);
        meter.setString("Overall panic: " + overall + "%  -  " + level.getLabel());
        meter.setForeground(COLORS.get(level));
        message.setText(MESSAGES.get(level));
        message.setForeground(COLORS.get(level).darker());

        Map<PanicLevel, Long> counts = PanicCalculator.countByLevel(exams, today);
        summary.setText(counts.isEmpty() ? "No upcoming exams. Add one to begin."
                : counts.entrySet().stream()
                        .map(en -> en.getKey().getLabel() + ": " + en.getValue())
                        .reduce((a, b) -> a + "   |   " + b).orElse(""));
    }

    private void showError(String text) {
        JOptionPane.showMessageDialog(this, text, "Please check", JOptionPane.WARNING_MESSAGE);
    }

    /** Example data so the app is not empty on first launch (dates are relative to today). */
    public void loadSampleData() {
        Exam dsa = new Exam("Data Structures", today.plusDays(2));
        dsa.addItem(new Chapter("Trees", 3));
        dsa.addItem(new Chapter("Graphs", 4));
        Chapter sorting = new Chapter("Sorting", 2);
        sorting.toggleDone();
        dsa.addItem(sorting);
        dsa.addItem(new PracticePaper("Mock paper 1", 2));

        Exam pp = new Exam("Programming Paradigm", today.plusDays(6));
        Chapter oop = new Chapter("Object-oriented", 2);
        oop.toggleDone();
        pp.addItem(oop);
        pp.addItem(new Chapter("Event-driven", 3));
        pp.addItem(new Chapter("Declarative", 3));
        pp.addItem(new Chapter("Functional", 2));

        Exam ld = new Exam("Logic Design", today.plusDays(4));
        ld.addItem(new Chapter("Boolean algebra", 3));
        ld.addItem(new Chapter("K-maps", 3));
        ld.addItem(new Chapter("Sequential circuits", 4));

        Exam maths = new Exam("Mathematics", today.plusDays(12));
        maths.addItem(new Chapter("Linear algebra", 5));
        maths.addItem(new Chapter("Probability", 4));

        exams.add(dsa); exams.add(pp); exams.add(ld); exams.add(maths);
        refresh();
    }

    // ---------- cell renderers ----------

    /** Colours the Level column using the same colour table as the meter. */
    private class LevelRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean sel,
                                                       boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, value, sel, focus, row, col);
            setHorizontalAlignment(CENTER);
            if (row < shown.size()) {
                PanicLevel level = PanicCalculator.level(PanicCalculator.score(shown.get(row), today));
                setForeground(Color.WHITE);
                setBackground(COLORS.get(level));
            }
            return this;
        }
    }

    /** Greys out finished items. */
    private static class ItemRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean sel, boolean focus) {
            super.getListCellRendererComponent(list, value, index, sel, focus);
            if (value instanceof StudyItem && ((StudyItem) value).isDone() && !sel) {
                setForeground(Color.GRAY);
            }
            return this;
        }
    }
}
