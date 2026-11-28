package com.github.bizzareowl.loom.integrations.pipeline.mapping;

public class InvalidRequestBodyException extends RuntimeException {
    public InvalidRequestBodyException(String message) {
        super(message);
    }
}
