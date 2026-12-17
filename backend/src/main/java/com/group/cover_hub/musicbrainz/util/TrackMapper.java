package com.group.cover_hub.musicbrainz.util;

import com.group.cover_hub.common.model.entity.OriginalArtist;
import com.group.cover_hub.common.model.entity.OriginalTrack;
import com.group.cover_hub.musicbrainz.dto.response.ArtistResponse;
import com.group.cover_hub.musicbrainz.dto.response.OriginalTrackResponse;
import org.springframework.stereotype.Component;

@Component
public class TrackMapper {
    public  OriginalTrackResponse toOriginalTrackResponse(OriginalTrack track){
        OriginalArtist artist = track.getOriginalArtist();

        ArtistResponse artistResponse = new ArtistResponse(
                artist.getMusicBrainzId(),
                artist.getName()
        );

        return new OriginalTrackResponse(
                track.getId(),
                track.getTitle(),
                artistResponse,
                track.getStatus()
        );
    }
}
