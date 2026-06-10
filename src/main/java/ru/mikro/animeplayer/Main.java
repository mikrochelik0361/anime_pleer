package ru.mikro.animeplayer;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ru.mikro.animeplayer.util.LanguageManager; // Импортируем наш менеджер языков

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Загружаем стартовый экран авторизации с поддержкой выбранного языка
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"), LanguageManager.getBundle());
        Parent root = loader.load();

        Scene scene = new Scene(root);

        primaryStage.setTitle("Видеоплеер аниме");
        primaryStage.setScene(scene);

        // 1. РАЗРЕШАЕМ изменение размеров окна
        primaryStage.setResizable(true);

        // 2. УСТАНАВЛИВАЕМ минимальные размеры, чтобы интерфейс не сжимался слишком сильно
        primaryStage.setMinWidth(950);   // Минимальная ширина
        primaryStage.setMinHeight(650);  // Минимальная высота

        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}