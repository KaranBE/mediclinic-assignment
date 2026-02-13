package com.airtribe.meditrack.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Utility class for date formatting and parsing using java.time API.
 */
public final class DateUtil {

    public static final DateTimeFormatter DATE_FORMAT =
        DateTimeFormatter.ofPattern("dd-MM-yyyy");
    public static final DateTimeFormatter DATE_TIME_FORMAT =
        DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    public static final DateTimeFormatter CSV_DATE_FORMAT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private DateUtil() {
        // utility class
    }

    public static String formatDate(LocalDate date) {
        return date != null ? date.format(DATE_FORMAT) : "N/A";
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.format(DATE_TIME_FORMAT) : "N/A";
    }

    public static String formatForCSV(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.format(CSV_DATE_FORMAT) : "";
    }

    public static LocalDate parseDate(String dateStr) {
        try {
            return LocalDate.parse(dateStr, DATE_FORMAT);
        } catch (DateTimeParseException e) {
            System.out.println("⚠ Invalid date format. Expected dd-MM-yyyy: " + dateStr);
            return null;
        }
    }

    public static LocalDateTime parseDateTime(String dateTimeStr) {
        try {
            return LocalDateTime.parse(dateTimeStr, DATE_TIME_FORMAT);
        } catch (DateTimeParseException e) {
            System.out.println("⚠ Invalid date-time format. Expected dd-MM-yyyy HH:mm: " + dateTimeStr);
            return null;
        }
    }

    public static LocalDate parseCsvDate(String dateStr) {
        try {
            return LocalDate.parse(dateStr, CSV_DATE_FORMAT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static boolean isFutureDate(LocalDate date) {
        return date != null && date.isAfter(LocalDate.now());
    }

    public static boolean isFutureDateTime(LocalDateTime dateTime) {
        return dateTime != null && dateTime.isAfter(LocalDateTime.now());
    }
}
