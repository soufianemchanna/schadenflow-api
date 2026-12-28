package com.sosmoch.schadenflow.claim.exceptions;

public class ClaimNotFoundException extends RuntimeException {
  public ClaimNotFoundException(String message) {
    super(message);
  }
}
