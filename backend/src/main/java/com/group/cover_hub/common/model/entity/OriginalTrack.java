package com.group.cover_hub.common.model.entity;

import com.group.cover_hub.common.model.enums.OriginalTrackStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@NoArgsConstructor
@Getter
@Setter
@Table(
        name = "original_tracks",
        uniqueConstraints = {
                @UniqueConstraint(
                columnNames = {
                        "artist_key",
                        "normalized_title"
                })
        })

public class OriginalTrack {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "normalized_title", nullable = false)
    private String normalizedTitle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OriginalTrackStatus status = OriginalTrackStatus.EMPTY;

    @Column(name = "artist_key", nullable = false, length = 64)
    private String artistKey;

    @ManyToMany
    @JoinTable(name = "original_track_artists",
            joinColumns = @JoinColumn(name = "track_id"),
            inverseJoinColumns = @JoinColumn(name = "artist_id"))
    @OrderColumn(name = "credit_position")
    private List<OriginalArtist> originalArtists = new ArrayList<>();

    @OneToMany(mappedBy = "originalTrack")
    private List<Cover> covers = new ArrayList<>();
}
