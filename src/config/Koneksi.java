
package config;

import java.sql.Connection;
import java.sql.DriverManager;

public class Koneksi {

    private static Connection conn;

    public static Connection getConnection() {
        if (conn == null) {
            try {
                String url = "jdbc:mysql://localhost:3306/db_wisata?useSSL=false&serverTimezone=Asia/Jakarta";
                String user = "root";
                String pass = "";

                conn = DriverManager.getConnection(url, user, pass);

            } catch (Exception e) {
                System.out.println("Koneksi gagal: " + e.getMessage());
            }
        }
        return conn;
    }
}
