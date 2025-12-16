package com.football.league_manager.controller;
import com.football.league_manager.entity.Match;
import com.football.league_manager.entity.Team;

import com.football.league_manager.entity.League;
import com.football.league_manager.entity.User;
import com.football.league_manager.repository.LeagueRepository;
import com.football.league_manager.repository.UserRepository;
import com.football.league_manager.security.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Random;
import java.util.Map;
import java.util.HashMap;
import java.util.Collections;
import java.util.ArrayList;

@RestController
@RequestMapping("/api/leagues")
public class LeagueController {

    @Autowired
    private LeagueRepository leagueRepository;

    @Autowired
    private UserRepository userRepository;

    // 1. PUBLIC: Get all leagues
    @GetMapping
    public List<League> getAllLeagues() {
        return leagueRepository.findAll();
    }

    // 2. SECURED: Create a new league
    @PostMapping
    public ResponseEntity<?> createLeague(@RequestBody League league, Authentication authentication) {
        // 1. Get the logged-in user
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("Error: User not found."));

        // 2. Generate a Slug url (e.g. "Sunday League" -> "sunday-league")
        String baseSlug = league.getName().toLowerCase().replaceAll("[^a-z0-9]", "-");
        // Add random number to ensure uniqueness if needed
        String slug = baseSlug + "-" + (new Random().nextInt(9000) + 1000);
        league.setSlug(slug);

        // 3. Save the league first
        League savedLeague = leagueRepository.save(league);

        // 4. Assign the current user as Admin
        user.getManagedLeagues().add(savedLeague);
        userRepository.save(user);

        return ResponseEntity.ok(savedLeague);
    }

    @Autowired
    private com.football.league_manager.repository.MatchRepository matchRepository; // Add this if missing
    @Autowired
    private com.football.league_manager.repository.TeamRepository teamRepository; // Add this if missing

    // GET Calculate Table
    @GetMapping("/{id}/table")
    public List<com.football.league_manager.dto.LeagueTableEntry> getLeagueTable(@PathVariable Long id) {
        // 1. Get all teams and matches
        List<Team> teams = teamRepository.findByLeagueId(id);
        List<Match> matches = matchRepository.findByLeagueId(id);

        // 2. Initialize the table
        Map<String, com.football.league_manager.dto.LeagueTableEntry> table = new HashMap<>();
        for (Team team : teams) {
            table.put(team.getName(), new com.football.league_manager.dto.LeagueTableEntry(team.getName()));
        }

        // 3. Process every played match
        for (Match match : matches) {
            if (match.getStatus() == Match.MatchStatus.PLAYED) {
                String home = match.getHomeTeam().getName();
                String away = match.getAwayTeam().getName();
                int hScore = match.getHomeScore();
                int aScore = match.getAwayScore();

                // Update Home Team
                updateStats(table.get(home), hScore, aScore);
                // Update Away Team
                updateStats(table.get(away), aScore, hScore);
            }
        }

        // 4. Sort and return
        List<com.football.league_manager.dto.LeagueTableEntry> sortedTable = new ArrayList<>(table.values());
        Collections.sort(sortedTable);
        return sortedTable;
    }

    private void updateStats(com.football.league_manager.dto.LeagueTableEntry entry, int goalsFor, int goalsAgainst) {
        if (entry == null) return;

        entry.setPlayed(entry.getPlayed() + 1);
        entry.setGoalsFor(entry.getGoalsFor() + goalsFor);
        entry.setGoalsAgainst(entry.getGoalsAgainst() + goalsAgainst);

        if (goalsFor > goalsAgainst) {
            entry.setWon(entry.getWon() + 1);
            entry.setPoints(entry.getPoints() + 3);
        } else if (goalsFor == goalsAgainst) {
            entry.setDrawn(entry.getDrawn() + 1);
            entry.setPoints(entry.getPoints() + 1);
        } else {
            entry.setLost(entry.getLost() + 1);
        }
    }
}