package com.example.isgas.ui;

import com.example.isgas.db.DataSourceProvider;
import com.example.isgas.model.ResidListModel;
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

public class ResidListController {

    private static final Logger log = LoggerFactory.getLogger(ResidListController.class);

    @FXML private TableView<ResidListModel> residTable;
    @FXML private TableColumn<ResidListModel, String> colStreet;
    @FXML private TableColumn<ResidListModel, String> colHouse;
    @FXML private TableColumn<ResidListModel, String> colFlat;
    @FXML private TextField searchField;

    private final ObservableList<ResidListModel> masterData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colStreet.setCellValueFactory(new PropertyValueFactory<>("street"));
        colHouse.setCellValueFactory(new PropertyValueFactory<>("house"));
        colFlat.setCellValueFactory(new PropertyValueFactory<>("flat"));

        residTable.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
                ResidListModel selected = residTable.getSelectionModel().getSelectedItem();
                if (selected != null) openDetails(selected.getId());
            }
        });

        setupSearchFilter();
        loadData();
    }

    @FXML
    private void loadData() {
        masterData.clear();
        String sql = "SELECT RESID_ID, STREET, HOUSE, FLAT FROM RESIDENTALS " +
                "WHERE ROWNUM <= 1000";

        try (Connection conn = DataSourceProvider.get().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                masterData.add(new ResidListModel(
                        rs.getInt("RESID_ID"),
                        rs.getString("STREET"),
                        rs.getString("HOUSE"),
                        rs.getString("FLAT")
                ));
            }
            log.info("Загружено {} резидентов", masterData.size());

        } catch (SQLException e) {
            log.error("Ошибка загрузки списка резидентов", e);
            AlertHelper.showError("Ошибка БД", "Не удалось загрузить список резидентов.");
        }
    }

    private void setupSearchFilter() {
        FilteredList<ResidListModel> filteredData = new FilteredList<>(masterData, p -> true);

        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            filteredData.setPredicate(resid -> {
                if (newVal == null || newVal.isEmpty()) return true;
                String lower = newVal.toLowerCase();
                return resid.getStreet() != null && resid.getStreet().toLowerCase().contains(lower);
            });
        });

        residTable.setItems(filteredData);
    }

    private void openDetails(int residId) {
        ResidController.CURRENT_RESID_ID = residId;
        ViewManager.showView("/resid-view.fxml", "Карточка резидента", 900, 700, null);
    }

    @FXML
    private void addResid() {
        ResidController.CURRENT_RESID_ID = 0;
        ViewManager.showView("/resid-view.fxml", "Новый резидент", 900, 700, null);
    }

    @FXML
    private void deleteResid() {
        ResidListModel selected = residTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Удаление", "Выберите запись для удаления.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение");
        confirm.setHeaderText("Удалить адрес частного сектора?");
        confirm.setContentText(selected.getStreet() + ", д. " + selected.getHouse());
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        // В RESIDENTALS нет IS_DELETED (судя по вашим запросам), поэтому DELETE
        String sql = "DELETE FROM RESIDENTALS WHERE RESID_ID = ?";
        try (Connection conn = DataSourceProvider.get().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, selected.getId());
            stmt.executeUpdate();
            log.info("Удален резидент ID={}", selected.getId());
            masterData.remove(selected);
        } catch (SQLException e) {
            log.error("Ошибка удаления резидента", e);
            AlertHelper.showError("Ошибка БД",
                    "Не удалось удалить запись. Возможно, есть связанные договоры.");
        }
    }
}