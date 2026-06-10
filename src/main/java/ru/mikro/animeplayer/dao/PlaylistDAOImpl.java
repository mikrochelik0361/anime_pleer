package ru.mikro.animeplayer.dao;

import ru.mikro.animeplayer.database.DatabaseConfig;
import ru.mikro.animeplayer.model.Anime;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlaylistDAOImpl implements PlaylistDAO {

    private final Connection connection;

    public PlaylistDAOImpl() throws SQLException {
        this.connection = DatabaseConfig.getInstance().getConnection();
    }

    @Override
    public boolean createPlaylist(int userId, String name) throws SQLException {
        String sql = "INSERT INTO playlists (user_id, name) VALUES (?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, name);
            return stmt.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            return false;
        }
    }

    @Override
    public boolean addAnimeToPlaylist(int playlistId, int animeId) throws SQLException {
        String sql = "INSERT INTO playlist_items (playlist_id, anime_id) VALUES (?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, playlistId);
            stmt.setInt(2, animeId);
            return stmt.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            return false;
        }
    }

    @Override
    public boolean removeAnimeFromPlaylist(int playlistId, int animeId) throws SQLException {
        String sql = "DELETE FROM playlist_items WHERE playlist_id = ? AND anime_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, playlistId);
            stmt.setInt(2, animeId);
            return stmt.executeUpdate() > 0;
        }
    }

    @Override
    public List<Anime> getPlaylistAnime(int userId, String playlistName) throws SQLException {
        List<Anime> animeList = new ArrayList<>();
        String sql = "SELECT a.* FROM anime a " +
                "JOIN playlist_items pi ON a.id = pi.anime_id " +
                "JOIN playlists p ON pi.playlist_id = p.id " +
                "WHERE p.user_id = ? AND p.name = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, playlistName);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Anime anime = new Anime();
                anime.setId(rs.getInt("id"));
                anime.setTitleRu(rs.getString("title_ru"));
                anime.setTitleEn(rs.getString("title_en"));
                anime.setPosterPath(rs.getString("poster_path")); // ТЕПЕРЬ СЧИТЫВАЕМ ПОСТЕР
                anime.setType(rs.getString("type"));
                anime.setEpisodesCount(rs.getInt("episodes_count")); // СЧИТЫВАЕМ КОЛИЧЕСТВО СЕРИЙ
                anime.setStudio(rs.getString("studio")); // СЧИТЫВАЕМ СТУДИЮ
                anime.setDirector(rs.getString("director")); // СЧИТЫВАЕМ РЕЖИССЕРА
                anime.setReleaseYear(rs.getInt("release_year"));
                anime.setDescription(rs.getString("description")); // СЧИТЫВАЕМ ОПИСАНИЕ
                anime.setRating(rs.getDouble("rating"));
                anime.setAnilibriaId(rs.getInt("anilibria_id")); // СЧИТЫВАЕМ ID ДЛЯ ПЛЕЕРА

                // СЧИТЫВАЕМ И СБИРАЕМ СПИСОК ЖАНРОВ
                String genresStr = rs.getString("genres");
                if (genresStr != null && !genresStr.isEmpty()) {
                    anime.setGenres(List.of(genresStr.split(",")));
                }

                animeList.add(anime);
            }
        }
        return animeList;
    }

    @Override
    public List<String> getUserPlaylists(int userId) throws SQLException {
        List<String> playlists = new ArrayList<>();
        String sql = "SELECT name FROM playlists WHERE user_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                playlists.add(rs.getString("name"));
            }
        }
        return playlists;
    }

    @Override
    public int getPlaylistId(int userId, String name) throws SQLException {
        String sql = "SELECT id FROM playlists WHERE user_id = ? AND name = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, name);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("id");
            }
        }
        return -1;
    }
}