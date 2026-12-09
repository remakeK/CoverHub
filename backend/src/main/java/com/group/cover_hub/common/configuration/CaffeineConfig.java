package com.group.cover_hub.common.configuration;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.group.cover_hub.musicbrainz.dto.other.SearchKey;
import com.group.cover_hub.musicbrainz.dto.response.TrackSearchResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.List;

@Configuration
public class CaffeineConfig {

    @Bean
    public Cache<SearchKey, List<TrackSearchResponse>> searchCache(
            @Value("${caffeine.max.size}") int maxSize,
            @Value("${caffeine.duration-in-minute}") int duration
    ){
        return Caffeine.newBuilder()
                .maximumSize(maxSize)
                .expireAfterWrite(Duration.ofMinutes(duration))
                .build();
    }
}
