package ru.mikro.animeplayer.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import ru.mikro.animeplayer.Main;
import ru.mikro.animeplayer.dao.AnimeDAO;
import ru.mikro.animeplayer.dao.AnimeDAOImpl;
import ru.mikro.animeplayer.model.Anime;
import ru.mikro.animeplayer.util.SessionManager;
import ru.mikro.animeplayer.util.LanguageManager; // ИМПОРТ
import javafx.scene.control.ComboBox;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MainController {

    @FXML
    private Button btnMyLists;
    @FXML
    private TextField searchField;
    @FXML
    private FlowPane animeGrid;

    @FXML
    private ComboBox<String> cmbGenreFilter;
    @FXML
    private ComboBox<String> cmbTypeFilter;
    @FXML
    private ComboBox<String> cmbSort;

    private AnimeDAO animeDAO;
    private final List<Anime> allAnimeList = new ArrayList<>();

    @FXML
    public void initialize() {
        try {
            animeDAO = new AnimeDAOImpl();
            setupFilters();
            loadAnimeData();

            searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());
            cmbGenreFilter.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> applyFilters());
            cmbTypeFilter.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> applyFilters());
            cmbSort.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> applyFilters());

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void setupFilters() {
        cmbGenreFilter.getItems().addAll(
                "Все жанры", "Экшен", "Фэнтези", "Драма", "Комедия", "Школа", "Сёнен", "Фантастика", "Романтика"
        );
        cmbGenreFilter.getSelectionModel().selectFirst();

        cmbTypeFilter.getItems().addAll(
                "Все типы", "ТВ-сериал", "Фильм", "OVA", "ONA"
        );
        cmbTypeFilter.getSelectionModel().selectFirst();

        cmbSort.getItems().addAll(
                "Без сортировки",
                "По рейтингу (выс.)",
                "По рейтингу (низ.)",
                "По году (нов.)",
                "По году (стар.)"
        );
        cmbSort.getSelectionModel().selectFirst();

        setupFilterStyles(cmbGenreFilter);
        setupFilterStyles(cmbTypeFilter);
        setupFilterStyles(cmbSort);
    }

    private void setupFilterStyles(ComboBox<String> comboBox) {
        comboBox.setCellFactory(lv -> new ListCell<String>() {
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
        comboBox.setButtonCell(new ListCell<String>() {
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
    }

    private void loadAnimeData() {
        try {
            allAnimeList.clear();
            allAnimeList.addAll(animeDAO.findAll());
            applyFilters();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void applyFilters() {
        String searchQuery = searchField.getText() == null ? "" : searchField.getText().toLowerCase().trim();
        String selectedGenre = cmbGenreFilter.getValue();
        String selectedType = cmbTypeFilter.getValue();
        String selectedSort = cmbSort.getValue();

        List<Anime> filtered = new ArrayList<>();

        for (Anime anime : allAnimeList) {
            boolean matchesSearch = searchQuery.isEmpty() ||
                    (anime.getTitleRu() != null && anime.getTitleRu().toLowerCase().contains(searchQuery)) ||
                    (anime.getTitleEn() != null && anime.getTitleEn().toLowerCase().contains(searchQuery));

            boolean matchesGenre = selectedGenre == null || selectedGenre.equals("Все жанры") ||
                    (anime.getGenres() != null && anime.getGenres().contains(selectedGenre));

            boolean matchesType = selectedType == null || selectedType.equals("Все типы") ||
                    (anime.getType() != null && anime.getType().equalsIgnoreCase(selectedType));

            if (matchesSearch && matchesGenre && matchesType) {
                filtered.add(anime);
            }
        }

        if (selectedSort != null) {
            switch (selectedSort) {
                case "По рейтингу (выс.)":
                    filtered.sort((a1, a2) -> Double.compare(a2.getRating(), a1.getRating()));
                    break;
                case "По рейтингу (низ.)":
                    filtered.sort((a1, a2) -> Double.compare(a1.getRating(), a2.getRating()));
                    break;
                case "По году (нов.)":
                    filtered.sort((a1, a2) -> Integer.compare(a2.getReleaseYear(), a1.getReleaseYear()));
                    break;
                case "По году (стар.)":
                    filtered.sort((a1, a2) -> Integer.compare(a1.getReleaseYear(), a2.getReleaseYear()));
                    break;
            }
        }

        animeGrid.getChildren().clear();
        for (Anime anime : filtered) {
            animeGrid.getChildren().add(createAnimeCard(anime));
        }
    }

    private VBox createAnimeCard(Anime anime) {
        VBox card = new VBox(8);
        card.setPadding(new javafx.geometry.Insets(12));
        card.setPrefWidth(180);
        card.setStyle("-fx-background-color: #16213e; -fx-background-radius: 12; -fx-cursor: hand;");

        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.rgb(0, 0, 0, 0.3));
        shadow.setRadius(15);
        card.setEffect(shadow);

        javafx.scene.layout.StackPane poster = new javafx.scene.layout.StackPane();
        poster.setPrefSize(156, 220);
        poster.setStyle("-fx-background-color: #0f3460; -fx-background-radius: 8;");

        if (anime.getPosterPath() != null && !anime.getPosterPath().isEmpty()) {
            javafx.scene.image.ImageView imageView = new javafx.scene.image.ImageView();
            imageView.setFitWidth(156);
            imageView.setFitHeight(220);
            imageView.setPreserveRatio(false);

            javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle(156, 220);
            clip.setArcWidth(8);
            clip.setArcHeight(8);
            imageView.setClip(clip);

            javafx.scene.image.Image img = new javafx.scene.image.Image(anime.getPosterPath(), true);
            imageView.setImage(img);

            poster.getChildren().add(imageView);
        } else {
            javafx.scene.control.Label posterText = new javafx.scene.control.Label("🎬");
            posterText.setStyle("-fx-font-size: 48px;");
            poster.getChildren().add(posterText);
        }

        // Русское название
        javafx.scene.control.Label lblTitle = new javafx.scene.control.Label(anime.getTitleRu());
        lblTitle.setStyle("-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;");
        lblTitle.setWrapText(true);

        // === АНГЛИЙСКОЕ НАЗВАНИЕ ПОД РУССКИМ (В СТИЛЕ ШИКИМОРИ) ===
        javafx.scene.control.Label lblTitleEn = new javafx.scene.control.Label(anime.getTitleEn());
        lblTitleEn.setStyle("-fx-text-fill: #808090; -fx-font-size: 11px; -fx-font-style: italic;");
        lblTitleEn.setWrapText(true);

        // Инфо-строка
        javafx.scene.control.Label lblInfo = new javafx.scene.control.Label(
                anime.getReleaseYear() + " • " + anime.getType());
        lblInfo.setStyle("-fx-text-fill: #a0a0a0; -fx-font-size: 11px;");

        // Рейтинг
        javafx.scene.control.Label lblRating = new javafx.scene.control.Label("⭐ " + anime.getRating());
        lblRating.setStyle("-fx-text-fill: #f1c40f; -fx-font-size: 12px; -fx-font-weight: bold;");

        // Добавляем постер, русское, английское названия, инфо и рейтинг
        card.getChildren().addAll(poster, lblTitle, lblTitleEn, lblInfo, lblRating);

        // Hover-эффект
        card.setOnMouseEntered(e -> {
            card.setScaleX(1.05);
            card.setScaleY(1.05);
            shadow.setColor(Color.rgb(233, 69, 96, 0.3));
        });
        card.setOnMouseExited(e -> {
            card.setScaleX(1.0);
            card.setScaleY(1.0);
            shadow.setColor(Color.rgb(0, 0, 0, 0.3));
        });

        card.setOnMouseClicked(e -> {
            openAnimeDetail(anime);
        });

        return card;
    }

    private void openAnimeDetail(Anime selectedAnime) {
        try {
            Stage stage = (Stage) searchField.getScene().getWindow();
            double currentWidth = stage.getWidth();
            double currentHeight = stage.getHeight();

            // Передаем LanguageManager.getBundle()
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/fxml/anime_detail.fxml"), LanguageManager.getBundle());
            Parent root = loader.load();

            AnimeDetailController controller = loader.getController();
            controller.setAnime(selectedAnime);

            Scene scene = new Scene(root, currentWidth, currentHeight);
            stage.setScene(scene);
            stage.setTitle("Видеоплеер аниме — " + selectedAnime.getTitleRu());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // === МЕНЮ НАВИГАЦИИ ===

    @FXML
    private void handleCatalog() {
        // Мы уже на каталоге, ничего не делаем
    }

    @FXML
    private void handleMyLists() {
        navigate("/fxml/my_lists.fxml", "title.mylists");
    }

    @FXML
    private void handleHistory() {
        navigate("/fxml/history.fxml", "title.history");
    }

    @FXML
    private void handleSettings() {
        navigate("/fxml/settings.fxml", "title.settings");
    }

    @FXML
    private void handleLogout() {
        SessionManager.setCurrentUser(null);
        navigate("/fxml/login.fxml", "menu.logout");
    }

    private void navigate(String fxmlPath, String titleKey) {
        try {
            Stage stage = (Stage) searchField.getScene().getWindow();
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
}