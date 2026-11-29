package com.hostel.util;

import com.hostel.model.Complaint;

import java.time.LocalDate;

public class ValidationUtilTest {

    public static void main(String[] args) {
        testMobileValidation();
        testDescriptionValidation();
        testCategoryAndStatusValidation();
        testRollNoValidation();
        testHtmlEscaping();
        testComplaintOverdueAndClosed();
        System.out.println("All core model and validation checks passed.");
    }

    private static void testMobileValidation() {
        assertTrue(ValidationUtil.isValidMobile("9876543210"), "10 digits should be valid");
        assertTrue(ValidationUtil.isValidMobile(" 9876543210 "), "trimmed 10 digits should be valid");
        assertFalse(ValidationUtil.isValidMobile("987654321"), "9 digits should fail");
        assertFalse(ValidationUtil.isValidMobile("98765432101"), "11 digits should fail");
        assertFalse(ValidationUtil.isValidMobile("98765abc10"), "letters in mobile should fail");
        assertFalse(ValidationUtil.isValidMobile(null), "null mobile should fail");
    }

    private static void testDescriptionValidation() {
        assertTrue(ValidationUtil.isValidDescription("1234567890"), "10 chars should be valid");
        assertTrue(ValidationUtil.isValidDescription("Fan is not working in room A-101"), "long text should be valid");
        assertFalse(ValidationUtil.isValidDescription("Broken"), "short text should fail");
        assertFalse(ValidationUtil.isValidDescription("   short   "), "trimmed < 10 chars should fail");
        assertFalse(ValidationUtil.isValidDescription(null), "null description should fail");
    }

    private static void testCategoryAndStatusValidation() {
        assertTrue(ValidationUtil.isValidCategory("Electrical"), "Electrical valid");
        assertTrue(ValidationUtil.isValidCategory("Water"), "Water valid");
        assertTrue(ValidationUtil.isValidCategory("Cleaning"), "Cleaning valid");
        assertTrue(ValidationUtil.isValidCategory("Other"), "Other valid");
        assertFalse(ValidationUtil.isValidCategory("Plumbing"), "Unknown category invalid");

        assertTrue(ValidationUtil.isValidStatus("Open"), "Open valid");
        assertTrue(ValidationUtil.isValidStatus("In Progress"), "In Progress valid");
        assertTrue(ValidationUtil.isValidStatus("Closed"), "Closed valid");
        assertFalse(ValidationUtil.isValidStatus("Resolved"), "Unknown status invalid");
    }

    private static void testRollNoValidation() {
        assertTrue(ValidationUtil.isValidRollNo("21CS001"), "Valid roll no");
        assertTrue(ValidationUtil.isValidRollNo("CS-2024_01"), "Alphanumeric with dash/underscore valid");
        assertFalse(ValidationUtil.isValidRollNo("A"), "1 char too short");
        assertFalse(ValidationUtil.isValidRollNo("21CS 001"), "Spaces not allowed");
    }

    private static void testHtmlEscaping() {
        String raw = "<script>alert('xss' & \"test\")</script>";
        String expected = "&lt;script&gt;alert(&#39;xss&#39; &amp; &quot;test&quot;)&lt;/script&gt;";
        if (!expected.equals(HtmlUtil.esc(raw))) {
            throw new AssertionError("HTML escaping mismatch: " + HtmlUtil.esc(raw));
        }
        if (!"".equals(HtmlUtil.esc(null))) {
            throw new AssertionError("Null escape should return empty string");
        }
    }

    private static void testComplaintOverdueAndClosed() {
        Complaint overdue = new Complaint();
        overdue.setStatus("Open");
        overdue.setRaisedOn(LocalDate.now().minusDays(4));
        assertTrue(overdue.isOverdue(), "Open > 3 days should be overdue");
        assertFalse(overdue.isClosed(), "Open ticket should not be closed");

        Complaint recent = new Complaint();
        recent.setStatus("Open");
        recent.setRaisedOn(LocalDate.now().minusDays(3));
        assertFalse(recent.isOverdue(), "Open exactly 3 days should not be overdue");

        Complaint inProgressOld = new Complaint();
        inProgressOld.setStatus("In Progress");
        inProgressOld.setRaisedOn(LocalDate.now().minusDays(6));
        assertFalse(inProgressOld.isOverdue(), "In Progress should not be marked Open overdue");

        Complaint closed = new Complaint();
        closed.setStatus("Closed");
        closed.setRaisedOn(LocalDate.now().minusDays(5));
        closed.setClosedOn(LocalDate.now().minusDays(1));
        assertTrue(closed.isClosed(), "Closed status should report closed");
        assertFalse(closed.isOverdue(), "Closed ticket should not be overdue");
    }

    private static void assertTrue(boolean condition, String msg) {
        if (!condition) {
            throw new AssertionError("Expected true: " + msg);
        }
    }

    private static void assertFalse(boolean condition, String msg) {
        if (condition) {
            throw new AssertionError("Expected false: " + msg);
        }
    }
}
