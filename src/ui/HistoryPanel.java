package ui;

import service.*;

import java.awt.*;
import java.util.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

@SuppressWarnings("serial")
class HistoryPanel extends PlannerPanel {
    private final DefaultTableModel history =
            readOnly(
                    "Date",
                    "Event",
                    "Type",
                    "Expected",
                    "Portions",
                    "BDT",
                    "Actual guests",
                    "Cooked",
                    "Left",
                    "Left %");
    private final JTable records = table(history);
    private final EventStore store = new EventStore();
    private java.util.List<Properties> events = new ArrayList<>();

    HistoryPanel() {
        records.getColumnModel().getColumn(1).setPreferredWidth(165);
        add(
                page(
                        new JLabel(
                                "Select one event to review or record results. Ctrl-click two rows"
                                    + " to compare. Cooked and left are full-meal equivalents."),
                        new JScrollPane(records),
                        actions(
                                button("Review", this::review),
                                button("Record results", this::outcome),
                                button("Compare two", this::compare),
                                button("Delete", this::delete))));
        try {
            reload();
        } catch (Exception error) {
            message(error.getMessage());
        }
    }

    void saveEvent(Properties event) throws java.io.IOException {
        store.save(event);
        reload();
    }

    private void reload() throws java.io.IOException {
        events = store.load();
        history.setRowCount(0);
        for (Properties event : events) {
            history.addRow(
                    new Object[] {
                        event.getProperty("date"),
                        event.getProperty("name"),
                        event.getProperty("type"),
                        event.getProperty("guests"),
                        event.getProperty("portions"),
                        event.getProperty("cost"),
                        event.getProperty("actual", "-"),
                        event.getProperty("cooked", "-"),
                        event.getProperty("left", "-"),
                        rate(event)
                    });
        }
    }

    private String rate(Properties event) {
        if (!event.containsKey("left")) return "Pending";
        return money(
                        100.0
                                * Integer.parseInt(event.getProperty("left"))
                                / Integer.parseInt(event.getProperty("cooked")))
                + "%";
    }

    private Properties selected() throws Exception {
        if (records.getSelectedRowCount() != 1) throw new Exception("Select one saved event.");
        return events.get(records.getSelectedRow());
    }

    private void review() throws Exception {
        JTextArea report = new JTextArea(selected().getProperty("report"), 18, 55);
        report.setEditable(false);
        report.setCaretPosition(0);
        message(new JScrollPane(report));
    }

    private void outcome() throws Exception {
        Properties event = selected();
        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        String[] keys = {"actual", "cooked", "left"};
        String[] labels = {"Actual guests", "Cooked portions", "Leftover portions"};
        JSpinner[] values = new JSpinner[3];
        for (int i = 0; i < 3; i++) {
            values[i] =
                    spin(
                            Integer.parseInt(
                                    event.getProperty(
                                            keys[i], i == 1 ? event.getProperty("portions") : "0")),
                            i == 1 ? 1 : 0,
                            1000000);
            form.add(new JLabel(labels[i]));
            form.add(values[i]);
        }
        if (!confirm(form)) return;
        Properties updated = (Properties) event.clone();
        for (int i = 0; i < 3; i++) {
            values[i].commitEdit();
            updated.setProperty(keys[i], values[i].getValue().toString());
        }
        if ((int) values[2].getValue() > (int) values[1].getValue())
            throw new Exception("Leftovers exceed cooked portions.");
        store.save(updated);
        reload();
    }

    private void compare() throws Exception {
        int[] rows = records.getSelectedRows();
        if (rows.length != 2)
            throw new Exception("Select two events using Ctrl-click or Command-click.");
        StringBuilder text = new StringBuilder();
        for (int row : rows) {
            Properties event = events.get(row);
            text.append(
                    event.getProperty("name")
                            + "  ("
                            + event.getProperty("date")
                            + ")\nExpected "
                            + event.getProperty("guests")
                            + "  /  Actual "
                            + event.getProperty("actual", "pending")
                            + "  /  Estimated BDT "
                            + event.getProperty("cost")
                            + "\nLeftovers: "
                            + event.getProperty("left", "-")
                            + " of "
                            + event.getProperty("cooked", "-")
                            + " portions  ("
                            + rate(event)
                            + ")\n\n");
        }
        message(text.toString());
    }

    private void delete() throws Exception {
        Properties event = selected();
        if (confirm("Delete " + event.getProperty("name") + " permanently?")) {
            store.delete(event);
            reload();
        }
    }

    private boolean confirm(Object body) {
        return JOptionPane.showConfirmDialog(this, body, "Muthobhat", JOptionPane.OK_CANCEL_OPTION)
                == JOptionPane.OK_OPTION;
    }
}
