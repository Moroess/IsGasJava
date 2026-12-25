package com.example.isgas.ui;

import com.example.isgas.db.DataSourceProvider;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ResidController {

    private static final Logger log = LoggerFactory.getLogger(ResidController.class);
    public static int CURRENT_RESID_ID = 0; // 0 = новая запись

    @FXML private ComboBox<String> cbStreet;
    @FXML private TextField edHouse;
    @FXML private TextField edKr;
    @FXML private TextField edFlat;
    @FXML private TextField edLiversNo;
    @FXML private TextField edPostIndex;
    @FXML private DatePicker dpStartupDate;

    private final ObservableList<String> streetNames = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        loadStreets();

        if (CURRENT_RESID_ID > 0) {
            loadDetails(CURRENT_RESID_ID);
        }
    }

    private void loadStreets() {
        // Берем уникальные названия улиц из таблицы RESIDENTALS
        String sql = "SELECT DISTINCT STREET FROM RESIDENTALS WHERE STREET IS NOT NULL ORDER BY STREET";
        try (Connection conn = DataSourceProvider.get().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            streetNames.clear();
            while (rs.next()) {
                streetNames.add(rs.getString("STREET"));
            }
            cbStreet.setItems(streetNames);

        } catch (SQLException e) {
            log.error("Ошибка загрузки улиц", e);
            AlertHelper.showError("Ошибка БД", "Не удалось загрузить список улиц.");
        }
    }

    private void loadDetails(int residId) {
        String sql = "SELECT STREET, HOUSE, KR, FLAT, LIVERS_NO, POST_INDEX, STARTUP_DATE " +
                "FROM RESIDENTALS WHERE RESID_ID = ?";
        try (Connection conn = DataSourceProvider.get().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, residId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    cbStreet.setValue(getSafeString(rs, "STREET"));
                    edHouse.setText(getSafeString(rs, "HOUSE"));
                    edKr.setText(getSafeString(rs, "KR"));
                    edFlat.setText(getSafeString(rs, "FLAT"));
                    edLiversNo.setText(getSafeString(rs, "LIVERS_NO"));
                    edPostIndex.setText(getSafeString(rs, "POST_INDEX"));

                    java.sql.Date date = rs.getDate("STARTUP_DATE");
                    if (date != null) dpStartupDate.setValue(date.toLocalDate());
                }
            }
        } catch (SQLException e) {
            log.error("Ошибка загрузки резидента", e);
            AlertHelper.showError("Ошибка БД", "Не удалось загрузить данные резидента.");
        }
    }

    @FXML
    private void saveData() {
        if (cbStreet.getValue() == null || cbStreet.getValue().trim().isEmpty()) {
            AlertHelper.showError("Ошибка валидации", "Выберите или введите улицу!");
            return;
        }
        if (edHouse.getText() == null || edHouse.getText().trim().isEmpty()) {
            AlertHelper.showError("Ошибка валидации", "Введите номер дома!");
            return;
        }

        try (Connection conn = DataSourceProvider.get().getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (CURRENT_RESID_ID == 0) {
                    String sql = "INSERT INTO RESIDENTALS (STREET, HOUSE, KR, FLAT, LIVERS_NO, POST_INDEX, STARTUP_DATE) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?)";
                    try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                        stmt.setString(1, cbStreet.getValue());
                        stmt.setString(2, edHouse.getText().trim());
                        stmt.setString(3, getTextOrNull(edKr));
                        stmt.setString(4, getTextOrNull(edFlat));
                        stmt.setString(5, getTextOrNull(edLiversNo));
                        stmt.setString(6, getTextOrNull(edPostIndex));
                        if (dpStartupDate.getValue() != null)
                            stmt.setDate(7, java.sql.Date.valueOf(dpStartupDate.getValue()));
                        else
                            stmt.setNull(7, java.sql.Types.DATE);
                        stmt.executeUpdate();
                    }
                    log.info("Создан новый резидент: {} д.{}", cbStreet.getValue(), edHouse.getText());
                } else {
                    String sql = "UPDATE RESIDENTALS SET STREET=?, HOUSE=?, KR=?, FLAT=?, LIVERS_NO=?, POST_INDEX=?, STARTUP_DATE=? " +
                            "WHERE RESID_ID=?";
                    try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                        stmt.setString(1, cbStreet.getValue());
                        stmt.setString(2, edHouse.getText().trim());
                        stmt.setString(3, getTextOrNull(edKr));
                        stmt.setString(4, getTextOrNull(edFlat));
                        stmt.setString(5, getTextOrNull(edLiversNo));
                        stmt.setString(6, getTextOrNull(edPostIndex));
                        if (dpStartupDate.getValue() != null)
                            stmt.setDate(7, java.sql.Date.valueOf(dpStartupDate.getValue()));
                        else
                            stmt.setNull(7, java.sql.Types.DATE);
                        stmt.setInt(8, CURRENT_RESID_ID);
                        stmt.executeUpdate();
                    }
                    log.info("Обновлен резидент ID={}", CURRENT_RESID_ID);
                }
                conn.commit();
                AlertHelper.showInfo("Успех", "Данные резидента сохранены!");
            } catch (SQLException e) {
                conn.rollback();
                log.error("Ошибка сохранения резидента", e);
                AlertHelper.showError("Ошибка БД", "Не удалось сохранить данные: " + e.getMessage());
            }
        } catch (SQLException e) {
            log.error("Ошибка подключения к БД", e);
        }
    }

    private String getTextOrNull(TextField tf) {
        String text = tf.getText();
        return (text == null || text.trim().isEmpty()) ? null : text.trim();
    }

    private String getSafeString(ResultSet rs, String colName) {
        try {
            String val = rs.getString(colName);
            return val != null ? val : "";
        } catch (SQLException e) {
            return "";
        }
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) edHouse.getScene().getWindow();
        stage.close();
    }
}