package util;

import java.sql.Connection;

public class Test {

    public static void main(String[] args) {

        Connection cn = SingletonConnection.getConnection();

        if (cn != null) {
            System.out.println("Test réussi.");
        } else {
            System.out.println("Connexion échouée.");
        }
    }
}