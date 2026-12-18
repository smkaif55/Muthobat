package ui;

import static model.Menu.*;

import model.GuestPlan;

import service.Calculator;

import java.awt.*;
import java.time.*;
import java.util.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

@SuppressWarnings("serial")
public class Planner extends PlannerPanel {

    private final JTabbedPane tabs = new JTabbedPane();
    private final JTextField name = new JTextField("Wedding reception"),
            date = new JTextField(LocalDate.now().toString());
    private final JComboBox<String> type =
            new JComboBox<>(
                    new String[] {
                        "Wedding", "Milad", "University program", "Community meal", "Other"
                    });
    private final JSpinner[] numbers = {
        spin(400, 0, 100000),
        spin(100, 0, 100000),
        spin(90, 1, 100),
        spin(60, 1, 100),
        spin(5, 0, 100),
        spin(0, 0, 1000000000)
    };
    private final JCheckBox[] dishes = new JCheckBox[DISHES.length];
    private final DefaultTableModel recipes =
            new DefaultTableModel() {
                public boolean isCellEditable(int r, int c) {
                    return c > 0;
                }
            };
    private final JTable grid = table(recipes);
    private final DefaultTableModel shopping =
            readOnly("Ingredient", "Buy", "BDT / unit", "Subtotal (BDT)");
    private final JLabel headline = new JLabel(), budget = new JLabel();
    private final HistoryPanel historyPanel = new HistoryPanel();

    public Planner() {

        setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        JLabel title = new JLabel("   MUTHOBHAT     /     Event food planner");
        title.setOpaque(true);
        title.setBackground(GREEN);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setPreferredSize(new Dimension(0, 62));
        add(title, BorderLayout.NORTH);
        add(tabs);
        tabs.addTab("  1   Event & menu  ", planPanel());
        recipes.addColumn("Ingredient");
        recipes.addColumn("BDT / unit");
        for (String dish : DISHES) recipes.addColumn(dish);
        for (int i = 0; i < ITEMS.length; i++) {
            recipes.addRow(new Object[] {ITEMS[i]});
            for (int c = 0; c < DEFAULTS[i].length; c++)
                recipes.setValueAt(DEFAULTS[i][c], i, c + 1);
        }
        grid.getColumnModel().getColumn(0).setPreferredWidth(150);

        tabs.addTab(
                "  2   Recipes & prices  ",
                page(
                        new JLabel(
                                "Sample values. Double-click to edit prices and quantities per 100"
                                    + " adult portions. Use 0 for unused ingredients."),
                        new JScrollPane(grid),
                        actions(button("Calculate plan", this::calculate))));
        headline.setFont(new Font("SansSerif", Font.BOLD, 17));
        headline.setForeground(GREEN);
        JPanel totals = new JPanel(new GridLayout(2, 1, 0, 6));
        totals.add(headline);
        totals.add(budget);
        tabs.addTab(
                "  3   Shopping list  ",
                page(
                        totals,
                        new JScrollPane(table(shopping)),
                        actions(
                                button("Recalculate", this::calculate),
                                button("Save as new event", this::save))));
        tabs.addTab("  4   History & leftovers  ", historyPanel);
        tabs.addChangeListener(
                e -> {
                    if (tabs.getSelectedIndex() == 2) {
                        try {
                            compute();
                        } catch (Exception error) {
                            shopping.setRowCount(0);
                            headline.setText("Check your inputs");
                            budget.setText(error.getMessage());
                        }
                    }
                });
    }

    private JPanel planPanel() {
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Guest estimates"));
        form.add(new JLabel("Event name"));
        form.add(name);
        form.add(new JLabel("Date (YYYY-MM-DD)"));
        form.add(date);
        form.add(new JLabel("Event type"));
        form.add(type);
        String[] labels = {
            "Invited adults",
            "Invited children",
            "Expected attendance (%)",
            "Child portion (%)",
            "Extra food (%)",
            "Budget BDT (0 = unset)"
        };
        for (int i = 0; i < labels.length; i++) {
            form.add(new JLabel(labels[i]));
            form.add(numbers[i]);
        }
        JPanel menu = new JPanel(new GridLayout(0, 1));
        menu.setBorder(BorderFactory.createTitledBorder("Choose dishes"));
        for (int i = 0; i < dishes.length; i++) {
            dishes[i] = new JCheckBox(DISHES[i], i < 4);
            menu.add(dishes[i]);
        }
        JPanel body = new JPanel(new GridLayout(1, 2, 22, 0));
        body.add(form);
        body.add(menu);
        return page(
                new JLabel(
                        "Plan portions for your guests. Adjust the sample recipes and local prices"
                            + " before buying."),
                body,
                actions(
                        button("Edit recipes & prices", () -> tabs.setSelectedIndex(1)),
                        button("Calculate plan", this::calculate)));
    }

