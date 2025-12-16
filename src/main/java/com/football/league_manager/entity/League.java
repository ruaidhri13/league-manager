package com.football.league_manager.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "leagues")
@Data
@NoArgsConstructor
// Exclude collections from toString/equals to prevent infinite recursion
@ToString(exclude = {"admins", "teams"})
@EqualsAndHashCode(exclude = {"admins", "teams"})
public class League {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "allow_draws")
    private boolean allowDraws = true;

    // Inverse side of the Admin relationship
    @ManyToMany(mappedBy = "managedLeagues")
    private Set<User> admins = new HashSet<>();

    // One League has many Teams
    @OneToMany(mappedBy = "league", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Team> teams = new HashSet<>();
}