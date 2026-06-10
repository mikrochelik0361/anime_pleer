package ru.mikro.animeplayer.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.stage.Stage;
import ru.mikro.animeplayer.Main;
import ru.mikro.animeplayer.util.LanguageManager;
import ru.mikro.animeplayer.util.SessionManager;

public class SettingsController {

    @FXML
    private ComboBox<String> cmbLanguage;

    @FXML
    public void initialize() {
        cmbLanguage.getItems().addAll("Русский (RU)", "English (EN)");

        // Выбираем текущий активный язык в списке
        if (LanguageManager.getLocale().getLanguage().equals("en")) {
            cmbLanguage.getSelectionModel().select("English (EN)");
        } else {
            cmbLanguage.getSelectionModel().select("Русский (RU)");
        }

        setupComboBoxStyle(cmbLanguage);

        // Слушатель смены языка
        cmbLanguage.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                if (newVal.contains("English")) {
                    LanguageManager.setLanguage("en");
                } else {
                    LanguageManager.setLanguage("ru");
                }
                // Перезагружаем текущую сцену настроек для мгновенного обновления интерфейса!
                reloadSettingsScene();
            }
        });
    }

    private void setupComboBoxStyle(ComboBox<String> comboBox) {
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

    private void reloadSettingsScene() {
        navigate("/fxml/settings.fxml", "Settings");
    }

    // === МЕНЮ НАВИГАЦИИ ===

    @FXML
    private void handleCatalog() {
        navigate("/fxml/main.fxml", "Catalog");
    }

    @FXML
    private void handleMyLists() {
        navigate("/fxml/my_lists.fxml", "My Lists");
    }

    @FXML
    private void handleHistory() {
        navigate("/fxml/history.fxml", "History");
    }

    @FXML
    private void handleLogout() {
        SessionManager.setCurrentUser(null);
        navigate("/fxml/login.fxml", "Logout");
    }

    private void navigate(String fxmlPath, String title) {
        try {
            Stage stage = (Stage) cmbLanguage.getScene().getWindow();
            double w = stage.getWidth();
            double h = stage.getHeight();

            // ВАЖНО: передаем ResourceBundle при загрузке любого FXML-файла
            FXMLLoader loader = new FXMLLoader(Main.class.getResource(fxmlPath), LanguageManager.getBundle());
            Parent root = loader.load();

            Scene scene = new Scene(root, w, h);
            stage.setScene(scene);
            stage.setTitle("Видеоплеер аниме — " + title);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}