    private double[][] readRecipes() throws Exception {
        double[][] values = new double[ITEMS.length][DISHES.length + 1];
        for (int r = 0; r < values.length; r++) {
            for (int c = 0; c < values[r].length; c++) {
                try {
                    double v = Double.parseDouble(recipes.getValueAt(r, c + 1).toString());
                    if (!Double.isFinite(v) || v < 0 || v > 1000000 || (c > 0 && v > 10000))
                        throw new NumberFormatException();
                    values[r][c] = v;
                } catch (NumberFormatException error) {
                    throw new Exception("Check " + ITEMS[r] + " / " + recipes.getColumnName(c + 1));
                }
            }
        }
        return values;
    }

    private Properties compute() throws Exception {
        if (grid.isEditing()) grid.getCellEditor().stopCellEditing();
        if (name.getText().isBlank()) throw new Exception("Enter an event name.");
        Properties event = new Properties();
        event.setProperty("name", name.getText().trim());
        event.setProperty("type", type.getSelectedItem().toString());
        event.setProperty("date", LocalDate.parse(date.getText().trim()).toString());

        for (int i = 0; i < numbers.length; i++) {
            numbers[i].commitEdit();
        }
        int adults = (int) numbers[0].getValue();
        int children = (int) numbers[1].getValue();
        int attendance = (int) numbers[2].getValue();
        int childPercent = (int) numbers[3].getValue();
        int extraPercent = (int) numbers[4].getValue();
        int budgetLimit = (int) numbers[5].getValue();
        GuestPlan guestPlan =
                new GuestPlan(adults, children, attendance, childPercent, extraPercent);
        boolean[] selected = new boolean[dishes.length];
        StringJoiner menu = new StringJoiner(", ");
        for (int i = 0; i < dishes.length; i++) {
            selected[i] = dishes[i].isSelected();
            if (selected[i]) menu.add(DISHES[i]);
        }
        var result = Calculator.estimate(guestPlan, selected, readRecipes());
        String title =
                result.guests()
                        + " guests     /     "
                        + result.portions()
                        + " adult portions     /     BDT "
                        + money(result.total());
        headline.setText(title);
        String status =
                budgetLimit == 0
                        ? "No budget set"
                        : "BDT "
                                + money(Math.abs(budgetLimit - result.total()))
                                + (result.total() > budgetLimit ? " over budget" : " remaining");
        budget.setText(
                status
                        + "    |    Estimated ingredients only. Excludes labour, fuel and"
                        + " delivery.");
        shopping.setRowCount(0);
        StringBuilder report =
                new StringBuilder(
                        event.getProperty("name")
                                + "  "
                                + event.getProperty("date")
                                + "\n"
                                + menu
                                + "\n"
                                + adults
                                + " adults, "
                                + children
                                + " children, "
                                + attendance
                                + "% attendance, "
                                + childPercent
                                + "% child size, "
                                + extraPercent
                                + "% extra\n"
                                + title
                                + "\n"
                                + status
                                + "\n\n");
        for (var line : result.shopping()) {
            shopping.addRow(
                    new Object[] {
                        line.item(), line.quantity(), money(line.price()), money(line.cost())
                    });
            report.append(
                    line.item()
                            + "   "
                            + line.quantity()
                            + " x "
                            + money(line.price())
                            + " = "
                            + money(line.cost())
                            + " BDT\n");
        }
        event.setProperty("report", report.toString());
        event.setProperty("guests", "" + result.guests());
        event.setProperty("portions", "" + result.portions());
        event.setProperty("cost", money(result.total()));
        return event;
    }

    private void calculate() throws Exception {
        compute();
        tabs.setSelectedIndex(2);
    }

    private void save() throws Exception {
        Properties event = compute();
        event.setProperty("id", UUID.randomUUID().toString());
        historyPanel.saveEvent(event);
        tabs.setSelectedIndex(3);
    }
}
