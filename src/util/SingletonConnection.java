package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;
import java.io.InputStream;

public class SingletonConnection {

    private static Connection cnx;

    private SingletonConnection() {

        try {
            Properties props = new Properties();

           
            InputStream input = getClass()
                    .getClassLoader()
                    .getResourceAsStream("conf.properties");

            if (input == null) {
                throw new RuntimeException("conf.properties introuvable !");
            }

            props.load(input);

            String url = props.getProperty("jdbc.url");
            String user = props.getProperty("jdbc.user");
            String password = props.getProperty("jdbc.password");

            cnx = DriverManager.getConnection(url, user, password);

            System.out.println("Connexion réussie ✔");

        } catch (Exception e) {
            System.out.println("Erreur connexion DB ❌");
            e.printStackTrace();
        }
    }

    public static Connection getConnection() {
        if (cnx == null) {
            new SingletonConnection();
        }
        return cnx;
    }
}