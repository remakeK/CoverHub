package com.group.cover_hub.musicbrainz.dto.other;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MusicBrainzRecording(
        UUID id,
        String title,
        Integer score,
        Integer length,
        Boolean video,
        String disambiguation,

        @JsonProperty("first-release-date")
        String firstReleaseDate,

        @JsonProperty("artist-credit")
        List<MusicBrainzArtistCredit> artistCredit
) {}