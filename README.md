# Compte rendu – Évaluation 4 : architecture microservices UniShop
Mohamed Yessine Mhiri – IIT Sfax

## 1. Analyse et décomposition
UniShop couvre le catalogue (liste, détail, stock) et la prise de commande (client, commande, ligne). Deux domaines en sont extraits :

| Service | Responsabilité | Données |
|---|---|---|
| produit-service | catalogue et stock | Produit, Reservation |
| commande-service | commandes | Client, Commande, LigneCommande |

Le client reste dans commande-service : UniShop n'a aucune fonction de gestion des clients, un service dédié ajouterait des appels réseau sans bénéfice.

## 2. Schéma
```mermaid
flowchart LR
  U[Client HTTP / orchestrateur] --> G[Gateway nginx :8090]
  G -->|/api/produits| P[produit-service]
  G -->|/api/commandes| C[commande-service]
  C -->|REST : réserver / annuler| P
  P --> DP[(MariaDB produit)]
  C --> DC[(MariaDB commande)]
```

## 3. Interfaces
| Méthode et chemin | Rôle | Codes prévus |
|---|---|---|
| GET /api/produits, /api/produits/{id} | catalogue | 200, 404 |
| POST /api/commandes | commander | 201, 400, 404, 409, 503 |
| GET /api/commandes/{id} | consulter | 200, 404 |
| POST /api/produits/{id}/reservations (interne) | réserver le stock | 201, 404, 409 |
| DELETE /api/reservations/{reference} (interne) | compensation | 200 |

## 4. Choix
- **Une base par service** : aucun accès croisé. La clé étrangère LigneCommande → Produit disparaît ; le prix unitaire est copié dans la ligne.
- **REST synchrone** : le client attend une réponse immédiate (stock suffisant ou non). Un broker serait disproportionné ici.
- **Saga simple** : l'ancienne transaction unique est remplacée par deux transactions locales, réservation puis enregistrement. En cas d'échec ou de délai dépassé (3 s), la réservation est annulée.
- **Java sans framework** (HttpServer du JDK, JDBC, Jackson) : services petits, dépendances limitées.
- **MariaDB** : compatible avec le SQL MySQL d'origine.
- **Gateway** : point d'entrée unique ; les routes de réservation ne sont pas exposées. Seul le port local 8090 est publié.

## 5. Déploiement et tests
`cp .env.example .env` (changer le mot de passe), `docker compose up --build -d`, puis `./test.sh`.

Testé sans Docker (deux services + MariaDB) : commande valide 201 et stock 12 → 11 ; quantité 999 : 409 ; produit inconnu : 404 ; quantité 0 : 400 ; échec d'écriture de la commande : 500 et stock inchangé (compensation) ; produit-service arrêté : 503, consultation des commandes toujours disponible.

Captures à ajouter : `docker compose ps`, sortie de `./test.sh`, arrêt de produit-service (`docker compose stop produit-service`).

## 6. Limites
Si l'annulation échoue, ou si une réservation retardée arrive après son annulation, du stock reste bloqué. Évolutions : expiration des réservations, authentification entre services. Les pages JSP ne sont pas reprises : cette version expose uniquement l'API.

## 7. Difficultés et solutions
- Transaction répartie sur deux bases : réservation et compensation.
- (À compléter avec les difficultés rencontrées au déploiement.)

## 8. Dépôt GitHub
(à compléter)
