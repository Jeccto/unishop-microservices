import com.sun.net.httpserver.HttpExchange;
import java.util.Map;
import java.util.UUID;

public class App {
    record Demande(String nom, String email, int produitId, int quantite) { }
    static final CommandeRepository depot = new CommandeRepository();
    static final ProduitClient produits = new ProduitClient();

    public static void main(String[] args) throws Exception {
        Http.demarrer(Integer.parseInt(Http.env("PORT", "8083")), Map.of("/api/commandes", App::commandes));
    }

    static Http.Reponse commandes(HttpExchange x) throws Exception {
        String chemin = x.getRequestURI().getPath(), methode = x.getRequestMethod();
        if (methode.equals("GET") && chemin.matches("/api/commandes/\\d{1,9}"))
            return new Http.Reponse(200, depot.trouver(Integer.parseInt(chemin.split("/")[3])));
        if (!methode.equals("POST") || !chemin.equals("/api/commandes"))
            throw new Http.Erreur(404, "Ressource inconnue.");

        Demande d = Http.JSON.readValue(x.getRequestBody(), Demande.class);
        if (d == null || d.nom() == null || d.nom().isBlank() || d.email() == null
                || !d.email().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+") || d.quantite() < 1)
            throw new Http.Erreur(400, "Demande de commande invalide.");

        String reference = UUID.randomUUID().toString();
        var prix = produits.reserver(d.produitId(), reference, d.quantite());
        try {
            int id = depot.enregistrer(d.nom().trim(), d.email(), d.produitId(), d.quantite(), prix);
            return new Http.Reponse(201, Map.of("commandeId", id));
        } catch (Exception e) {
            produits.annuler(reference);   // compensation si l'écriture locale échoue
            throw e;
        }
    }
}
