package ru.gnidenko.tinyurl.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import ru.gnidenko.tinyurl.model.Url;
import ru.gnidenko.tinyurl.repo.UrlRepository;

import java.time.Instant;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class RedirectControllerIntegrationTest extends AbstractContainerClass {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UrlRepository urlRepository;

    @Test
    void testRedirectWithValidShortCode() throws Exception {
        String shortCode = "abc123";
        String sourceUrl = "https://example.com/target";
        Url url = new Url();
        url.setShortUrl(shortCode);
        url.setSourceUrl(sourceUrl);
        urlRepository.save(url);

        mockMvc.perform(get("/r/" + shortCode))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl(sourceUrl));
    }

    @Test
    void testRedirectWithValidAlias() throws Exception {
        String alias = "myAlias";
        String sourceUrl = "https://example.com/target-alias";
        Url url = new Url();
        url.setShortUrl(alias);
        url.setAlias(alias);
        url.setSourceUrl(sourceUrl);
        urlRepository.save(url);

        mockMvc.perform(get("/r/" + alias))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl(sourceUrl));
    }

    @Test
    void testRedirectWithNonExistentCode() throws Exception {
        mockMvc.perform(get("/r/nonexistent"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.msg").exists());
    }

    @Test
    void testRedirectWithExpiredTtl() throws Exception {
        String shortCode = "expired";
        Url url = new Url();
        url.setShortUrl(shortCode);
        url.setSourceUrl("https://example.com/expired");
        url.setExpiryDate(Instant.now().minusSeconds(60));
        urlRepository.save(url);

        mockMvc.perform(get("/r/" + shortCode))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.msg").exists());
    }
}
