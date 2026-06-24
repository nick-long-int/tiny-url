package ru.gnidenko.tinyurl.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.gnidenko.tinyurl.dto.RequestDto;
import ru.gnidenko.tinyurl.dto.ResponseDto;
import ru.gnidenko.tinyurl.service.UrlService;

@RestController
@RequestMapping("/api/v1/url")
@RequiredArgsConstructor
public class UrlController {

    private final UrlService service;

    @PostMapping
    public ResponseDto createShortUrl(
        @Valid @RequestBody RequestDto requestDto
    ) {
        return service.createShortUrl(requestDto);
    }
}
