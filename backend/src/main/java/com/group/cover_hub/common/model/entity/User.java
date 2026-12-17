package com.group.cover_hub.common.model.entity;

import com.group.cover_hub.common.model.enums.UserRole;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 64)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(length = 1024)
    private String description;

    @Column
    private String photoObjectKey;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private UserRole role;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "creator")
    private List<Cover> covers = new ArrayList<>();

    @OneToMany(mappedBy = "user")
    private List<CoverPerformer> performances = new ArrayList<>();
}
