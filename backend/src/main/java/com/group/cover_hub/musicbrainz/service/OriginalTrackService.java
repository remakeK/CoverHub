package com.group.cover_hub.musicbrainz.service;

import com.group.cover_hub.musicbrainz.dto.response.ArtistResponse;
import com.group.cover_hub.common.model.entity.OriginalArtist;
import com.group.cover_hub.common.model.entity.OriginalTrack;
import com.group.cover_hub.common.model.enums.OriginalTrackStatus;
import com.group.cover_hub.musicbrainz.dto.request.OriginalTrackRequest;
import com.group.cover_hub.musicbrainz.dto.response.OriginalTrackResponse;
import com.group.cover_hub.musicbrainz.util.TrackTitleNormalizer;
import com.group.cover_hub.common.repository.OriginalArtistRepository;
import com.group.cover_hub.common.repository.OriginalTrackRepository;
import com.group.cover_hub.common.service.CrudLookupService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OriginalTrackService {
    private final OriginalArtistRepository originalArtistRepository;
    private final OriginalTrackRepository originalTrackRepository;
    private final CrudLookupService crudLookupService;

    @Transactional
    public OriginalTrackResponse getTrackInfo(OriginalTrackRequest request){
        String normalizedTitle = TrackTitleNormalizer.normalize(request.title());

        OriginalTrack track = originalTrackRepository
                .findByOriginalArtist_MusicBrainzIdAndNormalizedTitle(
                        request.artistMusicBrainzId(),
                        normalizedTitle
                )
                .orElseGet(() -> createTrack(request));

        return toResponse(track);
    }

    private OriginalTrack createTrack(OriginalTrackRequest request){
        OriginalArtist artist = originalArtistRepository
                .findByMusicBrainzId(request.artistMusicBrainzId())
                .orElseGet(() -> createArtist(request));

        OriginalTrack track = new OriginalTrack();

        track.setOriginalArtist(artist);
        track.setStatus(OriginalTrackStatus.EMPTY);
        track.setTitle(
                TrackTitleNormalizer.cleanTitle(request.title())
        );
        track.setNormalizedTitle(
                TrackTitleNormalizer.normalize(request.title())
        );

        return originalTrackRepository.save(track);
    }

    private OriginalArtist createArtist(OriginalTrackRequest request){
        OriginalArtist artist = new OriginalArtist();

        artist.setName(request.artistName());
        artist.setMusicBrainzId(request.artistMusicBrainzId());

        return originalArtistRepository.save(artist);
    }

    @Transactional
    public OriginalTrackResponse getById(Long id) {
        OriginalTrack track = crudLookupService.findOriginalTrack(id);
        return toResponse(track);
    }

    @Transactional
    public void markInUse(OriginalTrack track){
        if (track.getStatus() == OriginalTrackStatus.EMPTY) {
            track.setStatus(OriginalTrackStatus.INUSE);
        }
    }

    private OriginalTrackResponse toResponse(OriginalTrack track){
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
