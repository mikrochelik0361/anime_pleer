package ru.mikro.animeplayer.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import ru.mikro.animeplayer.Main;
import ru.mikro.animeplayer.api.AnilibriaApiClient;
import ru.mikro.animeplayer.database.DatabaseConfig;
import ru.mikro.animeplayer.model.Anime;
import ru.mikro.animeplayer.model.User;
import ru.mikro.animeplayer.util.SessionManager;
import ru.mikro.animeplayer.util.LanguageManager; // ИМПОРТ
import ru.mikro.animeplayer.dao.EpisodeDAO;
import ru.mikro.animeplayer.dao.EpisodeDAOImpl;
import ru.mikro.animeplayer.model.Episode;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.sql.*;
import java.util.List;
import java.util.Map;
import ru.mikro.animeplayer.dao.PlaylistDAO;
import ru.mikro.animeplayer.dao.PlaylistDAOImpl;
import java.util.Set;
import java.util.HashSet;

public class AnimeDetailController {

    @FXML
    private Label lblTitle, lblTitleRu, lblTitleEn, lblRating, lblYear, lblType;
    @FXML
    private Label lblGenres, lblStudio, lblEpisodes, lblDescription;
    @FXML
    private Button btnBack, btnWatch, btnAddToPlaylist;
    @FXML
    private ComboBox<String> cmbStatus;
    @FXML
    private ImageView imgPoster;

    @FXML
    private Button btnEdit;

    private int targetEpisodeNumber = -1;
    private final Set<Integer> completedEpisodeIds = new HashSet<>();

    @FXML
    private ListView<Episode> listEpisodes;

    private EpisodeDAO episodeDAO;
    private Episode selectedEpisode;
    private Anime currentAnime;
    private boolean isUpdatingStatus = false;

