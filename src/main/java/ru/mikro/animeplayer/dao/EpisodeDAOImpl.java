package ru.mikro.animeplayer.dao;

import ru.mikro.animeplayer.database.DatabaseConfig;
import ru.mikro.animeplayer.model.Episode;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EpisodeDAOImpl implements EpisodeDAO {

    private final Connection connection;

    public EpisodeDAOImpl() throws SQLException {
        this.connection = DatabaseConfig.getInstance().getConnection();
    }

    @Override
    public List<Episode> findByAnimeId(int animeId) throws SQLException {
        List<Episode> episodes = new ArrayList<>();
        // ОБНОВЛЕННЫЙ SQL-ЗАПРОС: добавлено kodik_id (и удален sibnet_id, если он больше не нужен)
        // Если у вас было поле video_path и вы его используете для Kodik ID, то:
        String sql = "SELECT id, anime_id, episode_number, title, duration, kodik_id FROM episodes WHERE anime_id = ? ORDER BY episode_number";
        // Или если video_path = kodik_id:
        // String sql = "SELECT id, anime_id, episode_number, title, duration, video_path AS kodik_id FROM episodes WHERE anime_id = ? ORDER BY episode_number";


        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, animeId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Episode ep = new Episode();
                ep.setId(rs.getInt("id"));
                ep.setAnimeId(rs.getInt("anime_id"));
                ep.setEpisodeNumber(rs.getInt("episode_number"));
                ep.setTitle(rs.getString("title"));
                ep.setDuration(rs.getInt("duration"));
                // ep.setSibnetId(rs.getString("sibnet_id")); // УДАЛИТЬ, если уходите от Sibnet
                ep.setKodikId(rs.getString("kodik_id")); // НОВОЕ/ВОЗВРАЩЕННОЕ ПОЛЕ: читаем kodik_id
                episodes.add(ep);
            }
        }
        return episodes;
    }

    // Обновите методы saveEpisode/updateEpisode, если они у вас есть,
    // чтобы они работали с kodik_id и не работали с sibnet_id.
    /*
    public void saveEpisode(Episode episode) throws SQLException {
        String sql = "INSERT INTO episodes (anime_id, episode_number, title, duration, kodik_id) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, episode.getAnimeId());
            stmt.setInt(2, episode.getEpisodeNumber());
            stmt.setString(3, episode.getTitle());
            stmt.setInt(4, episode.getDuration());
            stmt.setString(5, episode.getKodikId()); // Добавляем kodik_id
            stmt.executeUpdate();

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    episode.setId(generatedKeys.getInt(1));
                }
            }
        }
    }

    public void updateEpisode(Episode episode) throws SQLException {
        String sql = "UPDATE episodes SET anime_id = ?, episode_number = ?, title = ?, duration = ?, kodik_id = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, episode.getAnimeId());
            stmt.setInt(2, episode.getEpisodeNumber());
            stmt.setString(3, episode.getTitle());
            stmt.setInt(4, episode.getDuration());
            stmt.setString(5, episode.getKodikId()); // Обновляем kodik_id
            stmt.setInt(6, episode.getId());
            stmt.executeUpdate();
        }
    }
    */
}