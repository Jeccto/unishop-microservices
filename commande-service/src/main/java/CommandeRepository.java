import java.math.BigDecimal;
import java.sql.*;
import java.util.Map;

/** Seul code qui accède à la base des commandes. */
class CommandeRepository {
    int enregistrer(String nom, String email, int produitId, int quantite, BigDecimal prix) throws SQLException {
        try (var c = Http.base()) {
            c.setAutoCommit(false);
            int client = inserer(c, "INSERT INTO Client(nom,email) VALUES (?,?)", nom, email);
            int commande = inserer(c, "INSERT INTO Commande(client_id,montant_total) VALUES (?,?)",
                client, prix.multiply(BigDecimal.valueOf(quantite)));
            inserer(c, "INSERT INTO LigneCommande(commande_id,produit_id,quantite,prix_unitaire) VALUES (?,?,?,?)",
                commande, produitId, quantite, prix);
            c.commit();
            return commande;
        }
    }

    Map<String, Object> trouver(int id) throws SQLException {
        try (var c = Http.base(); var ps = c.prepareStatement(
                "SELECT c.statut, c.montant_total, l.produit_id, l.quantite FROM Commande c "
                + "JOIN LigneCommande l ON l.commande_id = c.id WHERE c.id = ?")) {
            ps.setInt(1, id);
            try (var rs = ps.executeQuery()) {
                if (!rs.next()) throw new Http.Erreur(404, "Commande introuvable.");
                return Map.of("commandeId", id, "statut", rs.getString(1), "montantTotal", rs.getBigDecimal(2),
                    "produitId", rs.getInt(3), "quantite", rs.getInt(4));
            }
        }
    }

    private static int inserer(Connection c, String sql, Object... valeurs) throws SQLException {
        try (var ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            for (int i = 0; i < valeurs.length; i++) ps.setObject(i + 1, valeurs[i]);
            ps.executeUpdate();
            try (var cles = ps.getGeneratedKeys()) { return cles.next() ? cles.getInt(1) : 0; }
        }
    }
}
