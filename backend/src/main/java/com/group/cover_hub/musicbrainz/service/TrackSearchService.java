package com.group.cover_hub.musicbrainz.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.group.cover_hub.common.exception.InvalidArgumentException;
import com.group.cover_hub.common.model.enums.SearchType;
import com.group.cover_hub.common.service.PageService;
import com.group.cover_hub.musicbrainz.dto.response.ArtistResponse;
import com.group.cover_hub.common.model.dto.response.PageResponse;
import com.group.cover_hub.musicbrainz.dto.response.TrackSearchResponse;
import com.group.cover_hub.musicbrainz.dto.other.SearchKey;
import com.group.cover_hub.musicbrainz.dto.other.TrackKey;
import com.group.cover_hub.musicbrainz.dto.other.MusicBrainzArtist;
import com.group.cover_hub.musicbrainz.dto.other.MusicBrainzRecording;
import com.group.cover_hub.musicbrainz.dto.response.MusicBrainzSearchResponse;
import com.group.cover_hub.musicbrainz.util.TrackTitleNormalizer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class TrackSearchService {
    private final MusicBrainzService musicBrainzService;
    private final PageService pageService;

    private final Cache<SearchKey, List<TrackSearchResponse>> searchCache;

    public PageResponse<TrackSearchResponse> search(
            String title,
            String artist,
            int page,
            int size
    ) {
        pageService.validate(page, size, SearchType.TRACKS);

        List<TrackSearchResponse> tracks = getTracks(title, artist);

        return pageService.createResponse(page, size, tracks);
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
