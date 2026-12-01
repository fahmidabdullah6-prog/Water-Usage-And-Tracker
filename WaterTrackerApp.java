import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/*
 * ============================================================================
 *  Water Usage Tracker  |  SDG 6: Clean Water and Sanitation
 *  File: WaterTrackerApp.java   (Role 4 - Console UI and Integration)
 * ============================================================================
 *
 *  WHAT IT DOES
 *    The main program. It shows a Scanner-based console menu:
 *      1. Add fixture
 *      2. Record water usage
 *      3. View total consumption and estimated cost
 *      4. Show high-consumption fixtures and saving tips
 *      5. Exit program
 *
 *  HOW IT WORKS
 *    - main() creates a Household object, lets the user change its settings
 *      through SETTERS, and can load the assignment's sample fixtures.
 *    - Fixtures are always stored in WaterFixture (parent-class) references.
 *      Calling calculateWaterUsage() on them runs the ShowerFixture,
 *      ToiletFixture or ApplianceFixture version at runtime (POLYMORPHISM).
 *    - This class only handles input and output. All formulas live in the
 *      fixture classes and in Household, so no calculation is written twice.
 *    - Input is read as whole lines and then converted, which avoids the usual
 *      Scanner problem where nextInt() leaves a newline behind.
 *
 *  EXPECTED RESULTS  (sample data, 30 days, RM 2.00 per m3)
 *    Shower 2,280.0 L | Toilet 1,620.0 L | Washing Machine 960.0 L
 *    Total 4,860.0 L | Daily average 162.0 L | Estimated cost RM 9.72
 *    Highest user: Shower (46.9%)
 *
 *  KEY CONSIDERATIONS / POTENTIAL ISSUES
 *    - Invalid numbers, letters, blank text and future dates are re-asked.
 *      Any IllegalArgumentException from the other classes is caught in the
 *      menu loop, so the program never crashes on bad input.
 *    - Data is kept in memory only; it is lost when the program exits.
 *    - Once a fixture has dated records, its report total is the sum of those
 *      records (see Household.getFixtureUsage()).
 * ============================================================================
 */
public class WaterTrackerApp {

    private static final Scanner INPUT = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("==================================");
        System.out.println("       WATER USAGE TRACKER");
        System.out.println("   SDG 6 - Clean Water and Sanitation");
        System.out.println("==================================");

        // Object creation: one Household holds every fixture and record.
        String name = readRequiredText("Enter household name: ");
        Household household = new Household(name);

        // Setter usage: the user may change the defaults (blank keeps them).
        household.setTrackingPeriodDays(readPositiveIntOrDefault(
                "Tracking period in days (blank = " + household.getTrackingPeriodDays() + "): ",
                household.getTrackingPeriodDays()));
        household.setTariffPerCubicMetre(readNonNegativeDoubleOrDefault(
                String.format(Locale.ROOT, "Water tariff in RM per m3 (blank = %.2f): ",
                        household.getTariffPerCubicMetre()),
                household.getTariffPerCubicMetre()));

        // Getter usage: show the settings now in use.
        System.out.printf(Locale.ROOT,
                "Tracking period: %d days | Tariff: RM %.2f/m3 | High usage: above %.1f L%n",
                household.getTrackingPeriodDays(), household.getTariffPerCubicMetre(),
                household.getHighUsageThreshold());

        if (readYesNo("Load the sample household from the assignment? (y/n): ")) {
            loadSampleData(household);
        }

