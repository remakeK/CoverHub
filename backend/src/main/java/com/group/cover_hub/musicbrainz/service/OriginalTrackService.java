package com.group.cover_hub.musicbrainz.service;

import com.group.cover_hub.exception.ResourceNotFoundException;
import com.group.cover_hub.model.dto.response.ArtistResponse;
import com.group.cover_hub.model.entity.OriginalArtist;
import com.group.cover_hub.model.entity.OriginalTrack;
import com.group.cover_hub.model.enums.OriginalTrackStatus;
import com.group.cover_hub.musicbrainz.dto.request.OriginalTrackRequest;
import com.group.cover_hub.musicbrainz.dto.response.OriginalTrackResponse;
import com.group.cover_hub.musicbrainz.util.TrackTitleNormalizer;
import com.group.cover_hub.repository.OriginalArtistRepository;
import com.group.cover_hub.repository.OriginalTrackRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OriginalTrackService {
    private final OriginalArtistRepository originalArtistRepository;
    private final OriginalTrackRepository originalTrackRepository;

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
    public OriginalTrackResponse getById(Long id){
        OriginalTrack track = originalTrackRepository
                .findById(id)
                .orElseThrow(
                        () -> new ResourceNotFoundException(
                                "Композиция не найдена: " + id
                        )
                );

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
