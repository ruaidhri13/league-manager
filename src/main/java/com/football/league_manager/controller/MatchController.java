package com.football.league_manager.controller;

import com.football.league_manager.entity.League;
import com.football.league_manager.entity.Match;
import com.football.league_manager.entity.Team;
import com.football.league_manager.repository.LeagueRepository;
import com.football.league_manager.repository.MatchRepository;
import com.football.league_manager.repository.TeamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class MatchController {

    @Autowired
    private MatchRepository matchRepository;

    @Autowired
    private LeagueRepository leagueRepository;

    @Autowired
    private TeamRepository teamRepository;

    // 1. GET matches for a league
    @GetMapping("/leagues/{leagueId}/matches")
    public List<Match> getMatches(@PathVariable Long leagueId) {
        return matchRepository.findByLeagueId(leagueId);
    }

    // 2. POST Generate Fixtures (Simple Double Round Robin)
    @PostMapping("/leagues/{leagueId}/fixtures/generate")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> generateFixtures(@PathVariable Long leagueId) {
        League league = leagueRepository.findById(leagueId)
                .orElseThrow(() -> new RuntimeException("League not found"));

        List<Team> teams = teamRepository.findByLeagueId(leagueId);
        if (teams.size() < 2) {
            return ResponseEntity.badRequest().body("Need at least 2 teams to generate fixtures.");
        }

        List<Match> newMatches = new ArrayList<>();

        // Loop through every team against every other team
        for (Team home : teams) {
            for (Team away : teams) {
                if (!home.getId().equals(away.getId())) {
                    // Check if this match already exists (optional safety check)
                    // For MVP just create them
                    Match match = new Match();
                    match.setLeague(league);
                    match.setHomeTeam(home);
                    match.setAwayTeam(away);
                    match.setStatus(Match.MatchStatus.SCHEDULED);
                    match.setStage(Match.MatchStage.LEAGUE);
                    match.setMatchDate(LocalDateTime.now().plusDays(7)); // Default to next week

                    newMatches.add(match);
                }
            }
        }
        matchRepository.saveAll(newMatches);
        return ResponseEntity.ok("Generated " + newMatches.size() + " fixtures.");
    }

    // 3. PUT Enter Match Result
    @PutMapping("/matches/{matchId}/score")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> updateScore(@PathVariable Long matchId, @RequestBody Map<String, Integer> scoreData) {
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new RuntimeException("Match not found"));

        if (!scoreData.containsKey("homeScore") || !scoreData.containsKey("awayScore")) {
            return ResponseEntity.badRequest().body("Must provide homeScore and awayScore");
        }

        match.setHomeScore(scoreData.get("homeScore"));
        match.setAwayScore(scoreData.get("awayScore"));
        match.setStatus(Match.MatchStatus.PLAYED);

        return ResponseEntity.ok(matchRepository.save(match));
    }
}