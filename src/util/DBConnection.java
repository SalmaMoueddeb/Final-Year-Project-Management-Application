package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DBConnection {

    private static final Logger LOGGER = Logger.getLogger(DBConnection.class.getName());
    private static DBConnection instance;
    private static Connection connection;

    // Configuration de la base de données
    private static final String URL = "jdbc:mysql://localhost:3306/pfe_mang?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // Modifiez selon votre configuration

    // Constructeur privé (Singleton)
    private DBConnection() {
        try {
            // Chargement du driver MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");
            LOGGER.info("MySQL Driver loaded successfully");

            // Établissement de la connexion
            this.connection = DriverManager.getConnection(URL, USER, PASSWORD);
            LOGGER.info("Database connection established successfully");

        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "MySQL Driver NOT found", e);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Database connection failed", e);
        }
    }

    /**
     * Retourne l'instance unique de DBConnection
     */
    public static DBConnection getInstance() {
        if (instance == null) {
            synchronized (DBConnection.class) {
                if (instance == null) {
                    instance = new DBConnection();
                }
            }
        }
        return instance;
    }

    /**
     * Retourne la connexion active
     */
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to get connection", e);
        }
        return connection;
    }

    /**
     * Ferme la connexion
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                LOGGER.info("Connection closed successfully");
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to close connection", e);
        }
    }

    /**
     * Test de connexion
     */
    public static void main(String[] args) {
        System.out.println("=== Testing Database Connection ===\n");

        DBConnection db = DBConnection.getInstance();
        Connection conn = db.getConnection();

        if (conn != null) {
            try {
                System.out.println("Connection successful!");
                System.out.println("Database: " + conn.getCatalog());
                System.out.println("URL: " + conn.getMetaData().getURL());
            } catch (SQLException e) {
                System.err.println("Error getting connection info");
                e.printStackTrace();
            }
        } else {
            System.err.println("Connection FAILED!");
        }

        db.closeConnection();
    }
}