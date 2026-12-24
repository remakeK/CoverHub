package com.group.cover_hub.musicbrainz.dto.other;

import com.group.cover_hub.musicbrainz.dto.response.ArtistResponse;
import com.group.cover_hub.musicbrainz.util.TrackTitleNormalizer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.Collectors;

public record TrackKey(
        String artistKey,
        String normalizedTitle
) {
    public static TrackKey of(String title, List<ArtistResponse> artists) {
        String ids = artists.stream().map(a -> a.musicBrainzId().toString())
                .sorted().collect(Collectors.joining(","));
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(ids.getBytes(StandardCharsets.UTF_8));
            return new TrackKey(HexFormat.of().formatHex(digest), TrackTitleNormalizer.normalize(title));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
