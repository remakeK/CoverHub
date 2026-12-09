package com.group.cover_hub.common.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class MusicBrainzConfig {
    @Bean
    public RestClient musicBrainzClient(){
        return RestClient.builder()
                .baseUrl("https://musicbrainz.org/ws/2")
                .defaultHeader(
                        "User-Agent",
                        "CoverHub/1.0 (resistanceremake@gmail.com)"
                )
                .build();
    }
}
