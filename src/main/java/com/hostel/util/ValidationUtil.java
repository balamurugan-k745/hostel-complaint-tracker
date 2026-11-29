package com.hostel.util;

import java.util.List;

public final class ValidationUtil {

    public static final List<String> CATEGORIES = List.of("Electrical", "Water", "Cleaning", "Other");
    public static final List<String> STATUSES = List.of("Open", "In Progress", "Closed");

    private ValidationUtil() {
    }

    public static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidRollNo(String rollNo) {
        String cleaned = trim(rollNo);
        return cleaned.matches("[A-Za-z0-9_-]{2,20}");
    }

    public static boolean isValidRoomNo(String roomNo) {
        String cleaned = trim(roomNo);
        return !cleaned.isEmpty() && cleaned.length() <= 20;
    }

    public static boolean isValidMobile(String mobile) {
        String cleaned = trim(mobile);
        return cleaned.matches("\\d{10}");
    }

    public static boolean isValidDescription(String description) {
        String cleaned = trim(description);
        return cleaned.length() >= 10;
    }

    public static boolean isValidCategory(String category) {
        return category != null && CATEGORIES.contains(category.trim());
    }

    public static boolean isValidStatus(String status) {
        return status != null && STATUSES.contains(status.trim());
    }
}
