package ru.mikro.animeplayer.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.StackPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.stage.Stage;
import javafx.util.Duration;
import ru.mikro.animeplayer.Main;
import ru.mikro.animeplayer.dao.WatchProgressDAO;
import ru.mikro.animeplayer.dao.WatchProgressDAOImpl;
import ru.mikro.animeplayer.model.Anime;
import ru.mikro.animeplayer.model.Episode;
import ru.mikro.animeplayer.util.SessionManager;
import ru.mikro.animeplayer.util.LanguageManager; // ИМПОРТ

import java.sql.SQLException;

public class PlayerController {

    @FXML
    private StackPane playerContainer;
    @FXML
    private Label lblTitle;
    @FXML
    private Button btnBack, btnPlayPause, btnStop;
    @FXML
    private Slider progressSlider, volumeSlider;
    @FXML
    private Label lblTime;

    private MediaView mediaView;
    private MediaPlayer mediaPlayer;
    private Anime currentAnime;
    private Episode currentEpisode;
    private boolean isPlaying = false;
    private WatchProgressDAO watchProgressDAO;

    public void initialize() {
        try {
            watchProgressDAO = new WatchProgressDAOImpl();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        mediaView = new MediaView();
        playerContainer.getChildren().clear();
        playerContainer.getChildren().add(mediaView);

        playerContainer.widthProperty().addListener((observable, oldValue, newValue) -> {
            mediaView.setFitWidth(newValue.doubleValue());
        });

        playerContainer.heightProperty().addListener((observable, oldValue, newValue) -> {
            mediaView.setFitHeight(newValue.doubleValue());
        });
        mediaView.setPreserveRatio(true);
    }

    public void loadEpisode(Episode episode, Anime anime) {
        this.currentEpisode = episode;
        this.currentAnime = anime;

        if (lblTitle != null) {
            lblTitle.setText(anime.getTitleRu() + " - " + episode.getTitle());
        }

        if (episode != null && episode.getVideoUrl() != null && !episode.getVideoUrl().isEmpty()) {
            playVideo(episode.getVideoUrl());
        } else {
            System.err.println("Видеопоток отсутствует для серии: " + (episode != null ? episode.getTitle() : "N/A"));
            lblTitle.setText("Ошибка: Видеопоток не найден. Проверьте anilibria_id в БД.");
        }
    }

    private void playVideo(String url) {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
        }

        try {
            System.out.println("Запуск потока: " + url);
            Media media = new Media(url);
            mediaPlayer = new MediaPlayer(media);
            mediaView.setMediaPlayer(mediaPlayer);

            mediaPlayer.setOnReady(() -> {
                progressSlider.setMax(mediaPlayer.getTotalDuration().toSeconds());
                volumeSlider.setValue(mediaPlayer.getVolume() * 100);

                loadSavedProgress();

                mediaPlayer.play();
                btnPlayPause.setText("⏸");
                isPlaying = true;
            });

            mediaPlayer.currentTimeProperty().addListener((obs, oldTime, newTime) -> {
                if (!progressSlider.isValueChanging()) {
                    progressSlider.setValue(newTime.toSeconds());
                    updateProgressDisplay(newTime);
                }
            });

            mediaPlayer.setOnEndOfMedia(() -> {
                saveProgress(true);
                btnPlayPause.setText("▶");
                isPlaying = false;
            });

            progressSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
                if (progressSlider.isValueChanging() && mediaPlayer != null) {
                    mediaPlayer.seek(Duration.seconds(newVal.doubleValue()));
                }
            });

            volumeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
                if (mediaPlayer != null) {
                    mediaPlayer.setVolume(newVal.doubleValue() / 100.0);
                }
            });

        } catch (Exception e) {
            System.err.println("Ошибка при загрузке MediaPlayer: " + e.getMessage());
            lblTitle.setText("Ошибка воспроизведения формата HLS.");
        }
    }

    private void loadSavedProgress() {
        if (SessionManager.isLoggedIn() && watchProgressDAO != null && currentEpisode != null) {
            try {
                int savedTime = watchProgressDAO.getProgress(
                        SessionManager.getCurrentUser().getId(),
                        currentEpisode.getId()
                );

                if (savedTime > 10 && mediaPlayer != null) {
                    mediaPlayer.seek(Duration.seconds(savedTime));
                    System.out.println("Прогресс восстановлен с: " + savedTime + " сек");
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private void updateProgressDisplay(Duration currentTime) {
        if (mediaPlayer == null) return;
        Duration totalDuration = mediaPlayer.getTotalDuration();
        if (totalDuration == null || totalDuration.isUnknown()) {
            lblTime.setText(formatTime(currentTime));
        } else {
            lblTime.setText(formatTime(currentTime) + " / " + formatTime(totalDuration));
        }
    }

    private String formatTime(Duration duration) {
        int seconds = (int) duration.toSeconds();
        int minutes = seconds / 60;
        int remainingSeconds = seconds % 60;
        return String.format("%02d:%02d", minutes, remainingSeconds);
    }

    @FXML
    private void handlePlayPause() {
        if (mediaPlayer == null) return;

        if (isPlaying) {
            mediaPlayer.pause();
            btnPlayPause.setText("▶");
        } else {
            mediaPlayer.play();
            btnPlayPause.setText("⏸");
        }
        isPlaying = !isPlaying;
    }

    @FXML
    private void handleStop() {
        if (mediaPlayer == null) return;
        mediaPlayer.stop();
        btnPlayPause.setText("▶");
        isPlaying = false;
        progressSlider.setValue(0);
        updateProgressDisplay(Duration.ZERO);
    }

    @FXML
    private void handleBack() {
        saveProgress(false);
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
        }

        try {
            Stage stage = (Stage) btnBack.getScene().getWindow();
            double currentWidth = stage.getWidth();
            double currentHeight = stage.getHeight();

            // Передаем LanguageManager.getBundle()
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/fxml/anime_detail.fxml"), LanguageManager.getBundle());
            Parent root = loader.load();

            AnimeDetailController controller = loader.getController();
            controller.setAnime(currentAnime);

            Scene scene = new Scene(root, currentWidth, currentHeight);
            stage.setScene(scene);
            stage.setTitle("Видеоплеер аниме — " + currentAnime.getTitleRu());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void saveProgress(boolean isFinished) {
        if (SessionManager.isLoggedIn() && watchProgressDAO != null && currentEpisode != null && mediaPlayer != null) {
            try {
                int currentTime = (int) mediaPlayer.getCurrentTime().toSeconds();
                if (currentTime > 5) {
                    watchProgressDAO.saveProgress(
                            SessionManager.getCurrentUser().getId(),
                            currentEpisode.getId(),
                            currentTime,
                            isFinished
                    );
                    System.out.println("✅ Прогресс сохранен на " + currentTime + " секунде.");
                }
            } catch (SQLException e) {
                System.err.println("Ошибка сохранения прогресса: " + e.getMessage());
            }
        }
    }
}