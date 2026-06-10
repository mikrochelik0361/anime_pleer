package ru.mikro.animeplayer.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import ru.mikro.animeplayer.Main;
import ru.mikro.animeplayer.dao.UserDAO;
import ru.mikro.animeplayer.dao.UserDAOImpl;
import ru.mikro.animeplayer.model.User;
import ru.mikro.animeplayer.util.SessionManager;
import ru.mikro.animeplayer.util.LanguageManager;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    private Button loginButton;

    private UserDAO userDAO;

    @FXML
    public void initialize() {
        try {
            userDAO = new UserDAOImpl();
        } catch (Exception e) {
            errorLabel.setText("Ошибка подключения к БД");
        }
    }

    @FXML
    private void handleLogin() {
        String login = usernameField.getText().trim();
        String pass = passwordField.getText().trim();

        if (login.isEmpty() || pass.isEmpty()) {
            errorLabel.setText("Заполните все поля!");
            return;
        }

        try {
            User user = userDAO.authenticate(login, pass);

            if (user != null) {
                System.out.println("Успешный вход: " + user.getUsername());

                SessionManager.setCurrentUser(user);

                // Переход на главный экран с поддержкой локализации
                Stage stage = (Stage) loginButton.getScene().getWindow();

                // Передаем LanguageManager.getBundle()
                FXMLLoader loader = new FXMLLoader(Main.class.getResource("/fxml/main.fxml"), LanguageManager.getBundle());
                Parent root = loader.load();

                Scene scene = new Scene(root, 1100, 700);
                stage.setScene(scene);

                // Переведенный заголовок из messages.properties
                stage.setTitle("Видеоплеер аниме — " + LanguageManager.getBundle().getString("title.catalog"));
                stage.setWidth(1100);
                stage.setHeight(700);
            } else {
                errorLabel.setText("Неверный логин или пароль!");
            }

        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText("Ошибка: " + e.getMessage());
        }
    }
    @FXML
    private void handleShowRegister() {
        try {
            // Получаем текущее Stage (окно) через кнопку входа
            Stage stage = (Stage) loginButton.getScene().getWindow();
            double w = stage.getWidth();
            double h = stage.getHeight();

            // Загружаем регистрацию с передачей ResourceBundle
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/fxml/register.fxml"), LanguageManager.getBundle());
            Parent root = loader.load();

            Scene scene = new Scene(root, w, h);
            stage.setScene(scene);
            stage.setTitle("Видеоплеер аниме — " + LanguageManager.getBundle().getString("title.register"));
        } catch (Exception e) {
            System.err.println("Ошибка перехода на форму регистрации: " + e.getMessage());
            e.printStackTrace();
        }
    }
}