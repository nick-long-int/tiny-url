package ru.gnidenko.tinyurl.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import ru.gnidenko.tinyurl.service.UrlService;

@Controller
@RequiredArgsConstructor
public class RedirectController {

    private final UrlService urlService;

    @GetMapping("/r/{code}")
    public String redirect(@PathVariable String code) {
        String sourceUrl = urlService.getSourceUrl(code);
        return "redirect:" + sourceUrl;
    }
}
