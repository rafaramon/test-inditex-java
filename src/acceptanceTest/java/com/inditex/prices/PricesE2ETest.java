package com.inditex.prices;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.intuit.karate.Results;
import com.intuit.karate.Runner;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PricesE2ETest {

    @LocalServerPort
    private int port;

    @Value("${security.api-key.secret}")
    private String secret;

    @Test
    void pricesApiFeatures() {
        Instant now = Instant.now();
        Results results = Runner.path("classpath:karate")
                .systemProperty("baseUrl", "http://localhost:" + port)
                .systemProperty("apiKey", TestApiKeys.issue(secret, now.plus(Duration.ofHours(1))))
                .systemProperty("expiredApiKey", TestApiKeys.issue(secret, now.minus(Duration.ofHours(1))))
                .outputCucumberJson(true)
                .reportDir("build/karate-reports")
                .parallel(1);

        assertEquals(0, results.getFailCount(), results.getErrorMessages());
    }
}
