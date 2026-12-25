package kz.attractor.java.services;

import kz.attractor.java.models.TariffRule;

import java.util.ArrayList;
import java.util.List;
import java.util.prefs.PreferenceChangeListener;

public class TariffCalculator {

    private final List<TariffRule> rules;

    public TariffCalculator(List<TariffRule> rules) {
        this.rules = new ArrayList<>(rules);
    }

    public TariffCalculator() {
        this.rules = new ArrayList<>();
        resetToDefaultRules();
    }

    public void resetToDefaultRules() {
        rules.clear();
        rules.add(new TariffRule(9,21,10));
        rules.add(new TariffRule(0,9,0));
        rules.add(new TariffRule(21,24,0));
    }

    public void setCustomRules(List<TariffRule> customRules) {
        rules.clear();
        rules.addAll(customRules);
    }

    public List<TariffRule> getRules() {
        return new ArrayList<>(rules);
    }

    public int calculateStepCostCents(int simulationMinute) {
        return 10;
    }
}

