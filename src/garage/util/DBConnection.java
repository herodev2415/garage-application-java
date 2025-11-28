package garage.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static Connection conn = null;

    // Méthode pour obtenir une connexion SQLite
    public static Connection getConnection() {
        try {
            if (conn == null || conn.isClosed()) {
                // Remplace ce chemin par celui de ta base SQLite
                String url = "jdbc:sqlite:C:/Users/Herotiana/Desktop/GarageApp/garage.db";
                conn = DriverManager.getConnection(url);
                System.out.println("Connexion à SQLite réussie !");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Erreur de connexion !");
        }
        return conn;
    }

    // Fermer la connexion (à la fermeture de l'application)
    public static void closeConnection() {
        if (conn != null) {
            try {
                conn.close();
                System.out.println("Connexion SQLite fermée !");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
