package org.example;

import java.time.LocalDate;
import java.time.DayOfWeek;
import java.time.format.DateTimeFormatter;

public class DateUtility {
    private final LocalDate date;

    public DateUtility(LocalDate date) {
        this.date = date;
    }

    public DateUtility(int year, int month, int day) {
        this.date = LocalDate.of(year, month, day);
    }

    public LocalDate getDate() {
        return date;
    }

    public DateUtility addDays(int days) {
        return new DateUtility(date.plusDays(days));
    }

    public boolean isBefore(DateUtility other) {
        return date.isBefore(other.date);
    }

    public boolean isBeforeOrEqual(DateUtility other) {
        return date.isBefore(other.date) || date.isEqual(other.date);
    }

    public boolean isEqual(DateUtility other) {
        return date.isEqual(other.date);
    }

    public String toString() {
        return date.format(DateTimeFormatter.ISO_LOCAL_DATE);
    }

    public String getDayOfWeek() {
        return date.getDayOfWeek().toString();
    }

    public boolean isWeekend() {
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        return dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.FRIDAY;
    }

    public static DateUtility addWorkingDays(DateUtility startDate, int days) {
        DateUtility current = startDate;
        while (days > 0) {
            current = current.addDays(1);
            if (!current.isWeekend()) {
                days--;
            }
        }
        return current;
    }

    public static DateUtility skipToWeekday(DateUtility date) {
        DateUtility current = date;
        while (current.isWeekend()) {
            current = current.addDays(1);
        }
        return current;
    }
}