/*
 * ============================================================================
 *  Water Usage Tracker  |  SDG 6: Clean Water and Sanitation
 *  File: Household.java   (Role 3 - Data Records & Calculation Logic)
 * ============================================================================
 *
 *  WHAT IT DOES
 *    Represents one household. It stores:
 *      - a list of WaterFixture objects   (shower, toilet, washing machine ...)
 *      - a list of WaterUsageRecord objects (dated usage entries)
 *    and performs every calculation the reports need:
 *      - total water consumption (litres) and daily average
 *      - estimated cost  =  litres / 1000  x  tariff per cubic metre
 *      - high-consumption fixtures (above a threshold)
 *      - the highest-using fixture, its percentage share, and saving tips
 *
 *  CLASS RELATIONSHIPS (association)
 *
 *      Household 1 ------ * WaterFixture       (household HAS fixtures)
 *      Household 1 ------ * WaterUsageRecord   (household HAS records)
 *      WaterUsageRecord * ------ 1 WaterFixture (each record POINTS TO a fixture)
 *
 *    The lists are declared with the parent type WaterFixture, so one list can
 *    hold ShowerFixture, ToiletFixture and ApplianceFixture objects together.
 *    The loops below call fixture.calculateWaterUsage() on each element, and
 *    Java runs the correct subclass version at runtime (POLYMORPHISM).
 *
 *  HOW A FIXTURE'S USAGE IS WORKED OUT  (getFixtureUsage)
 *    - If the fixture has dated records  -> sum of litres in its records.
 *    - If it has no records yet          -> fixture.calculateWaterUsage(),
 *      i.e. the usage entered when the fixture was added.
 *    This avoids counting the same water twice, and lets a report work even
 *    before any dated usage has been recorded.
 *
 *  EXPECTED RESULTS  (assignment sample, 30-day period, RM 2.00 per m3)
 *    Shower 9.5 L/min x 240 min  = 2,280.0 L
 *    Toilet 6.0 L x 270 flushes  = 1,620.0 L
 *    Washer 80.0 L x 12 cycles   =   960.0 L
 *    calculateTotalConsumption()       -> 4860.0 L
 *    calculateDailyAverage()           -> 162.0 L   (4860 / 30)
 *    calculateEstimatedCost()          -> 9.72 RM   (4860 / 1000 x 2.00)
 *    getHighestUsingFixture()          -> Shower
 *    calculatePercentageShare(shower)  -> 46.9 %    (2280 / 4860 x 100)
 *    getHighConsumptionFixtures()      -> Shower, Toilet  (above 1,500 L)
 *
 *  KEY CONSIDERATIONS / POTENTIAL ISSUES
 *    - All volumes are LITRES; the tariff is RM per CUBIC METRE (1 m3 = 1000 L).
 *    - Every calculation guards against an empty household or a zero total,
 *      so nothing divides by zero (results are 0 or null instead).
 *    - The getters for the lists return READ-ONLY views. Outside code must use
 *      addFixture() / recordUsage(), so the validation cannot be bypassed.
 *    - Fixture names must be unique (case-insensitive) so that
 *      findFixtureByName() always finds exactly one fixture.
 *    - Validation errors are thrown as IllegalArgumentException; the menu in
 *      WaterTrackerApp should catch them and show the message to the user.
 * ============================================================================
 */

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class Household {

    /* ---------- Constants (formula inputs, documented in one place) ---------- */

    /** 1 cubic metre = 1000 litres. Used in the cost formula. */
    public static final double LITRES_PER_CUBIC_METRE = 1000.0;

    /** Default tariff in RM per m3. Matches the assignment sample (4,860 L -> RM 9.72). */
    public static final double DEFAULT_TARIFF_PER_CUBIC_METRE = 2.00;

    /** Default high-consumption threshold in litres for the tracking period. */
    public static final double DEFAULT_HIGH_USAGE_THRESHOLD = 1500.0;

    /** Default tracking period in days (a monthly report). */
    public static final int DEFAULT_TRACKING_PERIOD_DAYS = 30;

    /* Values used by the saving tips. */
    private static final double SHOWER_MINUTES_SAVED_PER_DAY = 2.0;   // "shower 2 minutes shorter"
    private static final double EFFICIENT_FLUSH_LITRES = 4.5;         // dual-flush / low-flow toilet
    private static final double GENERAL_SAVING_RATE = 0.10;           // "cut usage by 10%"

    /* ---------- Fields (private = encapsulation) ---------- */
    private String householdName;
    private double tariffPerCubicMetre;   // RM per m3 (0 or more)
    private double highUsageThreshold;    // litres (greater than 0)
    private int trackingPeriodDays;       // days covered by the report (greater than 0)

    // Association: a household HAS many fixtures and many usage records.
    private final List<WaterFixture> fixtures = new ArrayList<>();
    private final List<WaterUsageRecord> records = new ArrayList<>();

    /* ---------- Constructors ---------- */

    /**
     * Creates a household with the default tariff, threshold and period.
     *
     * @param householdName name of the household (not blank), e.g. "Tan Family"
     * @throws IllegalArgumentException if the name is blank
     */
    public Household(String householdName) {
        this(householdName, DEFAULT_TARIFF_PER_CUBIC_METRE,
                DEFAULT_HIGH_USAGE_THRESHOLD, DEFAULT_TRACKING_PERIOD_DAYS);
    }

    /**
     * Creates a household with custom settings.
     *
     * @param householdName       name of the household (not blank)
     * @param tariffPerCubicMetre RM per m3 (0 or more)
     * @param highUsageThreshold  litres above which a fixture is "high" (greater than 0)
     * @param trackingPeriodDays  number of days the usage covers (greater than 0)
     * @throws IllegalArgumentException if any value is invalid
     */
    public Household(String householdName, double tariffPerCubicMetre,
                     double highUsageThreshold, int trackingPeriodDays) {
        setHouseholdName(householdName);
        setTariffPerCubicMetre(tariffPerCubicMetre);
        setHighUsageThreshold(highUsageThreshold);
        setTrackingPeriodDays(trackingPeriodDays);
    }

    /* ---------- Getters ---------- */

    /** @return the household name */
    public String getHouseholdName() {
        return householdName;
    }

    /** @return tariff in RM per cubic metre */
    public double getTariffPerCubicMetre() {
        return tariffPerCubicMetre;
    }

    /** @return high-consumption threshold in litres */
    public double getHighUsageThreshold() {
        return highUsageThreshold;
    }

    /** @return number of days the report covers */
    public int getTrackingPeriodDays() {
        return trackingPeriodDays;
    }

    /** @return read-only view of the fixtures (use addFixture() to add) */
    public List<WaterFixture> getFixtures() {
        return Collections.unmodifiableList(fixtures);
    }

    /** @return read-only view of the usage records (use recordUsage() to add) */
    public List<WaterUsageRecord> getRecords() {
        return Collections.unmodifiableList(records);
    }

    /* ---------- Setters (validate, then store) ---------- */

    /**
     * @param householdName new name (not null, not blank)
     * @throws IllegalArgumentException if blank
     */
    public void setHouseholdName(String householdName) {
        if (householdName == null || householdName.trim().isEmpty()) {
            throw new IllegalArgumentException("Household name cannot be empty.");
        }
        this.householdName = householdName.trim();
    }

    /**
     * @param tariffPerCubicMetre RM per m3 (0 or more; 0 means free water)
     * @throws IllegalArgumentException if negative or not a number
     */
    public void setTariffPerCubicMetre(double tariffPerCubicMetre) {
        if (!(tariffPerCubicMetre >= 0)) {
            throw new IllegalArgumentException("Tariff cannot be negative.");
        }
        this.tariffPerCubicMetre = tariffPerCubicMetre;
    }

    /**
     * @param highUsageThreshold litres (greater than 0)
     * @throws IllegalArgumentException if zero, negative or not a number
     */
    public void setHighUsageThreshold(double highUsageThreshold) {
        if (!(highUsageThreshold > 0)) {
            throw new IllegalArgumentException("High-usage threshold must be greater than zero.");
        }
        this.highUsageThreshold = highUsageThreshold;
    }

    /**
     * @param trackingPeriodDays days (greater than 0)
     * @throws IllegalArgumentException if zero or negative
     */
    public void setTrackingPeriodDays(int trackingPeriodDays) {
        if (trackingPeriodDays <= 0) {
            throw new IllegalArgumentException("Tracking period must be at least 1 day.");
        }
        this.trackingPeriodDays = trackingPeriodDays;
    }

    /* ======================================================================
     *  MANAGING FIXTURES AND RECORDS
     * ====================================================================== */

    /**
     * Adds a fixture to the household.
     *
     * @param fixture any WaterFixture subclass object (not null, unique name)
     * @throws IllegalArgumentException if null or the name is already used
     */
    public void addFixture(WaterFixture fixture) {
        if (fixture == null) {
            throw new IllegalArgumentException("Fixture cannot be empty.");
        }
        if (findFixtureByName(fixture.getName()) != null) {
            throw new IllegalArgumentException(
                    "A fixture named \"" + fixture.getName() + "\" already exists.");
        }
        fixtures.add(fixture);
    }

    /**
     * Finds a fixture by name, ignoring upper/lower case and outer spaces.
     *
     * @param name the name to search for
     * @return the matching fixture, or null if none matches
     */
    public WaterFixture findFixtureByName(String name) {
        if (name == null) {
            return null;
        }
        for (WaterFixture fixture : fixtures) {                    // loop
            if (fixture.getName().equalsIgnoreCase(name.trim())) { // condition
                return fixture;
            }
        }
        return null;
    }

    /**
     * Records usage using the fixture's own formula (POLYMORPHIC call inside
     * WaterUsageRecord: fixture.calculateWaterUsage()).
     *
     * @param fixture a fixture already in this household
     * @param date    day of use (not null, not in the future)
     * @return the new record
     * @throws IllegalArgumentException if the fixture is not in this household
     *                                  or the date is invalid
     */
    public WaterUsageRecord recordUsage(WaterFixture fixture, LocalDate date) {
        requireOwnFixture(fixture);
        WaterUsageRecord record = new WaterUsageRecord(fixture, date);
        records.add(record);
        return record;
    }

    /**
     * Records usage with litres typed in by the user.
     *
     * @param fixture    a fixture already in this household
     * @param date       day of use (not null, not in the future)
     * @param litresUsed litres used (0 or more)
     * @return the new record
     * @throws IllegalArgumentException if any value is invalid
     */
    public WaterUsageRecord recordUsage(WaterFixture fixture, LocalDate date, double litresUsed) {
        requireOwnFixture(fixture);
        WaterUsageRecord record = new WaterUsageRecord(fixture, date, litresUsed);
        records.add(record);
        return record;
    }

    /**
     * Filter: all records that belong to one fixture.
     *
     * @param fixture the fixture to filter by
     * @return a new list (empty if there are no matching records)
     */
    public List<WaterUsageRecord> getRecordsForFixture(WaterFixture fixture) {
        List<WaterUsageRecord> result = new ArrayList<>();
        for (WaterUsageRecord record : records) {
            if (record.getFixture() == fixture) { // same object (association)
                result.add(record);
            }
        }
        return result;
    }

    /**
     * Filter: all records from start to end date, both days included.
     *
     * @param start first day (not null)
     * @param end   last day (not null, not before start)
     * @return a new list of matching records
     * @throws IllegalArgumentException if a date is null or end is before start
     */
    public List<WaterUsageRecord> getRecordsBetween(LocalDate start, LocalDate end) {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end dates cannot be empty.");
        }
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("End date cannot be before start date.");
        }
        List<WaterUsageRecord> result = new ArrayList<>();
        for (WaterUsageRecord record : records) {
            LocalDate d = record.getDate();
            if (!d.isBefore(start) && !d.isAfter(end)) {
                result.add(record);
            }
        }
        return result;
    }

    /* ======================================================================
     *  CALCULATIONS
     * ====================================================================== */

    /**
     * Litres used by ONE fixture.
     * Formula: sum of its record litres, or calculateWaterUsage() if it has
     * no records yet (see the file header for why).
     *
     * @param fixture the fixture (not null)
     * @return litres used (0 or more)
     */
    public double getFixtureUsage(WaterFixture fixture) {
        double sum = 0.0;
        boolean hasRecords = false;
        for (WaterUsageRecord record : records) {
            if (record.getFixture() == fixture) {
                sum += record.getLitresUsed();
                hasRecords = true;
            }
        }
        // POLYMORPHISM: the subclass formula runs here when there are no records.
        return hasRecords ? sum : fixture.calculateWaterUsage();
    }

    /**
     * Total water consumption.
     * Formula: total = sum of getFixtureUsage(f) for every fixture f.
     * Expected: 2280 + 1620 + 960 = 4860.0 L for the sample data.
     *
     * @return total litres (0 if the household has no fixtures)
     */
    public double calculateTotalConsumption() {
        double total = 0.0;
        for (WaterFixture fixture : fixtures) {
            total += getFixtureUsage(fixture);
        }
        return total;
    }

    /**
     * Daily average usage.
     * Formula: daily average = total litres / tracking period days.
     * Expected: 4860 / 30 = 162.0 L for the sample data.
     *
     * @return litres per day
     */
    public double calculateDailyAverage() {
        // trackingPeriodDays is always > 0 (setter validation), so no divide-by-zero.
        return calculateTotalConsumption() / trackingPeriodDays;
    }

    /**
     * Estimated water bill.
     * Formula: cost (RM) = litres / 1000 x tariff per cubic metre.
     * Expected: 4860 / 1000 x 2.00 = RM 9.72 for the sample data.
     *
     * @return estimated cost in RM
     */
    public double calculateEstimatedCost() {
        return calculateTotalConsumption() / LITRES_PER_CUBIC_METRE * tariffPerCubicMetre;
    }

    /**
     * Percentage share of one fixture.
     * Formula: share (%) = fixture litres / total litres x 100.
     * Expected: 2280 / 4860 x 100 = 46.9 % for the sample shower.
     *
     * @param fixture the fixture (not null)
     * @return percentage from 0 to 100 (0 if the total is 0)
     */
    public double calculatePercentageShare(WaterFixture fixture) {
        double total = calculateTotalConsumption();
        if (total == 0) {
            return 0.0; // avoid dividing by zero
        }
        return getFixtureUsage(fixture) / total * 100.0;
    }

    /**
     * Checks whether one fixture is above the high-usage threshold.
     * Condition: fixture litres > threshold (equal to the threshold is NOT high).
     *
     * @param fixture the fixture (not null)
     * @return true if it is a high-consumption fixture
     */
    public boolean isHighConsumption(WaterFixture fixture) {
        return getFixtureUsage(fixture) > highUsageThreshold;
    }

    /**
     * Filter: every fixture above the high-usage threshold.
     * Expected: [Shower, Toilet] for the sample data with a 1,500 L threshold.
     *
     * @return a new list (empty if no fixture is above the threshold)
     */
    public List<WaterFixture> getHighConsumptionFixtures() {
        List<WaterFixture> result = new ArrayList<>();
        for (WaterFixture fixture : fixtures) {
            if (isHighConsumption(fixture)) {
                result.add(fixture);
            }
        }
        return result;
    }

    /**
     * Finds the fixture that used the most water.
     * If two fixtures tie, the one added first is returned.
     *
     * @return the highest-using fixture, or null if there are no fixtures
     */
    public WaterFixture getHighestUsingFixture() {
        WaterFixture highest = null;
        double highestUsage = -1.0;
        for (WaterFixture fixture : fixtures) {
            double usage = getFixtureUsage(fixture);
            if (usage > highestUsage) {
                highest = fixture;
                highestUsage = usage;
            }
        }
        return highest;
    }

    /* ======================================================================
     *  SAVING TIPS
     * ====================================================================== */

    /**
     * A saving tip suited to the TYPE of fixture. instanceof checks the real
     * (runtime) type of the object behind the WaterFixture reference.
     *
     *   Shower    : saving = flow rate x 2 min x tracking days
     *               (assumes one shower a day; 9.5 x 2 x 30 = 570 L)
     *   Toilet    : saving = (litres per flush - 4.5) x number of flushes
     *               (only if the toilet uses more than 4.5 L per flush)
     *   Appliance : saving = litres per cycle (one fewer cycle, full loads only)
     *   Other     : saving = 10% of the fixture's usage
     *
     * @param fixture the fixture (not null)
     * @return one sentence of advice
     */
    public String getSavingTip(WaterFixture fixture) {
        String name = fixture.getName();

        if (fixture instanceof ShowerFixture) {
            ShowerFixture shower = (ShowerFixture) fixture;
            double saving = shower.getFlowRate() * SHOWER_MINUTES_SAVED_PER_DAY * trackingPeriodDays;
            return String.format(Locale.ROOT,
                    "%s: Reducing shower time by %.0f minutes could save about %,.0f L over %d days.",
                    name, SHOWER_MINUTES_SAVED_PER_DAY, saving, trackingPeriodDays);
        }

        if (fixture instanceof ToiletFixture) {
            ToiletFixture toilet = (ToiletFixture) fixture;
            if (toilet.getLitresPerFlush() > EFFICIENT_FLUSH_LITRES) {
                double saving = (toilet.getLitresPerFlush() - EFFICIENT_FLUSH_LITRES)
                        * toilet.getNumberOfFlushes();
                return String.format(Locale.ROOT,
                        "%s: Switching to a %.1f L dual-flush toilet could save about %,.0f L.",
                        name, EFFICIENT_FLUSH_LITRES, saving);
            }
            return name + ": Already water-efficient. Check the cistern for silent leaks regularly.";
        }

        if (fixture instanceof ApplianceFixture) {
            ApplianceFixture appliance = (ApplianceFixture) fixture;
            return String.format(Locale.ROOT,
                    "%s: Run only full loads. Each cycle you skip saves about %,.0f L.",
                    name, appliance.getLitresPerCycle());
        }

        // Any other kind of WaterFixture (e.g. a garden hose added as a plain WaterFixture).
        double saving = getFixtureUsage(fixture) * GENERAL_SAVING_RATE;
        return String.format(Locale.ROOT,
                "%s: Fix leaks and turn the tap off when not in use. Cutting use by 10%% saves about %,.0f L.",
                name, saving);
    }

    /**
     * Saving tips for every high-consumption fixture. If none is above the
     * threshold, a tip for the highest user is given instead, so the user
     * always gets at least one piece of advice (when fixtures exist).
     *
     * @return a new list of tips (empty only if there are no fixtures)
     */
    public List<String> getSavingTips() {
        List<String> tips = new ArrayList<>();
        for (WaterFixture fixture : getHighConsumptionFixtures()) {
            tips.add(getSavingTip(fixture));
        }
        if (tips.isEmpty() && !fixtures.isEmpty()) {
            tips.add(getSavingTip(getHighestUsingFixture()));
        }
        return tips;
    }

    /* ---------- Internal helper ---------- */

    /** Throws if the fixture is null or not part of this household. */
    private void requireOwnFixture(WaterFixture fixture) {
        if (fixture == null || !fixtures.contains(fixture)) {
            throw new IllegalArgumentException("Fixture must be added to the household first.");
        }
    }
}
