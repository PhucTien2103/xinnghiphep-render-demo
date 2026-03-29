package nhom13.vn.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;
//factory để tạo entity manager, quản lý kết nối đến database
public class JPAConfig {

    private static volatile EntityManagerFactory factory;

    public static EntityManager getEntityManager() {
        return getFactory().createEntityManager();
    }

    private static EntityManagerFactory getFactory() {
        if (factory == null) {
            synchronized (JPAConfig.class) {
                if (factory == null) {
                    factory = createFactoryWithRetry();
                }
            }
        }
        return factory;
    }

    private static Map<String, Object> buildOverrides() {
        Map<String, Object> properties = new HashMap<>();

        properties.put("jakarta.persistence.jdbc.url",
                buildJdbcUrl());
        properties.put("jakarta.persistence.jdbc.user", EnvConfig.get("DB_USER", "sa"));
        properties.put("jakarta.persistence.jdbc.password", EnvConfig.get("DB_PASSWORD", "123456"));
        properties.put("jakarta.persistence.jdbc.driver",
                EnvConfig.get("DB_DRIVER", "com.microsoft.sqlserver.jdbc.SQLServerDriver"));
        properties.put("hibernate.hbm2ddl.auto", EnvConfig.get("HIBERNATE_DDL_AUTO", "update"));
        properties.put("hibernate.show_sql",
                String.valueOf(EnvConfig.getBoolean("HIBERNATE_SHOW_SQL", true)));
        properties.put("hibernate.format_sql",
                String.valueOf(EnvConfig.getBoolean("HIBERNATE_FORMAT_SQL", true)));
        properties.put("hibernate.dialect",
                EnvConfig.get("HIBERNATE_DIALECT", "org.hibernate.dialect.SQLServerDialect"));

        return properties;
    }

    private static String buildJdbcUrl() {
        String directUrl = System.getenv("DB_URL");
        if (directUrl != null && !directUrl.isBlank()) {
            return directUrl;
        }

        String host = EnvConfig.get("DB_HOST", "localhost");
        String port = EnvConfig.get("DB_PORT", "1433");
        String databaseName = EnvConfig.get("DB_NAME", "XinNghiPhep");
        String encrypt = EnvConfig.get("DB_ENCRYPT", "true");
        String trustServerCertificate = EnvConfig.get("DB_TRUST_SERVER_CERTIFICATE", "true");

        return String.format(
                "jdbc:sqlserver://%s:%s;databaseName=%s;encrypt=%s;trustServerCertificate=%s",
                host, port, databaseName, encrypt, trustServerCertificate
        );
    }

    private static EntityManagerFactory createFactoryWithRetry() {
        RuntimeException lastError = null;

        for (int attempt = 1; attempt <= 5; attempt++) {
            try {
                return Persistence.createEntityManagerFactory("XinNghiPhepPU", buildOverrides());
            } catch (RuntimeException ex) {
                lastError = ex;
                if (attempt == 5) {
                    break;
                }

                try {
                    Thread.sleep(5000);
                } catch (InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException("Interrupted while waiting for database connection.", interruptedException);
                }
            }
        }

        throw lastError;
    }
}
