package kz.attractor.java.models;

import java.util.Objects;
import java.util.Random;

public class Car {
    private static final int TRANSITION_CHANCE_PERCENT = 3;

    private final String plateNumber;
    private CarState state;
    private int currentEntryMinute;

    public Car(String plateNumber) {
        this.plateNumber = plateNumber;
        this.state = CarState.IN_TRANSIT;
        this.currentEntryMinute = -1;
    }

    public boolean wantsToChangeState(Random random) {
        return random.nextInt(100) < TRANSITION_CHANCE_PERCENT;
    }

    public void enterParking(int minuteOfSimulation) {
        this.state = CarState.ON_PARKING;
        this.currentEntryMinute = minuteOfSimulation;
    }

    public void leaveParking() {
        this.state = CarState.IN_TRANSIT;
        this.currentEntryMinute = -1;
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    public CarState getState() {
        return state;
    }

    public int getCurrentEntryMinute() {
        return currentEntryMinute;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Car car = (Car) o;
        return Objects.equals(plateNumber, car.plateNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(plateNumber);
    }

    @Override
    public String toString() {
        return String.format("%s (%s)", plateNumber, state.getTitle());
    }
}

