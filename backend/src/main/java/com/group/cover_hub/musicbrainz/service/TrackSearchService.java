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
            String query,
            int page,
            int size
    ) {
        pageService.validate(page, size, SearchType.TRACKS);

        List<TrackSearchResponse> tracks = getTracks(query);

        return pageService.createResponse(page, size, tracks);
    }

    public List<TrackSearchResponse> getTracks(
            String query
    ) {
        SearchKey key = new SearchKey(normalizeQuery(query));

        log.info("Поиск результатов в кеше: {}", key);

        return searchCache.get(
                key,
                k -> fetchTracks(k.query())
        );
    }

    private List<TrackSearchResponse> fetchTracks(
            String query
    ) {
        String musicBrainzQuery = toMusicBrainzQuery(query);

        log.info(
                "Запрос к MusicBrainz: query={}",
                musicBrainzQuery
        );

        MusicBrainzSearchResponse response =
                musicBrainzService.searchRecordings(musicBrainzQuery);

        Map<TrackKey, TrackSearchResponse> uniqueTracks = new LinkedHashMap<>();

        for (MusicBrainzRecording recording : response.recordings()) {
            if (recording.title() == null || recording.title().isBlank()
                    || recording.artistCredit() == null || recording.artistCredit().isEmpty()) {
                continue;
            }

            MusicBrainzArtist mbArtist = recording.artistCredit().get(0).artist();

            if (mbArtist == null || mbArtist.id() == null) {
                continue;
            }

            String normalizedTitle = TrackTitleNormalizer.normalize(recording.title());

            TrackKey key = new TrackKey(mbArtist.id(), normalizedTitle);

            ArtistResponse artistResponse = new ArtistResponse(
                    mbArtist.id(),
                    mbArtist.name()
            );

            TrackSearchResponse trackResponse =
                    new TrackSearchResponse(
                            recording.title(),
                            artistResponse
                    );

            uniqueTracks.putIfAbsent(key, trackResponse);
        }

        return List.copyOf(uniqueTracks.values());
    }

    private String normalizeQuery(String value) {
        if (value == null || value.isBlank()) {
            throw new InvalidArgumentException(
                    "query",
                    "QUERY_REQUIRED",
                    "Строка поиска не может быть пустой"
            );
        }

        return value.strip()
                    .replaceAll("\\s+", " ")
                    .toLowerCase(Locale.ROOT)
                ;
    }

    private String toMusicBrainzQuery(String query) {
        int separatorIndex = query.indexOf(" - ");

        if (separatorIndex > 0
                && separatorIndex < query.length() - 3) {

            String artist = query.substring(0, separatorIndex);
            String title = query.substring(separatorIndex + 3);

            return phrase("recording", title)
                    + " AND "
                    + phrase("artist", artist);
        }

        List<String> conditions = new ArrayList<>();

        conditions.add(phrase("recording", query));
        conditions.add(phrase("artist", query));

        String[] words = query.split(" ");

        for (int i = 1; i < words.length; i++) {

            String artist = String.join(
                    " ",
                    Arrays.copyOfRange(words, 0, i)
            );

            String title = String.join(
                    " ",
                    Arrays.copyOfRange(words, i, words.length)
            );

            conditions.add(
                    "("
                            + phrase("artist", artist)
                            + " AND "
                            + phrase("recording", title)
                            + ")^2"
            );
        }

        return "(" + String.join(" OR ", conditions) + ")";
    }

    private String phrase(String field, String value) {
        String escapedValue = value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"");

        return field + ":\"" + escapedValue + "\"";
    }
}
