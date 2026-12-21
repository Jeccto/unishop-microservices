import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

/** Seul code qui accède à la base des produits. */
class ProduitRepository {
    record Produit(int id, String nom, String description, BigDecimal prix, String categorie, int stock) { }
    record Reservation(String reference, int produitId, int quantite, BigDecimal prixUnitaire) { }

    List<Produit> lister() throws SQLException { return lire("ORDER BY nom"); }

    Produit trouver(int id) throws SQLException {
        return lire("WHERE id = " + id).stream().findFirst()
            .orElseThrow(() -> new Http.Erreur(404, "Produit introuvable."));
    }

    private List<Produit> lire(String suite) throws SQLException {
        var liste = new ArrayList<Produit>();
        try (var c = Http.base(); var rs = c.createStatement().executeQuery(
                "SELECT id, nom, description, prix, categorie, stock FROM Produit " + suite)) {
            while (rs.next()) liste.add(new Produit(rs.getInt(1), rs.getString(2), rs.getString(3),
                rs.getBigDecimal(4), rs.getString(5), rs.getInt(6)));
        }
        return liste;
    }

    /** Décrémente le stock et trace la réservation dans une même transaction locale. */
    Reservation reserver(int produitId, String reference, int quantite) throws SQLException {
        try (var c = Http.base()) {
            c.setAutoCommit(false);   // la fermeture sans commit annule la transaction
            BigDecimal prix;
            try (var ps = prepare(c, "SELECT prix, stock FROM Produit WHERE id = ? FOR UPDATE", produitId);
                 var rs = ps.executeQuery()) {
                if (!rs.next()) throw rejet(c, 404, "Produit introuvable.");
                prix = rs.getBigDecimal(1);
                if (rs.getInt(2) < quantite) throw rejet(c, 409, "Stock insuffisant pour la quantité demandée.");
            }
            try (var ps = prepare(c, "INSERT INTO Reservation VALUES (?,?,?)", reference, produitId, quantite)) { ps.executeUpdate(); }
            try (var ps = prepare(c, "UPDATE Produit SET stock = stock - ? WHERE id = ?", quantite, produitId)) { ps.executeUpdate(); }
            c.commit();
            return new Reservation(reference, produitId, quantite, prix);
        }
    }

    /** Compensation : rend le stock. Sans effet si la réservation n'existe pas. */
    void annuler(String reference) throws SQLException {
        try (var c = Http.base()) {
            c.setAutoCommit(false);
            try (var ps = prepare(c, "SELECT produit_id, quantite FROM Reservation WHERE reference = ? FOR UPDATE", reference);
                 var rs = ps.executeQuery()) {
                if (rs.next()) {
                    try (var u = prepare(c, "UPDATE Produit SET stock = stock + ? WHERE id = ?", rs.getInt(2), rs.getInt(1))) { u.executeUpdate(); }
                    try (var d = prepare(c, "DELETE FROM Reservation WHERE reference = ?", reference)) { d.executeUpdate(); }
                }
            }
            c.commit();
        }
    }

    private static PreparedStatement prepare(Connection c, String sql, Object... valeurs) throws SQLException {
        var ps = c.prepareStatement(sql);
        for (int i = 0; i < valeurs.length; i++) ps.setObject(i + 1, valeurs[i]);
        return ps;
    }

    private static Http.Erreur rejet(Connection c, int status, String message) throws SQLException {
        c.rollback();
        return new Http.Erreur(status, message);
    }
}