    public void initialize() {
        // Настройка названий серий с отметками "Просмотрено" и правильным фоном ячеек
        listEpisodes.setCellFactory(lv -> new ListCell<Episode>() {
            @Override
            protected void updateItem(Episode episode, boolean empty) {
                super.updateItem(episode, empty);
                if (empty || episode == null) {
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    String text = episode.getEpisodeNumber() + ". " + episode.getTitle();

                    if (isSelected()) {
                        if (completedEpisodeIds.contains(episode.getId())) {
                            text += "  ✅";
                        }
                        setStyle("-fx-background-color: #0f3460; -fx-text-fill: #e94560; -fx-font-weight: bold;");
                    } else {
                        if (completedEpisodeIds.contains(episode.getId())) {
                            text += "  ✅";
                            setStyle("-fx-background-color: #16213e; -fx-text-fill: #2ecc71; -fx-font-weight: bold;");
                        } else {
                            setStyle("-fx-background-color: #16213e; -fx-text-fill: white; -fx-font-weight: normal;");
                        }
                    }
                    setText(text);
                }
            }
        });

        listEpisodes.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    selectedEpisode = newValue;
                    if (selectedEpisode != null) {
                        System.out.println("Выбрана серия: " + selectedEpisode.getTitle() + " (ID: " + selectedEpisode.getId() + ")");
                    }
                }
        );

        cmbStatus.getItems().addAll(
                "Запланировано",
                "Смотрю",
                "Просмотрено",
                "Пересматриваю",
                "Брошено"
        );

        cmbStatus.setCellFactory(lv -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    setStyle("-fx-text-fill: white; -fx-background-color: #16213e; -fx-padding: 8px;");
                }
            }
        });

        cmbStatus.setButtonCell(new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
                }
            }
        });

        cmbStatus.getSelectionModel().selectedItemProperty().addListener((observable, oldStatus, newStatus) -> {
            if (newStatus != null && !isUpdatingStatus) {
                saveStatusToDatabase(newStatus);
            }
        });

        // (Дублирующий белый setCellFactory удален!)
    }

    public void setAnime(Anime anime) {
        this.currentAnime = anime;

        if (anime.getPosterPath() != null && !anime.getPosterPath().isEmpty()) {
            Image image = new Image(anime.getPosterPath(), true);
            imgPoster.setImage(image);
        } else {
            imgPoster.setImage(null);
        }

        lblTitle.setText(anime.getTitleRu());
        lblTitleRu.setText(anime.getTitleRu());
        lblTitleEn.setText(anime.getTitleEn());
        lblRating.setText("⭐ " + anime.getRating());
        lblYear.setText(String.valueOf(anime.getReleaseYear()));
        lblType.setText(anime.getType());
        if (anime.getGenres() != null && !anime.getGenres().isEmpty()) {
            lblGenres.setText("Жанры: " + String.join(", ", anime.getGenres()));
        } else {
            lblGenres.setText("Жанры: —");
        }
        lblStudio.setText("Студия: " + anime.getStudio());
        lblEpisodes.setText("Серий: " + anime.getEpisodesCount());
        lblDescription.setText(anime.getDescription());

        loadEpisodes();
        loadSavedStatus();

        if (SessionManager.isLoggedIn() && "admin".equalsIgnoreCase(SessionManager.getCurrentUser().getRole())) {
            btnEdit.setVisible(true);
            btnEdit.setManaged(true); // Позволяет элементу корректно занять место на экране
        } else {
            btnEdit.setVisible(false);
            btnEdit.setManaged(false);
        }
    }

    private void loadSavedStatus() {
        if (!SessionManager.isLoggedIn() || currentAnime == null) return;

        User user = SessionManager.getCurrentUser();
        String sql = "SELECT status FROM user_anime_status WHERE user_id = ? AND anime_id = ?";

        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, user.getId());
            stmt.setInt(2, currentAnime.getId());

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String savedStatus = rs.getString("status");

                isUpdatingStatus = true;
                cmbStatus.getSelectionModel().select(savedStatus);
                isUpdatingStatus = false;

                System.out.println("ℹ️ Загружен статус аниме из БД: " + savedStatus);
            } else {
                cmbStatus.getSelectionModel().clearSelection();
            }

        } catch (SQLException e) {
            System.err.println("Ошибка загрузки статуса аниме: " + e.getMessage());
        }
    }

    private void saveStatusToDatabase(String statusName) {
        if (!SessionManager.isLoggedIn() || currentAnime == null) {
            System.out.println("Ошибка: сохранение невозможно (пользователь не авторизован)");
            return;
        }

        User user = SessionManager.getCurrentUser();
        String sql = "INSERT INTO user_anime_status (user_id, anime_id, status) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE status = ?";

        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, user.getId());
            stmt.setInt(2, currentAnime.getId());
            stmt.setString(3, statusName);
            stmt.setString(4, statusName);

            stmt.executeUpdate();
            System.out.println("✅ Статус аниме '" + currentAnime.getTitleRu() + "' изменен на: " + statusName);

        } catch (SQLException e) {
            System.err.println("Ошибка сохранения статуса в БД: " + e.getMessage());
        }
    }

    private void loadEpisodes() {
        try {
            episodeDAO = new EpisodeDAOImpl();
            List<Episode> episodes = episodeDAO.findByAnimeId(currentAnime.getId());

            loadCompletedEpisodes();

            listEpisodes.getItems().clear();
            listEpisodes.getItems().addAll(episodes);

            if (currentAnime.getAnilibriaId() > 0) {
                System.out.println("Запуск фонового потока для запроса к AniLibria ID: " + currentAnime.getAnilibriaId());

                new Thread(() -> {
                    try {
                        AnilibriaApiClient client = new AnilibriaApiClient();
                        Map<Integer, String> streams = client.getEpisodesStreams(currentAnime.getAnilibriaId());

                        javafx.application.Platform.runLater(() -> {
                            for (Episode ep : episodes) {
                                String streamUrl = null;
                                if (streams != null) {
                                    streamUrl = streams.get(ep.getEpisodeNumber());
                                }

                                if (streamUrl != null && !streamUrl.isEmpty()) {
                                    ep.setVideoUrl(streamUrl);
                                    System.out.println("Серия " + ep.getEpisodeNumber() + " успешно связана с видеопотоком (фоново).");
                                } else {
                                    if (ep.getKodikId() != null && !ep.getKodikId().isEmpty()) {
                                        ep.setVideoUrl(ep.getKodikId());
                                    }
                                }
                            }

                            listEpisodes.refresh();
                            System.out.println("✅ Видеопотоки успешно сопоставлены в фоновом режиме!");
                        });
                    } catch (Exception e) {
                        System.err.println("Ошибка в фоновом потоке запроса видео: " + e.getMessage());
                    }
                }).start();
            }

            if (!episodes.isEmpty()) {
                boolean selected = false;
                if (targetEpisodeNumber > 0) {
                    for (Episode ep : episodes) {
                        if (ep.getEpisodeNumber() == targetEpisodeNumber) {
                            listEpisodes.getSelectionModel().select(ep);
                            selectedEpisode = ep;
                            selected = true;
                            System.out.println("🎯 Автовыбор серии из истории: " + ep.getEpisodeNumber());
                            break;
                        }
                    }
                }
                if (!selected) {
                    listEpisodes.getSelectionModel().selectFirst();
                    selectedEpisode = episodes.get(0);
                }
            }

        } catch (SQLException e) {
            System.err.println("Ошибка загрузки серий: " + e.getMessage());
        }
    }

    @FXML
    private void handleBack() {
        try {
            Stage stage = (Stage) btnBack.getScene().getWindow();

            // Передаем LanguageManager.getBundle()
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/fxml/main.fxml"), LanguageManager.getBundle());
            Parent root = loader.load();

            Scene scene = new Scene(root, stage.getWidth(), stage.getHeight());
            stage.setScene(scene);
            stage.setTitle("Видеоплеер аниме — " + LanguageManager.getBundle().getString("title.catalog"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleWatch() {
        if (selectedEpisode == null) {
            System.out.println("Пожалуйста, выберите серию для просмотра.");
            return;
        }

        try {
            Stage stage = (Stage) btnWatch.getScene().getWindow();
            double currentWidth = stage.getWidth();
            double currentHeight = stage.getHeight();

            // Передаем LanguageManager.getBundle()
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/fxml/player.fxml"), LanguageManager.getBundle());
            Parent playerRoot = loader.load();
            PlayerController playerController = loader.getController();

            playerController.loadEpisode(selectedEpisode, currentAnime);

            Scene playerScene = new Scene(playerRoot, currentWidth, currentHeight);
            stage.setScene(playerScene);
            stage.setTitle("Видеоплеер аниме — " + currentAnime.getTitleRu() + " (" + selectedEpisode.getEpisodeNumber() + " серия)");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAddToPlaylist() {
        if (!SessionManager.isLoggedIn()) {
            System.out.println("Ошибка: пользователь не авторизован!");
            return;
        }

        User user = SessionManager.getCurrentUser();

        try {
            PlaylistDAO playlistDAO = new PlaylistDAOImpl();
            List<String> playlists = playlistDAO.getUserPlaylists(user.getId());

            if (!playlists.contains("Избранное")) {
                playlistDAO.createPlaylist(user.getId(), "Избранное");
                System.out.println("Создан плейлист 'Избранное'");
            }

            int playlistId = playlistDAO.getPlaylistId(user.getId(), "Избранное");
            boolean added = playlistDAO.addAnimeToPlaylist(playlistId, currentAnime.getId());

            if (added) {
                System.out.println("✅ Аниме добавлено в 'Избранное': " + currentAnime.getTitleRu());
            } else {
                System.out.println("⚠️ Аниме уже в плейлисте: " + currentAnime.getTitleRu());
            }

        } catch (SQLException e) {
            System.err.println("Ошибка добавления в плейлист: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void setTargetEpisodeNumber(int episodeNumber) {
        this.targetEpisodeNumber = episodeNumber;
    }

    private void loadCompletedEpisodes() {
        completedEpisodeIds.clear();
        if (!SessionManager.isLoggedIn() || currentAnime == null) return;

        String sql = "SELECT wp.episode_id FROM watch_progress wp " +
                "JOIN episodes e ON wp.episode_id = e.id " +
                "WHERE wp.user_id = ? AND e.anime_id = ? AND wp.is_completed = 1";

        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, SessionManager.getCurrentUser().getId());
            stmt.setInt(2, currentAnime.getId());

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                completedEpisodeIds.add(rs.getInt("episode_id"));
            }
            System.out.println("ℹ️ Загружено просмотренных серий для этого аниме: " + completedEpisodeIds.size());

        } catch (SQLException e) {
            System.err.println("Ошибка загрузки просмотренных серий: " + e.getMessage());
        }
    }
    @FXML
    private void handleEdit() {
        try {
            Stage stage = (Stage) btnEdit.getScene().getWindow();
            double w = stage.getWidth();
            double h = stage.getHeight();

            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/fxml/anime_edit.fxml"), LanguageManager.getBundle());
            Parent root = loader.load();

            // Передаем текущее аниме в контроллер редактора
            AnimeEditController controller = loader.getController();
            controller.setAnime(currentAnime);

            Scene scene = new Scene(root, w, h);
            stage.setScene(scene);
            stage.setTitle("Видеоплеер аниме — Редактирование");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}