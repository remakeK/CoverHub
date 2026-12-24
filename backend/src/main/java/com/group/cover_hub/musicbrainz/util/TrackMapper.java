package com.group.cover_hub.musicbrainz.util;

import java.util.List;
import com.group.cover_hub.common.model.entity.OriginalTrack;
import com.group.cover_hub.musicbrainz.dto.response.ArtistResponse;
import com.group.cover_hub.musicbrainz.dto.response.OriginalTrackResponse;
import org.springframework.stereotype.Component;

@Component
public class TrackMapper {
    public static List<ArtistResponse> artistsOf(OriginalTrack track) {
        return track.getOriginalArtists().stream()
                .map(artist -> new ArtistResponse(artist.getMusicBrainzId(), artist.getName()))
                .toList();
    }

    public OriginalTrackResponse toOriginalTrackResponse(OriginalTrack track){

        return new OriginalTrackResponse(
                track.getId(),
                track.getTitle(),
                track.getDescription(),
                artistsOf(track),
                track.getStatus()
        );
    }
}
