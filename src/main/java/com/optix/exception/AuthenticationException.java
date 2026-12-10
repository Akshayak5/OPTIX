package com.optix.exception;

/**
 * Kept separate from InvalidInputException so the servlet layer can show a
 * different message ("wrong username/password" vs "please fix this field"). Login failure
 */
public class AuthenticationException extends Exception {

    private static final long serialVersionUID = 1L;

    public AuthenticationException(String message) {
        super(message);
    }
}
