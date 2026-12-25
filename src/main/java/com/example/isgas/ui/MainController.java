package com.example.isgas.ui;

import com.example.isgas.db.DataSourceProvider;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class MainController {

    private static final Logger log = LoggerFactory.getLogger(MainController.class);

    @FXML private BorderPane rootPane;
    @FXML private Label healthIndicator;
    @FXML private Label healthStatusText;
    @FXML private Label userLabel;

    @FXML
    public void initialize() {
        if (Session.currentUser != null) {
            userLabel.setText("Пользователь: " + Session.currentUser +
                    " (" + Session.getRoleName() + ")");
        }

        // Плавное появление окна
        rootPane.setOpacity(0);
        FadeTransition ft = new FadeTransition(Duration.millis(400), rootPane);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();

        // Анимация карточек при наведении
        rootPane.lookupAll(".card").forEach(card -> {
            Node icon = card.lookup(".card-icon");
            card.setOnMouseEntered(e -> {
                animateScale(card, 1.03, 1.03);
                if (icon != null) animateScale(icon, 1.12, 1.12);
            });
            card.setOnMouseExited(e -> {
                animateScale(card, 1.0, 1.0);
                if (icon != null) animateScale(icon, 1.0, 1.0);
            });
        });

        checkHealth();
    }

    private void animateScale(Node node, double toX, double toY) {
        Timeline tl = new Timeline(
                new KeyFrame(Duration.millis(180),
                        new KeyValue(node.scaleXProperty(), toX, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(180),
                        new KeyValue(node.scaleYProperty(), toY, Interpolator.EASE_BOTH))
        );
        tl.play();
    }

    @FXML
    private void checkHealth() {
        healthIndicator.setStyle("-fx-text-fill: orange; -fx-font-size: 16px;");
        healthStatusText.setText("Проверка подключения к БД...");

        Task<Boolean> healthCheckTask = new Task<>() {
            @Override
            protected Boolean call() throws Exception {
                try (Connection conn = DataSourceProvider.get().getConnection();
                     PreparedStatement stmt = conn.prepareStatement("SELECT 1 FROM DUAL");
                     ResultSet rs = stmt.executeQuery()) {
                    return rs.next();
                } catch (Exception e) {
                    log.error("Health-check failed", e);
                    return false;
                }
            }
        };

        healthCheckTask.setOnSucceeded(event -> {
            boolean isHealthy = healthCheckTask.getValue();
            if (isHealthy) {
                healthIndicator.setStyle("-fx-text-fill: #27ae60; -fx-font-size: 16px;");
                healthStatusText.setText("База данных подключена. Система работает в штатном режиме.");
                startPulse(healthIndicator);
                log.info("Health-check: УСПЕШНО");
            } else {
                healthIndicator.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 16px;");
                healthStatusText.setText("Ошибка подключения к базе данных!");
                log.warn("Health-check: ОШИБКА");
            }
        });

        Thread thread = new Thread(healthCheckTask);
        thread.setDaemon(true);
        thread.start();
    }

    private void startPulse(Label dot) {
        ScaleTransition st = new ScaleTransition(Duration.millis(700), dot);
        st.setFromX(1.0); st.setToX(1.3);
        st.setFromY(1.0); st.setToY(1.3);
        st.setCycleCount(Animation.INDEFINITE);
        st.setAutoReverse(true);
        st.play();
    }

    @FXML
    private void gotoConsumer() {
        openNewWindow("/consumer-list-view.fxml", "Потребители");
    }

    @FXML
    private void gotoResid() {
        openNewWindow("/resid-list-view.fxml", "Частный сектор");
    }

    @FXML
    private void gotoMultiflats() {
        openNewWindow("/multiflats-list-view.fxml", "Многоквартирные дома");
    }

    @FXML
    private void gotoTO() {
        openNewWindow("/to-list-view.fxml", "Техническое обслуживание");
    }

    private void openNewWindow(String fxmlPath, String title) {
        ViewManager.showView(fxmlPath, title, 800, 600, null);
    }

    @FXML
    private void handleLogout() {
        log.info("Пользователь {} вышел из системы", Session.currentUser);
        Session.currentUser = null;
        Session.currentRoleId = null;

        Stage currentStage = (Stage) healthIndicator.getScene().getWindow();
        ViewManager.showView("/login.fxml", "Авторизация", 600, 450, currentStage);
    }
}