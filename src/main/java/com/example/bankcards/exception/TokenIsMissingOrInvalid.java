package com.example.bankcards.exception;

public class TokenIsMissingOrInvalid extends RuntimeException {
  public TokenIsMissingOrInvalid(String message) {
    super(message);
  }
}
