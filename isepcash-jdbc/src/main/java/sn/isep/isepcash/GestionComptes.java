package sn.isep.isepcash;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

public class GestionComptes {

    private ConnexionBD connexionBD;

    public GestionComptes(ConnexionBD connexionBD) {
        this.connexionBD = connexionBD;
    }

    private void executer(String sql) throws SQLException {

        try (Connection connexion = connexionBD.ouvrir();
             Statement statement = connexion.createStatement()) {

            statement.executeUpdate(sql);
        }
    }

    public void creerTable() throws SQLException {

        executer("DROP TABLE IF EXISTS compte");

        String sql = "CREATE TABLE compte ("
                + "numero VARCHAR(9) PRIMARY KEY, "
                + "titulaire VARCHAR(80) NOT NULL, "
                + "type CHAR(3) NOT NULL, "
                + "solde BIGINT NOT NULL DEFAULT 0"
                + ")";

        executer(sql);

        System.out.println("Table compte créée !");
    }

   public List<String> colonnes() throws SQLException {
    List<String> liste = new ArrayList<>();

    String sql = "SHOW COLUMNS FROM compte";

    try (Connection conn = connexionBD.ouvrir();
         Statement stmt = conn.createStatement();
         ResultSet rs = stmt.executeQuery(sql)) {

        while (rs.next()) {
            String nom = rs.getString("Field");
            String type = rs.getString("Type");

            liste.add(nom + " " + type);
        }
    }

    return liste;
}
public boolean ajouter(Compte c) throws SQLException {

    if (trouver(c.getNumero()) != null) {
        return false;
    }

    String sql = "INSERT INTO compte (numero, titulaire, type, solde) VALUES ('"
            + c.getNumero() + "', '"
            + c.getTitulaire() + "', '"
            + c.getType() + "', "
            + c.getSolde() + ")";

    try (Connection connexion = connexionBD.ouvrir();
         Statement statement = connexion.createStatement()) {

        return statement.executeUpdate(sql) == 1;
    }
}
private List<Compte> selectionner(String sql) throws SQLException {

    List<Compte> comptes = new ArrayList<>();

    try (Connection connexion = connexionBD.ouvrir();
         Statement statement = connexion.createStatement();
         ResultSet resultat = statement.executeQuery(sql)) {

        while (resultat.next()) {

            Compte c = new Compte(
                    resultat.getString("numero"),
                    resultat.getString("titulaire"),
                    resultat.getString("type"),
                    resultat.getLong("solde")
            );

            comptes.add(c);
        }
    }

    return comptes;
}
public List<Compte> lister() throws SQLException {
    return selectionner("SELECT * FROM compte");
}
public Compte trouver(String numero) throws SQLException {

    List<Compte> comptes = selectionner(
            "SELECT * FROM compte WHERE numero = '" + numero + "'"
    );

    if (comptes.isEmpty()) {
        return null;
    }

    return comptes.get(0);
}
public List<Compte> listerParType(String type) throws SQLException {

    String sql = "SELECT * FROM compte WHERE type = '" + type + "'";

    return selectionner(sql);
}
public List<Compte> soldeAuMoins(long montant) throws SQLException {

    String sql = "SELECT * FROM compte WHERE solde >= " + montant;

    return selectionner(sql);
}
public Map<String, long[]> statistiquesParType() throws SQLException {

    Map<String, long[]> statistiques = new LinkedHashMap<>();

    String sql = "SELECT type, COUNT(*) AS nombre, SUM(solde) AS total "
            + "FROM compte GROUP BY type ORDER BY type";

    try (Connection connexion = connexionBD.ouvrir();
         Statement statement = connexion.createStatement();
         ResultSet resultat = statement.executeQuery(sql)) {

        while (resultat.next()) {

            String type = resultat.getString("type");
            long nombre = resultat.getLong("nombre");
            long total = resultat.getLong("total");

            statistiques.put(type, new long[]{nombre, total});
        }
    }

    return statistiques;
}
public int deposer(String numero, long montant) throws SQLException {

    String sql = "UPDATE compte SET solde = solde + "
            + montant + " WHERE numero = '" + numero + "'";

    return executerModification(sql);
}
private int executerModification(String sql) throws SQLException {

    try (Connection connexion = connexionBD.ouvrir();
         Statement statement = connexion.createStatement()) {

        return statement.executeUpdate(sql);
    }
}
public int changerTitulaire(String numero, String titulaire) throws SQLException {

    String sql = "UPDATE compte SET titulaire = '" + titulaire
            + "' WHERE numero = '" + numero + "'";

    return executerModification(sql);
}
public int bonusParType(String type, long bonus) throws SQLException {

    String sql = "UPDATE compte SET solde = solde + "
            + bonus + " WHERE type = '" + type + "'";

    return executerModification(sql);
}
public int supprimer(String numero) throws SQLException {

    String sql = "DELETE FROM compte WHERE numero = '" + numero + "'";

    return executerModification(sql);
}
public int supprimerSoldesNuls() throws SQLException {

    String sql = "DELETE FROM compte WHERE solde = 0";

    return executerModification(sql);
}
public void ajouterColonne(String nom, String type) throws SQLException {
    String sql = "ALTER TABLE compte ADD COLUMN " + nom + " " + type;
    executer(sql);
}
public void modifierColonne(String definition) throws SQLException {

    String sql = "ALTER TABLE compte MODIFY COLUMN " + definition;

    executer(sql);
}
public void supprimerColonne(String nom) throws SQLException {
    String sql = "ALTER TABLE compte DROP COLUMN " + nom;
    executer(sql);
}
public void renommerColonne(String ancien, String nouveau) throws SQLException {

    String sql = "ALTER TABLE compte RENAME COLUMN "
            + ancien + " TO " + nouveau;

    executer(sql);
}
}
