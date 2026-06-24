package ru.gnidenko.tinyurl.dto;

public record ResponseDto(
    String shortUrl,
    String alias
) {
}
