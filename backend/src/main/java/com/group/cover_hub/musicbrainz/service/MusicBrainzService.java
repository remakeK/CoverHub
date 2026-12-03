package com.group.cover_hub.musicbrainz.service;

import com.group.cover_hub.musicbrainz.dto.response.MusicBrainzSearchResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
@RequiredArgsConstructor
public class MusicBrainzService {
    private final RestClient musicBrainzRestClient;
    public MusicBrainzSearchResponse searchRecordings(
            String title,
            String artist
    ) {
        String query = "recording:\"" + title
                + "\" AND artist:\"" + artist + "\"";

        return musicBrainzRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/recording")
                        .queryParam("query", "{query}")
                        .queryParam("fmt", "json")
                        .queryParam("limit", 100)
                        .build(query))
                .retrieve()
                .body(MusicBrainzSearchResponse.class);
    }
}