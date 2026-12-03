package com.group.cover_hub.musicbrainz.dto.other;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MusicBrainzArtistCredit(
        String name,
        MusicBrainzArtist artist
) {}
