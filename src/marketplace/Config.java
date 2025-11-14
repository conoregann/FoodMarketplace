package marketplace;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * A utility class to load and hold configuration constants from a file.
 * This makes the application flexible and easy to reconfigure.
 */
public class Config {
    public static final String SERVER_HOST;
    public static final int SERVER_PORT;
    public static final int ITEM_SELL_DURATION_SECONDS;

    // A static initializer block that runs once when the class is first loaded.
    static {
        // Use temporary variables to hold the loaded values.
        String host;
        int port;
        int duration;

        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream("config.properties")) {
            props.load(in);
            host = props.getProperty("server.host", "localhost");
            port = Integer.parseInt(props.getProperty("server.port", "7896"));
            duration = Integer.parseInt(props.getProperty("item.sell.duration.seconds", "60"));
        } catch (IOException | NumberFormatException e) {
            // If the file can't be found or a number is invalid, we provide sensible default values.
            System.err.println("Warning: Could not load config.properties. Using default values. Error: " + e.getMessage());
            host = "localhost";
            port = 7896;
            duration = 60;
        }

        // Make the single, final assignment to the static final variables.
        SERVER_HOST = host;
        SERVER_PORT = port;
        ITEM_SELL_DURATION_SECONDS = duration;
    }
}