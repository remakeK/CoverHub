package com.group.cover_hub;

import com.group.cover_hub.musicbrainz.service.MusicBrainzService;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class MusicBrainzAnnotationTests {
    @Test
    void readsAnnotationAndCreditsFromRecordingLookupAndHandlesUnavailableService() {
        var client = RestClient.builder().baseUrl("https://musicbrainz.org/ws/2");
        var server = MockRestServiceServer.bindTo(client).build();
        var api = new MusicBrainzService(client.build());
        UUID id = UUID.randomUUID();
        String uri = "https://musicbrainz.org/ws/2/recording/" + id + "?inc=annotation+artists&fmt=json";
        server.expect(requestTo(uri)).andRespond(withSuccess("""
                {"title":"Song","annotation":"Session notes","disambiguation":"studio version",
                 "artist-credit":[{"artist":{"id":"00000000-0000-0000-0000-000000000001","name":"Artist"}}]}
                """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(uri)).andRespond(withServiceUnavailable());

        var details = api.lookupRecording(id);
        assertThat(details.annotation()).isEqualTo("Session notes");
        assertThat(details.artistCredit().get(0).artist().name()).isEqualTo("Artist");
        assertThat(api.lookupRecording(id)).isNull();
        server.verify();
    }
}
