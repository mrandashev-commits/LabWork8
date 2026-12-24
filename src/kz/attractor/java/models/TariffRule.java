package kz.attractor.java.models;

public class TariffRule {
    private final int startHour;
    private final int endHour;
    private final int centsPerFiveMinutes;

    public TariffRule(int startHour, int endHour, int centsPerFiveMinutes) {
        this.startHour = startHour;
        this.endHour = endHour;
        this.centsPerFiveMinutes = centsPerFiveMinutes;
    }

    public int getStartHour() {
        return startHour;
    }

    public int getEndHour() {
        return endHour;
    }

    public int getCentsPerFiveMinutes() {
        return centsPerFiveMinutes;
    }
}

