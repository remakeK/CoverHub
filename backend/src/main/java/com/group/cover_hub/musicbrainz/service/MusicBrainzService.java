package com.group.cover_hub.musicbrainz.service;

import com.group.cover_hub.common.exception.ExternalServiceException;
import com.group.cover_hub.musicbrainz.dto.response.MusicBrainzSearchResponse;
import com.group.cover_hub.musicbrainz.dto.response.RecordingDetails;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import java.util.UUID;


@Service
@Slf4j
@RequiredArgsConstructor
public class MusicBrainzService {

    private final RestClient musicBrainzRestClient;

    public RecordingDetails lookupRecording(UUID recordingId) {
        try {
            return musicBrainzRestClient.get()
                    .uri("/recording/{id}?inc=annotation+artists&fmt=json", recordingId)
                    .retrieve()
                    .body(RecordingDetails.class);
        } catch (RestClientException e) {
            log.warn("Не удалось получить аннотацию записи {}: {}", recordingId, e.getMessage());
            return null;
        }
    }

    public MusicBrainzSearchResponse searchRecordings(
            String query
    ) {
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
                    "Не удалось получить ответ от MusicBrainz",
                    e
            );
        }
    }
}
