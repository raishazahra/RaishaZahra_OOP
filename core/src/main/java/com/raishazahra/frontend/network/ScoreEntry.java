package com.raishazahra.frontend.network;

public class ScoreEntry {

    private Long id;
    private String playerName;
    private int point;

    public ScoreEntry() {
    }

    public ScoreEntry(Long id, String playerName, int point) {
        this.id = id;
        this.playerName = playerName;
        this.point = point;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public int getPoint() {
        return point;
    }

    public void setPoint(int point) {
        this.point = point;
    }
}
