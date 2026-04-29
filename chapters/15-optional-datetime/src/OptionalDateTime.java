// =============================================================================
// Chapter 15 - Optional & Date/Time API
// =============================================================================
// Run: javac OptionalDateTime.java && java OptionalDateTime
// =============================================================================

import java.time.*;
import java.time.format.*;
import java.time.temporal.*;
import java.util.*;
import java.util.stream.*;

public class OptionalDateTime {

    // --- Domain model for Optional demos ---
    record City(String name) {}
    record Address(String street, City city) {}
    record Customer(String name, Address address) {}
    record Order(String id, Customer customer) {}

    public static void main(String[] args) {
        System.out.println("=== Chapter 15: Optional & Date/Time API ===\n");
        optionalBasics();
        optionalChaining();
        orElseVsOrElseGet();
        dateTimeBasics();
        durationAndPeriod();
        formattingAndParsing();
        timezones();
        runChallenges();
    }

    // -------------------------------------------------------------------------
    static void optionalBasics() {
        System.out.println("--- Optional Basics ---");

        Optional<String> present  = Optional.of("Hello");
        Optional<String> empty    = Optional.empty();
        Optional<String> nullable = Optional.ofNullable(null);

        System.out.println("isPresent:  " + present.isPresent());
        System.out.println("isEmpty:    " + empty.isEmpty());
        System.out.println("orElse:     " + empty.orElse("default"));
        System.out.println("orElseGet:  " + empty.orElseGet(() -> "lazy-default"));

        // map — transforms if present, stays empty otherwise
        System.out.println("map upper:  " + present.map(String::toUpperCase).orElse("none"));
        System.out.println("filter:     " + present.filter(s -> s.startsWith("H")));

        // ifPresent
        present.ifPresent(s -> System.out.println("ifPresent:  " + s));

        // ifPresentOrElse (Java 9)
        empty.ifPresentOrElse(
            s -> System.out.println("present: " + s),
            () -> System.out.println("ifPresentOrElse: was empty"));

        // or (Java 9) — return fallback Optional
        Optional<String> result = nullable.or(() -> Optional.of("fallback"));
        System.out.println("or:         " + result.orElse("none") + "\n");
    }

    // -------------------------------------------------------------------------
    static void optionalChaining() {
        System.out.println("--- Optional Chaining (Nested Objects) ---");

        Order goodOrder = new Order("O1",
            new Customer("Alice",
                new Address("123 Main St", new City("Springfield"))));

        Order badOrder = new Order("O2",
            new Customer("Bob", null));   // null address

        // Safe deep access
        String city1 = Optional.ofNullable(goodOrder)
            .map(Order::customer)
            .map(Customer::address)
            .map(Address::city)
            .map(City::name)
            .orElse("Unknown");

        String city2 = Optional.ofNullable(badOrder)
            .map(Order::customer)
            .map(Customer::address)     // null — returns Optional.empty()
            .map(Address::city)
            .map(City::name)
            .orElse("Unknown");

        System.out.println("Order 1 city: " + city1);
        System.out.println("Order 2 city: " + city2 + "\n");
    }

    // -------------------------------------------------------------------------
    static void orElseVsOrElseGet() {
        System.out.println("--- orElse vs orElseGet ---");

        Optional<String> present = Optional.of("value");

        System.out.print("orElse (present):     ");
        String r1 = present.orElse(computeExpensive("orElse"));   // ALWAYS computed
        System.out.println(r1);

        System.out.print("orElseGet (present):  got = ");
        String r2 = present.orElseGet(() -> {
            System.out.print("[NOT called] ");
            return "expensive";
        });
        System.out.println(r2 + "\n");
    }

    static String computeExpensive(String label) {
        System.out.print("[computed:" + label + "] ");
        return "expensive-result";
    }

    // -------------------------------------------------------------------------
    static void dateTimeBasics() {
        System.out.println("--- Date/Time Basics ---");

        LocalDate today  = LocalDate.now();
        LocalTime now    = LocalTime.now();
        LocalDateTime dt = LocalDateTime.now();
        Instant instant  = Instant.now();

        System.out.println("LocalDate:    " + today);
        System.out.println("LocalTime:    " + now.truncatedTo(ChronoUnit.SECONDS));
        System.out.println("LocalDateTime:" + dt.truncatedTo(ChronoUnit.SECONDS));
        System.out.println("Instant:      " + instant);

        // Manipulation — immutable, returns new instance
        LocalDate nextWeek   = today.plusWeeks(1);
        LocalDate lastYear   = today.minusYears(1);
        LocalDate specific   = LocalDate.of(2024, Month.JANUARY, 1);

        System.out.println("Next week:    " + nextWeek);
        System.out.println("Last year:    " + lastYear);
        System.out.println("Specific:     " + specific);

        // Day-of-week
        System.out.println("Day of week:  " + today.getDayOfWeek());
        System.out.println("Is leap year: " + today.isLeapYear() + "\n");
    }

    // -------------------------------------------------------------------------
    static void durationAndPeriod() {
        System.out.println("--- Duration & Period ---");

        LocalDate start = LocalDate.of(1990, 3, 15);
        LocalDate end   = LocalDate.now();
        Period age = Period.between(start, end);
        System.out.printf("Age: %d years, %d months, %d days%n",
            age.getYears(), age.getMonths(), age.getDays());

        long totalDays = ChronoUnit.DAYS.between(start, end);
        System.out.println("Total days alive: " + totalDays);

        // Duration — time-based
        LocalTime morning  = LocalTime.of(9, 0);
        LocalTime evening  = LocalTime.of(17, 30);
        Duration workDay   = Duration.between(morning, evening);
        System.out.println("Work day: " + workDay.toHours() + "h " + workDay.toMinutesPart() + "m");

        Duration twoHours  = Duration.ofHours(2);
        LocalTime meetEnd  = morning.plus(twoHours);
        System.out.println("Meeting ends at: " + meetEnd + "\n");
    }

