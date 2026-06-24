package ru.gnidenko.tinyurl.exception;

import java.time.Instant;

public record ExceptionDto(
    String msg,
    Instant time,
    int code
) {
}
