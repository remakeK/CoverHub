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
                        "original_artist_id",
                        "normalized_title"
                })
        })

public class OriginalTrack {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(name = "normalized_title", nullable = false)
    private String normalizedTitle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OriginalTrackStatus status = OriginalTrackStatus.EMPTY;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "original_artist_id", nullable = false)
    private OriginalArtist originalArtist;

    @OneToMany(mappedBy = "originalTrack")
    private List<Cover> covers = new ArrayList<>();
}
