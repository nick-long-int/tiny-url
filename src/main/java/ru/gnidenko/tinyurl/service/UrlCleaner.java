package ru.gnidenko.tinyurl.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.gnidenko.tinyurl.repo.UrlRepository;

@Component
@RequiredArgsConstructor
public class UrlCleaner {

    private final UrlRepository urlRepository;

    @Transactional
    @Scheduled(cron = "0 0 0 * * *")
    public void cleanAtMidnight() {
        urlRepository.deleteExpired();
    }
}
