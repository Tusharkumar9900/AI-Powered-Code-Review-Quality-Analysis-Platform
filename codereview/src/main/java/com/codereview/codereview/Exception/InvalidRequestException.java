package com.codereview.codereview.Exception;

public class InvalidRequestException extends RuntimeException {
    public InvalidRequestException(String message) {
        super(message);
    }
      public InvalidRequestException(String message, Throwable cause) {
        super(message, cause);
    }
}
