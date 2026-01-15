package io.testomat.junit5.api;

public class TestomatApiException extends Exception {
    public TestomatApiException(String message) {
        super(message);
    }

    public TestomatApiException(String message, Throwable cause) {
        super(message, cause);
    }
}