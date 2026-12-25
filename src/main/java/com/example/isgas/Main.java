package com.example.isgas;

import atlantafx.base.theme.PrimerLight;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class Main extends Application {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    @Override
    public void init() {
        // Современная тема для всех контролов (таблицы, поля, кнопки)
        Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());
        log.info("Application starting...");
    }

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(
                Main.class.getResource("/login.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 600, 450);
        scene.getStylesheets().add(
                getClass().getResource("/styles.css").toExternalForm());
        stage.getIcons().add(new Image(
                Main.class.getResourceAsStream("/ic_launcher.jpg")));
        stage.setTitle("Авторизация");
        stage.setResizable(false);
        stage.setScene(scene);
        stage.show();
        log.info("UI started");
    }

    @Override
    public void stop() {
        com.example.isgas.db.DataSourceProvider.close();
        log.info("Application stopped");
    }

    public static void main(String[] args) {
        launch(args);
    }
}