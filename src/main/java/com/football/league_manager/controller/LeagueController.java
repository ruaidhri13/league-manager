package com.football.league_manager.controller;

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
}