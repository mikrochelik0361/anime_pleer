package ru.mikro.animeplayer.dao;

import java.sql.SQLException;

public interface WatchProgressDAO {

    void saveProgress(int userId, int episodeId, int currentTime, boolean isCompleted) throws SQLException;

    int getProgress(int userId, int episodeId) throws SQLException;
}