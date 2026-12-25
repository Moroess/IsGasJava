package com.example.isgas.ui;

import com.deepoove.poi.XWPFTemplate;
import com.example.isgas.db.DataSourceProvider;
import com.example.isgas.model.ConsumerContractModel;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseButton;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class ConsumerController {

    private static final Logger log = LoggerFactory.getLogger(ConsumerController.class);
    public static int CURRENT_CONSUMER_ID = 0;

    // Основная вкладка
    @FXML private TextField edCode;
    @FXML private TextField edCodeFlagman;
    @FXML private TextField edName;
    @FXML private CheckBox cbIsFl;
    @FXML private TextField edInn;
    @FXML private TextField edKpp;
    @FXML private TextField edPhone;
    @FXML private TextField edFax;
    @FXML private TextField edGuidOrgGis;
    @FXML private TextField edEmail;
    @FXML private TextField edAddress;
    @FXML private TextField edAddressF;
    @FXML private TextField edNote;
    @FXML private TextField edAddressDelivery;

    // Вкладка "Договоры"
    @FXML private TableView<ConsumerContractModel> contractsTable;
    @FXML private TableColumn<ConsumerContractModel, String> colContractNum;
    @FXML private TableColumn<ConsumerContractModel, String> colContractType;
    @FXML private TableColumn<ConsumerContractModel, String> colSignupDate;
    @FXML private TableColumn<ConsumerContractModel, String> colStartDate;
    @FXML private TableColumn<ConsumerContractModel, String> colEndDate;
    @FXML private TableColumn<ConsumerContractModel, String> colIsSend;
    @FXML private TableColumn<ConsumerContractModel, String> colIsSigned;

    @FXML
    public void initialize() {
        colContractNum.setCellValueFactory(new PropertyValueFactory<>("contractNum"));
        colContractType.setCellValueFactory(new PropertyValueFactory<>("typeName"));
        colSignupDate.setCellValueFactory(new PropertyValueFactory<>("signupDate"));
        colStartDate.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        colEndDate.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        colIsSend.setCellValueFactory(new PropertyValueFactory<>("isSend"));
        colIsSigned.setCellValueFactory(new PropertyValueFactory<>("isSigned"));

        contractsTable.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
                ConsumerContractModel selected = contractsTable.getSelectionModel().getSelectedItem();
                if (selected != null) openContractEditor(selected.getContractId());
            }
        });

        if (CURRENT_CONSUMER_ID > 0) {
            loadDetails(CURRENT_CONSUMER_ID);
            loadContracts(CURRENT_CONSUMER_ID);
        }
    }

    private void loadDetails(int consumerId) {
        String sql = "SELECT c.id, c.code_flagman, c.name, c.note, c.address, c.phone, c.fax, " +
                "c.inn, c.kpp, c.code, c.address_delivery, c.address_f, c.email, c.GUID_ORG_GIS, " +
                "nvl(c.fl,0) as fl FROM Consumers c WHERE c.ID = ?";
        try (Connection conn = DataSourceProvider.get().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, consumerId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    edCode.setText(getSafeString(rs, "CODE"));
                    edCodeFlagman.setText(getSafeString(rs, "CODE_FLAGMAN"));
                    edName.setText(getSafeString(rs, "NAME"));
                    cbIsFl.setSelected(rs.getInt("FL") == 1);
                    edInn.setText(getSafeString(rs, "INN"));
                    edKpp.setText(getSafeString(rs, "KPP"));
                    edPhone.setText(getSafeString(rs, "PHONE"));
                    edFax.setText(getSafeString(rs, "FAX"));
                    edGuidOrgGis.setText(getSafeString(rs, "GUID_ORG_GIS"));
                    edEmail.setText(getSafeString(rs, "EMAIL"));
                    edAddress.setText(getSafeString(rs, "ADDRESS"));
                    edAddressF.setText(getSafeString(rs, "ADDRESS_F"));
                    edNote.setText(getSafeString(rs, "NOTE"));
                    edAddressDelivery.setText(getSafeString(rs, "ADDRESS_DELIVERY"));
                }
            }
        } catch (SQLException e) {
            log.error("Ошибка БД при загрузке карточки потребителя", e);
            AlertHelper.showError("Ошибка БД", "Не удалось загрузить данные потребителя.");
        }
    }

    @FXML
    private void loadContracts() {
        if (CURRENT_CONSUMER_ID > 0) loadContracts(CURRENT_CONSUMER_ID);
    }

    private void loadContracts(int consumerId) {
        ObservableList<ConsumerContractModel> contracts = FXCollections.observableArrayList();
        String sql = "SELECT cc.CONTRACT_ID, cc.CONSUMER_ID, cc.CONTRACT_NUM, " +
                "cct.DESCRIPTION AS TYPE_NAME, cc.SIGNUP_DATE, cc.STARTUP_DATE, cc.END_DATE, " +
                "nvl(cc.IS_SIGNED,0) AS IS_SIGNED, nvl(cc.IS_SEND,0) AS IS_SEND " +
                "FROM CONSUMER_CONTRACTS cc " +
                "LEFT JOIN CONSUMER_CONTR_T cct ON cc.CONTRACT_TYPE = cct.ID " +
                "WHERE cc.CONSUMER_ID = ? " +
                "ORDER BY cc.END_DATE DESC, cc.SIGNUP_DATE DESC, cc.STARTUP_DATE DESC";
        try (Connection conn = DataSourceProvider.get().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, consumerId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    java.sql.Date signup = rs.getDate("SIGNUP_DATE");
                    java.sql.Date start = rs.getDate("STARTUP_DATE");
                    java.sql.Date end = rs.getDate("END_DATE");

                    contracts.add(new ConsumerContractModel(
                            rs.getInt("CONTRACT_ID"),
                            rs.getInt("CONSUMER_ID"),
                            rs.getString("CONTRACT_NUM"),
                            getSafeString(rs, "TYPE_NAME"),
                            signup != null ? signup.toLocalDate() : null,
                            start != null ? start.toLocalDate() : null,
                            end != null ? end.toLocalDate() : null,
                            rs.getInt("IS_SEND"),
                            rs.getInt("IS_SIGNED")
                    ));
                }
                contractsTable.setItems(contracts);
                log.info("Загружено {} договоров для потребителя {}", contracts.size(), consumerId);
            }
        } catch (SQLException e) {
            log.error("Ошибка загрузки договоров", e);
            AlertHelper.showError("Ошибка БД", "Не удалось загрузить список договоров.");
        }
    }

    @FXML
    private void addContract() {
        if (CURRENT_CONSUMER_ID <= 0) {
            AlertHelper.showError("Ошибка", "Сначала сохраните потребителя.");
            return;
        }
        ConsumerContractController.CURRENT_CONTRACT_ID = 0;
        ConsumerContractController.CURRENT_CONSUMER_ID = CURRENT_CONSUMER_ID;
        ViewManager.showView("/com/example/isgas/pages/consumer-contract-view.fxml", "Новый договор", 600, 450, null);
    }

    private void openContractEditor(int contractId) {
        ConsumerContractController.CURRENT_CONTRACT_ID = contractId;
        ConsumerContractController.CURRENT_CONSUMER_ID = CURRENT_CONSUMER_ID;
        ViewManager.showView("/com/example/isgas/pages/consumer-contract-view.fxml", "Редактирование договора", 600, 450, null);
    }

    @FXML
    private void saveData() {
        log.info("Нажата кнопка Сохранить (заглушка)");
        AlertHelper.showInfo("Информация", "Логика сохранения потребителя будет добавлена позже.");
    }

    @FXML
    private void printContract() {
        ConsumerContractModel selected = contractsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Печать", "Выберите договор в таблице.");
            return;
        }

        Map<String, Object> data = new HashMap<>();
        String sql = "SELECT cc.CONTRACT_NUM, cc.SIGNUP_DATE, cc.STARTUP_DATE, cc.END_DATE, " +
                "cct.DESCRIPTION AS TYPE_NAME, c.NAME, c.ADDRESS, c.INN " +
                "FROM CONSUMER_CONTRACTS cc " +
                "LEFT JOIN CONSUMER_CONTR_T cct ON cc.CONTRACT_TYPE = cct.ID " +
                "LEFT JOIN CONSUMERS c ON cc.CONSUMER_ID = c.ID " +
                "WHERE cc.CONTRACT_ID = ?";

        try (Connection conn = DataSourceProvider.get().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, selected.getContractId());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    data.put("contractNum", getSafeString(rs, "CONTRACT_NUM"));
                    data.put("signupDate", formatDate(rs.getDate("SIGNUP_DATE")));
                    data.put("startDate", formatDate(rs.getDate("STARTUP_DATE")));
                    data.put("endDate", formatDate(rs.getDate("END_DATE")));
                    data.put("contractType", getSafeString(rs, "TYPE_NAME"));
                    data.put("consumerName", getSafeString(rs, "NAME"));
                    data.put("consumerAddress", getSafeString(rs, "ADDRESS"));
                    data.put("consumerInn", getSafeString(rs, "INN"));
                }
            }
        } catch (SQLException e) {
            log.error("Ошибка загрузки данных для печати", e);
            AlertHelper.showError("Ошибка БД", "Не удалось загрузить данные договора.");
            return;
        }

        try (InputStream templateStream = getClass().getResourceAsStream("/templates/contract-template.docx")) {
            if (templateStream == null) {
                AlertHelper.showError("Ошибка", "Шаблон договора не найден в resources/templates/");
                return;
            }

            File outputFile = Files.createTempFile("contract-", ".docx").toFile();
            XWPFTemplate template = XWPFTemplate.compile(templateStream).render(data);
            template.writeToFile(outputFile.getAbsolutePath());
            template.close();

            if (Desktop.isDesktopSupported()) {
                Desktop desktop = Desktop.getDesktop();
                desktop.open(outputFile);
            }

            log.info("Сформирован договор для печати: {}", selected.getContractNum());

        } catch (IOException e) {
            log.error("Ошибка формирования договора", e);
            AlertHelper.showError("Ошибка", "Не удалось сформировать документ: " + e.getMessage());
        }
    }

    private String formatDate(java.sql.Date date) {
        return date != null ? date.toLocalDate().toString() : "";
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
        Stage stage = (Stage) edCode.getScene().getWindow();
        stage.close();
    }
}