/*
 * Water Usage Tracker (SDG 6: Clean Water and Sanitation)
 * File: ToiletFixture.java - Role 2
 *
 * What it does: A toilet. Inherits name and location from WaterFixture and
 *   overrides calculateWaterUsage() with: litres per flush x number of flushes.
 * Expected output: new ToiletFixture("Toilet", 6.0, 270).calculateWaterUsage()
 *   returns 1620.0 L. Zero or negative flushes are rejected.
 * Notes: waterConsumed is updated whenever litres per flush or flushes change.
 */

import java.util.Locale;

public class ToiletFixture extends WaterFixture {

    private double litresPerFlush;
    private int numberOfFlushes;

    /** Toilet with no location given. */
    public ToiletFixture(String name, double litresPerFlush, int numberOfFlushes) {
        this(name, DEFAULT_LOCATION, litresPerFlush, numberOfFlushes);
    }

    public ToiletFixture(String name, String location, double litresPerFlush, int numberOfFlushes) {
        super(name, location);
        setLitresPerFlush(litresPerFlush);
        setNumberOfFlushes(numberOfFlushes);
    }

    // ---------- Getters ----------

    public double getLitresPerFlush() {
        return litresPerFlush;
    }

    public int getNumberOfFlushes() {
        return numberOfFlushes;
    }

    // ---------- Setters ----------

    /** Must be greater than zero. */
    public void setLitresPerFlush(double litresPerFlush) {
        this.litresPerFlush = requirePositive(litresPerFlush, "Litres per flush");
        syncWaterConsumed();
    }

    /** Must be greater than zero. */
    public void setNumberOfFlushes(int numberOfFlushes) {
        this.numberOfFlushes = (int) requirePositive(numberOfFlushes, "Number of flushes");
        syncWaterConsumed();
    }

    // ---------- Overridden methods ----------

    /** Litres per flush x flushes, e.g. 6.0 x 270 = 1620.0 L. */
    @Override
    public double calculateWaterUsage() {
        return litresPerFlush * numberOfFlushes;
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "%s (%s): %.1f L/flush x %d flushes = %.1f L",
                getName(), getLocation(), litresPerFlush, numberOfFlushes, calculateWaterUsage());
    }

    /** Keeps the inherited waterConsumed equal to the calculated usage. */
    private void syncWaterConsumed() {
        setWaterConsumed(calculateWaterUsage());
    }
}
