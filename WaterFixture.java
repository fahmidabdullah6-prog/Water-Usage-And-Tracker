/*
 * Water Usage Tracker (SDG 6: Clean Water and Sanitation)
 * File: WaterFixture.java - Role 1
 *
 * What it does: Base class for every water-using fixture. Stores the name,
 *   location and water consumed, and defines calculateWaterUsage(), which
 *   each subclass overrides with its own formula.
 * Expected output: new WaterFixture("Garden Hose", "Garden") uses 0.0 L until
 *   setWaterConsumed() is called. Invalid values throw IllegalArgumentException.
 * Notes: All volumes are in litres. The validation helpers are protected so
 *   the subclasses can reuse them instead of repeating the same checks.
 */

import java.util.Locale;

public class WaterFixture {

    /** Used when no location is given. */
    public static final String DEFAULT_LOCATION = "Unspecified";

    private String name;
    private String location;
    private double waterConsumedLitres = 0.0;

    /** Creates a fixture with no water used yet. */
    public WaterFixture(String name, String location) {
        setName(name);
        setLocation(location);
    }

    // ---------- Getters ----------

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public double getWaterConsumed() {
        return waterConsumedLitres;
    }

    // ---------- Setters (validate before storing) ----------

    /** Name cannot be empty. */
    public void setName(String name) {
        this.name = requireText(name, "Fixture name");
    }

    /** Location cannot be empty. */
    public void setLocation(String location) {
        this.location = requireText(location, "Fixture location");
    }

    /** Water usage cannot be negative (zero is allowed). */
    public void setWaterConsumed(double litres) {
        this.waterConsumedLitres = requireNonNegative(litres, "Water usage");
    }

    // ---------- Polymorphism ----------

    /** Litres used. Subclasses override this with their own formula. */
    public double calculateWaterUsage() {
        return waterConsumedLitres;
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "%s (%s): %.1f L",
                name, location, calculateWaterUsage());
    }

    // ---------- Validation helpers (shared with subclasses) ----------

    /** Returns the trimmed text, or throws if it is empty. */
    protected static String requireText(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " cannot be empty.");
        }
        return value.trim();
    }

    /** Returns the value, or throws if it is negative. "!(value >= 0)" also rejects NaN. */
    protected static double requireNonNegative(double value, String label) {
        if (!(value >= 0)) {
            throw new IllegalArgumentException(label + " cannot be negative.");
        }
        return value;
    }

    /** Returns the value, or throws if it is zero or negative. */
    protected static double requirePositive(double value, String label) {
        if (!(value > 0)) {
            throw new IllegalArgumentException(label + " must be greater than zero.");
        }
        return value;
    }
}
