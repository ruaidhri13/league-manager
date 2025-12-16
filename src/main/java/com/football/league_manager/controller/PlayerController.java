package com.football.league_manager.controller;

import com.football.league_manager.entity.Player;
import com.football.league_manager.repository.PlayerRepository;
import com.football.league_manager.repository.TeamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class PlayerController {

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private TeamRepository teamRepository;

    // GET all players for a specific team (Public)
    @GetMapping("/teams/{teamId}/players")
    public List<Player> getPlayersByTeam(@PathVariable Long teamId) {
        return playerRepository.findByTeamId(teamId);
    }

    // POST add a player to a team (Secured)
    @PostMapping("/teams/{teamId}/players")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> addPlayerToTeam(@PathVariable Long teamId, @RequestBody Player player) {
        return teamRepository.findById(teamId).map(team -> {
            player.setTeam(team);
            return ResponseEntity.ok(playerRepository.save(player));
        }).orElseThrow(() -> new RuntimeException("Team not found with id " + teamId));
    }
}