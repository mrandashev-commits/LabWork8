package kz.attractor.java.models;

public class ParkingLogEntry {
    private static final int FREE_DURATION_LIMIT_MINUTES = 30;
    private static final int MINUTES_IN_DAY = 1440;
    private static final int MINUTES_IN_HOUR = 60;

    private final String plateNumber;
    private final int entryMinute;
    private final int exitMinute;
    private final int durationMinutes;
    private final int costCents;
    private final boolean receiptIssued;

    public ParkingLogEntry(String plateNumber, int entryMinute, int exitMinute, int costCents) {
        this.plateNumber = plateNumber;
        this.entryMinute = entryMinute;
        this.exitMinute = exitMinute;
        this.durationMinutes = exitMinute - entryMinute;
        this.receiptIssued = this.durationMinutes > FREE_DURATION_LIMIT_MINUTES;
        this.costCents = this.receiptIssued ? costCents : 0;
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    public int getEntryMinute() {
        return entryMinute;
    }

    public int getExitMinute() {
        return exitMinute;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public int getCostCents() {
        return costCents;
    }

    public boolean isReceiptIssued() {
        return receiptIssued;
    }

    public int getEntryDay() {
        return (entryMinute / MINUTES_IN_DAY) + 1;
    }

    public int getExitDay() {
        return (exitMinute / MINUTES_IN_DAY) + 1;
    }

    public static String formatSimulationTime(int totalMinutes) {
        int day = (totalMinutes / MINUTES_IN_DAY) + 1;
        int remainder = totalMinutes % MINUTES_IN_DAY;
        int hour = remainder / MINUTES_IN_HOUR;
        int minute = remainder % MINUTES_IN_HOUR;
        return String.format("день %02d, %02d:%02d", day, hour, minute);
    }

    @Override
    public String toString() {
        String receiptStatus = receiptIssued
                ? String.format("чек: %.2f$", costCents / 100.0)
                : "бесплатно (<= 30 мин)";
        return String.format("[%s] въезд: %s | выезд: %s | длительность: %d мин | %s",
                plateNumber,
                formatSimulationTime(entryMinute),
                formatSimulationTime(exitMinute),
                durationMinutes,
                receiptStatus);
    }
}

