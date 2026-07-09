package ru.gnidenko.tinyurl.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import ru.gnidenko.tinyurl.dto.RequestDto;
import ru.gnidenko.tinyurl.model.Url;
import ru.gnidenko.tinyurl.repo.UrlRepository;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UrlControllerIntegrationTest extends AbstractContainerClass {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UrlRepository urlRepository;

    private final String baseUrl = "/api/v1/url";
    private final String shortUrlPrefix = "http://localhost:8080/r/";

    @Test
    void createShortUrlSuccessfully() throws Exception {
        RequestDto request = new RequestDto("https://example.com/very-long-url", null, null);

        String responseJson = mockMvc.perform(post(baseUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.shortUrl").exists())
            .andExpect(jsonPath("$.alias").isEmpty())
            .andReturn()
            .getResponse()
            .getContentAsString();

        String shortUrl = objectMapper.readTree(responseJson).get("shortUrl").asText();
        assertThat(shortUrl).startsWith(shortUrlPrefix);
        Url saved = urlRepository.findByShortUrl(shortUrl.substring(shortUrlPrefix.length())).orElseThrow();
        assertThat(saved.getSourceUrl()).isEqualTo(request.url());
        assertThat(saved.getAlias()).isNull();
    }

    @Test
    void createShortUrlWithAliasSuccessfully() throws Exception {
        String alias = "testAlias";
        RequestDto request = new RequestDto("https://example.com/another", alias, null);

        mockMvc.perform(post(baseUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.shortUrl").value(shortUrlPrefix + alias))
            .andExpect(jsonPath("$.alias").value(alias));

        Url saved = urlRepository.findByAlias(alias).orElseThrow();
        assertThat(saved.getSourceUrl()).isEqualTo(request.url());
        assertThat(saved.getShortUrl()).isEqualTo(alias);
    }

    @Test
    void createShortUrlWithAliasWhichExists() throws Exception {
        String alias = "duplicate";
        Url existing = new Url();
        existing.setSourceUrl("https://example.com/first");
        existing.setAlias(alias);
        existing.setShortUrl(alias);
        urlRepository.save(existing);

        RequestDto request = new RequestDto("https://example.com/second", alias, null);

        mockMvc.perform(post(baseUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.msg").value(org.hamcrest.Matchers.containsString("already exist")));
    }

    @Test
    void createShortUrlWithIncorrectUrl() throws Exception {
        RequestDto request = new RequestDto("not-a-url", null, null);

        mockMvc.perform(post(baseUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.url").exists());
    }

    @Test
    void createShortUrlWithInvalidAliasPattern() throws Exception {
        RequestDto request = new RequestDto("https://example.com", "invalid_alia$", null);

        mockMvc.perform(post(baseUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.alias").exists());
    }

    @Test
    void createShortUrlWithExistingSourceUrl() throws Exception {
        String source = "https://example.com/existing";
        String shortCode = "exist";
        Url existing = new Url();
        existing.setSourceUrl(source);
        existing.setShortUrl(shortCode);
        urlRepository.save(existing);

        RequestDto request = new RequestDto(source, null, null);

        mockMvc.perform(post(baseUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.shortUrl").value(shortUrlPrefix + shortCode))
            .andExpect(jsonPath("$.alias").isEmpty());

        long count = urlRepository.count();
        assertThat(count).isEqualTo(1);
    }

    @Test
    void createShortUrlWithTtlInPast() throws Exception {
        RequestDto request = new RequestDto(
            "https://example.com/past-ttl",
            null,
            Instant.now().minusSeconds(3600)
        );

        mockMvc.perform(post(baseUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.ttl").exists());
    }
}