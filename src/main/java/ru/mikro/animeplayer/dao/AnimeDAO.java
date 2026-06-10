package ru.mikro.animeplayer.dao;

import ru.mikro.animeplayer.model.Anime;
import java.sql.SQLException;
import java.util.List;

public interface AnimeDAO {

    List<Anime> findAll() throws SQLException;

    List<Anime> searchByTitle(String query) throws SQLException;

}