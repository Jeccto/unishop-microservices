import com.sun.net.httpserver.HttpExchange;
import java.util.Map;

public class App {
    record Demande(String reference, int quantite) { }
    static final ProduitRepository depot = new ProduitRepository();

    public static void main(String[] args) throws Exception {
        Http.demarrer(Integer.parseInt(Http.env("PORT", "8082")),
            Map.of("/api/produits", App::produits, "/api/reservations", App::reservations));
    }

    static Http.Reponse produits(HttpExchange x) throws Exception {
        String chemin = x.getRequestURI().getPath(), methode = x.getRequestMethod();
        if (methode.equals("GET") && chemin.equals("/api/produits"))
            return new Http.Reponse(200, depot.lister());
        if (methode.equals("GET") && chemin.matches("/api/produits/\\d{1,9}"))
            return new Http.Reponse(200, depot.trouver(Integer.parseInt(chemin.split("/")[3])));
        if (methode.equals("POST") && chemin.matches("/api/produits/\\d{1,9}/reservations")) {
            Demande d = Http.JSON.readValue(x.getRequestBody(), Demande.class);
            if (d == null || d.reference() == null || !d.reference().matches("[\\w-]{1,36}") || d.quantite() < 1)
                throw new Http.Erreur(400, "Réservation invalide.");
            return new Http.Reponse(201, depot.reserver(Integer.parseInt(chemin.split("/")[3]), d.reference(), d.quantite()));
        }
        throw new Http.Erreur(404, "Ressource inconnue.");
    }

    static Http.Reponse reservations(HttpExchange x) throws Exception {
        String chemin = x.getRequestURI().getPath();
        if (x.getRequestMethod().equals("DELETE") && chemin.matches("/api/reservations/[\\w-]{1,36}")) {
            depot.annuler(chemin.split("/")[3]);
            return new Http.Reponse(200, Map.of("annulee", true));
        }
        throw new Http.Erreur(404, "Ressource inconnue.");
    }
}
