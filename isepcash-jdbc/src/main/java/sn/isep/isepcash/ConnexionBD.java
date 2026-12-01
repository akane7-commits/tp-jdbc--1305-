package sn.isep.isepcash;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.InputStream;
import java.io.IOException;
import java.util.Properties;

public class ConnexionBD {

    private String url;
    private String user;
    private String password;

    public ConnexionBD() throws IOException {
        Properties props = new Properties();

        InputStream fichier = getClass().getClassLoader()
                .getResourceAsStream("db.properties");

        if (fichier == null) {
            throw new IOException("Fichier db.properties introuvable");
        }

        props.load(fichier);
        url = props.getProperty("db.url");
        user = props.getProperty("db.user");
        password = props.getProperty("db.password");

        fichier.close();
    }

    public Connection ouvrir() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}