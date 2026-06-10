package ru.mikro.animeplayer.model;

public class Episode {
    private int id;
    private int animeId;
    private int episodeNumber;
    private String title;
    private int duration;
    private String kodikId;
    private String videoUrl; // НОВОЕ ПОЛЕ ДЛЯ ДИНАМИЧЕСКИХ ССЫЛОК ИЗ API

    // Конструктор по умолчанию
    public Episode() {
    }

    // Полный конструктор
    public Episode(int id, int animeId, int episodeNumber, String title, int duration, String kodikId) {
        this.id = id;
        this.animeId = animeId;
        this.episodeNumber = episodeNumber;
        this.title = title;
        this.duration = duration;
        this.kodikId = kodikId;
    }

    // --- Геттеры и Сеттеры ---

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getAnimeId() { return animeId; }
    public void setAnimeId(int animeId) { this.animeId = animeId; }
    public int getEpisodeNumber() { return episodeNumber; }
    public void setEpisodeNumber(int episodeNumber) { this.episodeNumber = episodeNumber; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }
    public String getKodikId() { return kodikId; }
    public void setKodikId(String kodikId) { this.kodikId = kodikId; }

    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }

    @Override
    public String toString() {
        return "Episode{" +
                "id=" + id +
                ", animeId=" + animeId +
                ", episodeNumber=" + episodeNumber +
                ", title='" + title + '\'' +
                ", duration=" + duration +
                ", videoUrl='" + videoUrl + '\'' +
                '}';
    }
}