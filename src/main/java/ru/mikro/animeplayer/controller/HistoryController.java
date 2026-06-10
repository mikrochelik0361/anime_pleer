package ru.mikro.animeplayer.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import ru.mikro.animeplayer.Main;
import ru.mikro.animeplayer.database.DatabaseConfig;
import ru.mikro.animeplayer.model.Anime;
import ru.mikro.animeplayer.model.HistoryItem;
import ru.mikro.animeplayer.util.SessionManager;
import ru.mikro.animeplayer.util.LanguageManager; // ИМПОРТ

import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class HistoryController {

    @FXML
    private ListView<HistoryItem> listHistory;

    @FXML
    public void initialize() {
        listHistory.setCellFactory(lv -> new ListCell<HistoryItem>() {
            @Override
            protected void updateItem(HistoryItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    VBox row = new VBox(5);
                    row.setStyle("-fx-background-color: #16213e; -fx-padding: 12px; -fx-background-radius: 8;");

                    Label titleLabel = new Label(item.getAnimeTitle() + " — " + item.getEpisodeNumber() + " серия (" + item.getEpisodeTitle() + ")");
                    titleLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");

                    int min = item.getProgressSeconds() / 60;
                    int sec = item.getProgressSeconds() % 60;
                    String progressText = item.isFinished() ? "Просмотрено полностью" : "Остановились на " + String.format("%02d:%02d", min, sec);

                    Label progressLabel = new Label(progressText);
                    progressLabel.setStyle("-fx-text-fill: " + (item.isFinished() ? "#2ecc71;" : "#e94560;") + " -fx-font-size: 12px;");

                    String formattedDate = new SimpleDateFormat("dd.MM.yyyy HH:mm").format(item.getWatchedAt());
                    Label dateLabel = new Label("Дата просмотра: " + formattedDate);
                    dateLabel.setStyle("-fx-text-fill: #a0a0a0; -fx-font-size: 11px;");

                    row.getChildren().addAll(titleLabel, progressLabel, dateLabel);
                    setGraphic(row);
                    setStyle("-fx-background-color: transparent; -fx-padding: 5px;");
                }
            }
        });
        listHistory.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                HistoryItem selected = listHistory.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    openAnimeDetailFromHistory(selected);
                }
            }
        });

        loadHistory();
    }

    private void loadHistory() {
        if (!SessionManager.isLoggedIn()) return;

        List<HistoryItem> historyList = new ArrayList<>();

        String sql = "SELECT e.anime_id, wp.episode_id, a.title_ru, e.episode_number, e.title, wp.watch_time, wp.is_completed, wp.last_watched_at " +
                "FROM watch_progress wp " +
                "JOIN episodes e ON wp.episode_id = e.id " +
                "JOIN anime a ON e.anime_id = a.id " +
                "WHERE wp.user_id = ? " +
                "ORDER BY wp.last_watched_at DESC";

        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, SessionManager.getCurrentUser().getId());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                HistoryItem item = new HistoryItem(
                        rs.getInt("anime_id"),
                        rs.getInt("episode_id"),
                        rs.getString("title_ru"),
                        rs.getInt("episode_number"),
                        rs.getString("title"),
                        rs.getInt("watch_time"),
                        rs.getBoolean("is_completed"),
                        rs.getTimestamp("last_watched_at")
                );
                historyList.add(item);
            }

            listHistory.getItems().setAll(historyList);

        } catch (SQLException e) {
            System.err.println("Ошибка загрузки истории просмотров: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleCatalog() {
        navigate("/fxml/main.fxml", "title.catalog");
    }

    @FXML
    private void handleSettings() {
        navigate("/fxml/settings.fxml", "title.settings");
    }

    @FXML
    private void handleMyLists() {
        navigate("/fxml/my_lists.fxml", "title.mylists");
    }

    @FXML
    private void handleLogout() {
        SessionManager.setCurrentUser(null);
        navigate("/fxml/login.fxml", "menu.logout");
    }

    private void navigate(String fxmlPath, String titleKey) {
        try {
            Stage stage = (Stage) listHistory.getScene().getWindow();
            double w = stage.getWidth();
            double h = stage.getHeight();

            // Передаем LanguageManager.getBundle()
            FXMLLoader loader = new FXMLLoader(Main.class.getResource(fxmlPath), LanguageManager.getBundle());
            Parent root = loader.load();

            Scene scene = new Scene(root, w, h);
            stage.setScene(scene);

            String localizedTitle = LanguageManager.getBundle().containsKey(titleKey)
                    ? LanguageManager.getBundle().getString(titleKey)
                    : titleKey;
            stage.setTitle("Видеоплеер аниме — " + localizedTitle);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void openAnimeDetailFromHistory(HistoryItem item) {
        try {
            Anime anime = null;
            String sql = "SELECT * FROM anime WHERE id = ?";
            try (Connection conn = DatabaseConfig.getInstance().getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, item.getAnimeId());
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    anime = new Anime();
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
                    anime.setAnilibriaId(rs.getInt("anilibria_id"));

                    String genresStr = rs.getString("genres");
                    if (genresStr != null && !genresStr.isEmpty()) {
                        anime.setGenres(List.of(genresStr.split(",")));
                    }
                }
            }

            if (anime != null) {
                Stage stage = (Stage) listHistory.getScene().getWindow();
                double w = stage.getWidth();
                double h = stage.getHeight();

                // Передаем LanguageManager.getBundle()
                FXMLLoader loader = new FXMLLoader(Main.class.getResource("/fxml/anime_detail.fxml"), LanguageManager.getBundle());
                Parent root = loader.load();

                AnimeDetailController controller = loader.getController();
                controller.setTargetEpisodeNumber(item.getEpisodeNumber());
                controller.setAnime(anime);

                Scene scene = new Scene(root, w, h);
                stage.setScene(scene);
                stage.setTitle("Видеоплеер аниме — " + anime.getTitleRu());
            }

        } catch (Exception e) {
            System.err.println("Ошибка перехода из истории в детали: " + e.getMessage());
            e.printStackTrace();
        }
    }
}