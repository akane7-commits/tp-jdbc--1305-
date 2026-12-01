package sn.isep.isepcash;

import java.util.Map;

public class Main {

    public static void main(String[] args) {

        try {
            ConnexionBD connexion = new ConnexionBD();
            GestionComptes gestion = new GestionComptes(connexion);

            // Créer la table et ajouter les comptes
            gestion.creerTable();

            gestion.ajouter(new Compte("771234567", "Awa Diop", "STD", 200000));
            gestion.ajouter(new Compte("781112233", "Moussa Fall", "PRM", 300000));
            gestion.ajouter(new Compte("701234500", "Fatou Sarr", "MAR", 15000));
            gestion.ajouter(new Compte("761010101", "Ibrahima Ndiaye", "STD", 0));
            gestion.ajouter(new Compte("751112222", "Khady Ba", "PRM", 0));

            System.out.println("=== TOUS LES COMPTES ===");
            for (Compte c : gestion.lister()) {
                System.out.println(c);
            }

            System.out.println("\n=== RECHERCHER UN COMPTE ===");
            System.out.println(gestion.trouver("771234567"));

            System.out.println("\n=== COMPTES STD ===");
            for (Compte c : gestion.listerParType("STD")) {
                System.out.println(c);
            }

            System.out.println("\n=== SOLDES AU MOINS 100000 ===");
            for (Compte c : gestion.soldeAuMoins(100000)) {
                System.out.println(c);
            }

            System.out.println("\n=== STATISTIQUES ===");
            Map<String, long[]> statistiques = gestion.statistiquesParType();

            for (Map.Entry<String, long[]> entree : statistiques.entrySet()) {
                System.out.println("Type : " + entree.getKey());
                System.out.println("Nombre : " + entree.getValue()[0]);
                System.out.println("Total : " + entree.getValue()[1] + " FCFA");
            }

            System.out.println("\n=== TEST DOUBLON ===");
            System.out.println(gestion.ajouter(
                    new Compte("771234567", "Doublon", "STD", 0)));

            System.out.println("\n=== TEST DES MODIFICATIONS ===");

            System.out.println("Dépôt : "
                    + gestion.deposer("761010101", 50000) + " ligne(s)");

            System.out.println("Dépôt sur compte inexistant : "
                    + gestion.deposer("700000000", 50000) + " ligne(s)");

            System.out.println("Changement de titulaire : "
                    + gestion.changerTitulaire("701234500", "Fatou Sarr Diallo")
                    + " ligne(s)");

            System.out.println("Bonus PRM : "
                    + gestion.bonusParType("PRM", 1000) + " ligne(s)");

            System.out.println("\n=== COMPTES APRÈS MODIFICATIONS ===");
            for (Compte c : gestion.lister()) {
                System.out.println(c);
            }

            System.out.println("\n=== TEST DES SUPPRESSIONS ===");

            System.out.println("Suppression : "
                    + gestion.supprimer("751112222") + " ligne(s)");

            System.out.println("Deuxième suppression : "
                    + gestion.supprimer("751112222") + " ligne(s)");

            System.out.println("Dépôt négatif : "
                    + gestion.deposer("701234500", -15000) + " ligne(s)");

            System.out.println("Suppression des soldes nuls : "
                    + gestion.supprimerSoldesNuls() + " ligne(s)");

            System.out.println("\n=== COMPTES APRÈS SUPPRESSION ===");
            for (Compte c : gestion.lister()) {
                System.out.println(c);
            }

            System.out.println("\n=== MODIFICATION DE LA TABLE ===");

            gestion.ajouterColonne("email", "VARCHAR(100)");
            gestion.ajouterColonne("ville", "VARCHAR(40) NOT NULL DEFAULT 'Dakar'");
            gestion.modifierColonne("titulaire VARCHAR(120) NOT NULL");
            gestion.renommerColonne("email", "courriel");

            for (String colonne : gestion.colonnes()) {
                System.out.println(colonne);
            }

            try (var connexionInfos = new ConnexionBD().ouvrir();
                 var statementInfos = connexionInfos.createStatement()) {

                statementInfos.executeUpdate(
                    "UPDATE compte SET courriel = 'awa.diop@isep.sn', ville = 'Thies' "
                    + "WHERE numero = '771234567'"
                );

                var resultat = statementInfos.executeQuery(
                    "SELECT numero, titulaire, ville, courriel "
                    + "FROM compte WHERE numero = '771234567'"
                );

                while (resultat.next()) {
                    System.out.println(resultat.getString("numero"));
                    System.out.println(resultat.getString("titulaire"));
                    System.out.println(resultat.getString("ville"));
                    System.out.println(resultat.getString("courriel"));
                }

                resultat.close();
            }

            gestion.supprimerColonne("courriel");

            System.out.println("\n=== COLONNES APRÈS SUPPRESSION ===");
            for (String colonne : gestion.colonnes()) {
                System.out.println(colonne);
            }

            System.out.println("\n=== COMPTES FINAUX ===");
            for (Compte c : gestion.lister()) {
                System.out.println(c);
            }

        } catch (Exception e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }
}