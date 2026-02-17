package com.chakray.api_users.exception;

public class DuplicateEntityException extends RuntimeException {
    public DuplicateEntityException(String message) { super(message); }
}