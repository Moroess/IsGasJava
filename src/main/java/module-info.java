module com.example.isgas {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires com.zaxxer.hikari;
    requires org.slf4j;
    requires atlantafx.base;
    requires org.kordamp.ikonli.javafx;
    requires poi.tl;
    requires java.desktop;

    // Открываем доступ для JavaFX, чтобы он мог создавать контроллеры и загружать FXML
    opens com.example.isgas.ui to javafx.fxml;
    opens com.example.isgas.model to javafx.base;
    // Для HikariCP (как мы обсуждали ранее)
    opens com.example.isgas.db to java.sql, com.zaxxer.hikari, java.base;

    exports com.example.isgas;
    exports com.example.isgas.ui;
}