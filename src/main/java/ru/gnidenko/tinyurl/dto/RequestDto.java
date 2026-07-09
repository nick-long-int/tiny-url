package ru.gnidenko.tinyurl.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.hibernate.validator.constraints.URL;

import java.time.Instant;

public record RequestDto(
    @NotBlank(message = "URL не может быть пустым")
    @URL(message = "Некорректный URL")
    String url,
    @Pattern(
        regexp = "^[a-zA-Z0-9_-]{3,20}$",
        message = "Алиас должен содержать от 3 до 20 латинских букв, цифр, '_' или '-'")
    String alias,
    @Future(message = "TTL должен быть в будущем")
    Instant ttl
) {
}
