package com.football.league_manager.controller;

import com.football.league_manager.entity.League;
import com.football.league_manager.entity.Team;
import com.football.league_manager.repository.LeagueRepository;
import com.football.league_manager.repository.TeamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TeamController {

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private LeagueRepository leagueRepository;

    // GET all teams for a specific league (Public)
    @GetMapping("/leagues/{leagueId}/teams")
    public List<Team> getTeamsByLeague(@PathVariable Long leagueId) {
        return teamRepository.findByLeagueId(leagueId);
    }

    // POST add a new team to a league (Secured)
    @PostMapping("/leagues/{leagueId}/teams")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> addTeamToLeague(@PathVariable Long leagueId, @RequestBody Team team) {
        return leagueRepository.findById(leagueId).map(league -> {
            team.setLeague(league);
            return ResponseEntity.ok(teamRepository.save(team));
        }).orElseThrow(() -> new RuntimeException("League not found with id " + leagueId));
    }
}