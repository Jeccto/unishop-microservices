import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.*;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.sql.*;
import java.util.Map;
import java.util.concurrent.Executors;

/** Couche HTTP/JSON minimale du service. */
final class Http {
    static final ObjectMapper JSON = new ObjectMapper();

    static final class Erreur extends RuntimeException {
        final int status;
        Erreur(int status, String message) { super(message); this.status = status; }
    }
    record Reponse(int status, Object corps) { }
    interface Route { Reponse traiter(HttpExchange x) throws Exception; }

    static String env(String cle, String defaut) { return System.getenv().getOrDefault(cle, defaut); }

    static Connection base() throws SQLException {
        return DriverManager.getConnection(env("DB_URL", ""), env("DB_USER", ""), env("DB_PASSWORD", ""));
    }

    static void demarrer(int port, Map<String, Route> routes) throws IOException {
        HttpServer serveur = HttpServer.create(new InetSocketAddress(port), 0);
        routes.forEach((chemin, route) -> serveur.createContext(chemin, x -> {
            Reponse r;
            try { r = route.traiter(x); }
            catch (Erreur e) { r = new Reponse(e.status, Map.of("erreur", e.getMessage())); }
            catch (com.fasterxml.jackson.core.JacksonException e) { r = new Reponse(400, Map.of("erreur", "JSON invalide.")); }
            catch (Exception e) { e.printStackTrace(); r = new Reponse(500, Map.of("erreur", "Erreur interne.")); }
            byte[] octets = JSON.writeValueAsBytes(r.corps());
            x.getResponseHeaders().set("Content-Type", "application/json;charset=UTF-8");
            x.sendResponseHeaders(r.status(), octets.length);
            try (var sortie = x.getResponseBody()) { sortie.write(octets); }
        }));
        serveur.setExecutor(Executors.newFixedThreadPool(8));
        serveur.start();
        System.out.println("Service démarré sur le port " + port);
    }
}
