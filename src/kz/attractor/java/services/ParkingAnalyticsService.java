package kz.attractor.java.services;

import kz.attractor.java.models.ParkingLogEntry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ParkingAnalyticsService {
    private static final int DAYS_COUNT = 30;
    private static final int MINUTES_IN_DAY = 1440;
    private static final int MINUTES_IN_HOUR = 60;
    private static final int STEPS_PER_DAY = MINUTES_IN_DAY / ParkingSimulator.STEP_MINUTES;
    private static final int SHORT_STAY_LIMIT_MINUTES = 30;

    private final List<ParkingLogEntry> logs;
    private final int[] occupiedSlotsPerStep;
    private final int parkingCapacity;

    private final Map<Integer, Integer> dailyEarningsCents;
    private final Map<String, Integer> totalDurationByCar;
    private final Map<Integer, Integer> shortStaysPerDay;
    private final Map<String, Set<Integer>> daysByCar;

    public ParkingAnalyticsService(ParkingSimulator simulator) {
        this.logs = simulator.getCompletedLogs();
        this.occupiedSlotsPerStep = simulator.getOccupiedSlotsPerStep();
        this.parkingCapacity = simulator.getParkingCapacity();

        this.dailyEarningsCents = new HashMap<>();
        this.totalDurationByCar = new HashMap<>();
        this.shortStaysPerDay = new HashMap<>();
        this.daysByCar = new HashMap<>();

        buildIndexes();
    }

    private void buildIndexes() {
        for (int day = 1; day <= DAYS_COUNT; day++) {
            dailyEarningsCents.put(day, 0);
            shortStaysPerDay.put(day, 0);
        }

        for (ParkingLogEntry entry : logs) {
            int exitDay = entry.getExitDay();
            if (exitDay <= DAYS_COUNT) {
                int currentDaySum = dailyEarningsCents.getOrDefault(exitDay, 0);
                dailyEarningsCents.put(exitDay, currentDaySum + entry.getCostCents());
            }

            String plate = entry.getPlateNumber();
            int currentDuration = totalDurationByCar.getOrDefault(plate, 0);
            totalDurationByCar.put(plate, currentDuration + entry.getDurationMinutes());

            if (entry.getDurationMinutes() < SHORT_STAY_LIMIT_MINUTES && exitDay <= DAYS_COUNT) {
                int currentShortCount = shortStaysPerDay.getOrDefault(exitDay, 0);
                shortStaysPerDay.put(exitDay, currentShortCount + 1);
            }

            daysByCar.putIfAbsent(plate, new HashSet<>());
            Set<Integer> visitedDays = daysByCar.get(plate);
            int entryDay = entry.getEntryDay();
            int lastDay = Math.min(exitDay, DAYS_COUNT);
            for (int day = entryDay; day <= lastDay; day++) {
                visitedDays.add(day);
            }
        }
    }

    public double getEarningsForDayDollars(int day) {
        return dailyEarningsCents.getOrDefault(day, 0) / 100.0;
    }

    public double[] getMinAvgMaxEarningsDollars() {
        int minCents = Integer.MAX_VALUE;
        int maxCents = Integer.MIN_VALUE;
        int totalCents = 0;

        for (int day = 1; day <= DAYS_COUNT; day++) {
            int dayCents = dailyEarningsCents.getOrDefault(day, 0);
            if (dayCents < minCents) {
                minCents = dayCents;
            }
            if (dayCents > maxCents) {
                maxCents = dayCents;
            }
            totalCents += dayCents;
        }

        double minDollars = minCents / 100.0;
        double avgDollars = (totalCents / (double) DAYS_COUNT) / 100.0;
        double maxDollars = maxCents / 100.0;
        return new double[]{minDollars, avgDollars, maxDollars};
    }

    public List<Map.Entry<String, Integer>> getTop10LongestParkedCars() {
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(totalDurationByCar.entrySet());
        entries.sort((e1, e2) -> e2.getValue().compareTo(e1.getValue()));

        int limit = Math.min(10, entries.size());
        List<Map.Entry<String, Integer>> top10 = new ArrayList<>();
        for (int i = 0; i < limit; i++) {
            top10.add(entries.get(i));
        }
        return top10;
    }

    public int getShortStaysCountForDay(int day) {
        return shortStaysPerDay.getOrDefault(day, 0);
    }

    public double getAverageOccupancyPercentForDay(int day) {
        double avgOccupied = getAverageOccupiedSlotsForDay(day);
        return (avgOccupied / parkingCapacity) * 100.0;
    }

    public double getAverageOccupiedSlotsForDay(int day) {
        int startStep = (day - 1) * STEPS_PER_DAY;
        int endStep = Math.min(startStep + STEPS_PER_DAY, occupiedSlotsPerStep.length);
        int occupiedSum = 0;
        int count = 0;

        for (int i = startStep; i < endStep; i++) {
            occupiedSum += occupiedSlotsPerStep[i];
            count++;
        }

        if (count == 0) {
            return 0;
        }
        return occupiedSum / (double) count;
    }

    public List<String> getCarsByDayAndHour(int day, int hour) {
        int hourStartMinute = (day - 1) * MINUTES_IN_DAY + hour * MINUTES_IN_HOUR;
        int hourEndMinute = hourStartMinute + MINUTES_IN_HOUR;

        Set<String> plates = new HashSet<>();
        for (ParkingLogEntry entry : logs) {
            if (entry.getEntryMinute() < hourEndMinute && entry.getExitMinute() > hourStartMinute) {
                plates.add(entry.getPlateNumber());
            }
        }

        List<String> sortedPlates = new ArrayList<>(plates);
        sortedPlates.sort(String::compareTo);
        return sortedPlates;
    }

    public List<Integer> getDaysByCarPlate(String plateNumber) {
        Set<Integer> days = daysByCar.get(plateNumber.strip().toUpperCase());
        if (days == null) {
            return new ArrayList<>();
        }
        List<Integer> sortedDays = new ArrayList<>(days);
        sortedDays.sort(Integer::compareTo);
        return sortedDays;
    }

    public double[] getDailyOccupiedSlotsSeries() {
        double[] series = new double[DAYS_COUNT];
        for (int day = 1; day <= DAYS_COUNT; day++) {
            series[day - 1] = getAverageOccupiedSlotsForDay(day);
        }
        return series;
    }

    public double[] getDailyEarningsSeriesDollars() {
        double[] series = new double[DAYS_COUNT];
        for (int day = 1; day <= DAYS_COUNT; day++) {
            series[day - 1] = getEarningsForDayDollars(day);
        }
        return series;
    }

    public double[] getDailyShortStaysSeries() {
        double[] series = new double[DAYS_COUNT];
        for (int day = 1; day <= DAYS_COUNT; day++) {
            series[day - 1] = getShortStaysCountForDay(day);
        }
        return series;
    }

    public List<String> getSamplePlates(int count) {
        List<String> allPlates = new ArrayList<>(daysByCar.keySet());
        allPlates.sort(String::compareTo);
        int limit = Math.min(count, allPlates.size());
        List<String> sample = new ArrayList<>();
        for (int i = 0; i < limit; i++) {
            sample.add(allPlates.get(i));
        }
        return sample;
    }
}


