package ru.mikro.animeplayer.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.layout.FlowPane;
import javafx.stage.Stage;
import ru.mikro.animeplayer.Main;
import ru.mikro.animeplayer.dao.PlaylistDAO;
import ru.mikro.animeplayer.dao.PlaylistDAOImpl;
import ru.mikro.animeplayer.model.Anime;
import ru.mikro.animeplayer.util.SessionManager;
import ru.mikro.animeplayer.util.LanguageManager; // ИМПОРТ

import java.sql.SQLException;
import java.util.List;

public class MyListsController {

    @FXML
    private Button btnBack;
    @FXML
    private ListView<String> listPlaylists;
    @FXML
    private FlowPane animeGrid;

    private PlaylistDAO playlistDAO;

    @FXML
    public void initialize() {
        try {
            playlistDAO = new PlaylistDAOImpl();
            loadPlaylists();

            listPlaylists.setOnMouseClicked(e -> {
                String selected = listPlaylists.getSelectionModel().getSelectedItem();
                if (selected != null && !selected.equals("Нет плейлистов")) {
                    loadPlaylistAnime(selected);
                }
            });

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadPlaylists() {
        try {
            List<String> playlists = playlistDAO.getUserPlaylists(SessionManager.getCurrentUser().getId());
            listPlaylists.getItems().clear();

            if (playlists.isEmpty()) {
                listPlaylists.getItems().add("Нет плейлистов");
            } else {
                listPlaylists.getItems().addAll(playlists);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadPlaylistAnime(String playlistName) {
        try {
            List<Anime> animeList = playlistDAO.getPlaylistAnime(
                    SessionManager.getCurrentUser().getId(),
                    playlistName
            );

            animeGrid.getChildren().clear();

            for (Anime anime : animeList) {
                javafx.scene.layout.VBox card = createAnimeCard(anime);
                animeGrid.getChildren().add(card);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private javafx.scene.layout.VBox createAnimeCard(Anime anime) {
        javafx.scene.layout.VBox card = new javafx.scene.layout.VBox(8);
        card.setPadding(new javafx.geometry.Insets(12));
        card.setPrefWidth(180);
        card.setStyle("-fx-background-color: #16213e; -fx-background-radius: 12; -fx-cursor: hand;");

        // Постер
        javafx.scene.image.ImageView poster = new javafx.scene.image.ImageView();
        poster.setFitWidth(156);
        poster.setFitHeight(210);
        poster.setPreserveRatio(false);

        javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle(156, 210);
        clip.setArcWidth(12);
        clip.setArcHeight(12);
        poster.setClip(clip);

        // Картинка теперь будет загружаться автоматически, так как poster_path считывается из БД!
        if (anime.getPosterPath() != null && !anime.getPosterPath().isEmpty()) {
            javafx.scene.image.Image img = new javafx.scene.image.Image(anime.getPosterPath(), true);
            poster.setImage(img);
        }

        // Русское название
        javafx.scene.control.Label title = new javafx.scene.control.Label(anime.getTitleRu());
        title.setStyle("-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;");
        title.setWrapText(true);

        // Английское название под русским
        javafx.scene.control.Label titleEn = new javafx.scene.control.Label(anime.getTitleEn());
        titleEn.setStyle("-fx-text-fill: #808090; -fx-font-size: 11px; -fx-font-style: italic;");
        titleEn.setWrapText(true);

        // Дополнительная инфо-строка
        javafx.scene.control.Label info = new javafx.scene.control.Label(
                anime.getReleaseYear() + " • " + anime.getType());
        info.setStyle("-fx-text-fill: #a0a0a0; -fx-font-size: 11px;");

        // Добавляем элементы в карточку
        card.getChildren().addAll(poster, title, titleEn, info);

        card.setOnMouseClicked(e -> {
            try {
                Stage stage = (Stage) card.getScene().getWindow();
                double w = stage.getWidth();
                double h = stage.getHeight();

                // Передаем LanguageManager.getBundle()
                FXMLLoader loader = new FXMLLoader(Main.class.getResource("/fxml/anime_detail.fxml"), LanguageManager.getBundle());
                Parent root = loader.load();

                AnimeDetailController controller = loader.getController();
                controller.setAnime(anime); // Передаем полный, заполненный объект Anime!

                Scene scene = new Scene(root, w, h);
                stage.setScene(scene);
                stage.setTitle("Видеоплеер аниме — " + anime.getTitleRu());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        return card;
    }

    @FXML
    private void handleBack() {
        try {
            Stage stage = (Stage) btnBack.getScene().getWindow();
            double currentWidth = stage.getWidth();
            double currentHeight = stage.getHeight();

            // Передаем LanguageManager.getBundle()
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/fxml/main.fxml"), LanguageManager.getBundle());
            Parent root = loader.load();

            Scene scene = new Scene(root, currentWidth, currentHeight);
            stage.setScene(scene);
            stage.setTitle("Видеоплеер аниме — " + LanguageManager.getBundle().getString("title.catalog"));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}