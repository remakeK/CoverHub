package com.group.cover_hub.musicbrainz.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.group.cover_hub.musicbrainz.dto.other.MusicBrainzArtistCredit;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RecordingDetails(String title, String annotation,
        @JsonProperty("artist-credit") List<MusicBrainzArtistCredit> artistCredit) {}
