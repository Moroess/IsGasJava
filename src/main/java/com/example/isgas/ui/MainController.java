package com.example.isgas.ui;

import com.example.isgas.db.DataSourceProvider;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class MainController {

    private static final Logger log = LoggerFactory.getLogger(MainController.class);

    @FXML private Label healthIndicator;
    @FXML private Label healthStatusText;
    @FXML private Label userLabel;

    @FXML
    public void initialize() {
        // Автоматически запускаем проверку при открытии главного окна
        if (Session.currentUser != null) {
            userLabel.setText("Пользователь: " + Session.currentUser +
                    " (" + Session.getRoleName() + ")");
        }
        checkHealth();
    }

    @FXML
    private void checkHealth() {
        // Меняем статус на "Проверка..."
        healthIndicator.setStyle("-fx-text-fill: orange; -fx-font-size: 16px;");
        healthStatusText.setText("Проверка подключения к БД...");

        // Создаем фоновую задачу, чтобы не блокировать интерфейс
        Task<Boolean> healthCheckTask = new Task<>() {
            @Override
            protected Boolean call() throws Exception {
                try (Connection conn = DataSourceProvider.get().getConnection();
                     PreparedStatement stmt = conn.prepareStatement("SELECT 1 FROM DUAL");
                     ResultSet rs = stmt.executeQuery()) {
                    return rs.next(); // Если есть результат, значит БД работает
                } catch (Exception e) {
                    log.error("Health-check failed", e);
                    return false;
                }
            }
        };

        // Что делать, когда задача завершилась успешно
        healthCheckTask.setOnSucceeded(event -> {
            boolean isHealthy = healthCheckTask.getValue();
            if (isHealthy) {
                healthIndicator.setStyle("-fx-text-fill: #27ae60; -fx-font-size: 16px;"); // Зеленый
                healthStatusText.setText("База данных подключена. Система работает в штатном режиме.");
                log.info("Health-check: УСПЕШНО");
            } else {
                healthIndicator.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 16px;"); // Красный
                healthStatusText.setText("Ошибка подключения к базе данных!");
                log.warn("Health-check: ОШИБКА");
            }
        });

        // Запускаем задачу в отдельном потоке
        Thread thread = new Thread(healthCheckTask);
        thread.setDaemon(true); // Чтобы поток закрылся вместе с программой
        thread.start();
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

    // Вспомогательный метод для открытия новых окон
    private void openNewWindow(String fxmlPath, String title) {
        // Внимание: чтобы получить текущее окно, мы можем использовать любой элемент из FXML.
        // Если метод вызывается из MainController, у нас нет прямого доступа к Stage.
        // Самый простой способ — передать window через статический метод или использовать Event.
        // Но так как у нас ViewManager ожидает Stage, давайте достанем его хитрым способом.

        // Вместо этого лучше передавать Stage через ViewManager без закрытия текущего.
        // Если вы помните, ViewManager.showView(..., currentStage) ЗАКРЫВАЕТ окно, если оно передано.
        // Нам нужно передать null, чтобы ViewManager не закрывал главное меню!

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