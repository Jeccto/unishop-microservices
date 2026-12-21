SET NAMES utf8mb4;
CREATE TABLE IF NOT EXISTS Client (
  id INT PRIMARY KEY AUTO_INCREMENT,
  nom VARCHAR(120) NOT NULL,
  email VARCHAR(180) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS Commande (
  id INT PRIMARY KEY AUTO_INCREMENT,
  client_id INT NOT NULL,
  date_commande TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  statut VARCHAR(30) NOT NULL DEFAULT 'EN_ATTENTE',
  montant_total DECIMAL(10,2) NOT NULL DEFAULT 0,
  CONSTRAINT fk_commande_client FOREIGN KEY (client_id) REFERENCES Client(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS LigneCommande (
  commande_id INT NOT NULL,
  produit_id INT NOT NULL,
  quantite INT NOT NULL,
  prix_unitaire DECIMAL(10,2) NOT NULL,
  PRIMARY KEY (commande_id, produit_id),
  CONSTRAINT fk_ligne_commande FOREIGN KEY (commande_id) REFERENCES Commande(id),
  CONSTRAINT chk_ligne_quantite CHECK (quantite > 0)
) ENGINE=InnoDB;

