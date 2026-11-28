/*
 * ============================================================================
 *  Water Usage Tracker  |  SDG 6: Clean Water and Sanitation
 *  File: ApplianceFixture.java  (package-private subclass of WaterFixture)
 * ============================================================================
 *
 *  WHAT IT DOES
 *    Models a water-using household appliance (such as a washing machine).
 *    Water used = litres per cycle x number of cycles.
 *
 *  HOW IT WORKS
 *    - Inheritance: extends WaterFixture to inherit name, location, and
 *      waterConsumed along with their validated getters/setters.
 *    - Encapsulation: litresPerCycle and numberOfCycles are private and updated
 *      only through setters using WaterFixture's validation helpers.
 *    - Polymorphism: overrides calculateWaterUsage() and toString() so calls
 *      through a WaterFixture reference execute ApplianceFixture logic at runtime.
 *    - Consistency: syncWaterConsumed() keeps the inherited waterConsumed
 *      field aligned whenever litresPerCycle or numberOfCycles changes.
 *
 *  EXPECTED RESULTS
 *    new ApplianceFixture("Washing Machine", "Laundry", 50.0, 2).calculateWaterUsage() -> 100.0
 *    then setNumberOfCycles(3): calculateWaterUsage() and getWaterConsumed()         -> 150.0
 *    blank name/location, or cycle count / litres per cycle <= 0                    -> IllegalArgumentException
 *
 *  KEY CONSIDERATIONS / POTENTIAL ISSUES
 *    - litresPerCycle is in LITRES and numberOfCycles is an int (> 0).
 *    - Zero or negative cycle counts are rejected because a recorded appliance run
 *      must have at least 1 cycle; use setWaterConsumed(0) to record zero usage.
 *    - Calling setWaterConsumed() directly overrides the calculated total until
 *      setLitresPerCycle() or setNumberOfCycles() is called next.
 */

import java.util.Locale;

class ApplianceFixture extends WaterFixture {

    /* ---------- Fields (private = encapsulation) ---------- */
    private double litresPerCycle; // litres per cycle (> 0)
    private int numberOfCycles;   // number of cycles (> 0)

    /* ---------- Constructors ---------- */

    /**
     * Creates an appliance fixture with DEFAULT_LOCATION.
     *
     * @param name           fixture name (not null, not blank)
     * @param litresPerCycle litres used per cycle (greater than 0)
     * @param numberOfCycles number of cycles (greater than 0)
     * @throws IllegalArgumentException if any value is invalid
     */
    public ApplianceFixture(String name, double litresPerCycle, int numberOfCycles) {
        this(name, DEFAULT_LOCATION, litresPerCycle, numberOfCycles);
    }

    /**
     * Creates an appliance fixture with a specified location.
     *
     * @param name           fixture name (not null, not blank)
     * @param location       place in the house (not null, not blank)
     * @param litresPerCycle litres used per cycle (greater than 0)
     * @param numberOfCycles number of cycles (greater than 0)
     * @throws IllegalArgumentException if any value is invalid
     */
    public ApplianceFixture(String name, String location, double litresPerCycle, int numberOfCycles) {
        super(name, location);
        setLitresPerCycle(litresPerCycle);
        setNumberOfCycles(numberOfCycles);
    }

    /* ---------- Getters ---------- */

    /** @return litres consumed per cycle */
    public double getLitresPerCycle() {
        return litresPerCycle;
    }

    /** @return number of cycles */
    public int getNumberOfCycles() {
        return numberOfCycles;
    }

    /* ---------- Setters (validate, store, then re-sync) ---------- */

    /**
     * @param litresPerCycle litres per cycle (greater than 0)
     * @throws IllegalArgumentException if zero, negative, or NaN
     */
    public void setLitresPerCycle(double litresPerCycle) {
        this.litresPerCycle = requirePositive(litresPerCycle, "Litres per cycle");
        syncWaterConsumed();
    }

    /**
     * @param numberOfCycles number of cycles (greater than 0)
     * @throws IllegalArgumentException if zero or negative
     */
    public void setNumberOfCycles(int numberOfCycles) {
        this.numberOfCycles = (int) requirePositive(numberOfCycles, "Number of cycles");
        syncWaterConsumed();
    }

    /* ---------- Polymorphic behaviour (overrides) ---------- */

    /**
     * OVERRIDES WaterFixture.calculateWaterUsage().
     *
     * @return litres per cycle x number of cycles, in litres
     */
    @Override
    public double calculateWaterUsage() {
        return litresPerCycle * numberOfCycles;
    }

    /** Shows the appliance calculation summary, e.g. "50.0 L/cycle x 2 cycles = 100.0 L". */
    @Override
    public String toString() {
        return String.format(Locale.ROOT, "%s (%s): %.1f L/cycle x %d cycles = %.1f L",
                getName(), getLocation(), litresPerCycle, numberOfCycles, calculateWaterUsage());
    }

    /* ---------- Internal helper ---------- */

    /** Keeps inherited waterConsumed synchronized with calculated usage. */
    private void syncWaterConsumed() {
        setWaterConsumed(calculateWaterUsage());
    }
}