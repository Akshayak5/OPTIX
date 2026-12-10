package com.optix.service.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

import com.optix.exception.AuthenticationException;
import com.optix.exception.InvalidInputException;
import com.optix.model.User;
import com.optix.service.UserOperations;
import com.optix.util.DatabaseConnection;

public class UserOperationsImpl implements UserOperations {

    @Override
    public User register(
            String fullName,
            String email,
            String phone,
            String username,
            String password)
            throws InvalidInputException {

        // -----------------------------
        // Validation
        // -----------------------------

        if (fullName == null || fullName.trim().isEmpty()) {
            throw new InvalidInputException("Full name is required.");
        }

        if (!User.isValidFullName(fullName)) {
            throw new InvalidInputException(
                    "Full name should contain letters only.");
        }

        if (email == null || email.trim().isEmpty()) {
            throw new InvalidInputException("Email address is required.");
        }

        if (!User.isValidEmail(email)) {
            throw new InvalidInputException(
                    "Please enter a valid email address (for example name@gmail.com).");
        }

        if (phone == null || phone.trim().isEmpty()) {
            throw new InvalidInputException("Phone number is required.");
        }

        if (!User.isValidPhone(phone)) {
            throw new InvalidInputException(
                    "Phone number must be exactly 10 digits.");
        }

        if (username == null || username.trim().isEmpty()) {
            throw new InvalidInputException("Username is required.");
        }

        if (!User.isValidUsername(username)) {
            throw new InvalidInputException(
                    "Username must be 4-20 characters, start with a letter, "
                    + "and use only letters, digits or underscore.");
        }

        if (password == null || password.isEmpty()) {
            throw new InvalidInputException("Password is required.");
        }

        if (!User.isValidPassword(password)) {
            throw new InvalidInputException(
                    "Password must be at least 8 characters and include an uppercase letter, "
                    + "a lowercase letter, a number and a special character (e.g. @ # $ !), with no spaces.");
        }

        fullName = fullName.trim();
        email = email.trim();
        phone = phone.trim();
        username = username.trim();

        // -----------------------------
        // Check duplicates
        // -----------------------------

        String duplicateSql =
                "SELECT username, email, phone "
                + "FROM users "
                + "WHERE LOWER(username) = LOWER(?) "
                + "OR LOWER(email) = LOWER(?) "
                + "OR phone = ?";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement ps =
                    connection.prepareStatement(duplicateSql)
        ) {

            ps.setString(1, username);
            ps.setString(2, email);
            ps.setString(3, phone);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String existingUsername =
                            rs.getString("username");

                    String existingEmail =
                            rs.getString("email");

                    String existingPhone =
                            rs.getString("phone");

                    if (existingUsername != null
                            && existingUsername.equalsIgnoreCase(username)) {
                        throw new InvalidInputException(
                                "That username is already taken.");
                    }

                    if (existingEmail != null
                            && existingEmail.equalsIgnoreCase(email)) {
                        throw new InvalidInputException(
                                "An account with this email already exists.");
                    }

                    if (existingPhone != null
                            && existingPhone.equals(phone)) {
                        throw new InvalidInputException(
                                "An account with this phone number already exists.");
                    }
                }
            }

        } catch (InvalidInputException e) {
            throw e;

        } catch (SQLException e) {
            throw new InvalidInputException(
                    "Unable to check the database: " + e.getMessage());
        }

        // -----------------------------
        // Insert user into MySQL
        // -----------------------------

        String insertSql =
                "INSERT INTO users "
                + "(full_name, email, phone, username, password, role) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement ps =
                    connection.prepareStatement(insertSql)
        ) {

            ps.setString(1, fullName);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setString(4, username);
            ps.setString(5, password);
            ps.setString(6, User.ROLE_USER);

            ps.executeUpdate();

        } catch (SQLIntegrityConstraintViolationException e) {

            throw new InvalidInputException(
                    "An account with those details already exists.");

        } catch (SQLException e) {

            throw new InvalidInputException(
                    "Unable to create the account: " + e.getMessage());
        }

        // Return the same user that was stored in MySQL.
        return new User(
                fullName,
                email,
                phone,
                username,
                password,
                User.ROLE_USER
        );
    }

    @Override
    public User authenticate(
            String username,
            String password)
            throws InvalidInputException, AuthenticationException {

        if (username == null || username.trim().isEmpty()) {
            throw new InvalidInputException(
                    "Please enter your username, email or phone.");
        }

        if (password == null || password.isEmpty()) {
            throw new InvalidInputException(
                    "Please enter your password.");
        }

        String loginValue = username.trim();

        String sql =
                "SELECT id, full_name, email, phone, username, "
                + "password, role "
                + "FROM users "
                + "WHERE LOWER(username) = LOWER(?) "
                + "OR LOWER(email) = LOWER(?) "
                + "OR phone = ? "
                + "LIMIT 1";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement ps =
                    connection.prepareStatement(sql)
        ) {

            ps.setString(1, loginValue);
            ps.setString(2, loginValue);
            ps.setString(3, loginValue);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new AuthenticationException(
                            "Incorrect username/email or password.");
                }

                String storedPassword =
                        rs.getString("password");

                if (storedPassword == null
                        || !storedPassword.equals(password)) {
                    throw new AuthenticationException(
                            "Incorrect username/email or password.");
                }

                return mapUser(rs);
            }

        } catch (AuthenticationException e) {
            throw e;

        } catch (SQLException e) {
            throw new AuthenticationException(
                    "Unable to connect to the database.");
        }
    }

    @Override
    public User findByUsername(String username) {

        if (username == null || username.trim().isEmpty()) {
            return null;
        }

        String sql =
                "SELECT id, full_name, email, phone, username, "
                + "password, role "
                + "FROM users "
                + "WHERE LOWER(username) = LOWER(?) "
                + "LIMIT 1";

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement ps =
                    connection.prepareStatement(sql)
        ) {

            ps.setString(1, username.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapUser(rs);
                }
            }

        } catch (SQLException e) {
            // Keep interface contract simple; callers receive null.
        }

        return null;
    }

    private User mapUser(ResultSet rs) throws SQLException {

        return new User(
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("role")
        );
    }
}