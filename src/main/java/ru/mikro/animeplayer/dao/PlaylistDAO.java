package ru.mikro.animeplayer.dao;

import ru.mikro.animeplayer.model.Anime;
import java.sql.SQLException;
import java.util.List;

public interface PlaylistDAO {

    boolean createPlaylist(int userId, String name) throws SQLException;

    boolean addAnimeToPlaylist(int playlistId, int animeId) throws SQLException;

    boolean removeAnimeFromPlaylist(int playlistId, int animeId) throws SQLException;

    List<Anime> getPlaylistAnime(int userId, String playlistName) throws SQLException;

    List<String> getUserPlaylists(int userId) throws SQLException;

    int getPlaylistId(int userId, String name) throws SQLException;
}