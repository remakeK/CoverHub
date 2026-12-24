package com.group.cover_hub.musicbrainz.service;

import com.group.cover_hub.common.model.entity.OriginalArtist;
import com.group.cover_hub.common.model.entity.OriginalTrack;
import com.group.cover_hub.common.model.enums.OriginalTrackStatus;
import com.group.cover_hub.musicbrainz.dto.request.OriginalTrackRequest;
import com.group.cover_hub.musicbrainz.dto.response.OriginalTrackResponse;
import com.group.cover_hub.musicbrainz.dto.response.RecordingDetails;
import com.group.cover_hub.musicbrainz.util.TrackMapper;
import com.group.cover_hub.musicbrainz.dto.other.TrackKey;
import com.group.cover_hub.musicbrainz.dto.response.ArtistResponse;
import com.group.cover_hub.common.repository.OriginalArtistRepository;
import com.group.cover_hub.common.repository.OriginalTrackRepository;
import com.group.cover_hub.common.service.CrudLookupService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

@Service
@RequiredArgsConstructor
public class OriginalTrackService {
    private final OriginalArtistRepository originalArtistRepository;
    private final OriginalTrackRepository originalTrackRepository;
    private final CrudLookupService crudLookupService;
    private final TrackMapper trackMapper;
    private final MusicBrainzService musicBrainzService;
    private final TransactionTemplate transactions;

    public OriginalTrackResponse getTrackInfo(OriginalTrackRequest request){
        TrackKey key = TrackKey.of(request.title(), request.artists());
        String description = findDescription(request, key);
        return transactions.execute(transaction -> {
            OriginalTrack track = originalTrackRepository
                    .findByArtistKeyAndNormalizedTitle(key.artistKey(), key.normalizedTitle())
                    .orElseGet(() -> createTrack(request, key));
            if (track.getDescription() == null && description != null) {
                track.setDescription(description);
            }
            return trackMapper.toOriginalTrackResponse(track);
        });
    }

    private String findDescription(OriginalTrackRequest request, TrackKey key) {
        if (request.recordingId() == null || originalTrackRepository.existsByArtistKeyAndNormalizedTitleAndDescriptionIsNotNull(
                key.artistKey(), key.normalizedTitle())) {
            return null;
        }
        RecordingDetails details = musicBrainzService.lookupRecording(request.recordingId());
        if (details == null || details.annotation() == null || details.annotation().isBlank()
                || !request.title().equals(details.title()) || details.artistCredit() == null) {
            return null;
        }
        var artistIds = details.artistCredit().stream()
                .filter(c -> c != null && c.artist() != null && c.artist().id() != null)
                .map(c -> c.artist().id()).sorted().toList();
        var requestedIds = request.artists().stream().map(ArtistResponse::musicBrainzId).sorted().toList();
        return artistIds.size() == details.artistCredit().size() && artistIds.equals(requestedIds)
                ? details.annotation().strip() : null;
    }

    private OriginalTrack createTrack(OriginalTrackRequest request, TrackKey key){
        OriginalTrack track = new OriginalTrack();
        for (ArtistResponse credit : request.artists()) {
            OriginalArtist artist = originalArtistRepository.findByMusicBrainzId(credit.musicBrainzId())
                    .orElseGet(() -> createArtist(credit));
            track.getOriginalArtists().add(artist);
        }
        track.setArtistKey(key.artistKey());
        track.setStatus(OriginalTrackStatus.EMPTY);
        track.setTitle(request.title());
        track.setNormalizedTitle(key.normalizedTitle());

        return originalTrackRepository.save(track);
    }

    private OriginalArtist createArtist(ArtistResponse credit){
        OriginalArtist artist = new OriginalArtist();

        artist.setName(credit.name());
        artist.setMusicBrainzId(credit.musicBrainzId());

        return originalArtistRepository.save(artist);
    }

    @Transactional(readOnly = true)
    public OriginalTrackResponse getById(Long id) {
        OriginalTrack track = crudLookupService.findOriginalTrack(id);
        return trackMapper.toOriginalTrackResponse(track);
    }

    @Transactional
    public void markInUse(OriginalTrack track){
        if (track.getStatus() == OriginalTrackStatus.EMPTY) {
            track.setStatus(OriginalTrackStatus.INUSE);
        }
    }
}
