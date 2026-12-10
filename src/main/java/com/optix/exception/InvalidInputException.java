package com.optix.exception;

/**
 * Thrown whenever data supplied to the service layer fails validation. Invalid input
 * (empty fields, bad e-mail/phone/username/password shape, duplicate account, etc).
 */
public class InvalidInputException extends Exception {

    private static final long serialVersionUID = 1L;

    public InvalidInputException(String message) {
        super(message);
    }
}
