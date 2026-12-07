package com.github.bizzareowl.loom.integrations.pipeline.execution;

public class InvalidIntegrationRequestURLException extends RuntimeException {
    public InvalidIntegrationRequestURLException(String message, Throwable throwable) {
        super(message, throwable);
    }
}
