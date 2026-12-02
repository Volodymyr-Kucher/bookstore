package com.ua.bookstore.web.dto;

import java.util.List;

/**
 * Структурована відповідь про помилку (єдиний формат для всіх помилок API).
 */
public record ErrorResponse(
        int status,
        String error,
        String message,
        List<String> details
) {
    public ErrorResponse(int status, String error, String message) {
        this(status, error, message, List.of());
    }
}
