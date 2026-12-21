import java.math.BigDecimal;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.Map;

/** Communication REST synchrone avec produit-service. */
class ProduitClient {
    private final String url = Http.env("PRODUIT_URL", "http://localhost:8082/api");
    private final HttpClient http = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
        .connectTimeout(Duration.ofSeconds(2)).build();

    BigDecimal reserver(int produitId, String reference, int quantite) {
        HttpResponse<String> res;
        try {
            String corps = Http.JSON.writeValueAsString(Map.of("reference", reference, "quantite", quantite));
            res = envoyer(HttpRequest.newBuilder(URI.create(url + "/produits/" + produitId + "/reservations"))
                .header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(corps)));
            if (res.statusCode() == 201) return Http.JSON.readTree(res.body()).get("prixUnitaire").decimalValue();
            if (res.statusCode() == 404) throw new Http.Erreur(404, "Produit introuvable.");
            if (res.statusCode() == 409) throw new Http.Erreur(409, "Stock insuffisant pour la quantité demandée.");
        } catch (Http.Erreur e) {
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
        }
        annuler(reference);   // résultat incertain : on compense
        throw new Http.Erreur(503, "Service produit indisponible.");
    }

    void annuler(String reference) {
        try {
            var res = envoyer(HttpRequest.newBuilder(URI.create(url + "/reservations/" + reference)).DELETE());
            if (res.statusCode() != 200) System.err.println("Réservation à vérifier : " + reference);
        } catch (Exception e) {
            System.err.println("Réservation à vérifier : " + reference);
        }
    }

    private HttpResponse<String> envoyer(HttpRequest.Builder requete) throws Exception {
        return http.send(requete.timeout(Duration.ofSeconds(3)).build(), HttpResponse.BodyHandlers.ofString());
    }
}
