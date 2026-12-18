package model;

// All percentages are entered as whole numbers. For example, 60 means 60%.
public record GuestPlan(
        int adults, int children, int attendance, int childPercent, int extraPercent) {
    public GuestPlan {
        if (adults < 0 || children < 0 || adults + children == 0)
            throw new IllegalArgumentException("Enter at least one guest.");
        if (attendance < 1
                || attendance > 100
                || childPercent < 1
                || childPercent > 100
                || extraPercent < 0
                || extraPercent > 100)
            throw new IllegalArgumentException(
                    "Check the attendance, child portion and extra food percentages.");
    }

    public int expectedGuests() {
        return (int) Math.ceil((adults + children) * attendance / 100.0);
    }

    public int portions() {
        // Count children as smaller portions, then allow for attendance and extra food.
        long hundredths = adults * 100L + children * childPercent;
        long scaled = hundredths * attendance * (100 + extraPercent);
        // Each of the three percentages contributes a factor of 100.
        return (int) Math.ceil(scaled / 1_000_000.0);
    }
}
