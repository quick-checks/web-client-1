package com.michalrys.wc.task;

import com.michalrys.wc.task.dto.MeteosourceResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class MetoosourceClient {
    private final WebClient webClient;
    private final String url;

    public MetoosourceClient(
            WebClient.Builder builder,
            @Value("${meteosource.url}") String url) {
        this.webClient = builder.build();
        this.url = url;
    }

    public MeteosourceResponse fetch() {
        return webClient
                .get()
                .uri(url)
                .retrieve()
                .bodyToMono(MeteosourceResponse.class)
                .block();
    }
}
