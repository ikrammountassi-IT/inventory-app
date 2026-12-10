package com.groupe.inventory.exception;

public class DonneeInvalideException extends RuntimeException {
    public DonneeInvalideException(String message) {
        super(message);
    }
}