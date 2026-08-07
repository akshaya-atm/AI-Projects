package com.akshaya.outlast.context;

import com.akshaya.outlast.model.Player;
import com.akshaya.outlast.model.Team;
import com.akshaya.outlast.model.Host;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class GameContext {
    private List<Player> activePlayers = new ArrayList<>();
    private List<Team> teams = new ArrayList<>();
    private Host host;
    private int currentRound = 1;

    // Getters and Setters
    public List<Player> getActivePlayers() {
        return activePlayers;
    }

    public void setActivePlayers(List<Player> activePlayers) {
        this.activePlayers = activePlayers;
    }

    public List<Team> getTeams() {
        return teams;
    }

    public void setTeams(List<Team> teams) {
        this.teams = teams;
    }

    public Host getHost() {
        return host;
    }

    public void setHost(Host host) {
        this.host = host;
    }

    public int getCurrentRound() {
        return currentRound;
    }

    public void setCurrentRound(int currentRound) {
        this.currentRound = currentRound;
    }

    // Helper method to look up active players by unique ID
    public Player getPlayerById(String id) {
        if (id == null) return null;
        return activePlayers.stream()
                .filter(p -> id.equals(p.getId()))
                .findFirst()
                .orElse(null);
    }
}
