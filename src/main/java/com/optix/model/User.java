package com.optix.model;

import java.io.Serializable;
import java.util.regex.Pattern;

/**
 * Core application entity.
 *
 * Phase 1 - Core Application Setup and Design:
 *  - identifies the user entity with attributes like username/password (plus the
 *    extra profile fields OPTIX collects on registration: full name, email, phone)
 *  - a proper class structure with multiple constructors and behaviour methods
 *  - basic validation logic implemented with plain Java string handling
 */
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^(?!.*\\.\\.)[A-Za-z0-9][A-Za-z0-9._%+-]{2,63}@([A-Za-z0-9]([A-Za-z0-9-]*[A-Za-z0-9])?\\.)+[A-Za-z]{2,6}$");

    /** Common typos of popular providers, rejected so mistyped addresses don't slip through. */
    private static final Pattern EMAIL_TYPO_PATTERN =
            Pattern.compile("@(gmial|gmai|gmal|gnail|gamil|gmail\\.co|gmail\\.con|gmail\\.om|gmail\\.cm|yahooo|yaho|hotmial|outlok)\\.", Pattern.CASE_INSENSITIVE);

    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[0-9]{10}$");

    /** Role constants. Everyone who self-registers is a plain USER; only the
     *  seeded account (or one promoted directly in the store) is ADMIN. */
    public static final String ROLE_USER = "USER";
    public static final String ROLE_ADMIN = "ADMIN";

    private String fullName;
    private String email;
    private String phone;
    private String username;
    private String password;
    private String role = ROLE_USER;

    /** No-arg constructor, required for simple object creation / frameworks. */
    public User() {
    }

    /** Convenience constructor used internally once a username has been derived. */
    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    /** Full constructor used by the registration flow. Always creates a regular user. */
    public User(String fullName, String email, String phone, String username, String password) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.username = username;
        this.password = password;
        this.role = ROLE_USER;
    }

    /** Full constructor with an explicit role, used for seeding privileged accounts. */
    public User(String fullName, String email, String phone, String username, String password, String role) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    // ---------------------------------------------------------------------
    // Getters and setters
    // ---------------------------------------------------------------------

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    /** Convenience check used by servlets/filters to gate admin-only pages. */
    public boolean isAdmin() {
        return ROLE_ADMIN.equalsIgnoreCase(role);
    }

    // ---------------------------------------------------------------------
    // Basic validation logic (string handling) - Phase 1
    // ---------------------------------------------------------------------

    /** A name should not be empty and should contain only letters/spaces. */
    public static boolean isValidFullName(String fullName) {
        if (fullName == null) {
            return false;
        }
        String trimmed = fullName.trim();
        return trimmed.length() >= 2 && trimmed.matches("[A-Za-z ]+");
    }

    /** Simple RFC-lite e-mail shape check done with String/regex handling. */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        String e = email.trim();
        if (e.toLowerCase().matches(".*@gmail\\.(co|con|om|cm)$") || EMAIL_TYPO_PATTERN.matcher(e).find()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(e).matches();
    }

    /** Expects a plain 10 digit Indian mobile number, no symbols. */
    public static boolean isValidPhone(String phone) {
        if (phone == null) {
            return false;
        }
        return PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    /** Username: 4-20 chars, letters/digits/underscore only, no leading digit. */
    public static boolean isValidUsername(String username) {
        if (username == null) {
            return false;
        }
        String trimmed = username.trim();
        return trimmed.matches("^[A-Za-z][A-Za-z0-9_]{3,19}$");
    }

    /** Password: 8-64 chars with an uppercase, a lowercase, a digit and a special character; no spaces. */
    public static boolean isValidPassword(String password) {
        if (password == null || password.length() < 8 || password.length() > 64) {
            return false;
        }
        boolean upper = false, lower = false, digit = false, special = false;
        for (char c : password.toCharArray()) {
            if (Character.isWhitespace(c)) {
                return false;
            }
            if (Character.isUpperCase(c)) upper = true;
            else if (Character.isLowerCase(c)) lower = true;
            else if (Character.isDigit(c)) digit = true;
            else special = true;
        }
        return upper && lower && digit && special;
    }

    @Override
    public String toString() {
        return "User{" +
                "fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", username='" + username + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        User user = (User) o;
        return username != null && username.equalsIgnoreCase(user.username);
    }

    @Override
    public int hashCode() {
        return username == null ? 0 : username.toLowerCase().hashCode();
    }
}