package ru.mikro.animeplayer.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import ru.mikro.animeplayer.Main;
import ru.mikro.animeplayer.dao.UserDAO;
import ru.mikro.animeplayer.dao.UserDAOImpl;
import ru.mikro.animeplayer.util.LanguageManager;

public class RegisterController {

    @FXML
    private TextField usernameField;
    @FXML
    private TextField emailField; // СВЯЗЫВАЕМ ПОЛЕ EMAIL
    @FXML
    private PasswordField passwordField;
    @FXML
    private PasswordField confirmPasswordField;
    @FXML
    private Label errorLabel;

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
    private void handleRegister() {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim(); // ЧИТАЕМ ЗНАЧЕНИЕ EMAIL
        String password = passwordField.getText().trim();
        String confirmPassword = confirmPasswordField.getText().trim();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            errorLabel.setText("Заполните все поля!");
            return;
        }

        // Проверка совпадения паролей
        if (!password.equals(confirmPassword)) {
            errorLabel.setText("Пароли не совпадают!");
            return;
        }

        try {
            // Передаем email третьим аргументом в ваш оригинальный метод register
            boolean success = userDAO.register(username, password, email);

            if (success) {
                System.out.println("✅ Новый пользователь зарегистрирован: " + username);
                handleShowLogin();
            } else {
                errorLabel.setText("Этот логин или почта уже заняты!");
            }

        } catch (Exception e) {
            e.printStackTrace();
            errorLabel.setText("Ошибка регистрации: " + e.getMessage());
        }
    }

    @FXML
    private void handleShowLogin() {
        try {
            Stage stage = (Stage) usernameField.getScene().getWindow();
            double w = stage.getWidth();
            double h = stage.getHeight();

            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/fxml/login.fxml"), LanguageManager.getBundle());
            Parent root = loader.load();

            Scene scene = new Scene(root, w, h);
            stage.setScene(scene);
            stage.setTitle("Видеоплеер аниме — " + LanguageManager.getBundle().getString("login.title"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}