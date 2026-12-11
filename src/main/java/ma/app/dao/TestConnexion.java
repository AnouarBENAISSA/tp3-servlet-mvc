package ma.app.dao;

import java.sql.Connection;

public class TestConnexion {
    public static void main(String[] args) throws Exception {
        try (Connection c = FabriqueConnexion.getConnexion()) {
            System.out.println("Connecté, MySQL " + c.getMetaData().getDatabaseProductVersion());
        }
    }
}