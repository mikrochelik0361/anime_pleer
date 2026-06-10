package ru.mikro.animeplayer.model;

import java.sql.Timestamp;

public class HistoryItem {
    private int animeId;       // НОВОЕ ПОЛЕ
    private int episodeId;     // НОВОЕ ПОЛЕ
    private String animeTitle;
    private int episodeNumber;
    private String episodeTitle;
    private int progressSeconds;
    private boolean finished;
    private Timestamp watchedAt;

    // Обновленный конструктор
    public HistoryItem(int animeId, int episodeId, String animeTitle, int episodeNumber, String episodeTitle, int progressSeconds, boolean finished, Timestamp watchedAt) {
        this.animeId = animeId;
        this.episodeId = episodeId;
        this.animeTitle = animeTitle;
        this.episodeNumber = episodeNumber;
        this.episodeTitle = episodeTitle;
        this.progressSeconds = progressSeconds;
        this.finished = finished;
        this.watchedAt = watchedAt;
    }

    // Геттеры для новых полей
    public int getAnimeId() { return animeId; }
    public int getEpisodeId() { return episodeId; }

    // Остальные геттеры без изменений ...
    public String getAnimeTitle() { return animeTitle; }
    public int getEpisodeNumber() { return episodeNumber; }
    public String getEpisodeTitle() { return episodeTitle; }
    public int getProgressSeconds() { return progressSeconds; }
    public boolean isFinished() { return finished; }
    public Timestamp getWatchedAt() { return watchedAt; }
}