package ui;

import java.awt.*;
import java.util.Locale;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

// Shared Swing controls used by the planning and history screens.
@SuppressWarnings("serial")
abstract class PlannerPanel extends JPanel {
    protected static final Color GREEN = new Color(13, 83, 70);

    PlannerPanel() {
        super(new BorderLayout(0, 12));
    }

    protected void message(Object body) {
        JOptionPane.showMessageDialog(this, body, "Muthobhat", JOptionPane.PLAIN_MESSAGE);
    }

    protected String money(double value) {
        return String.format(Locale.US, "%,.2f", value);
    }

    protected static JSpinner spin(int value, int min, int max) {
        return new JSpinner(new SpinnerNumberModel(value, min, max, 1));
    }

    protected static DefaultTableModel readOnly(String... names) {
        return new DefaultTableModel(names, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }

    protected static JTable table(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setRowHeight(27);
        t.getTableHeader().setReorderingAllowed(false);
        t.setSelectionBackground(new Color(186, 230, 212));
        t.setSelectionForeground(Color.BLACK);
        t.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        return t;
    }

    protected JPanel page(JComponent top, JComponent center, JComponent bottom) {
        JPanel panel = new JPanel(new BorderLayout(12, 14));
        panel.setBorder(BorderFactory.createEmptyBorder(14, 14, 10, 14));
        panel.add(top, BorderLayout.NORTH);
        panel.add(center);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    protected JPanel actions(JButton... buttons) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        for (JButton b : buttons) panel.add(b);
        return panel;
    }

    protected interface Action {
        void run() throws Exception;
    }

    protected JButton button(String label, Action action) {
        JButton b = new JButton(label);
        b.setBackground(GREEN);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(11, 18, 11, 18));
        b.addActionListener(
                e -> {
                    try {
                        action.run();
                    } catch (Exception ex) {
                        message(ex.getMessage());
                    }
                });
        return b;
    }
}
