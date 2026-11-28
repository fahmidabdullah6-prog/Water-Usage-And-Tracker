/*
 * ============================================================================
 *  Water Usage Tracker  |  SDG 6: Clean Water and Sanitation
 *  File: WaterFixture.java   (contains two classes)
 * ============================================================================
 *
 *  WHAT IS IN THIS FILE
 *    Part 1  WaterFixture   base class: the data and behaviour every
 *                           water-using fixture has in common
 *    Part 2  ShowerFixture  subclass: a fixture whose usage is flow rate x time
 *
 *  HOW THE TWO CLASSES RELATE
 *
 *      +-------------------------------+
 *      | WaterFixture                  |   name, location, waterConsumed
 *      | calculateWaterUsage()         |   default: returns waterConsumed
 *      +---------------^---------------+
 *                      |  extends ("a shower IS-A water fixture")
 *      +---------------+---------------+
 *      | ShowerFixture                 |   adds flowRate, duration
 *      | calculateWaterUsage()         |   overrides: flowRate x duration
 *      +-------------------------------+
 *
 *  WHY ONE FILE
 *    Java allows only one public top-level class per file, and it must match
 *    the file name. WaterFixture is therefore public and ShowerFixture is
 *    package-private. Both sit in the default package, so other classes in
 *    the project (e.g. Household, WaterTrackerApp) can use both.
 *
 *  QUICK EXAMPLE
 *    WaterFixture f = new ShowerFixture("Master Bath Shower", 9.5, 8);
 *    f.calculateWaterUsage();   // 76.0  (the ShowerFixture version runs)
 *    f.getWaterConsumed();      // 76.0  (kept in sync automatically)
 *    System.out.println(f);     // Master Bath Shower (Unspecified): 9.5 L/min x 8.0 min = 76.0 L
 * ============================================================================
 */

import java.util.Locale;

/* ############################################################################
 *  PART 1  -  WaterFixture (base class)
 * ############################################################################
 *
 *  WHAT IT DOES
 *    Stores what every fixture shares (name, location, water consumed) and
 *    declares calculateWaterUsage(), the method each subclass overrides.
 *
 *  HOW IT WORKS
 *    - Encapsulation: all fields are private. They are read through public
 *      getters and changed through public setters that validate first.
 *    - Validation lives in three small protected helpers (requireText,
 *      requireNonNegative, requirePositive). The setters use them, and so can
 *      subclasses, which keeps the rules in one place instead of copy-pasted.
 *    - Polymorphism: calculateWaterUsage() here is the generic default and
 *      simply returns the recorded water consumed. A subclass replaces it with
 *      its own formula, and a WaterFixture reference runs the subclass version
 *      at runtime.
 *
 *  EXPECTED RESULTS
 *    getName() / getLocation()  -> stored text, trimmed of surrounding spaces
 *    getWaterConsumed()         -> litres, 0 or more
 *    calculateWaterUsage()      -> litres, 0 or more
 *    invalid input              -> IllegalArgumentException with a clear message,
 *                                  and the object keeps its previous valid state
 *
 *  KEY CONSIDERATIONS / POTENTIAL ISSUES
 *    - Every volume is in LITRES. Do not mix in millilitres or gallons.
 *    - Validation uses exceptions, so the menu code (WaterTrackerApp) should
 *      catch IllegalArgumentException when it reads user input.
 *    - Values are doubles, so results such as 0.1 x 3 may carry tiny rounding
 *      errors. Format numbers with printf/String.format when displaying them.
 *    - setWaterConsumed() is public and inherited by every subclass. For a
 *      subclass that calculates its own usage (e.g. ShowerFixture), calling it
 *      directly stores a different value until that subclass recalculates.
 */
public class WaterFixture {

    /** Location text used when the caller does not say where the fixture is. */
    public static final String DEFAULT_LOCATION = "Unspecified";

    /* ---------- Fields (private = encapsulation) ---------- */
    private String name;                      // e.g. "Master Bath Shower"
    private String location;                  // e.g. "Master Bathroom"
    private double waterConsumedLitres = 0.0; // litres used so far

    /* ---------- Constructor ---------- */

    /**
     * Creates a fixture that has not used any water yet.
     *
     * @param name     fixture name (not null, not blank)
     * @param location place in the house (not null, not blank)
     * @throws IllegalArgumentException if name or location is null or blank
     */
    public WaterFixture(String name, String location) {
        setName(name);
        setLocation(location);
    }

    /* ---------- Getters ---------- */

    /** @return the fixture name */
    public String getName() {
        return name;
    }

    /** @return where the fixture is in the house */
    public String getLocation() {
        return location;
    }

    /** @return water consumed in litres */
    public double getWaterConsumed() {
        return waterConsumedLitres;
    }

    /* ---------- Setters (validate, then store) ---------- */

    /**
     * @param name new fixture name (not null, not blank)
     * @throws IllegalArgumentException if the name is null or blank
     */
    public void setName(String name) {
        this.name = requireText(name, "Fixture name");
    }

    /**
     * @param location new location (not null, not blank)
     * @throws IllegalArgumentException if the location is null or blank
     */
    public void setLocation(String location) {
        this.location = requireText(location, "Fixture location");
    }

    /**
     * Records the water consumed. Zero is allowed.
     *
     * @param litres water consumed in litres (0 or more)
     * @throws IllegalArgumentException if the value is negative or not a number
     */
    public void setWaterConsumed(double litres) {
        this.waterConsumedLitres = requireNonNegative(litres, "Water usage");
    }

    /* ---------- Polymorphic behaviour ---------- */

    /**
     * Water used by this fixture, in litres. Subclasses OVERRIDE this with
     * their own formula. The default returns the recorded water consumed.
     *
     * @return litres used (never negative)
     */
    public double calculateWaterUsage() {
        return waterConsumedLitres;
    }

    /** One-line summary. Calls calculateWaterUsage(), so it is polymorphic too. */
    @Override
    public String toString() {
        return String.format(Locale.ROOT, "%s (%s): %.1f L",
                name, location, calculateWaterUsage());
    }

    /* ---------- Validation helpers (shared with subclasses) ---------- */

    /** Returns the trimmed text, or throws if it is null or blank. */
    protected static String requireText(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " cannot be empty.");
        }
        return value.trim();
    }

    /** Returns the value, or throws if it is negative or NaN. Zero is allowed. */
    protected static double requireNonNegative(double value, String label) {
        // "!(value >= 0)" rather than "value < 0" so NaN is rejected as well.
        if (!(value >= 0)) {
            throw new IllegalArgumentException(label + " cannot be negative.");
        }
        return value;
    }

    /** Returns the value, or throws if it is zero, negative or NaN. */
    protected static double requirePositive(double value, String label) {
        if (!(value > 0)) {
            throw new IllegalArgumentException(label + " must be greater than zero.");
        }
        return value;
    }
}

/* ############################################################################
 *  PART 2  -  ShowerFixture (subclass of WaterFixture)
 * ############################################################################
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
 *      the next setFlowRate() or setDuration() call (see Part 1).
 */
class ShowerFixture extends WaterFixture {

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
