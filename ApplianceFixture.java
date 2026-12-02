/*
 * Water Usage Tracker (SDG 6: Clean Water and Sanitation)
 * File: ApplianceFixture.java - Role 2
 *
 * What it does: A water-using appliance such as a washing machine. Inherits
 *   name and location from WaterFixture and overrides calculateWaterUsage()
 *   with: litres per cycle x number of cycles.
 * Expected output: new ApplianceFixture("Washing Machine", 80.0, 12)
 *   .calculateWaterUsage() returns 960.0 L. Zero or negative cycles are rejected.
 * Notes: waterConsumed is updated whenever litres per cycle or cycles change.
 */

import java.util.Locale;

public class ApplianceFixture extends WaterFixture {

    private double litresPerCycle;
    private int numberOfCycles;

    /** Appliance with no location given. */
    public ApplianceFixture(String name, double litresPerCycle, int numberOfCycles) {
        this(name, DEFAULT_LOCATION, litresPerCycle, numberOfCycles);
    }

    public ApplianceFixture(String name, String location, double litresPerCycle, int numberOfCycles) {
        super(name, location);
        setLitresPerCycle(litresPerCycle);
        setNumberOfCycles(numberOfCycles);
    }

    // ---------- Getters ----------

    public double getLitresPerCycle() {
        return litresPerCycle;
    }

    public int getNumberOfCycles() {
        return numberOfCycles;
    }

    // ---------- Setters ----------

    /** Must be greater than zero. */
    public void setLitresPerCycle(double litresPerCycle) {
        this.litresPerCycle = requirePositive(litresPerCycle, "Litres per cycle");
        syncWaterConsumed();
    }

    /** Must be greater than zero. */
    public void setNumberOfCycles(int numberOfCycles) {
        this.numberOfCycles = (int) requirePositive(numberOfCycles, "Number of cycles");
        syncWaterConsumed();
    }

    // ---------- Overridden methods ----------

    /** Litres per cycle x cycles, e.g. 80.0 x 12 = 960.0 L. */
    @Override
    public double calculateWaterUsage() {
        return litresPerCycle * numberOfCycles;
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "%s (%s): %.1f L/cycle x %d cycles = %.1f L",
                getName(), getLocation(), litresPerCycle, numberOfCycles, calculateWaterUsage());
    }

    /** Keeps the inherited waterConsumed equal to the calculated usage. */
    private void syncWaterConsumed() {
        setWaterConsumed(calculateWaterUsage());
    }
}
