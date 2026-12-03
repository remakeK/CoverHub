package com.group.cover_hub.musicbrainz.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.group.cover_hub.model.dto.response.ArtistResponse;
import com.group.cover_hub.model.dto.response.PageResponse;
import com.group.cover_hub.musicbrainz.dto.response.TrackSearchResponse;
import com.group.cover_hub.musicbrainz.dto.other.SearchKey;
import com.group.cover_hub.musicbrainz.dto.other.TrackKey;
import com.group.cover_hub.musicbrainz.dto.other.MusicBrainzArtist;
import com.group.cover_hub.musicbrainz.dto.other.MusicBrainzRecording;
import com.group.cover_hub.musicbrainz.dto.response.MusicBrainzSearchResponse;
import com.group.cover_hub.musicbrainz.util.TrackTitleNormalizer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class TrackSearchService {
    private final MusicBrainzService musicBrainzService;

    @Value("${caffeine.max.size}")
    private int maxSize;
    @Value("${caffeine.duration-in-minute}")
    private int duration;

    private final Cache<SearchKey, List<TrackSearchResponse>> searchCache =
            Caffeine.newBuilder()
                    .maximumSize(maxSize)
                    .expireAfterWrite(Duration.ofMinutes(duration))
                    .build();

    public PageResponse<TrackSearchResponse> search(
            String title,
            String artist,
            int page,
            int size
    ){
        if (page < 0 || size < 1 || size > 100){
            throw new IllegalArgumentException(
                    "Некорректные параметры пагинации"
            );
        }

        List<TrackSearchResponse> tracks = getTracks(title, artist);

        int totalElements = tracks.size();

        int totalPages = (int) Math.ceil((double) totalElements / size);
        int fromIndex = (int) Math.min((long) page * size, totalElements);
        int toIndex = Math.min(fromIndex + size, totalElements);

        List<TrackSearchResponse> content =
                List.copyOf(tracks.subList(fromIndex, toIndex));

        return new PageResponse<>(
                content,
                page,
                size,
                totalElements,
                totalPages
        );
    }

    public List<TrackSearchResponse> getTracks(
            String title,
            String artist
    ) {
        SearchKey key = new SearchKey(
                normalizeQuery(title),
                normalizeQuery(artist)
        );

        log.info("Поиск результатов в кеше: {}", key);

        return searchCache.get(
                key,
                k -> fetchTracks(k.title(), k.artist())
        );
    }

    private List<TrackSearchResponse> fetchTracks(
            String title,
            String artist
    ) {
        log.info("Запрос к MusicBrainz: title={}, artist={}", title, artist);

        MusicBrainzSearchResponse response =
                musicBrainzService.searchRecordings(title, artist);

        Map<TrackKey, TrackSearchResponse> uniqueTracks = new LinkedHashMap<>();

        for (MusicBrainzRecording recording : response.recordings()) {
            if (recording.artistCredit() == null || recording.artistCredit().isEmpty()) {
                continue;
            }

            MusicBrainzArtist mbArtist = recording.artistCredit().get(0).artist();

            if (mbArtist == null || mbArtist.id() == null) {
                continue;
            }

            String cleanTitle = TrackTitleNormalizer.cleanTitle(recording.title());
            String normalizedTitle = TrackTitleNormalizer.normalize(recording.title());

            TrackKey key = new TrackKey(mbArtist.id(), normalizedTitle);

            ArtistResponse artistResponse = new ArtistResponse(
                    mbArtist.id(),
                    mbArtist.name()
            );

            TrackSearchResponse trackResponse =
                    new TrackSearchResponse(
                            cleanTitle,
                            artistResponse
                    );

            uniqueTracks.putIfAbsent(key, trackResponse);
        }

        return List.copyOf(uniqueTracks.values());
    }

    private String normalizeQuery(String value) {
        return value.strip()
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", " ");
    }
}