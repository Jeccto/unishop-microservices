SET NAMES utf8mb4;
CREATE TABLE IF NOT EXISTS Produit (
  id INT PRIMARY KEY AUTO_INCREMENT,
  nom VARCHAR(120) NOT NULL,
  description TEXT,
  prix DECIMAL(10,2) NOT NULL,
  categorie VARCHAR(80) NOT NULL,
  stock INT NOT NULL DEFAULT 0,
  CONSTRAINT chk_produit_prix CHECK (prix >= 0),
  CONSTRAINT chk_produit_stock CHECK (stock >= 0)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS Reservation (reference VARCHAR(36) PRIMARY KEY, produit_id INT NOT NULL, quantite INT NOT NULL) ENGINE=InnoDB;
INSERT INTO Produit (nom, description, prix, categorie, stock)
SELECT 'Ordinateur portable', 'Ordinateur portable pour les études et le développement.', 1899.000, 'Informatique', 12
WHERE NOT EXISTS (SELECT 1 FROM Produit WHERE nom = 'Ordinateur portable');
INSERT INTO Produit (nom, description, prix, categorie, stock)
SELECT 'Souris sans fil', 'Souris sans fil avec récepteur USB.', 49.900, 'Accessoires', 40
WHERE NOT EXISTS (SELECT 1 FROM Produit WHERE nom = 'Souris sans fil');
INSERT INTO Produit (nom, description, prix, categorie, stock)
SELECT 'Clavier USB', 'Clavier USB AZERTY.', 69.000, 'Accessoires', 25
WHERE NOT EXISTS (SELECT 1 FROM Produit WHERE nom = 'Clavier USB');
INSERT INTO Produit (nom, description, prix, categorie, stock)
SELECT 'Casque audio', 'Casque audio filaire avec microphone.', 119.500, 'Audio', 18
WHERE NOT EXISTS (SELECT 1 FROM Produit WHERE nom = 'Casque audio');
