package ru.mikro.animeplayer.dao;

import ru.mikro.animeplayer.database.DatabaseConfig;
import ru.mikro.animeplayer.model.Anime;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AnimeDAOImpl implements AnimeDAO {

    private final Connection connection;

    public AnimeDAOImpl() throws SQLException {
        this.connection = DatabaseConfig.getInstance().getConnection();
    }

    @Override
    public List<Anime> findAll() throws SQLException {
        List<Anime> animeList = new ArrayList<>();
        String sql = "SELECT * FROM anime ORDER BY title_ru";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                animeList.add(mapResultSetToAnime(rs));
            }
        }
        return animeList;
    }

    @Override
    public List<Anime> searchByTitle(String query) throws SQLException {
        List<Anime> results = new ArrayList<>();
        String sql = "SELECT * FROM anime WHERE title_ru LIKE ? OR title_en LIKE ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            String pattern = "%" + query + "%";
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                results.add(mapResultSetToAnime(rs));
            }
        }
        return results;
    }

    private Anime mapResultSetToAnime(ResultSet rs) throws SQLException {
        Anime anime = new Anime();
        anime.setId(rs.getInt("id"));
        anime.setTitleRu(rs.getString("title_ru"));
        anime.setTitleEn(rs.getString("title_en"));
        anime.setPosterPath(rs.getString("poster_path"));
        anime.setType(rs.getString("type"));
        anime.setEpisodesCount(rs.getInt("episodes_count"));
        anime.setStudio(rs.getString("studio"));
        anime.setDirector(rs.getString("director"));
        anime.setReleaseYear(rs.getInt("release_year"));
        anime.setDescription(rs.getString("description"));
        anime.setRating(rs.getDouble("rating"));
        anime.setAnilibriaId(rs.getInt("anilibria_id")); // ЧИТАЕМ ДОБАВЛЕННОЕ ПОЛЕ

        String genresStr = rs.getString("genres");
        if (genresStr != null && !genresStr.isEmpty()) {
            anime.setGenres(List.of(genresStr.split(",")));
        }

        return anime;
    }
    // Добавьте этот метод в класс AnimeDAOImpl.java:
    public void update(Anime anime) throws SQLException {
        String sql = "UPDATE anime SET title_ru = ?, title_en = ?, poster_path = ?, type = ?, " +
                "genres = ?, episodes_count = ?, studio = ?, director = ?, release_year = ?, " +
                "description = ?, rating = ?, anilibria_id = ? WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, anime.getTitleRu());
            stmt.setString(2, anime.getTitleEn());
            stmt.setString(3, anime.getPosterPath());
            stmt.setString(4, anime.getType());
            stmt.setString(5, anime.getGenres() != null ? String.join(",", anime.getGenres()) : "");
            stmt.setInt(6, anime.getEpisodesCount());
            stmt.setString(7, anime.getStudio());
            stmt.setString(8, anime.getDirector());
            stmt.setInt(9, anime.getReleaseYear());
            stmt.setString(10, anime.getDescription());
            stmt.setDouble(11, anime.getRating());
            stmt.setInt(12, anime.getAnilibriaId());
            stmt.setInt(13, anime.getId());

            stmt.executeUpdate();
        }
    }
}