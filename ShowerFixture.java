/*
 * Water Usage Tracker (SDG 6: Clean Water and Sanitation)
 * File: ShowerFixture.java - Role 1
 *
 * What it does: A shower. Inherits name and location from WaterFixture and
 *   overrides calculateWaterUsage() with: flow rate x minutes.
 * Expected output: new ShowerFixture("Shower", 9.5, 240).calculateWaterUsage()
 *   returns 2280.0 L. A flow rate or duration of zero or less is rejected.
 * Notes: Flow rate is in litres per minute; duration is the total minutes
 *   tracked for the period. waterConsumed is updated whenever either changes.
 */

import java.util.Locale;

public class ShowerFixture extends WaterFixture {

    private double flowRate; // litres per minute
    private double duration; // minutes

    /** Shower with no location given. */
    public ShowerFixture(String name, double flowRate, double duration) {
        this(name, DEFAULT_LOCATION, flowRate, duration);
    }

    public ShowerFixture(String name, String location, double flowRate, double duration) {
        super(name, location);
        setFlowRate(flowRate);
        setDuration(duration);
    }

    // ---------- Getters ----------

    public double getFlowRate() {
        return flowRate;
    }

    public double getDuration() {
        return duration;
    }

    // ---------- Setters ----------

    /** Must be greater than zero. */
    public void setFlowRate(double flowRate) {
        this.flowRate = requirePositive(flowRate, "Flow rate");
        syncWaterConsumed();
    }

    /** Must be greater than zero. */
    public void setDuration(double duration) {
        this.duration = requirePositive(duration, "Duration");
        syncWaterConsumed();
    }

    // ---------- Overridden methods ----------

    /** Flow rate x minutes, e.g. 9.5 x 240 = 2280.0 L. */
    @Override
    public double calculateWaterUsage() {
        return flowRate * duration;
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "%s (%s): %.1f L/min x %.1f min = %.1f L",
                getName(), getLocation(), flowRate, duration, calculateWaterUsage());
    }

    /** Keeps the inherited waterConsumed equal to the calculated usage. */
    private void syncWaterConsumed() {
        setWaterConsumed(calculateWaterUsage());
    }
}
