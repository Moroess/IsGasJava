package com.example.isgas.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TOListController {

    private static final Logger log = LoggerFactory.getLogger(TOController.class);

    // Таблица 1: Частный сектор
    @FXML private TableView<Object> tableResid;
    @FXML private TableColumn<Object, String> residColStreet;
    @FXML private TableColumn<Object, String> residColHouse;
    @FXML private TableColumn<Object, String> residColDate;

    // Таблица 2: МКД
    @FXML private TableView<Object> tableMultiflat;
    @FXML private TableColumn<Object, String> mfColStreet;
    @FXML private TableColumn<Object, String> mfColHouse;
    @FXML private TableColumn<Object, String> mfColDate;

    // Таблица 3: Квартиры
    @FXML private TableView<Object> tableFlat;
    @FXML private TableColumn<Object, String> flatColAddress;
    @FXML private TableColumn<Object, String> flatColDate;

    @FXML
    public void initialize() {
        // Привязка колонок (пока заглушки, так как нет моделей данных)
        residColStreet.setCellValueFactory(new PropertyValueFactory<>("street"));
        residColHouse.setCellValueFactory(new PropertyValueFactory<>("house"));
        residColDate.setCellValueFactory(new PropertyValueFactory<>("date"));

        mfColStreet.setCellValueFactory(new PropertyValueFactory<>("street"));
        mfColHouse.setCellValueFactory(new PropertyValueFactory<>("house"));
        mfColDate.setCellValueFactory(new PropertyValueFactory<>("date"));

        flatColAddress.setCellValueFactory(new PropertyValueFactory<>("address"));
        flatColDate.setCellValueFactory(new PropertyValueFactory<>("date"));

        // Загружаем данные (пока пустые)
        loadAllData();
    }

    @FXML
    private void loadAllData() {
        log.info("Загрузка данных для ТО...");

        // Здесь будут ваши SQL-запросы. Пока ставим пустые списки, чтобы не было ошибок.
        // Как только вы дадите запрос, мы заменим это на реальную загрузку.

        tableResid.setItems(FXCollections.observableArrayList());
        tableMultiflat.setItems(FXCollections.observableArrayList());
        tableFlat.setItems(FXCollections.observableArrayList());
    }
}