package com.group.cover_hub.musicbrainz.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MusicBrainzSearchResponse(
        Integer count,
        Integer offset,
        List<MusicBrainzRecording> recordings
) {}