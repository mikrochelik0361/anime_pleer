package ru.mikro.animeplayer.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import ru.mikro.animeplayer.Main;
import ru.mikro.animeplayer.dao.AnimeDAOImpl;
import ru.mikro.animeplayer.model.Anime;
import ru.mikro.animeplayer.util.LanguageManager;

import java.util.List;

public class AnimeEditController {

    @FXML
    private TextField txtTitleRu, txtTitleEn, txtYear, txtType, txtRating, txtAnilibriaId, txtStudio, txtDirector, txtPosterPath, txtGenres;
    @FXML
    private TextArea txtDescription;
    @FXML
    private Label lblError;

    private Anime currentAnime;

    public void setAnime(Anime anime) {
        this.currentAnime = anime;

        // Заполняем поля текущими значениями
        txtTitleRu.setText(anime.getTitleRu());
        txtTitleEn.setText(anime.getTitleEn());
        txtYear.setText(String.valueOf(anime.getReleaseYear()));
        txtType.setText(anime.getType());
        txtRating.setText(String.valueOf(anime.getRating()));
        txtAnilibriaId.setText(String.valueOf(anime.getAnilibriaId()));
        txtStudio.setText(anime.getStudio());
        txtDirector.setText(anime.getDirector());
        txtPosterPath.setText(anime.getPosterPath());
        txtDescription.setText(anime.getDescription());

        if (anime.getGenres() != null) {
            txtGenres.setText(String.join(",", anime.getGenres()));
        } else {
            txtGenres.setText("");
        }
    }

    @FXML
    private void handleSave() {
        lblError.setText("");

        try {
            // Валидируем и считываем числовые поля
            int year = Integer.parseInt(txtYear.getText().trim());
            double rating = Double.parseDouble(txtRating.getText().trim());
            int anilibriaId = Integer.parseInt(txtAnilibriaId.getText().trim());

            // Обновляем поля объекта
            currentAnime.setTitleRu(txtTitleRu.getText().trim());
            currentAnime.setTitleEn(txtTitleEn.getText().trim());
            currentAnime.setReleaseYear(year);
            currentAnime.setType(txtType.getText().trim());
            currentAnime.setRating(rating);
            currentAnime.setAnilibriaId(anilibriaId);
            currentAnime.setStudio(txtStudio.getText().trim());
            currentAnime.setDirector(txtDirector.getText().trim());
            currentAnime.setPosterPath(txtPosterPath.getText().trim());
            currentAnime.setDescription(txtDescription.getText().trim());

            String genresStr = txtGenres.getText().trim();
            if (!genresStr.isEmpty()) {
                currentAnime.setGenres(List.of(genresStr.split(",")));
            } else {
                currentAnime.setGenres(List.of());
            }

            // Сохраняем изменения в базу данных
            AnimeDAOImpl animeDAO = new AnimeDAOImpl();
            animeDAO.update(currentAnime);

            System.out.println("✅ Изменения аниме сохранены в БД.");

            // Возвращаемся в детальное окно
            handleCancel();

        } catch (NumberFormatException e) {
            lblError.setText("Ошибка: Неверный формат чисел (Год, Рейтинг или ID)!");
        } catch (Exception e) {
            lblError.setText("Ошибка сохранения: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleCancel() {
        try {
            Stage stage = (Stage) txtTitleRu.getScene().getWindow();
            double w = stage.getWidth();
            double h = stage.getHeight();

            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/fxml/anime_detail.fxml"), LanguageManager.getBundle());
            Parent root = loader.load();

            AnimeDetailController controller = loader.getController();
            controller.setAnime(currentAnime);

            Scene scene = new Scene(root, w, h);
            stage.setScene(scene);
            stage.setTitle("Видеоплеер аниме — " + currentAnime.getTitleRu());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}