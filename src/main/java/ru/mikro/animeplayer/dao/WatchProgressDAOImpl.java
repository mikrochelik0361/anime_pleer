package ru.mikro.animeplayer.dao;

import ru.mikro.animeplayer.database.DatabaseConfig;
import java.sql.*;

public class WatchProgressDAOImpl implements WatchProgressDAO {

    private final Connection connection;

    public WatchProgressDAOImpl() throws SQLException {
        this.connection = DatabaseConfig.getInstance().getConnection();
    }

    @Override
    public void saveProgress(int userId, int episodeId, int currentTime, boolean isCompleted) throws SQLException {
        String sql = "INSERT INTO watch_progress (user_id, episode_id, watch_time, is_completed) " +
                "VALUES (?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE watch_time = ?, is_completed = ?, last_watched = CURRENT_TIMESTAMP";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, episodeId);
            stmt.setInt(3, currentTime);
            stmt.setBoolean(4, isCompleted);
            stmt.setInt(5, currentTime);
            stmt.setBoolean(6, isCompleted);
            stmt.executeUpdate();
        }
    }

    @Override
    public int getProgress(int userId, int episodeId) throws SQLException {
        String sql = "SELECT watch_time FROM watch_progress WHERE user_id = ? AND episode_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, episodeId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("watch_time");
            }
        }
        return 0;
    }
}