package com.group.cover_hub;

import com.group.cover_hub.common.repository.CoverRepository;
import com.group.cover_hub.cover.service.CoverService;
import com.group.cover_hub.cover.utils.CoverSpecifications;
import com.group.cover_hub.musicbrainz.dto.other.*;
import com.group.cover_hub.musicbrainz.dto.request.OriginalTrackRequest;
import com.group.cover_hub.musicbrainz.dto.response.*;
import com.group.cover_hub.musicbrainz.service.*;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@SpringBootTest
@Transactional
class TrackArtistCreditsTests {
    @Autowired TrackSearchService search;
    @Autowired OriginalTrackService tracks;
    @Autowired CoverRepository covers;
    @Autowired CoverService coverService;
    @Autowired EntityManager em;
    @Autowired JdbcTemplate jdbc;
    @MockitoBean MusicBrainzService musicBrainz;

    private final ArtistResponse first = new ArtistResponse(UUID.randomUUID(), "First");
    private final ArtistResponse second = new ArtistResponse(UUID.randomUUID(), "Second");
    private final List<ArtistResponse> duet = List.of(first, second);

    @Test
    void searchKeepsAllCreditsAndGroupsVersionsOfTheSameLineup() {
        var recordings = List.of(recording("Song", duet), recording("Song (Live)", List.of(second, first)),
                recording("Song", List.of(first)));
        when(musicBrainz.searchRecordings(anyString())).thenReturn(new MusicBrainzSearchResponse(3, 0, recordings));

        assertThat(search.getTracks("Song")).containsExactly(new TrackSearchResponse("Song", duet, recordings.get(0).id()),
                new TrackSearchResponse("Song", List.of(first), recordings.get(2).id()));
    }

    @Test
    void fillsMissingDescriptionFromSelectedRecordingAndKeepsItOnReselection() {
        var recording = recording("Song", duet);
        var request = new OriginalTrackRequest("Song", duet, recording.id());
        var legacy = tracks.getTrackInfo(new OriginalTrackRequest("Song", duet));
        assertThat(legacy.description()).isNull();
        String annotation = "Подробности записи. ".repeat(30).strip();
        when(musicBrainz.lookupRecording(recording.id())).thenReturn(
                new RecordingDetails("Song", annotation, recording.artistCredit()));
        assertThat(tracks.getTrackInfo(request).id()).isEqualTo(legacy.id());
        em.flush();
        em.clear();
        assertThat(tracks.getById(legacy.id()).description()).isEqualTo(annotation);
        assertThat(tracks.getTrackInfo(request).description()).isEqualTo(annotation);
        verify(musicBrainz).lookupRecording(recording.id());
    }

    @Test
    void savesTrackWithoutDescriptionWhenAnnotationIsAbsentOrBelongsToAnotherArtist() {
        var recording = recording("Song", duet);
        var request = new OriginalTrackRequest("Song", duet, recording.id());
        when(musicBrainz.lookupRecording(recording.id())).thenReturn(
                new RecordingDetails("Song", "  ", recording.artistCredit()),
                new RecordingDetails("Song", "Другая запись", recording("Song", List.of(first)).artistCredit()));
        var track = tracks.getTrackInfo(request);
        assertThat(track.description()).isNull();
        assertThat(tracks.getTrackInfo(request)).isEqualTo(track);
    }

    @Test
    void savedCreditsSurviveReloadAndAreSearchableAcrossPerformers() {
        var track = tracks.getTrackInfo(new OriginalTrackRequest("Song", duet));
        em.flush();
        em.clear();
        assertThat(tracks.getById(track.id()).artists()).containsExactly(first, second);
        assertThat(tracks.getTrackInfo(new OriginalTrackRequest("Song (Remaster)", List.of(second, first))))
                .isEqualTo(track);
        assertThat(tracks.getTrackInfo(new OriginalTrackRequest("Song", List.of(first))).id())
                .isNotEqualTo(track.id());

        jdbc.update("insert into users (name,email,password,role,created_at) values ('Owner','owner@test','x','ROLE_USER',current_timestamp)");
        jdbc.update("""
                insert into covers (title,creator_id,category_id,original_track_id,status,created_at,likes,dislikes,views,popularity)
                select 'Cover',u.id,c.id,?,'PUBLISHED',current_timestamp,0,0,0,0 from users u,categories c
                where u.email='owner@test' and c.category_title='OTHER'
                """, track.id());
        var matches = covers.findAll(CoverSpecifications.matchesQuery("second first"));
        assertThat(matches).hasSize(1);
        assertThat(coverService.getPublishedCover(matches.get(0).getId()).originalArtists()).isEqualTo(duet);
    }

    private MusicBrainzRecording recording(String title, List<ArtistResponse> artists) {
        var credits = artists.stream().map(a -> new MusicBrainzArtistCredit(a.name(),
                new MusicBrainzArtist(a.musicBrainzId(), a.name()))).toList();
        return new MusicBrainzRecording(UUID.randomUUID(), title, 100, null, false, null, null, credits);
    }
}
