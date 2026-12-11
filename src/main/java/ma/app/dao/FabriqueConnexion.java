package ma.app.dao;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

public final class FabriqueConnexion {
    private static final DataSource DS;

    static {
        try {
            DS = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/boutique");
        } catch (NamingException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private FabriqueConnexion() {}

    public static Connection getConnexion() throws SQLException {
        return DS.getConnection();    
    }
}