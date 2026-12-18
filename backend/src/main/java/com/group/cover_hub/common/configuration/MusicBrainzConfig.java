package com.group.cover_hub.common.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class MusicBrainzConfig {
    @Bean
    public RestClient musicBrainzClient(){
        SimpleClientHttpRequestFactory requestFactory =
                new SimpleClientHttpRequestFactory();

        requestFactory.setConnectTimeout(Duration.ofSeconds(5));
        requestFactory.setReadTimeout(Duration.ofSeconds(10));

        return RestClient.builder()
                .baseUrl("https://musicbrainz.org/ws/2")
                .requestFactory(requestFactory)
                .defaultHeader(
                        "User-Agent",
                        "CoverHub/1.0 (resistanceremake@gmail.com)"
                )
                .build();
    }
}
