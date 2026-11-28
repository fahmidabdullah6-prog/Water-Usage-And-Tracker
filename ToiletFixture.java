/*
 * ============================================================================
 *  Water Usage Tracker  |  SDG 6: Clean Water and Sanitation
 *  File: ToiletFixture.java  (package-private subclass of WaterFixture)
 * ============================================================================
 *
 *  WHAT IT DOES
 *    Models a toilet fixture. Water used = litres per flush x number of flushes.
 *
 *  HOW IT WORKS
 *    - Inheritance: extends WaterFixture to reuse name, location, and
 *      waterConsumed along with their validated getters/setters.
 *    - Encapsulation: litresPerFlush and numberOfFlushes are private and updated
 *      only through setters that validate via WaterFixture helpers.
 *    - Polymorphism: overrides calculateWaterUsage() and toString() so calls
 *      through a WaterFixture reference execute ToiletFixture logic at runtime.
 *    - Consistency: syncWaterConsumed() updates the inherited waterConsumed
 *      field whenever litresPerFlush or numberOfFlushes changes.
 *
 *  EXPECTED RESULTS
 *    new ToiletFixture("Guest Toilet", "Ground Floor", 6.0, 5).calculateWaterUsage() -> 30.0
 *    then setNumberOfFlushes(4): calculateWaterUsage() and getWaterConsumed()      -> 24.0
 *    blank name/location, or flush count / litres per flush <= 0                  -> IllegalArgumentException
 *
 *  KEY CONSIDERATIONS / POTENTIAL ISSUES
 *    - litresPerFlush is in LITRES and numberOfFlushes is an int (> 0).
 *    - Zero or negative flush counts are rejected because a valid flush event
 *      must have at least 1 flush; use setWaterConsumed(0) to record zero usage.
 *    - Calling setWaterConsumed() directly overrides the calculated total until
 *      setLitresPerFlush() or setNumberOfFlushes() is called next.
 */

import java.util.Locale;

class ToiletFixture extends WaterFixture {

    /* ---------- Fields (private = encapsulation) ---------- */
    private double litresPerFlush; // litres per flush (> 0)
    private int numberOfFlushes;   // number of flushes (> 0)

    /* ---------- Constructors ---------- */

    /**
     * Creates a toilet fixture with DEFAULT_LOCATION.
     *
     * @param name            fixture name (not null, not blank)
     * @param litresPerFlush  litres used per flush (greater than 0)
     * @param numberOfFlushes number of flushes (greater than 0)
     * @throws IllegalArgumentException if any value is invalid
     */
    public ToiletFixture(String name, double litresPerFlush, int numberOfFlushes) {
        this(name, DEFAULT_LOCATION, litresPerFlush, numberOfFlushes);
    }

    /**
     * Creates a toilet fixture with a specified location.
     *
     * @param name            fixture name (not null, not blank)
     * @param location        place in the house (not null, not blank)
     * @param litresPerFlush  litres used per flush (greater than 0)
     * @param numberOfFlushes number of flushes (greater than 0)
     * @throws IllegalArgumentException if any value is invalid
     */
    public ToiletFixture(String name, String location, double litresPerFlush, int numberOfFlushes) {
        super(name, location);
        setLitresPerFlush(litresPerFlush);
        setNumberOfFlushes(numberOfFlushes);
    }

    /* ---------- Getters ---------- */

    /** @return litres consumed per flush */
    public double getLitresPerFlush() {
        return litresPerFlush;
    }

    /** @return number of flushes */
    public int getNumberOfFlushes() {
        return numberOfFlushes;
    }

    /* ---------- Setters (validate, store, then re-sync) ---------- */

    /**
     * @param litresPerFlush litres per flush (greater than 0)
     * @throws IllegalArgumentException if zero, negative, or NaN
     */
    public void setLitresPerFlush(double litresPerFlush) {
        this.litresPerFlush = requirePositive(litresPerFlush, "Litres per flush");
        syncWaterConsumed();
    }

    /**
     * @param numberOfFlushes number of flushes (greater than 0)
     * @throws IllegalArgumentException if zero or negative
     */
    public void setNumberOfFlushes(int numberOfFlushes) {
        this.numberOfFlushes = (int) requirePositive(numberOfFlushes, "Number of flushes");
        syncWaterConsumed();
    }

    /* ---------- Polymorphic behaviour (overrides) ---------- */

    /**
     * OVERRIDES WaterFixture.calculateWaterUsage().
     *
     * @return litres per flush x number of flushes, in litres
     */
    @Override
    public double calculateWaterUsage() {
        return litresPerFlush * numberOfFlushes;
    }

    /** Shows the toilet calculation summary, e.g. "6.0 L/flush x 5 flushes = 30.0 L". */
    @Override
    public String toString() {
        return String.format(Locale.ROOT, "%s (%s): %.1f L/flush x %d flushes = %.1f L",
                getName(), getLocation(), litresPerFlush, numberOfFlushes, calculateWaterUsage());
    }

    /* ---------- Internal helper ---------- */

    /** Keeps inherited waterConsumed synchronized with calculated usage. */
    private void syncWaterConsumed() {
        setWaterConsumed(calculateWaterUsage());
    }
}