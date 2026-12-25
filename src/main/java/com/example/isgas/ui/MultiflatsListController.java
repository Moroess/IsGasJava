package com.example.isgas.ui;

import com.example.isgas.db.DataSourceProvider;
import com.example.isgas.model.MultiflatsListModel;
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

public class MultiflatsListController {

    private static final Logger log = LoggerFactory.getLogger(MultiflatsListController.class);

    @FXML private TableView<MultiflatsListModel> multiflatTable;
    @FXML private TableColumn<MultiflatsListModel, String> colStreet;
    @FXML private TableColumn<MultiflatsListModel, String> colHouse;
    @FXML private TableColumn<MultiflatsListModel, String> colBuilding;
    @FXML private TextField searchField;

    private final ObservableList<MultiflatsListModel> masterData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colStreet.setCellValueFactory(new PropertyValueFactory<>("streetName"));
        colHouse.setCellValueFactory(new PropertyValueFactory<>("house"));
        colBuilding.setCellValueFactory(new PropertyValueFactory<>("building"));

        multiflatTable.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
                MultiflatsListModel selected = multiflatTable.getSelectionModel().getSelectedItem();
                if (selected != null) openCard(selected.getMfId());
            }
        });

        setupSearchFilter();
        loadData();
    }

    @FXML
    private void loadData() {
        masterData.clear();

        String sql = "SELECT * FROM (" +
                "SELECT t.MF_ID, t.HOUSE, t.BUILDING, t.HOUSE_NUM, t.NAME AS STR_NAME, t.ST_ABBR " +
                "FROM ( " +
                "  SELECT mf.*, sn.NAME, st.ST_ABBR " +
                "  FROM GAS.MULTIFLATS mf " +
                "  LEFT OUTER JOIN GAS.STREETS s ON s.CODE=mf.STREET " +
                "  LEFT OUTER JOIN GAS.STREET_NAMES sn ON sn.CODE=s.CODE AND sn.IS_MAIN=1 " +
                "  LEFT OUTER JOIN GAS.STREET_TYPES ST ON ST.ST_ID=S.ST_ID " +
                "  WHERE (mf.IS_DELETED IS NULL OR mf.IS_DELETED = 0) " +
                ") t " +
                "ORDER BY t.NAME, t.HOUSE_NUM, To_Number(RegExp_Substr(t.BUILDING, '^\\d*')), Regexp_Replace(t.BUILDING, '^\\d*(\\D.*)', '\\1')" +
                ") WHERE ROWNUM <= 1000";

        try (Connection conn = DataSourceProvider.get().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                masterData.add(new MultiflatsListModel(
                        rs.getInt("MF_ID"),
                        rs.getString("STR_NAME") + " " + rs.getString("ST_ABBR"),
                        rs.getString("HOUSE"),
                        rs.getString("BUILDING")
                ));
            }
            log.info("Загружено {} МКД", masterData.size());

        } catch (SQLException e) {
            log.error("Ошибка загрузки списка МКД", e);
            AlertHelper.showError("Ошибка БД", "Не удалось загрузить список МКД.");
        }
    }

    private void setupSearchFilter() {
        FilteredList<MultiflatsListModel> filteredData = new FilteredList<>(masterData, p -> true);

        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            filteredData.setPredicate(mf -> {
                if (newVal == null || newVal.isEmpty()) return true;
                String lower = newVal.toLowerCase();
                return mf.getStreetName() != null && mf.getStreetName().toLowerCase().contains(lower);
            });
        });

        multiflatTable.setItems(filteredData);
    }

    private void openCard(int mfId) {
        MultiflatsController.CURRENT_MF_ID = mfId;
        ViewManager.showView("/multiflats-view.fxml", "Карточка МКД", 1000, 750, null);
    }

    @FXML
    private void addMultiflat() {
        MultiflatsController.CURRENT_MF_ID = 0;
        ViewManager.showView("/multiflats-view.fxml", "Новый МКД", 1000, 750, null);
    }

    @FXML
    private void deleteMultiflat() {
        MultiflatsListModel selected = multiflatTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showError("Удаление", "Выберите запись для удаления.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение");
        confirm.setHeaderText("Удалить МКД?");
        confirm.setContentText(selected.getStreetName() + ", д. " + selected.getHouse());
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        String sql = "UPDATE GAS.MULTIFLATS SET IS_DELETED = 1 WHERE MF_ID = ?";
        try (Connection conn = DataSourceProvider.get().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, selected.getMfId());
            stmt.executeUpdate();
            log.info("Удален МКД ID={}", selected.getMfId());
            masterData.remove(selected);
        } catch (SQLException e) {
            log.error("Ошибка удаления МКД", e);
            AlertHelper.showError("Ошибка БД", "Не удалось удалить МКД.");
        }
    }
}