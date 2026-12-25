package com.example.isgas.model;

import com.example.isgas.ui.ConsumerController;
import com.example.isgas.ui.ConsumerListController;
import com.example.isgas.ui.ViewManager;

public class ConsumerListModel {

    private void openDetails(int consumerId) {
        ConsumerController.CURRENT_CONSUMER_ID = consumerId;
        ViewManager.showView("/consumer-view.fxml", "Карточка потребителя", 900, 700, null);
    }
}
