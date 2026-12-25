package com.example.isgas.db;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.io.InputStream;
import java.util.Properties;

public final class DataSourceProvider {

    private static final Logger log = LoggerFactory.getLogger(DataSourceProvider.class);
    private static volatile HikariDataSource dataSource;

    private DataSourceProvider() {}

    public static synchronized DataSource get() {
        if (dataSource == null) {
            dataSource = createDataSource();
        }
        return dataSource;
    }

    private static HikariDataSource createDataSource() {
        try (InputStream in =
 DataSourceProvider.class.getClassLoader().getResourceAsStream("db.properties")) {
            Properties props = new Properties();
            props.load(in);

            HikariConfig cfg = new HikariConfig();
            cfg.setJdbcUrl(props.getProperty("db.url"));
            cfg.setUsername(props.getProperty("db.user"));
            cfg.setPassword(props.getProperty("db.password"));
            cfg.setMaximumPoolSize(Integer.parseInt(
                    props.getProperty("db.pool.maxSize", "10")));
            cfg.setConnectionTimeout(Long.parseLong(
                    props.getProperty("db.pool.connectionTimeoutMs", "5000")));
            cfg.setPoolName("GasAppPool");

            log.info("Initializing HikariCP pool for {}", cfg.getJdbcUrl());
            return new HikariDataSource(cfg);
        } catch (Exception e) {
            log.error("Failed to initialize DataSource", e);
            throw new IllegalStateException("Не удалось инициализировать пул соединений", e);
        }
    }

    public static synchronized void close() {
        if (dataSource != null) {
            dataSource.close();
            dataSource = null;
            log.info("HikariCP pool closed");
        }
    }
}