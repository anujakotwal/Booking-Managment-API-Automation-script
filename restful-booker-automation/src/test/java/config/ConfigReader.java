package config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * ConfigReader loads test configuration from the config.properties file
 * located in the test resources directory.
 */
public class ConfigReader {

    private static final Logger log = LoggerFactory.getLogger(ConfigReader.class);
    private static final Properties properties = new Properties();
    private static final String CONFIG_FILE = "config.properties";

    static {
        loadProperties();
    }

    private static void loadProperties() {
        try (InputStream inputStream = ConfigReader.class
                .getClassLoader()
                .getResourceAsStream(CONFIG_FILE)) {

            if (inputStream == null) {
                throw new RuntimeException("Configuration file not found: " + CONFIG_FILE);
            }
            properties.load(inputStream);
            log.info("Configuration loaded successfully from {}", CONFIG_FILE);

        } catch (IOException e) {
            log.error("Failed to load configuration: {}", e.getMessage());
            throw new RuntimeException("Failed to load config: " + CONFIG_FILE, e);
        }
    }

    /**
     * Returns the base URL for the API.
     */
    public static String getBaseUrl() {
        return getProperty("base.url");
    }

    /**
     * Returns the admin username for authentication.
     */
    public static String getUsername() {
        return getProperty("auth.username");
    }

    /**
     * Returns the admin password for authentication.
     */
    public static String getPassword() {
        return getProperty("auth.password");
    }

    /**
     * Returns connection timeout in milliseconds.
     */
    public static int getConnectionTimeout() {
        return Integer.parseInt(getProperty("connection.timeout", "10000"));
    }

    /**
     * Returns socket timeout in milliseconds.
     */
    public static int getSocketTimeout() {
        return Integer.parseInt(getProperty("socket.timeout", "30000"));
    }

    /**
     * Generic property getter with a key.
     */
    public static String getProperty(String key) {
        String value = System.getProperty(key, properties.getProperty(key));
        if (value == null || value.isEmpty()) {
            throw new RuntimeException("Property not found or empty: " + key);
        }
        return value.trim();
    }

    /**
     * Generic property getter with a key and default value.
     */
    public static String getProperty(String key, String defaultValue) {
        return System.getProperty(key, properties.getProperty(key, defaultValue)).trim();
    }
}