    // -------------------------------------------------------------------------
    static void formattingAndParsing() {
        System.out.println("--- Formatting & Parsing ---");

        LocalDate date = LocalDate.of(2024, 6, 15);
        LocalDateTime dateTime = LocalDateTime.of(2024, 6, 15, 14, 30, 0);

        // Built-in formatters
        System.out.println("ISO date:      " + date.format(DateTimeFormatter.ISO_LOCAL_DATE));
        System.out.println("ISO datetime:  " + dateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

        // Custom patterns
        DateTimeFormatter custom = DateTimeFormatter.ofPattern("MMMM d, yyyy");
        DateTimeFormatter short_ = DateTimeFormatter.ofPattern("MM/dd/yy HH:mm");
        System.out.println("Custom:        " + date.format(custom));
        System.out.println("Short:         " + dateTime.format(short_));

        // Parsing
        LocalDate parsed   = LocalDate.parse("2024-06-15");
        LocalDate parsedCustom = LocalDate.parse("June 15, 2024", custom);
        System.out.println("Parsed ISO:    " + parsed);
        System.out.println("Parsed custom: " + parsedCustom + "\n");
    }

    // -------------------------------------------------------------------------
    static void timezones() {
        System.out.println("--- Timezones ---");

        ZonedDateTime utc   = ZonedDateTime.now(ZoneOffset.UTC);
        ZonedDateTime ny    = ZonedDateTime.now(ZoneId.of("America/New_York"));
        ZonedDateTime tokyo = ZonedDateTime.now(ZoneId.of("Asia/Tokyo"));
        ZonedDateTime london= ZonedDateTime.now(ZoneId.of("Europe/London"));

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm z");
        System.out.println("UTC:    " + utc.format(fmt));
        System.out.println("NYC:    " + ny.format(fmt));
        System.out.println("Tokyo:  " + tokyo.format(fmt));
        System.out.println("London: " + london.format(fmt));

        // Convert Instant to ZonedDateTime
        Instant now = Instant.now();
        ZonedDateTime inNY = now.atZone(ZoneId.of("America/New_York"));
        System.out.println("\nInstant in NY: " + inNY.format(fmt) + "\n");
    }

    // =========================================================================
    // CHALLENGES
    // =========================================================================
    static void runChallenges() {
        System.out.println("=== Challenges ===\n");

        // Challenge 1: Age in years with birthday check
        System.out.println("Challenge #1: Age Calculator");
        String dob = "1990-03-15";
        LocalDate birthday = LocalDate.parse(dob);
        LocalDate today = LocalDate.now();
        Period age = Period.between(birthday, today);
        MonthDay birthdayThisYear = MonthDay.of(birthday.getMonth(), birthday.getDayOfMonth());
        MonthDay todayMD = MonthDay.of(today.getMonth(), today.getDayOfMonth());
        boolean hadBirthday = !birthdayThisYear.isAfter(todayMD);
        System.out.printf("  DOB: %s -> Age: %d years (%s had birthday this year)%n",
            dob, age.getYears(), hadBirthday ? "already" : "not yet");

        // Challenge 2: Business days
        System.out.println("\nChallenge #2: Business Days Between Two Dates");
        LocalDate from = LocalDate.of(2024, 1, 1);
        LocalDate to   = LocalDate.of(2024, 1, 31);
        long businessDays = from.datesUntil(to)
            .filter(d -> d.getDayOfWeek() != DayOfWeek.SATURDAY
                      && d.getDayOfWeek() != DayOfWeek.SUNDAY)
            .count();
        System.out.println("  Business days in Jan 2024: " + businessDays);

        // Challenge 3: Every third Monday for next 6 months
        System.out.println("\nChallenge #3: Every Third Monday (next 6 months)");
        LocalDate cursor = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY));
        LocalDate limit  = today.plusMonths(6);
        int count = 0;
        List<LocalDate> thirdMondays = new ArrayList<>();
        while (!cursor.isAfter(limit)) {
            count++;
            if (count % 3 == 0) thirdMondays.add(cursor);
            cursor = cursor.plusWeeks(1);
        }
        thirdMondays.stream().limit(6)
            .forEach(d -> System.out.println("  " + d + " (" + d.getDayOfWeek() + ")"));

        // Challenge 4: Timezone converter for a fixed Instant
        System.out.println("\nChallenge #4: Timezone Converter");
        Instant moment = Instant.parse("2024-06-15T15:00:00Z");
        List<String> zones = List.of("America/New_York", "Europe/London", "Asia/Tokyo", "Australia/Sydney");
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm z");
        zones.forEach(tz -> System.out.println("  " + moment.atZone(ZoneId.of(tz)).format(fmt)));

        // Challenge 5: Next upcoming meeting
        System.out.println("\nChallenge #5: Next Upcoming Meeting");
        List<String> meetings = List.of(
            "2020-01-15T09:00:00", "2030-12-25T10:00:00",
            "2031-03-01T14:00:00", "2029-07-04T08:30:00");
        LocalDateTime now2 = LocalDateTime.now();
        meetings.stream()
            .map(LocalDateTime::parse)
            .filter(m -> m.isAfter(now2))
            .min(Comparator.naturalOrder())
            .ifPresentOrElse(
                m -> System.out.println("  Next meeting: " + m),
                () -> System.out.println("  No upcoming meetings"));
    }
}