        boolean running = true;
        while (running) {
            showMenu();
            int choice = readInt("Choose an option (1-5): ");
            try {
                switch (choice) {
                    case 1:
                        addFixture(household);
                        break;
                    case 2:
                        recordWaterUsage(household);
                        break;
                    case 3:
                        showReport(household);
                        break;
                    case 4:
                        showHighConsumption(household);
                        break;
                    case 5:
                        System.out.println("Thank you for using Water Usage Tracker. Goodbye!");
                        running = false;
                        break;
                    default:
                        System.out.println("Please choose a menu option from 1 to 5.");
                }
            } catch (IllegalArgumentException ex) {
                // Fixture, record and household setters use this exception for invalid values.
                System.out.println("Input error: " + ex.getMessage());
            }
        }
    }

    /**
     * Loads the sample household from the assignment (page 8) and
     * demonstrates inheritance, setters and polymorphism on the way.
     * Expected: Shower 2,280 L, Toilet 1,620 L, Washing Machine 960 L.
     */
    private static void loadSampleData(Household household) {
        // Inheritance + polymorphism: three different subclasses stored in
        // parent-class (WaterFixture) references.
        WaterFixture[] samples = {
                new ShowerFixture("Shower", "Master Bathroom", 9.5, 200),
                new ToiletFixture("Toilet", "Master Bathroom", 6.0, 270),
                new ApplianceFixture("Washing Machine", "Laundry", 80.0, 12)
        };

        // Setter usage: correct the shower time from 200 to 240 minutes
        // (8 minutes a day x 30 days). The cast is needed because
        // setDuration() exists only in ShowerFixture.
        ShowerFixture shower = (ShowerFixture) samples[0];
        shower.setDuration(240);

        System.out.println("\nSample fixtures (calculateWaterUsage() runs each subclass's own formula):");
        for (WaterFixture fixture : samples) {
            household.addFixture(fixture);
            System.out.println("  " + fixture); // toString() is overridden in each subclass
        }
        System.out.println("Sample loaded. Choose 3 or 4 to see the report.");
    }

    /** Prints the main menu options. */
    private static void showMenu() {
        System.out.println("\n========== MAIN MENU ==========");
        System.out.println("1. Add fixture");
        System.out.println("2. Record water usage");
        System.out.println("3. View total consumption and estimated cost");
        System.out.println("4. Show high-consumption fixtures and saving tips");
        System.out.println("5. Exit");
    }

    /**
     * Menu 1: asks for the fixture type and its details, then creates the
     * matching subclass object and adds it to the household.
     */
    private static void addFixture(Household household) {
        System.out.println("\nChoose fixture type:");
        System.out.println("1. Shower");
        System.out.println("2. Toilet");
        System.out.println("3. Appliance (e.g. washing machine)");
        System.out.println("4. Other fixture (e.g. garden hose)");
        int type = readInt("Type (1-4): ");
        if (type < 1 || type > 4) {
            System.out.println("Invalid fixture type. Choose 1 to 4.");
            return;
        }

        String name = readRequiredText("Fixture name: ");
        // Check the name straight away, so the user does not type every
        // value only to be told the name is already taken.
        if (household.findFixtureByName(name) != null) {
            System.out.println("A fixture named \"" + name + "\" already exists. Use a different name.");
            return;
        }
        String location = readRequiredText("Location in house: ");
        WaterFixture fixture;

        switch (type) {
            case 1:
                double flowRate = readPositiveDouble("Flow rate (litres/minute): ");
                double duration = readPositiveDouble("Total usage duration (minutes): ");
                fixture = new ShowerFixture(name, location, flowRate, duration);
                break;
            case 2:
                double litresPerFlush = readPositiveDouble("Litres per flush: ");
                int flushes = readPositiveInt("Number of flushes: ");
                fixture = new ToiletFixture(name, location, litresPerFlush, flushes);
                break;
            case 3:
                double litresPerCycle = readPositiveDouble("Litres per cycle: ");
                int cycles = readPositiveInt("Number of cycles: ");
                fixture = new ApplianceFixture(name, location, litresPerCycle, cycles);
                break;
            default:
                fixture = new WaterFixture(name, location);
                fixture.setWaterConsumed(readNonNegativeDouble("Initial usage (litres): "));
                break;
        }

        // Parent-class reference demonstrates polymorphism: each fixture has
        // its own calculateWaterUsage() implementation.
        household.addFixture(fixture);
        System.out.printf(Locale.ROOT, "Added: %s (%s) | %.1f L%n",
                fixture.getName(), fixture.getLocation(), fixture.calculateWaterUsage());
        System.out.println("This is the fixture's current usage estimate. Dated records can be added from menu 2.");
    }

    /**
     * Menu 2: picks a fixture and a date, then saves a WaterUsageRecord using
     * either the fixture's own formula or litres typed by the user.
     */
    private static void recordWaterUsage(Household household) {
        if (household.getFixtures().isEmpty()) {
            System.out.println("Add at least one fixture first (menu 1).");
            return;
        }
        printFixtures(household);
        String fixtureName = readRequiredText("Enter a fixture name from the list: ");
        WaterFixture fixture = household.findFixtureByName(fixtureName);
        if (fixture == null) {
            System.out.println("Fixture not found. Check its name and try again.");
            return;
        }
        LocalDate date = readDate("Usage date (YYYY-MM-DD, blank = today): ");
        System.out.println("1. Use the fixture's calculated usage");
        System.out.println("2. Enter actual litres used");
        int mode = readInt("Choose recording method (1-2): ");
        WaterUsageRecord record;
        if (mode == 1) {
            record = household.recordUsage(fixture, date);
        } else if (mode == 2) {
            double litres = readNonNegativeDouble("Litres used: ");
            record = household.recordUsage(fixture, date, litres);
        } else {
            System.out.println("Invalid recording method; no record was saved.");
            return;
        }
        System.out.println("Recorded: " + record);
        System.out.println("Note: once a fixture has dated records, its report usage is the sum of those records, not the initial estimate plus records.");
    }

    /**
     * Menu 3: prints each fixture's usage, the total, daily average,
     * estimated cost and the highest user, in the format of the
     * assignment's sample output.
     */
    private static void showReport(Household household) {
        System.out.println("\n========== WATER USAGE REPORT ==========");
        System.out.println("Household: " + household.getHouseholdName());
        System.out.printf(Locale.ROOT, "Period: %d days%n", household.getTrackingPeriodDays());
        if (!hasFixtures(household)) {
            return;
        }
        for (WaterFixture fixture : household.getFixtures()) {
            // getFixtureUsage() uses the records if there are any, otherwise
            // the fixture's own formula, so the maths is not repeated here.
            printReportLine(fixture.getName(),
                    String.format(Locale.ROOT, "%,.1f L", household.getFixtureUsage(fixture)));
        }
        System.out.println("----------------------------------------");
        printReportLine("Total", String.format(Locale.ROOT, "%,.1f L",
                household.calculateTotalConsumption()));
        printReportLine("Daily Average", String.format(Locale.ROOT, "%,.1f L",
                household.calculateDailyAverage()));
        printReportLine("Estimated Cost", String.format(Locale.ROOT, "RM %,.2f",
                household.calculateEstimatedCost()));
        printHighestUser(household);
        printReportLine("Tariff Used", String.format(Locale.ROOT, "RM %.2f per m3",
                household.getTariffPerCubicMetre()));
        System.out.println("Estimate only; it is not an official water bill.");
    }

    /**
     * Menu 4: lists every fixture above the high-usage threshold, the
     * highest user, and a saving tip for each high user.
     */
    private static void showHighConsumption(Household household) {
        System.out.println("\n====== HIGH CONSUMPTION & SAVING TIPS ======");
        if (!hasFixtures(household)) {
            return;
        }
        System.out.printf(Locale.ROOT, "High-usage threshold: more than %,.1f L%n",
                household.getHighUsageThreshold());
        List<WaterFixture> high = household.getHighConsumptionFixtures();
        if (high.isEmpty()) {
            System.out.println("No fixtures are above the threshold.");
        } else {
            for (WaterFixture fixture : high) {
                System.out.printf(Locale.ROOT, "HIGH: %s - %,.1f L%n",
                        fixture.getName(), household.getFixtureUsage(fixture));
            }
        }
        printHighestUser(household);
        for (String tip : household.getSavingTips()) {
            System.out.println("Tip: " + tip);
        }
    }

    /* ---------- Shared output helpers (used by menus 3 and 4) ---------- */

    /** Returns true if fixtures exist; otherwise prints a hint and returns false. */
    private static boolean hasFixtures(Household household) {
        if (household.getFixtures().isEmpty()) {
            System.out.println("No fixtures added yet. Use menu 1 to begin.");
            return false;
        }
        return true;
    }

    /** Prints "label : value" with the colons lined up. */
    private static void printReportLine(String label, String value) {
        System.out.printf(Locale.ROOT, "%-16s : %s%n", label, value);
    }

    /** Prints the highest-using fixture and its percentage share, e.g. "Shower (46.9%)". */
    private static void printHighestUser(Household household) {
        WaterFixture highest = household.getHighestUsingFixture();
        if (highest != null) {
            printReportLine("Highest User", String.format(Locale.ROOT, "%s (%.1f%%)",
                    highest.getName(), household.calculatePercentageShare(highest)));
        }
    }

    /** Lists all fixtures so the user can pick one by name. */
    private static void printFixtures(Household household) {
        System.out.println("\nAvailable fixtures:");
        for (WaterFixture fixture : household.getFixtures()) {
            System.out.printf("- %s (%s)%n", fixture.getName(), fixture.getLocation());
        }
    }

    /* ---------- Input helpers (all re-ask until the input is valid) ---------- */

    /** Asks y/n and returns true for "y" or "yes". */
    private static boolean readYesNo(String prompt) {
        while (true) {
            System.out.print(prompt);
            String answer = INPUT.nextLine().trim().toLowerCase(Locale.ROOT);
            if (answer.equals("y") || answer.equals("yes")) {
                return true;
            }
            if (answer.equals("n") || answer.equals("no")) {
                return false;
            }
            System.out.println("Please type y or n.");
        }
    }

    /** Reads a whole number above zero; a blank line returns the default. */
    private static int readPositiveIntOrDefault(String prompt, int defaultValue) {
        while (true) {
            System.out.print(prompt);
            String text = INPUT.nextLine().trim();
            if (text.isEmpty()) {
                return defaultValue;
            }
            try {
                int value = Integer.parseInt(text);
                if (value > 0) {
                    return value;
                }
                System.out.println("Enter a number greater than zero.");
            } catch (NumberFormatException ex) {
                System.out.println("Enter a whole number, please.");
            }
        }
    }

    /** Reads a number of zero or more; a blank line returns the default. */
    private static double readNonNegativeDoubleOrDefault(String prompt, double defaultValue) {
        while (true) {
            System.out.print(prompt);
            String text = INPUT.nextLine().trim();
            if (text.isEmpty()) {
                return defaultValue;
            }
            try {
                double value = Double.parseDouble(text);
                if (Double.isFinite(value) && value >= 0) {
                    return value;
                }
                System.out.println("Enter zero or a positive number.");
            } catch (NumberFormatException ex) {
                System.out.println("Enter a valid number, please (e.g. 2.00).");
            }
        }
    }

    // Read whole lines, then parse them. This avoids the common Scanner issue
    // where nextInt() leaves a newline before a following nextLine().
    private static String readRequiredText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = INPUT.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("This field cannot be empty. Please try again.");
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(INPUT.nextLine().trim());
            } catch (NumberFormatException ex) {
                System.out.println("Enter a whole number, please.");
            }
        }
    }

    private static int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("Enter a number greater than zero.");
        }
    }

    private static double readPositiveDouble(String prompt) {
        while (true) {
            double value = readDouble(prompt);
            if (Double.isFinite(value) && value > 0) {
                return value;
            }
            System.out.println("Enter a number greater than zero.");
        }
    }

    private static double readNonNegativeDouble(String prompt) {
        while (true) {
            double value = readDouble(prompt);
            if (Double.isFinite(value) && value >= 0) {
                return value;
            }
            System.out.println("Enter zero or a positive number.");
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(INPUT.nextLine().trim());
            } catch (NumberFormatException ex) {
                System.out.println("Enter a valid number, please (e.g. 9.5).");
            }
        }
    }

    private static LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String text = INPUT.nextLine().trim();
            try {
                LocalDate date = text.isEmpty() ? LocalDate.now() : LocalDate.parse(text);
                if (date.isAfter(LocalDate.now())) {
                    System.out.println("Future dates are not allowed. Try again.");
                    continue;
                }
                return date;
            } catch (DateTimeParseException ex) {
                System.out.println("Invalid date. Use YYYY-MM-DD, e.g. 2026-11-20.");
            }
        }
    }
}
