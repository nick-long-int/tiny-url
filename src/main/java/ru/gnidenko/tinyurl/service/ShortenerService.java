package ru.gnidenko.tinyurl.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.gnidenko.tinyurl.repo.UrlRepository;

import java.security.SecureRandom;

@Service
@RequiredArgsConstructor
public class ShortenerService {

    @Value("${code-length}")
    private int codeLength;
    private final UrlRepository repository;
    private final SecureRandom secureRandom;

    private static final String BASE62 = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";

    public String shorten(String url) {
        String code;
        do {
            code = generateRandomCode(codeLength);
        } while (repository.findByShortUrl(code).isPresent());
        return code;
    }

    private String generateRandomCode(int codeLength) {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < codeLength; i++) {
            code.append(BASE62.charAt(secureRandom.nextInt(BASE62.length())));
        }
        return code.toString();
    }


}
