package model;

public class Menu {
    public static final String[] DISHES = {
        "Kacchi", "Chicken roast", "Borhani", "Firni", "Khichuri", "Salad"
    };
    public static final String[] ITEMS = {
        "Rice (kg)",
        "Mutton (kg)",
        "Potato (kg)",
        "Onion (kg)",
        "Oil (L)",
        "Yogurt (kg)",
        "Spice mix (kg)",
        "Chicken (pieces)",
        "Milk (L)",
        "Sugar (kg)",
        "Mint (kg)",
        "Lentils (kg)",
        "Cucumber (kg)",
        "Tomato (kg)"
    };

    // Illustrative BDT prices and ingredient quantities per 100 adult portions.
    public static final double[][] DEFAULTS = {
        {110, 15, 0, 0, 2, 12, 0}, {1100, 22, 0, 0, 0, 0, 0}, {45, 9, 0, 0, 0, 4, 0},
        {85, 4, 5, 0, 0, 3, 2}, {180, 3, 4, 0, 0, 2, 0}, {200, 4, 3, 15, 0, 0, 0},
        {900, 1, 1, .25, 0, .6, 0}, {65, 0, 100, 0, 0, 0, 0}, {100, 0, 0, 0, 16, 0, 0},
        {135, 0, .3, .6, 3, 0, 0}, {300, 0, 0, .25, 0, 0, 0}, {145, 0, 0, 0, 0, 5, 0},
        {60, 0, 0, 0, 0, 0, 6}, {95, 0, 0, 0, 0, 0, 4}
    };
}
