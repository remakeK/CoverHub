package com.group.cover_hub;

import com.group.cover_hub.common.repository.CommentRepository;
import com.group.cover_hub.musicbrainz.dto.request.OriginalTrackRequest;
import com.group.cover_hub.musicbrainz.dto.response.ArtistResponse;
import com.group.cover_hub.musicbrainz.service.OriginalTrackService;
import com.group.cover_hub.security.service.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CoverCommentApiTests {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired JwtService jwt;
    @Autowired OriginalTrackService tracks;
    @Autowired CommentRepository comments;
    String url;
    String draftUrl;
    String author;
    String owner;
    long authorId;
    long coverId;

    @BeforeEach
    void setUp() {
        jdbc.update("""
                insert into users (name,email,password,role,created_at)
                values ('Owner','owner@test','x','ROLE_USER',current_timestamp),
                       ('Reader','reader@test','x','ROLE_USER',current_timestamp)
                """);
        long trackId = tracks.getTrackInfo(new OriginalTrackRequest("Track",
                List.of(new ArtistResponse(UUID.randomUUID(), "Artist")))).id();
        for (String status : List.of("PUBLISHED", "DRAFT")) {
            jdbc.update("""
                    insert into covers (title,creator_id,category_id,original_track_id,status,created_at,likes,dislikes,views,popularity)
                    select ?,u.id,c.id,?,?,current_timestamp,0,0,0,0 from users u,categories c
                    where u.email='owner@test' and c.category_title='OTHER'
                    """, status, trackId, status);
        }
        coverId = jdbc.queryForObject("select id from covers where title='PUBLISHED'", Long.class);
        long draftId = jdbc.queryForObject("select id from covers where title='DRAFT'", Long.class);
        url = "/api/covers/" + coverId + "/comments";
        draftUrl = "/api/covers/" + draftId + "/comments";
        authorId = jdbc.queryForObject("select id from users where email='reader@test'", Long.class);
        author = "Bearer " + jwt.generateAccessToken("reader@test");
        owner = "Bearer " + jwt.generateAccessToken("owner@test");
    }

    @Test
    void authorCanCommentEditAndDeleteAndGuestsCanRead() throws Exception {
        mvc.perform(post(url).header("Authorization", author).contentType("application/json")
                        .content("{\"text\":\" Отлично! \"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.userId").value(authorId))
                .andExpect(jsonPath("$.coverId").value(coverId)).andExpect(jsonPath("$.text").value("Отлично!"));
        long id = comments.findAll().get(0).getId();
        mvc.perform(get(url).param("size", "1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].userId").value(authorId));
        mvc.perform(patch(url + "/" + id).header("Authorization", author).contentType("application/json")
                        .content("{\"text\":\"Обновлено\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.userId").value(authorId))
                .andExpect(jsonPath("$.text").value("Обновлено"));
        mvc.perform(delete(url + "/" + id).header("Authorization", author)).andExpect(status().isNoContent());
        mvc.perform(get(url)).andExpect(jsonPath("$.totalElements").value(0));
    }

    @Test
    void rejectsAnonymousWritesInvalidTextAndDraftComments() throws Exception {
        mvc.perform(post(url).contentType("application/json").content("{\"text\":\"OK\"}"))
                .andExpect(status().isUnauthorized());
        for (String invalid : List.of("  ", "x".repeat(256))) {
            mvc.perform(post(url).header("Authorization", author).contentType("application/json")
                            .content("{\"text\":\"" + invalid + "\"}")).andExpect(status().isBadRequest());
        }
        mvc.perform(post(draftUrl).header("Authorization", author).contentType("application/json")
                        .content("{\"text\":\"OK\"}")).andExpect(status().isConflict());
    }

    @Test
    void commentBelongsToOneCoverAndOnlyItsWriterCanChangeIt() throws Exception {
        mvc.perform(post(url).header("Authorization", author).contentType("application/json")
                        .content("{\"text\":\"OK\"}")).andExpect(status().isCreated());
        long id = comments.findAll().get(0).getId();
        mvc.perform(patch(url + "/" + id).header("Authorization", owner).contentType("application/json")
                        .content("{\"text\":\"edit\"}")).andExpect(status().isForbidden());
        mvc.perform(delete(url + "/" + id).header("Authorization", owner)).andExpect(status().isForbidden());
        mvc.perform(delete(draftUrl + "/" + id).header("Authorization", author)).andExpect(status().isNotFound());
    }

    @Test
    void adminCanDeleteAnotherUsersCommentButCannotEditIt() throws Exception {
        jdbc.update("""
                insert into users (name,email,password,role,created_at)
                values ('Admin','admin@test','x','ROLE_ADMIN',current_timestamp)
                """);
        String admin = "Bearer " + jwt.generateAccessToken("admin@test");
        mvc.perform(post(url).header("Authorization", author).contentType("application/json")
                        .content("{\"text\":\"OK\"}")).andExpect(status().isCreated());
        long id = comments.findAll().get(0).getId();
        mvc.perform(patch(url + "/" + id).header("Authorization", admin).contentType("application/json")
                        .content("{\"text\":\"edit\"}")).andExpect(status().isForbidden());
        mvc.perform(delete(draftUrl + "/" + id).header("Authorization", admin)).andExpect(status().isNotFound());
        mvc.perform(delete(url + "/" + id).header("Authorization", admin)).andExpect(status().isNoContent());
        mvc.perform(get(url)).andExpect(jsonPath("$.totalElements").value(0));
    }
}
