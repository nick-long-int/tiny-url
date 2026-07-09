package ru.gnidenko.tinyurl.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import ru.gnidenko.tinyurl.dto.RequestDto;
import ru.gnidenko.tinyurl.dto.ResponseDto;
import ru.gnidenko.tinyurl.exception.AliasAlreadyExistException;
import ru.gnidenko.tinyurl.exception.NotFoundException;
import ru.gnidenko.tinyurl.model.Url;
import ru.gnidenko.tinyurl.repo.UrlRepository;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UrlServiceTest {

    @Mock
    private UrlRepository repository;

    @Mock
    private ShortenerService shortener;

    @InjectMocks
    private UrlService urlService;

    private final String sourceUrl = "https://example.com/long-url";
    private final String shortCode = "abc123";
    private final String alias = "myalias";
    private final String prefix = "http://localhost:8080/r/";
    private final Instant ttl = Instant.now().plusSeconds(3600);

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(urlService, "prefix", prefix);
    }

    @Test
    void createShortUrlWhenShortUrlExists() {

        RequestDto request = new RequestDto(sourceUrl, null, null);
        Url existingUrl = new Url(1L, sourceUrl, shortCode, null, null);
        when(repository.findBySourceUrl(sourceUrl)).thenReturn(Optional.of(existingUrl));

        ResponseDto response = urlService.createShortUrl(request);

        assertThat(response.shortUrl()).isEqualTo(prefix + shortCode);
        assertThat(response.alias()).isNull();
        verify(repository, never()).save(any());
        verify(shortener, never()).shorten(any());
    }

    @Test
    void createShortUrl() {
        RequestDto request = new RequestDto(sourceUrl, null, ttl);
        when(repository.findBySourceUrl(sourceUrl)).thenReturn(Optional.empty());
        when(shortener.shorten(sourceUrl)).thenReturn(shortCode);

        ResponseDto response = urlService.createShortUrl(request);

        assertThat(response.shortUrl()).isEqualTo(prefix + shortCode);
        assertThat(response.alias()).isNull();

        verify(repository).save(argThat(url ->
            url.getSourceUrl().equals(sourceUrl) &&
                url.getShortUrl().equals(shortCode) &&
                url.getExpiryDate().equals(ttl) &&
                url.getAlias() == null
        ));
        verify(shortener).shorten(sourceUrl);
    }

    @Test
    void createShortUrlWhenAliasProvided() {
        RequestDto request = new RequestDto(sourceUrl, alias, ttl);
        when(repository.findBySourceUrl(sourceUrl)).thenReturn(Optional.empty());
        when(repository.existsByAlias(alias)).thenReturn(false);

        ResponseDto response = urlService.createShortUrl(request);

        assertThat(response.shortUrl()).isEqualTo(prefix + alias);
        assertThat(response.alias()).isEqualTo(alias);

        verify(repository).save(argThat(url ->
            url.getSourceUrl().equals(sourceUrl) &&
                url.getShortUrl().equals(alias) &&
                url.getAlias().equals(alias) &&
                url.getExpiryDate().equals(ttl)
        ));
        verify(shortener, never()).shorten(any());
    }

    @Test
    void createShortUrlWhenAliasAlreadyExists() {
        RequestDto request = new RequestDto(sourceUrl, alias, ttl);
        when(repository.findBySourceUrl(sourceUrl)).thenReturn(Optional.empty());
        when(repository.existsByAlias(alias)).thenReturn(true);

        assertThatThrownBy(() -> urlService.createShortUrl(request))
            .isInstanceOf(AliasAlreadyExistException.class)
            .hasMessageContaining(alias);

        verify(repository, never()).save(any());
        verify(shortener, never()).shorten(any());
    }

    @Test
    void createShortUrlWhenAliasIsBlank() {
        RequestDto request = new RequestDto(sourceUrl, "   ", ttl);
        when(repository.findBySourceUrl(sourceUrl)).thenReturn(Optional.empty());
        when(shortener.shorten(sourceUrl)).thenReturn(shortCode);

        ResponseDto response = urlService.createShortUrl(request);

        assertThat(response.shortUrl()).isEqualTo(prefix + shortCode);
        assertThat(response.alias()).isNull();
        verify(repository).save(any());
        verify(shortener).shorten(sourceUrl);
    }

    @Test
    void getSourceUrlWhenShortUrlExists() {
        Url url = new Url(1L, sourceUrl, shortCode, null, null);
        when(repository.findByShortUrl(shortCode)).thenReturn(Optional.of(url));

        String result = urlService.getSourceUrl(shortCode);

        assertThat(result).isEqualTo(sourceUrl);
    }

    @Test
    void getSourceUrlWhenShortUrlNotFound() {
        when(repository.findByShortUrl("unknown")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> urlService.getSourceUrl("unknown"))
            .isInstanceOf(NotFoundException.class)
            .hasMessageContaining("unknown");
    }

    @Test
    void getSourceUrlWhenExpired() {
        Url url = new Url(1L, sourceUrl, shortCode, null, Instant.now().minusSeconds(60));
        when(repository.findByShortUrl(shortCode)).thenReturn(Optional.of(url));

        assertThatThrownBy(() -> urlService.getSourceUrl(shortCode))
            .isInstanceOf(NotFoundException.class)
            .hasMessageContaining(shortCode);
    }
}