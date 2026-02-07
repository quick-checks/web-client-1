package com.michalrys.wc.task;

import com.michalrys.wc.task.dto.MeteosourceResponse;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.DisposableServer;
import reactor.netty.http.server.HttpServer;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = {MeteosourceClientWebTestClientBootTest.TestConfig.class})
class MeteosourceClientWebTestClientBootTest {
    private static DisposableServer stubServer;
    private static final AtomicReference<String> capturedPath = new AtomicReference<>();

    @BeforeAll
    static void startStubServer() {
        stubServer = HttpServer.create()
                .port(0)
                .route(routes -> routes.get("/api/v1/free/point", (req, res) -> {
                    capturedPath.set(req.uri());
                    return res.status(200)
                            .header("Content-Type", "application/json")
                            .sendString(reactor.core.publisher.Mono.just(MOCK_RESPONSE_JSON));
                }))
                .bindNow();
    }

    @AfterAll
    static void stopStubServer() {
        if (stubServer != null) {
            stubServer.disposeNow();
        }
    }

    @DynamicPropertySource
    static void overrideMeteosourceUrl(DynamicPropertyRegistry registry) {
        String url = "http://localhost:" + stubServer.port() + "/api/v1/free/point";
        registry.add("meteosource.url", () -> url);
    }

    @Autowired
    MeteosourceClient meteosourceClient;

    @Test
    void shouldUseWebTestClientToValidateStubAndThenClientShouldDeserialize() {
        String baseUrl = "http://localhost:" + stubServer.port();

        // 1) WebTestClient is used here (your main goal)
        WebTestClient.bindToServer()
                .baseUrl(baseUrl)
                .build()
                .get()
                .uri("/api/v1/free/point")
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType("application/json")
                .expectBody()
                .jsonPath("$.hourly.data[0].date").isEqualTo("2026-02-07T04:00:00")
                .jsonPath("$.hourly.data[0].temperature").isEqualTo(0.5);

        // 2) Then test your client uses WebClient and maps correctly
        MeteosourceResponse response = meteosourceClient.fetch();

        assertThat(capturedPath.get()).isEqualTo("/api/v1/free/point");
        assertThat(response.hourly().data().get(0).date()).isEqualTo("2026-02-07T04:00:00");
        assertThat(response.hourly().data().get(0).temperature()).isEqualTo(0.5);
    }

    @Configuration
    static class TestConfig {
        @Bean
        WebClient.Builder webClientBuilder() {
            return WebClient.builder();
        }

        @Bean
        MeteosourceClient meteosourceClient(
                WebClient.Builder builder,
                @Value("${meteosource.url}") String url
        ) {
            return new MeteosourceClient(builder, url);
        }
    }

    private static final String MOCK_RESPONSE_JSON = """
            {
              "hourly": {
                "data": [
                  {
                    "date": "2026-02-07T04:00:00",
                    "temperature": 0.5
                  },
                  {
                    "date": "2026-02-07T05:00:00",
                    "temperature": 0.5
                  }
                ]
              }
            }
            """;
}
