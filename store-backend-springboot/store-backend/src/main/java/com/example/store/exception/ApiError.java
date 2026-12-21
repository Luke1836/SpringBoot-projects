package com.example.store.exception;

import java.util.List;

public record ApiError(int status, String error, String message, List<?> details) {}
