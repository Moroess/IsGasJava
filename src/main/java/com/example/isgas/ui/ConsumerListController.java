package com.example.isgas.ui;

import com.example.isgas.db.DataSourceProvider;
import com.example.isgas.model.Consumer;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseButton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ConsumerListController {

    private static final Logger log = LoggerFactory.getLogger(ConsumerListController.class);

    @FXML private TableView<Consumer> consumerTable;
    @FXML private TableColumn<Consumer, String> colCode;
    @FXML private TableColumn<Consumer, String> colName;
    @FXML private TableColumn<Consumer, String> colInn;
    @FXML private TableColumn<Consumer, String> colKpp;
    @FXML private TableColumn<Consumer, String> colAddress;
    @FXML private TableColumn<Consumer, String> colPhone;
    @FXML private TextField searchField;

    private final ObservableList<Consumer> masterData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colCode.setCellValueFactory(new PropertyValueFactory<>("code"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colInn.setCellValueFactory(new PropertyValueFactory<>("inn"));
        colKpp.setCellValueFactory(new PropertyValueFactory<>("kpp"));
        colAddress.setCellValueFactory(new PropertyValueFactory<>("address"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));

        consumerTable.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
                Consumer selected = consumerTable.getSelectionModel().getSelectedItem();
                if (selected != null) openConsumerCard(selected.getId());
            }
        });

        setupSearchFilter();
        loadData();
    }

    @FXML
    private void loadData() {
        masterData.clear();

        String sql = "SELECT DISTINCT C.ID, C.CODE, C.CODE_FLAGMAN, C.NAME, C.INN, C.KPP, C.ADDRESS, C.PHONE " +
                "FROM CONSUMERS C " +
                "WHERE ROWNUM <= 1000 " +
                "ORDER BY C.NAME";

        try (Connection conn = DataSourceProvider.get().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                masterData.add(new Consumer(
                        rs.getInt("ID"),
                        rs.getString("CODE"),
                        rs.getString("CODE_FLAGMAN"),
                        rs.getString("NAME"),
                        rs.getString("INN"),
                        rs.getString("KPP"),
                        rs.getString("ADDRESS"),
                        rs.getString("PHONE")
                ));
            }
            log.info("Загружено {} потребителей", masterData.size());

        } catch (SQLException e) {
            log.error("Ошибка при загрузке списка потребителей", e);
            AlertHelper.showError("Ошибка БД", "Не удалось загрузить список потребителей.");
        }
    }

    private void setupSearchFilter() {
        FilteredList<Consumer> filteredData = new FilteredList<>(masterData, p -> true);

        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            filteredData.setPredicate(consumer -> {
                if (newVal == null || newVal.isEmpty()) return true;
                String lower = newVal.toLowerCase();
                return consumer.getCode() != null && consumer.getCode().toLowerCase().contains(lower);
            });
        });

        consumerTable.setItems(filteredData);
    }

    private void openConsumerCard(int consumerId) {
        ConsumerController.CURRENT_CONSUMER_ID = consumerId;
        log.info("Открыта карточка потребителя ID={}", consumerId);
        ViewManager.showView("/consumer-view.fxml", "Карточка потребителя", 1000, 800, null);
    }

    @FXML
    private void addConsumer() {
        ConsumerController.CURRENT_CONSUMER_ID = 0;
        ViewManager.showView("/consumer-view.fxml", "Новый потребитель", 1000, 800, null);
    }

    @FXML
    private void deleteConsumer() {
        // Проверка прав — внутри метода!
        if (!Session.isAdmin()) {
            AlertHelper.showError("Доступ запрещён", "Удаление доступно только администратору.");
            return;
        }

        Consumer selected = consumerTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Удаление", "Выберите запись для удаления.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение");
        confirm.setHeaderText("Удалить потребителя?");
        confirm.setContentText(selected.getName() + " (код: " + selected.getCode() + ")");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        String sql = "DELETE FROM CONSUMERS WHERE ID = ?";
        try (Connection conn = DataSourceProvider.get().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, selected.getId());
            stmt.executeUpdate();
            log.info("Удален потребитель ID={} ({})", selected.getId(), selected.getName());
            masterData.remove(selected);
        } catch (SQLException e) {
            log.error("Ошибка удаления потребителя", e);
            AlertHelper.showError("Ошибка БД",
                    "Не удалось удалить потребителя. Возможно, есть связанные записи (договоры, документы).\n" +
                            "Сначала удалите связанные данные.");
        }
    }
}