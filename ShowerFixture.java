/*
 * ============================================================================
 *  Water Usage Tracker  |  SDG 6: Clean Water and Sanitation
 *  File: ShowerFixture.java   (Role 1 - subclass of WaterFixture)
 * ============================================================================
 *
 *  WHAT IT DOES
 *    Models a shower. Water used = flow rate (litres per minute) x duration
 *    (minutes).
 *
 *  HOW IT WORKS
 *    - Inheritance: "extends WaterFixture" gives it name, location and
 *      waterConsumed, with their validated getters and setters, for free.
 *    - Specialisation: it adds only what a shower alone has, flowRate and
 *      duration, and reuses the base class validation helpers for them.
 *    - Polymorphism: it OVERRIDES calculateWaterUsage() (and toString()) with
 *      shower-specific versions.
 *    - Consistency: whenever flowRate or duration changes, the inherited
 *      waterConsumed is refreshed, so getWaterConsumed() and
 *      calculateWaterUsage() always agree.
 *
 *  EXPECTED RESULTS
 *    new ShowerFixture("Master Bath Shower", 9.5, 8).calculateWaterUsage() -> 76.0
 *    then setDuration(10): calculateWaterUsage() and getWaterConsumed()    -> 95.0
 *    blank name, or flow rate / duration of zero or less -> IllegalArgumentException
 *
 *  KEY CONSIDERATIONS / POTENTIAL ISSUES
 *    - flowRate is in LITRES PER MINUTE and duration is in MINUTES.
 *    - duration is a double, so 7.5 minutes is valid. It is the total shower
 *      time being tracked (e.g. per day or per month), not one single shower,
 *      unless the team decides to track it that way.
 *    - Zero flow rate and zero duration are rejected because they describe no
 *      shower at all. To record "no usage", use setWaterConsumed(0).
 *    - Calling setWaterConsumed() directly overrides the calculated value until
 *      the next setFlowRate() or setDuration() call (see WaterFixture.java).
 * ============================================================================
 */

import java.util.Locale;

public class ShowerFixture extends WaterFixture {

    /* ---------- Fields ---------- */
    private double flowRate; // litres per minute (> 0)
    private double duration; // minutes (> 0)

    /* ---------- Constructors ---------- */

    /**
     * Shower with an unknown location (set to DEFAULT_LOCATION). Matches the
     * assignment example: new ShowerFixture("Master Bath Shower", 9.5, 8).
     *
     * @param name     fixture name (not blank)
     * @param flowRate litres per minute (greater than 0)
     * @param duration minutes (greater than 0)
     * @throws IllegalArgumentException if any value is invalid
     */
    public ShowerFixture(String name, double flowRate, double duration) {
        this(name, DEFAULT_LOCATION, flowRate, duration);
    }

    /**
     * Shower with a known location.
     *
     * @param name     fixture name (not blank)
     * @param location place in the house (not blank)
     * @param flowRate litres per minute (greater than 0)
     * @param duration minutes (greater than 0)
     * @throws IllegalArgumentException if any value is invalid
     */
    public ShowerFixture(String name, String location, double flowRate, double duration) {
        super(name, location); // name and location are validated by the base class
        setFlowRate(flowRate);
        setDuration(duration);
    }

    /* ---------- Getters ---------- */

    /** @return flow rate in litres per minute */
    public double getFlowRate() {
        return flowRate;
    }

    /** @return duration in minutes */
    public double getDuration() {
        return duration;
    }

    /* ---------- Setters (validate, store, then re-sync) ---------- */

    /**
     * @param flowRate litres per minute (greater than 0)
     * @throws IllegalArgumentException if zero, negative or not a number
     */
    public void setFlowRate(double flowRate) {
        this.flowRate = requirePositive(flowRate, "Flow rate");
        syncWaterConsumed();
    }

    /**
     * @param duration minutes (greater than 0)
     * @throws IllegalArgumentException if zero, negative or not a number
     */
    public void setDuration(double duration) {
        this.duration = requirePositive(duration, "Duration");
        syncWaterConsumed();
    }

    /* ---------- Polymorphic behaviour (overrides) ---------- */

    /**
     * OVERRIDES WaterFixture.calculateWaterUsage().
     *
     * @return flow rate x duration in litres, e.g. 9.5 x 8 = 76.0
     */
    @Override
    public double calculateWaterUsage() {
        return flowRate * duration;
    }

    /** Shows the calculation, e.g. "9.5 L/min x 8.0 min = 76.0 L". */
    @Override
    public String toString() {
        return String.format(Locale.ROOT, "%s (%s): %.1f L/min x %.1f min = %.1f L",
                getName(), getLocation(), flowRate, duration, calculateWaterUsage());
    }

    /* ---------- Internal helper ---------- */

    /** Copies the calculated usage into the inherited waterConsumed field. */
    private void syncWaterConsumed() {
        setWaterConsumed(calculateWaterUsage());
    }
}
