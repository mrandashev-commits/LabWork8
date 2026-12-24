package kz.attractor.java.services;

import kz.attractor.java.models.Car;
import kz.attractor.java.models.CarState;
import kz.attractor.java.models.ParkingLogEntry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public class ParkingSimulator {
    public static final int DAYS_COUNT = 30;
    public static final int STEP_MINUTES = 5;
    public static final int MINUTES_IN_DAY = 1440;
    public static final int TOTAL_MINUTES = DAYS_COUNT * MINUTES_IN_DAY;
    public static final int DEFAULT_CARS_COUNT = 200;
    public static final int DEFAULT_PARKING_CAPACITY = 20;

    private final int carsCount;
    private final int parkingCapacity;
    private final TariffCalculator tariffCalculator;
    private final Random random;

    private final List<Car> cars;
    private final List<ParkingLogEntry> completedLogs;
    private final List<ParkingLogEntry> receipts;
    private final int[] occupiedSlotsPerStep;
    private final Map<String, Integer> activeCarCostsCents;

    public ParkingSimulator(TariffCalculator tariffCalculator) {
        this(DEFAULT_CARS_COUNT, DEFAULT_PARKING_CAPACITY, tariffCalculator);
    }

    public ParkingSimulator(int carsCount, int parkingCapacity, TariffCalculator tariffCalculator) {
        this.carsCount = carsCount;
        this.parkingCapacity = parkingCapacity;
        this.tariffCalculator = tariffCalculator;
        this.random = new Random();
        this.cars = new ArrayList<>();
        this.completedLogs = new ArrayList<>();
        this.receipts = new ArrayList<>();
        this.occupiedSlotsPerStep = new int[TOTAL_MINUTES / STEP_MINUTES];
        this.activeCarCostsCents = new HashMap<>();
    }

    public void runSimulation() {
        resetState();
        generateCars();

        int occupiedCount = 0;
        int stepIndex = 0;

        for (int minute = 0; minute < TOTAL_MINUTES; minute += STEP_MINUTES) {
            for (Car car : cars) {
                if (car.getState() == CarState.ON_PARKING) {
                    if (car.wantsToChangeState(random)) {
                        int entryMinute = car.getCurrentEntryMinute();
                        int accumulatedCost = activeCarCostsCents.getOrDefault(car.getPlateNumber(), 0);
                        ParkingLogEntry entry = new ParkingLogEntry(
                                car.getPlateNumber(),
                                entryMinute,
                                minute,
                                accumulatedCost
                        );
                        completedLogs.add(entry);
                        if (entry.isReceiptIssued()) {
                            receipts.add(entry);
                        }
                        activeCarCostsCents.remove(car.getPlateNumber());
                        car.leaveParking();
                        occupiedCount--;
                    } else {
                        int stepCost = tariffCalculator.calculateStepCostCents(minute);
                        int updatedCost = activeCarCostsCents.getOrDefault(car.getPlateNumber(), 0) + stepCost;
                        activeCarCostsCents.put(car.getPlateNumber(), updatedCost);
                    }
                } else {
                    if (occupiedCount < parkingCapacity && car.wantsToChangeState(random)) {
                        car.enterParking(minute);
                        int stepCost = tariffCalculator.calculateStepCostCents(minute);
                        activeCarCostsCents.put(car.getPlateNumber(), stepCost);
                        occupiedCount++;
                    }
                }
            }
            occupiedSlotsPerStep[stepIndex] = occupiedCount;
            stepIndex++;
        }

        closeRemainingParkedCars();
    }

    private void closeRemainingParkedCars() {
        for (Car car : cars) {
            if (car.getState() == CarState.ON_PARKING) {
                int entryMinute = car.getCurrentEntryMinute();
                int accumulatedCost = activeCarCostsCents.getOrDefault(car.getPlateNumber(), 0);
                ParkingLogEntry entry = new ParkingLogEntry(
                        car.getPlateNumber(),
                        entryMinute,
                        TOTAL_MINUTES,
                        accumulatedCost
                );
                completedLogs.add(entry);
                if (entry.isReceiptIssued()) {
                    receipts.add(entry);
                }
                activeCarCostsCents.remove(car.getPlateNumber());
                car.leaveParking();
            }
        }
    }

    private void resetState() {
        cars.clear();
        completedLogs.clear();
        receipts.clear();
        activeCarCostsCents.clear();
    }

    private void generateCars() {
        Set<String> usedPlates = new HashSet<>();
        while (usedPlates.size() < carsCount) {
            int digits = random.nextInt(900) + 100;
            char letter1 = (char) ('A' + random.nextInt(26));
            char letter2 = (char) ('A' + random.nextInt(26));
            char letter3 = (char) ('A' + random.nextInt(26));
            String plate = String.format("01KG %d %c%c%c", digits, letter1, letter2, letter3);
            if (usedPlates.add(plate)) {
                cars.add(new Car(plate));
            }
        }
    }

    public List<ParkingLogEntry> getCompletedLogs() {
        return new ArrayList<>(completedLogs);
    }

    public List<ParkingLogEntry> getReceipts() {
        return new ArrayList<>(receipts);
    }

    public int[] getOccupiedSlotsPerStep() {
        return occupiedSlotsPerStep;
    }

    public int getParkingCapacity() {
        return parkingCapacity;
    }
}

