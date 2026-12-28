package com.sosmoch.schadenflow.claim.exceptions;

public class InvalidClaimRequestException extends RuntimeException {
    public InvalidClaimRequestException(String message) {
        super(message);
    }
}
