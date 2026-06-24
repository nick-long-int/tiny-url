package ru.gnidenko.tinyurl.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import ru.gnidenko.tinyurl.dto.RequestDto;
import ru.gnidenko.tinyurl.dto.ResponseDto;
import ru.gnidenko.tinyurl.exception.AliasAlreadyExistException;
import ru.gnidenko.tinyurl.exception.NotFoundException;
import ru.gnidenko.tinyurl.model.Url;
import ru.gnidenko.tinyurl.repo.UrlRepository;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UrlService {

    private final UrlRepository repository;
    private final ShortenerService shortener;

    @Transactional(
        isolation = Isolation.READ_COMMITTED,
        propagation = Propagation.REQUIRES_NEW
    )
    public ResponseDto createShortUrl(RequestDto requestDto) {

        Optional<Url> url = repository.findBySourceUrl(requestDto.url());
        if (url.isPresent()) {
            Url existingUrl = url.get();
            return new ResponseDto(existingUrl.getShortUrl(), existingUrl.getAlias());
        }

        Url newUrl = new Url();
        newUrl.setSourceUrl(requestDto.url());
        newUrl.setExpiryDate(requestDto.ttl());

        if (requestDto.alias() != null && !requestDto.alias().isBlank()) {
            if (repository.existsByAlias(requestDto.alias())) {
                throw new AliasAlreadyExistException(requestDto.alias() + " already exist");
            }

            newUrl.setAlias(requestDto.alias());
            newUrl.setShortUrl(requestDto.alias());
            repository.save(newUrl);
            return new ResponseDto(newUrl.getShortUrl(), newUrl.getAlias());
        }

        String shortUrl = shortener.shorten(requestDto.url());
        newUrl.setShortUrl(shortUrl);
        repository.save(newUrl);

        return new ResponseDto(newUrl.getShortUrl(), newUrl.getAlias());
    }

    @Transactional(readOnly = true)
    public String getSourceUrl(String url) {
        return repository.findByShortUrl(url)
            .orElseThrow(() -> new NotFoundException(url))
            .getSourceUrl();
    }
}
