package com.github.bizzareowl.loom.integrations.pipeline.mapping;

public class InvalidRequestBody extends RuntimeException {
    public InvalidRequestBody(String message) {
        super(message);
    }
}
