package com.group.cover_hub.musicbrainz.service;

import com.group.cover_hub.exception.ExternalServiceException;
import com.group.cover_hub.musicbrainz.dto.response.MusicBrainzSearchResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;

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

        try {
            MusicBrainzSearchResponse response = musicBrainzRestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/recording")
                            .queryParam("query", "{query}")
                            .queryParam("fmt", "json")
                            .queryParam("limit", 100)
                            .build(query))
                    .retrieve()
                    .body(MusicBrainzSearchResponse.class);

            if (response == null || response.recordings() == null) {
                throw new ExternalServiceException(
                        HttpStatus.BAD_GATEWAY,
                        "MUSICBRAINZ_BAD_RESPONSE",
                        "MusicBrainz вернул некорректный ответ",
                        null
                );
            }

            return response;

        } catch (HttpServerErrorException.ServiceUnavailable
                 | HttpClientErrorException.TooManyRequests e) {

            throw new ExternalServiceException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "MUSICBRAINZ_UNAVAILABLE",
                    "MusicBrainz временно недоступен. Попробуйте позже",
                    e
            );

        } catch (ResourceAccessException e) {

            throw new ExternalServiceException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "MUSICBRAINZ_CONNECTION_ERROR",
                    "Не удалось установить соединение с MusicBrainz",
                    e
            );

        }
    }
}