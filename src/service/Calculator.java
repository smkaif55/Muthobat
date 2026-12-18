package service;

import static model.Menu.*;

import model.GuestPlan;

import java.util.*;

public final class Calculator {
    public record Line(String item, double quantity, double price, double cost) {}

    public record Estimate(int guests, int portions, List<Line> shopping, double total) {}

    public static Estimate estimate(GuestPlan plan, boolean[] selected, double[][] recipe) {
        int guests = plan.expectedGuests();
        int portions = plan.portions();
        List<Line> lines = new ArrayList<>();
        double total = 0;
        boolean any = false;
        for (int j = 0; j < selected.length; j++) {
            if (!selected[j]) continue;
            any = true;
            boolean populated = false;
            for (double[] row : recipe) populated |= row[j + 1] > 0;
            if (!populated) throw new IllegalArgumentException("Add ingredients for " + DISHES[j]);
        }
        if (!any) throw new IllegalArgumentException("Select at least one dish.");
        for (int i = 0; i < ITEMS.length; i++) {
            // Add shared ingredients before rounding the shopping quantity.
            double perHundred = 0;
            for (int j = 0; j < selected.length; j++)
                if (selected[j]) perHundred += recipe[i][j + 1];
            if (perHundred == 0) continue;
            double unit = ITEMS[i].contains("pieces") ? 1 : 1000;
            double qty = Math.ceil(perHundred * portions * unit / 100 - 1e-9) / unit;
            double cost = Math.round(qty * recipe[i][0] * 100) / 100.0;
            lines.add(new Line(ITEMS[i], qty, recipe[i][0], cost));
            total += cost;
        }
        return new Estimate(guests, portions, lines, total);
    }
}
