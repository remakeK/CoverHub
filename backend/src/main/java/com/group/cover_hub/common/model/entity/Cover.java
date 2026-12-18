package com.group.cover_hub.common.model.entity;

import com.group.cover_hub.common.model.enums.CoverStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@NoArgsConstructor
@Getter
@Setter
@Table(
        name = "covers",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_covers_creator_track_title",
                        columnNames = {
                                "creator_id",
                                "original_track_id",
                                "title"
                        }
                )
        }
)
public class Cover {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 128)
    private String title;

    @Column(length = 255)
    private String description;

    @Column
    private String thumbnailObjectKey;

    @Column
    private String videoHlsMasterObjectKey;

    @Column
    private String audioHlsMasterObjectKey;

    @Column
    private String youtubeUrl;

    @Column
    private long views = 0;

    @Column(nullable = false)
    private long likes = 0;

    @Column(nullable = false)
    private long dislikes = 0;

    @Column(insertable = false, updatable = false)
    private long popularity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CoverStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "original_track_id", nullable = false)
    private OriginalTrack originalTrack;

    @OneToMany(mappedBy = "cover")
    private List<CoverPerformer> coverPerformers = new ArrayList<>();

    @OneToMany(mappedBy = "cover", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<Rating> ratings = new ArrayList<>();

    @OneToMany(mappedBy = "cover", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<Comment> comments = new ArrayList<>();

    @OneToMany(mappedBy = "cover", cascade = CascadeType.ALL)
    private List<MediaAsset> mediaAssets = new ArrayList<>();
}
