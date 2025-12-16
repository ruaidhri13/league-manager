package com.football.league_manager.dto;

public class LeagueTableEntry implements Comparable<LeagueTableEntry> {
    private String teamName;
    private int played;
    private int won;
    private int drawn;
    private int lost;
    private int goalsFor;
    private int goalsAgainst;
    private int points;

    public LeagueTableEntry(String teamName) {
        this.teamName = teamName;
    }

    // Logic to sort the table: Points -> Goal Difference -> Goals For
    @Override
    public int compareTo(LeagueTableEntry other) {
        if (this.points != other.points) {
            return other.points - this.points; // Higher points first
        }
        int thisGD = this.goalsFor - this.goalsAgainst;
        int otherGD = other.goalsFor - other.goalsAgainst;
        if (thisGD != otherGD) {
            return otherGD - thisGD; // Higher GD first
        }
        return other.goalsFor - this.goalsFor; // Higher GF first
    }

    // Getters and Setters
    public String getTeamName() { return teamName; }
    public int getPlayed() { return played; }
    public void setPlayed(int played) { this.played = played; }
    public int getWon() { return won; }
    public void setWon(int won) { this.won = won; }
    public int getDrawn() { return drawn; }
    public void setDrawn(int drawn) { this.drawn = drawn; }
    public int getLost() { return lost; }
    public void setLost(int lost) { this.lost = lost; }
    public int getGoalsFor() { return goalsFor; }
    public void setGoalsFor(int goalsFor) { this.goalsFor = goalsFor; }
    public int getGoalsAgainst() { return goalsAgainst; }
    public void setGoalsAgainst(int goalsAgainst) { this.goalsAgainst = goalsAgainst; }
    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }
}