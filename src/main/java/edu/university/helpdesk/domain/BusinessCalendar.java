package edu.university.helpdesk.domain;

import java.time.LocalDate;
import java.util.Set;

/**
 * Business time: Monday to Friday 08:30-17:30, Europe/Istanbul, except the given public holidays
 * (FS-02 R-01, A-08, A-13).
 */
record BusinessCalendar(Set<LocalDate> publicHolidays) {
}
