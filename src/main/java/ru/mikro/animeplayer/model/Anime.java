package ru.mikro.animeplayer.model;

import java.util.List;

public class Anime {

    private int id;
    private String titleRu;
    private String titleEn;
    private String posterPath;
    private String type;
    private List<String> genres;
    private int episodesCount;
    private String studio;
    private String director;
    private int releaseYear;
    private String description;
    private double rating;
    private WatchStatus status;
    private int anilibriaId; // НОВОЕ ПОЛЕ

    public enum WatchStatus {
        PLANNED("Запланировано"),
        WATCHING("Смотрю"),
        COMPLETED("Просмотрено"),
        REWATCHING("Пересматриваю"),
        DROPPED("Брошено");

        private final String displayName;

        WatchStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    // Конструкторы
    public Anime() {}

    public Anime(String titleRu, String titleEn, String type, int releaseYear, double rating) {
        this.titleRu = titleRu;
        this.titleEn = titleEn;
        this.type = type;
        this.releaseYear = releaseYear;
        this.rating = rating;
    }

    // Геттеры и сеттеры
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitleRu() {
        return titleRu;
    }

    public void setTitleRu(String titleRu) {
        this.titleRu = titleRu;
    }

    public String getTitleEn() {
        return titleEn;
    }

    public void setTitleEn(String titleEn) {
        this.titleEn = titleEn;
    }

    public String getPosterPath() {
        return posterPath;
    }

    public void setPosterPath(String posterPath) {
        this.posterPath = posterPath;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public List<String> getGenres() {
        return genres;
    }

    public void setGenres(List<String> genres) {
        this.genres = genres;
    }

    public int getEpisodesCount() {
        return episodesCount;
    }

    public void setEpisodesCount(int episodesCount) {
        this.episodesCount = episodesCount;
    }

    public String getStudio() {
        return studio;
    }

    public void setStudio(String studio) {
        this.studio = studio;
    }

    public String getDirector() {
        return director;
    }

    public void setDirector(String director) {
        this.director = director;
    }

    public int getReleaseYear() {
        return releaseYear;
    }

    public void setReleaseYear(int releaseYear) {
        this.releaseYear = releaseYear;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public WatchStatus getStatus() {
        return status;
    }

    public void setStatus(WatchStatus status) {
        this.status = status;
    }

    public int getAnilibriaId() {
        return anilibriaId;
    }

    public void setAnilibriaId(int anilibriaId) {
        this.anilibriaId = anilibriaId;
    }

    @Override
    public String toString() {
        return titleRu + " (" + releaseYear + ")";
    }
}