package kz.attractor.java.models;

public class TariffRule {
    private final int startHour;
    private final int endHour;
    private final int centsPerFiveMinutes;

    public TariffRule(int startHour, int endHour, int centsPerFiveMinutes) {
        if (startHour < 0 || startHour > 23) {
            throw new IllegalArgumentException("Нельзя начать оплату");
        }
        if (endHour < 0 || endHour > 24) {
            throw new IllegalArgumentException("Нельзя закончить оплату");
        }
        if (centsPerFiveMinutes < 0) {
            throw new IllegalArgumentException("Стоимость не может быть отрицательной");
        }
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

