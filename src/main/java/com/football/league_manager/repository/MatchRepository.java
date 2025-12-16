package com.football.league_manager.repository;

import com.football.league_manager.entity.Match;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MatchRepository extends JpaRepository<Match, Long> {
    // Fetch all matches for a league (for table calculation)
    List<Match> findByLeagueId(Long leagueId);

    // Fetch matches for a specific round (e.g. Gameweek 1)
    List<Match> findByLeagueIdAndRoundNumber(Long leagueId, Integer roundNumber);
}