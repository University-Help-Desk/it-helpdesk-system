package edu.university.helpdesk.domain;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.Set;

/**
 * Business time: Monday to Friday 08:30-17:30, Europe/Istanbul, except the given public holidays
 * (FS-02 R-01, A-08, A-13).
 */
public record BusinessCalendar(Set<LocalDate> publicHolidays) {

    private static final ZoneId ZONE = ZoneId.of("Europe/Istanbul");
    private static final LocalTime OPENING = LocalTime.of(8, 30);
    private static final LocalTime CLOSING = LocalTime.of(17, 30);

    /** The moment at which {@code amount} of business time has passed since {@code start} (FS-02 R-02, R-03). */
    Instant plusBusinessTime(Instant start, Duration amount) {
        ZonedDateTime from = start.atZone(ZONE);
        LocalDate day = from.toLocalDate();
        LocalTime time = from.toLocalTime().isBefore(OPENING) ? OPENING : from.toLocalTime();
        Duration remaining = amount;
        while (true) {
            if (isBusinessDay(day) && time.isBefore(CLOSING)) {
                Duration untilClosing = Duration.between(time, CLOSING);
                if (remaining.compareTo(untilClosing) <= 0) {
                    return day.atTime(time).atZone(ZONE).toInstant().plus(remaining);
                }
                remaining = remaining.minus(untilClosing);
            }
            day = day.plusDays(1);
            time = OPENING;
        }
    }

    /** Business time between two moments; zero if {@code end} is not after {@code start} (FS-02 R-04). */
    Duration businessTimeBetween(Instant start, Instant end) {
        ZonedDateTime from = start.atZone(ZONE);
        ZonedDateTime to = end.atZone(ZONE);
        Duration total = Duration.ZERO;
        for (LocalDate day = from.toLocalDate(); !day.isAfter(to.toLocalDate()); day = day.plusDays(1)) {
            ZonedDateTime opening = day.atTime(OPENING).atZone(ZONE);
            ZonedDateTime closing = day.atTime(CLOSING).atZone(ZONE);
            ZonedDateTime first = from.isAfter(opening) ? from : opening;
            ZonedDateTime last = to.isBefore(closing) ? to : closing;
            if (isBusinessDay(day) && first.isBefore(last)) {
                total = total.plus(Duration.between(first, last));
            }
        }
        return total;
    }

    /** Midnight at the start of the local day that contains {@code now}. */
    public Instant startOfDay(Instant now) {
        return now.atZone(ZONE).toLocalDate().atStartOfDay(ZONE).toInstant();
    }

    /** Midnight at the start of the Monday of the local week that contains {@code now}. */
    public Instant startOfWeek(Instant now) {
        return now.atZone(ZONE).toLocalDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                .atStartOfDay(ZONE).toInstant();
    }

    private boolean isBusinessDay(LocalDate day) {
        if (publicHolidays.contains(day)) {
            return false;
        }
        return day.getDayOfWeek() != DayOfWeek.SATURDAY && day.getDayOfWeek() != DayOfWeek.SUNDAY;
    }
}
