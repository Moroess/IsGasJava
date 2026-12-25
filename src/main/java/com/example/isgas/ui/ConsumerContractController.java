package com.example.isgas.ui;

import com.example.isgas.db.DataSourceProvider;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class ConsumerContractController {

    private static final Logger log = LoggerFactory.getLogger(ConsumerContractController.class);

    // Передаются из ConsumerController
    public static int CURRENT_CONTRACT_ID = 0;   // 0 = новый
    public static int CURRENT_CONSUMER_ID = 0;   // ID потребителя

    @FXML private TextField edContractNum;
    @FXML private ComboBox<String> cbContractType;
    @FXML private DatePicker dpSignupDate;
    @FXML private DatePicker dpStartDate;
    @FXML private DatePicker dpEndDate;
    @FXML private CheckBox cbIsSend;
    @FXML private CheckBox cbIsSigned;

    // маппинг "DESCRIPTION -> CONTRACT_TYPE (ID)"
    private final Map<String, Integer> typeMap = new HashMap<>();

    @FXML
    public void initialize() {
        loadContractTypes();

        if (CURRENT_CONTRACT_ID > 0) {
            loadContract(CURRENT_CONTRACT_ID);
        }
    }

    private void loadContractTypes() {
        String sql = "SELECT ID, DESCRIPTION FROM CONSUMER_CONTR_T ORDER BY DESCRIPTION";
        try (Connection conn = DataSourceProvider.get().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("ID");
                String desc = rs.getString("DESCRIPTION");
                if (desc == null) desc = "(без названия)";
                typeMap.put(desc, id);
                cbContractType.getItems().add(desc);
            }
        } catch (SQLException e) {
            log.error("Ошибка загрузки типов договоров", e);
            AlertHelper.showError("Ошибка БД", "Не удалось загрузить справочник типов договоров.");
        }
    }

    private void loadContract(int contractId) {
        String sql = "SELECT CONTRACT_NUM, CONTRACT_TYPE, SIGNUP_DATE, STARTUP_DATE, END_DATE, " +
                "NVL(IS_SEND,0) AS IS_SEND, NVL(IS_SIGNED,0) AS IS_SIGNED " +
                "FROM CONSUMER_CONTRACTS WHERE CONTRACT_ID = ?";
        try (Connection conn = DataSourceProvider.get().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, contractId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    edContractNum.setText(rs.getString("CONTRACT_NUM"));
                    int typeId = rs.getInt("CONTRACT_TYPE");

                    // Находим описание типа по ID
                    String typeDesc = typeMap.entrySet().stream()
                            .filter(e -> e.getValue() == typeId)
                            .map(Map.Entry::getKey)
                            .findFirst().orElse(null);
                    if (typeDesc != null) cbContractType.setValue(typeDesc);

                    java.sql.Date signup = rs.getDate("SIGNUP_DATE");
                    if (signup != null) dpSignupDate.setValue(signup.toLocalDate());

                    java.sql.Date start = rs.getDate("STARTUP_DATE");
                    if (start != null) dpStartDate.setValue(start.toLocalDate());

                    java.sql.Date end = rs.getDate("END_DATE");
                    if (end != null) dpEndDate.setValue(end.toLocalDate());

                    cbIsSend.setSelected(rs.getInt("IS_SEND") == 1);
                    cbIsSigned.setSelected(rs.getInt("IS_SIGNED") == 1);
                }
            }
        } catch (SQLException e) {
            log.error("Ошибка загрузки договора ID={}", contractId, e);
            AlertHelper.showError("Ошибка БД", "Не удалось загрузить договор.");
        }
    }

    @FXML
    private void saveContract() {
        if (edContractNum.getText() == null || edContractNum.getText().trim().isEmpty()) {
            AlertHelper.showError("Ошибка валидации", "Введите номер договора.");
            return;
        }
        if (cbContractType.getValue() == null) {
            AlertHelper.showError("Ошибка валидации", "Выберите тип договора.");
            return;
        }
        if (CURRENT_CONSUMER_ID <= 0) {
            AlertHelper.showError("Ошибка", "Не задан потребитель для договора.");
            return;
        }

        Integer typeId = typeMap.get(cbContractType.getValue());
        if (typeId == null) {
            AlertHelper.showError("Ошибка", "Тип договора не найден в справочнике.");
            return;
        }

        String sql;
        boolean isInsert = (CURRENT_CONTRACT_ID == 0);

        if (isInsert) {
            sql = "INSERT INTO CONSUMER_CONTRACTS " +
                    "(CONSUMER_ID, CONTRACT_TYPE, CONTRACT_NUM, SIGNUP_DATE, STARTUP_DATE, END_DATE, IS_SEND, IS_SIGNED) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        } else {
            sql = "UPDATE CONSUMER_CONTRACTS SET CONTRACT_TYPE=?, CONTRACT_NUM=?, SIGNUP_DATE=?, " +
                    "STARTUP_DATE=?, END_DATE=?, IS_SEND=?, IS_SIGNED=? WHERE CONTRACT_ID=?";
        }

        try (Connection conn = DataSourceProvider.get().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            int idx = 1;

            if (isInsert) {
                stmt.setInt(idx++, CURRENT_CONSUMER_ID);
            }

            stmt.setInt(idx++, typeId);
            stmt.setString(idx++, edContractNum.getText().trim());

            if (dpSignupDate.getValue() != null)
                stmt.setDate(idx++, java.sql.Date.valueOf(dpSignupDate.getValue()));
            else
                stmt.setNull(idx++, java.sql.Types.DATE);

            if (dpStartDate.getValue() != null)
                stmt.setDate(idx++, java.sql.Date.valueOf(dpStartDate.getValue()));
            else
                stmt.setNull(idx++, java.sql.Types.DATE);

            if (dpEndDate.getValue() != null)
                stmt.setDate(idx++, java.sql.Date.valueOf(dpEndDate.getValue()));
            else
                stmt.setNull(idx++, java.sql.Types.DATE);

            stmt.setInt(idx++, cbIsSend.isSelected() ? 1 : 0);
            stmt.setInt(idx++, cbIsSigned.isSelected() ? 1 : 0);

            if (!isInsert) {
                stmt.setInt(idx, CURRENT_CONTRACT_ID);
            }

            stmt.executeUpdate();

            log.info("{} договор ID={} для потребителя {}", isInsert ? "Создан" : "Обновлен",
                    CURRENT_CONTRACT_ID, CURRENT_CONSUMER_ID);

            AlertHelper.showInfo("Успех", "Договор сохранен.");
            closeWindow();

        } catch (SQLException e) {
            log.error("Ошибка сохранения договора", e);
            AlertHelper.showError("Ошибка БД",
                    "Не удалось сохранить договор. Проверьте права доступа и корректность данных.");
        }
    }

    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) edContractNum.getScene().getWindow();
        stage.close();
    }
}