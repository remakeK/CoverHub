package com.group.cover_hub.musicbrainz.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.group.cover_hub.musicbrainz.dto.other.MusicBrainzRecording;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MusicBrainzSearchResponse(
        Integer count,
        Integer offset,
        List<MusicBrainzRecording> recordings
) {}