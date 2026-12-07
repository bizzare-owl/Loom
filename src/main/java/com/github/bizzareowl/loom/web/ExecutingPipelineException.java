package com.github.bizzareowl.loom.web;

public class ExecutingPipelineException extends RuntimeException {
    public ExecutingPipelineException(String message, Throwable e) {
        super(message, e);
    }
}
