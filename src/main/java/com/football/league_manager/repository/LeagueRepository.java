package com.football.league_manager.repository;

import com.football.league_manager.entity.League;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface LeagueRepository extends JpaRepository<League, Long> {
    Optional<League> findBySlug(String slug);
}