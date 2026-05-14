
package Interfaces;
 import java.sql.*;

public class DatabaseConnector {
   


    private static Connection con;
    
    // Méthode pour établir la connexion
    public static Connection connect() {
        if (con == null) {
            try {
                // Charger le driver
                Class.forName("com.mysql.jdbc.Driver");
                
                // Établir la connexion
                con = DriverManager.getConnection("jdbc:mysql://localhost:3306/database?useUnicode=true&characterEncoding=UTF-8", "root", "");
                if(con == null || con.isClosed()){
                    con = DriverManager.getConnection("jdbc:mysql://localhost:3306/database?useUnicode=true&characterEncoding=UTF-8", "root", "");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return con;
    }

    // Méthode pour fermer la connexion
    public static void closeConnection() {
        try {
            if (con != null && !con.isClosed()) {
                con.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

