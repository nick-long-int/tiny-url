package ru.gnidenko.tinyurl.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ru.gnidenko.tinyurl.model.Url;

import java.util.Optional;

@Repository
public interface UrlRepository extends JpaRepository<Url, Long> {

    Optional<Url> findBySourceUrl(String sourceUrl);
    Optional<Url> findByShortUrl(String shortUrl);
    Optional<Url> findByAlias(String alias);
    boolean existsByAlias(String alias);

    @Modifying
    @Query("DELETE FROM Url u WHERE u.expiryDate IS NOT NULL AND u.expiryDate < CURRENT_TIMESTAMP")
    void deleteExpired();
}
