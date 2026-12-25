package com.example.isgas.ui;

import com.example.isgas.db.DataSourceProvider;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class MultiflatsController {

    private static final Logger log = LoggerFactory.getLogger(MultiflatsController.class);
    public static int CURRENT_MF_ID = 0;

    @FXML private ComboBox<Integer> cbStreet;
    @FXML private TextField edHouse;
    @FXML private TextField edBuilding;
    @FXML private TextField edPostIndex;
    @FXML private TextField edPtoDocNo;
    @FXML private TextField edFlats;
    @FXML private TextField edFloors;
    @FXML private DatePicker dpStartupDate;
    @FXML private ComboBox<String> cbGasType;
    @FXML private TextField edOwner;
    @FXML private TextField edOwnerAdr;
    @FXML private TextField edNotes;

    // Карта: ID улицы -> Полное название
    private final Map<Integer, String> streetMap = new HashMap<>();
    private final ObservableList<Integer> streetIds = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        loadStreets();

        if (CURRENT_MF_ID > 0) {
            loadDetails(CURRENT_MF_ID);
        }
    }

    private void loadStreets() {
        String sql = "SELECT s.CODE, sn.NAME, st.ST_ABBR " +
                "FROM GAS.STREETS s " +
                "LEFT JOIN GAS.STREET_NAMES sn ON sn.CODE = s.CODE AND sn.IS_MAIN = 1 " +
                "LEFT JOIN GAS.STREET_TYPES st ON st.ST_ID = s.ST_ID " +
                "ORDER BY sn.NAME";

        try (Connection conn = DataSourceProvider.get().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("CODE");
                String name = rs.getString("NAME");
                String abbr = rs.getString("ST_ABBR");
                String full = (name != null ? name : "") + (abbr != null ? " " + abbr : "");
                streetMap.put(id, full.trim());
                streetIds.add(id);
            }

            cbStreet.setItems(streetIds);
            cbStreet.setConverter(new StringConverter<>() {
                @Override
                public String toString(Integer id) {
                    return id == null ? "" : streetMap.getOrDefault(id, String.valueOf(id));
                }

                @Override
                public Integer fromString(String string) {
                    return null; // не используется при выборе из списка
                }
            });

        } catch (SQLException e) {
            log.error("Ошибка загрузки улиц", e);
            AlertHelper.showError("Ошибка БД", "Не удалось загрузить справочник улиц.");
        }
    }

    private void loadDetails(int mfId) {
        String sql = "SELECT STREET, HOUSE, BUILDING, POST_INDEX, PTO_DOC_NO, " +
                "FLATS, FLOORS, STARTUP_DATE, MF_GAS_TYPE, HOUSE_COMMENTS " +
                "FROM GAS.MULTIFLATS WHERE MF_ID = ?";

        try (Connection conn = DataSourceProvider.get().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, mfId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    cbStreet.setValue(rs.getInt("STREET"));
                    edHouse.setText(getSafeString(rs, "HOUSE"));
                    edBuilding.setText(getSafeString(rs, "BUILDING"));
                    edPostIndex.setText(getSafeString(rs, "POST_INDEX"));
                    edPtoDocNo.setText(getSafeString(rs, "PTO_DOC_NO"));
                    edFlats.setText(getSafeString(rs, "FLATS"));
                    edFloors.setText(getSafeString(rs, "FLOORS"));
                    edNotes.setText(getSafeString(rs, "HOUSE_COMMENTS"));

                    java.sql.Date date = rs.getDate("STARTUP_DATE");
                    if (date != null) dpStartupDate.setValue(date.toLocalDate());
                }
            }
        } catch (SQLException e) {
            log.error("Ошибка загрузки МКД", e);
            AlertHelper.showError("Ошибка БД", "Не удалось загрузить данные МКД.");
        }
    }

    @FXML
    private void saveData() {
        if (cbStreet.getValue() == null) {
            AlertHelper.showError("Ошибка валидации", "Выберите улицу!");
            return;
        }
        if (edHouse.getText() == null || edHouse.getText().trim().isEmpty()) {
            AlertHelper.showError("Ошибка валидации", "Введите номер дома!");
            return;
        }

        try (Connection conn = DataSourceProvider.get().getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (CURRENT_MF_ID == 0) {
                    String sql = "INSERT INTO GAS.MULTIFLATS (STREET, HOUSE, BUILDING, POST_INDEX, " +
                            "PTO_DOC_NO, FLATS, FLOORS, STARTUP_DATE, HOUSE_COMMENTS) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                    try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                        stmt.setInt(1, cbStreet.getValue());
                        stmt.setString(2, edHouse.getText().trim());
                        stmt.setString(3, getTextOrNull(edBuilding));
                        stmt.setString(4, getTextOrNull(edPostIndex));
                        stmt.setString(5, getTextOrNull(edPtoDocNo));
                        stmt.setString(6, getTextOrNull(edFlats));
                        stmt.setString(7, getTextOrNull(edFloors));
                        if (dpStartupDate.getValue() != null)
                            stmt.setDate(8, java.sql.Date.valueOf(dpStartupDate.getValue()));
                        else
                            stmt.setNull(8, java.sql.Types.DATE);
                        stmt.setString(9, getTextOrNull(edNotes));
                        stmt.executeUpdate();
                    }
                    log.info("Создан новый МКД на улице ID={}, дом {}", cbStreet.getValue(), edHouse.getText());
                } else {
                    String sql = "UPDATE GAS.MULTIFLATS SET STREET=?, HOUSE=?, BUILDING=?, POST_INDEX=?, " +
                            "PTO_DOC_NO=?, FLATS=?, FLOORS=?, STARTUP_DATE=?, HOUSE_COMMENTS=? " +
                            "WHERE MF_ID=?";
                    try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                        stmt.setInt(1, cbStreet.getValue());
                        stmt.setString(2, edHouse.getText().trim());
                        stmt.setString(3, getTextOrNull(edBuilding));
                        stmt.setString(4, getTextOrNull(edPostIndex));
                        stmt.setString(5, getTextOrNull(edPtoDocNo));
                        stmt.setString(6, getTextOrNull(edFlats));
                        stmt.setString(7, getTextOrNull(edFloors));
                        if (dpStartupDate.getValue() != null)
                            stmt.setDate(8, java.sql.Date.valueOf(dpStartupDate.getValue()));
                        else
                            stmt.setNull(8, java.sql.Types.DATE);
                        stmt.setString(9, getTextOrNull(edNotes));
                        stmt.setInt(10, CURRENT_MF_ID);
                        stmt.executeUpdate();
                    }
                    log.info("Обновлен МКД ID={}", CURRENT_MF_ID);
                }
                conn.commit();
                AlertHelper.showInfo("Успех", "Данные МКД сохранены!");
            } catch (SQLException e) {
                conn.rollback();
                log.error("Ошибка сохранения МКД", e);
                AlertHelper.showError("Ошибка БД", "Не удалось сохранить МКД: " + e.getMessage());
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