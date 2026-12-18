package main;

import ui.Planner;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(
                () -> {
                    JFrame window = new JFrame("Muthobhat | Event food planner");
                    window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                    window.setContentPane(new Planner());
                    window.setSize(1060, 720);
                    window.setLocationRelativeTo(null);
                    window.setVisible(true);
                });
    }
}
