package com.example.isgas.ui;

import com.example.isgas.db.DataSourceProvider;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginController {

    private static final Logger log = LoggerFactory.getLogger(LoginController.class);

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    @FXML
    private void handleLogin() {
        String user = usernameField.getText();
        String pass = passwordField.getText();

        if (user.isEmpty() || pass.isEmpty()) {
            errorLabel.setText("Введите логин и пароль");
            return;
        }

        String sql = "SELECT * FROM USER_PROFILES WHERE LOGIN = ? AND password = ?";
        try (Connection conn = DataSourceProvider.get().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user);
            stmt.setString(2, pass);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Session.currentUser = user;

                    // Читаем роль из USER_ROLES
                    String sqlRole = "SELECT ROLE_ID FROM USER_ROLES WHERE LOGIN = ?";
                    try (PreparedStatement roleStmt = conn.prepareStatement(sqlRole)) {
                        roleStmt.setString(1, user);
                        try (ResultSet roleRs = roleStmt.executeQuery()) {
                            if (roleRs.next()) {
                                Session.currentRoleId = roleRs.getInt("ROLE_ID");
                            } else {
                                Session.currentRoleId = 0; // нет роли
                            }
                        }
                    }

                    log.info("Успешный вход пользователя: {} (ROLE_ID={})", user, Session.currentRoleId);

                    Stage currentStage = (Stage) usernameField.getScene().getWindow();
                    ViewManager.showView("/main-view.fxml",
                            "ИС Газ", 1200, 800, currentStage);
                } else {
                    log.warn("Неудачная попытка входа. Логин: {}", user);
                    errorLabel.setText("Неверный логин или пароль");
                }
            }
        } catch (SQLException e) {
            log.error("Ошибка БД при авторизации", e);
            errorLabel.setText("Ошибка подключения к БД");
        }
    }

    @FXML
    private void handleCancel() {
        System.exit(0);
    }
}