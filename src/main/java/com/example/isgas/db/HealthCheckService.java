package com.example.isgas.db;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDateTime;

public class HealthCheckService {

    private static final Logger log = LoggerFactory.getLogger(HealthCheckService.class);

    public static final class Result {
        public final boolean healthy;
        public final String message;
        public final LocalDateTime timestamp = LocalDateTime.now();

        Result(boolean healthy, String message) {
            this.healthy = healthy;
            this.message = message;
        }
    }

    public Result check() {
        try (Connection conn = com.example.isgas.db.DataSourceProvider.get().getConnection()) {
            if (!conn.isValid(3)) {
                return new Result(false, "Соединение с Oracle невалидно");
            }
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT 1 FROM DUAL")) {
                rs.next();
            }
            log.info("Health-check: БД доступна");
            return new Result(true, "БД доступна, соединение валидно");
        } catch (Exception e) {
            log.error("Health-check failed", e);
            return new Result(false, "Ошибка health-check: " + e.getMessage());
        }
    }
}