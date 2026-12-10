package com.optix.service;

import com.optix.exception.AuthenticationException;
import com.optix.exception.InvalidInputException;
import com.optix.model.User;

/**
 * Phase 2
 * registration (with validation) and authentication (login).
 */
public interface UserOperations {

    /**
     * Validates the supplied fields and creates a new account.
     *
     * @throws InvalidInputException if any field is missing/malformed or the
     *                                username/e-mail is already registered
     */
    User register(String fullName, String email, String phone, String username, String password)
            throws InvalidInputException;

    /**
     * Checks a username/password pair against stored accounts.
     *
     * @throws InvalidInputException  if the fields are empty/malformed
     * @throws AuthenticationException if the credentials do not match a known account
     */
    User authenticate(String username, String password)
            throws InvalidInputException, AuthenticationException;

    /** Looks up an account by username, without exposing the password. */
    User findByUsername(String username);
}
