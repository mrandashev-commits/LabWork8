package kz.attractor.java.services;

import kz.attractor.java.models.TariffRule;

import java.util.ArrayList;
import java.util.List;

public class TariffCalculator {
    public void resetToDefaultRules() {
    }

    public void setCustomRules(List<TariffRule> customRules) {
    }

    public List<TariffRule> getRules() {
        return new ArrayList<>();
    }

    public int calculateStepCostCents(int simulationMinute) {
        return 10;
    }
}

