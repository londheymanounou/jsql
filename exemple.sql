CREATE TABLE Personne (
    id INT,
    age INT CHECK (age > 0),
    nom VARCHAR(50)
);

INSERT INTO Personne VALUES (1, 25, 'Bob, Jr'), (2, 30, 'Alice');

CREATE TABLE Produit (
    ref INT,
    libelle VARCHAR(100),
    prix DECIMAL(10,2)
);

INSERT INTO Produit (ref, libelle, prix) VALUES (10, 'Clavier', 29.90);
INSERT INTO Produit VALUES (11, 'Souris', 15.00);
