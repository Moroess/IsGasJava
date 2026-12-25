package com.example.isgas.ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;

public class ViewManager {

    // Загружаем и показываем новое окно
    public static void showView(String fxmlPath, String title, double width, double height, Stage currentStage) {
        try {
            FXMLLoader loader = new FXMLLoader(ViewManager.class.getResource(fxmlPath));
            Parent root = loader.load();
            Scene scene = new Scene(root, width, height);

            Stage stage = new Stage();
            stage.setTitle(title);
            stage.setScene(scene);

            // Закрываем текущее окно ТОЛЬКО если оно было передано (не null)
            if (currentStage != null) {
                currentStage.close();
            }

            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}