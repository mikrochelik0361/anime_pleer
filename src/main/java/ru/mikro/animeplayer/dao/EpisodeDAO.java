package ru.mikro.animeplayer.dao;

import ru.mikro.animeplayer.model.Episode;
import java.sql.SQLException;
import java.util.List;

public interface EpisodeDAO {
    List<Episode> findByAnimeId(int animeId) throws SQLException;
}