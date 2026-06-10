package ru.mikro.animeplayer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

/**
 * Главное окно с боковым меню и каталогом аниме.
 */
public class MainWindow {

    public void show(Stage stage) {
        // =================== БОКОВОЕ МЕНЮ ===================
        VBox sidebar = new VBox(10);
        sidebar.setPadding(new Insets(20));
        sidebar.setPrefWidth(220);
        sidebar.setStyle("-fx-background-color: #16213e;");

        // Логотип
        Label logo = new Label("🎬 АНИМЕ ПЛЕЕР");
        logo.setStyle("-fx-text-fill: #e94560; -fx-font-size: 16px; -fx-font-weight: bold;");

        // Кнопки меню
        Button btnCatalog = createMenuButton("📺 Каталог", true);
        Button btnMyLists = createMenuButton("📁 Мои списки", false);
        Button btnHistory = createMenuButton("⏱ История", false);
        Button btnSettings = createMenuButton("⚙ Настройки", false);

        // Разделитель
        VBox spacer = new VBox();
        VBox.setVgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        // Кнопка выхода
        Button btnLogout = createMenuButton("🚪 Выйти", false);
        btnLogout.setOnAction(e -> {
            // Вернуться на экран входа
            try {
                new Main().start(stage);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        sidebar.getChildren().addAll(logo, new Label(""), btnCatalog, btnMyLists, btnHistory, btnSettings, spacer, btnLogout);

        // =================== ВЕРХНЯЯ ПАНЕЛЬ ===================
        HBox topBar = new HBox(15);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(15, 25, 15, 25));
        topBar.setStyle("-fx-background-color: #16213e;");

        Label title = new Label("Каталог аниме");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");

        // Поле поиска
        javafx.scene.control.TextField searchField = new javafx.scene.control.TextField();
        searchField.setPromptText("🔍 Поиск...");
        searchField.setPrefWidth(300);
        searchField.setStyle("-fx-background-color: #0f3460; -fx-text-fill: white; -fx-prompt-text-fill: #666;");

        topBar.getChildren().addAll(title, searchField);

        // =================== КАРТОЧКИ АНИМЕ ===================
        FlowPane catalog = new FlowPane();
        catalog.setHgap(20);
        catalog.setVgap(20);
        catalog.setPadding(new Insets(25));
        catalog.setStyle("-fx-background-color: #1a1a2e;");

        // Пока добавим тестовые карточки (потом будут из БД)
        catalog.getChildren().addAll(
                createAnimeCard("Атака титанов", "2013", "8.8", "ТВ-сериал"),
                createAnimeCard("Токийский гуль", "2014", "8.0", "ТВ-сериал"),
                createAnimeCard("Судьба: Ночь схватки", "2006", "7.4", "ТВ-сериал"),
                createAnimeCard("Евангелион", "1995", "8.5", "ТВ-сериал"),
                createAnimeCard("Ковбой Бибоп", "1998", "8.9", "ТВ-сериал"),
                createAnimeCard("Стальной алхимик", "2009", "9.1", "ТВ-сериал")
        );

        ScrollPane scrollPane = new ScrollPane(catalog);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #1a1a2e;");

        // =================== СБОРКА ===================
        BorderPane root = new BorderPane();
        root.setLeft(sidebar);
        root.setTop(topBar);
        root.setCenter(scrollPane);

        Scene scene = new Scene(root, 1100, 700);
        stage.setTitle("Видеоплеер аниме — Каталог");
        stage.setScene(scene);
        stage.show();
    }

    // Создание кнопки меню
    private Button createMenuButton(String text, boolean isActive) {
        Button btn = new Button(text);
        btn.setPrefWidth(180);
        btn.setAlignment(Pos.CENTER_LEFT);

        if (isActive) {
            btn.setStyle("-fx-background-color: #e94560; -fx-text-fill: white; -fx-font-size: 13px; -fx-padding: 12 15;");
        } else {
            btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #a0a0a0; -fx-font-size: 13px; -fx-padding: 12 15;");
        }

        btn.setOnMouseEntered(e -> {
            if (!isActive) btn.setStyle("-fx-background-color: #1f2f4f; -fx-text-fill: white; -fx-font-size: 13px; -fx-padding: 12 15;");
        });
        btn.setOnMouseExited(e -> {
            if (!isActive) btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #a0a0a0; -fx-font-size: 13px; -fx-padding: 12 15;");
        });

        return btn;
    }

    // Создание карточки аниме
    private VBox createAnimeCard(String title, String year, String rating, String type) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(12));
        card.setPrefWidth(180);
        card.setStyle("-fx-background-color: #16213e; -fx-background-radius: 12;");

        // Эффект тени
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.rgb(0, 0, 0, 0.3));
        shadow.setRadius(15);
        card.setEffect(shadow);

        // Постер-заглушка (цветной квадрат)
        javafx.scene.layout.StackPane poster = new javafx.scene.layout.StackPane();
        poster.setPrefSize(156, 220);
        poster.setStyle("-fx-background-color: #0f3460; -fx-background-radius: 8;");

        Label posterText = new Label("🎬");
        posterText.setStyle("-fx-font-size: 48px;");
        poster.getChildren().add(posterText);

        // Информация
        Label lblTitle = new Label(title);
        lblTitle.setStyle("-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;");
        lblTitle.setWrapText(true);

        Label lblInfo = new Label(year + " • " + type);
        lblInfo.setStyle("-fx-text-fill: #a0a0a0; -fx-font-size: 11px;");

        Label lblRating = new Label("⭐ " + rating);
        lblRating.setStyle("-fx-text-fill: #f1c40f; -fx-font-size: 12px; -fx-font-weight: bold;");

        card.getChildren().addAll(poster, lblTitle, lblInfo, lblRating);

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

        // Клик по карточке
        card.setOnMouseClicked(e -> {
            System.out.println("Выбрано аниме: " + title);
        });

        return card;
    }
}