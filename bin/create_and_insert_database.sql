-- ========================================
-- SCRIPT COMPLET : CRÉATION DES TABLES + INSERTION DES DONNÉES
-- Base de données: DBECommerce
-- ========================================

-- Supprimer les tables existantes (dans l'ordre inverse des dépendances)
DROP TABLE IF EXISTS ligne_commande CASCADE;
DROP TABLE IF EXISTS commande CASCADE;
DROP TABLE IF EXISTS ligne_panier CASCADE;
DROP TABLE IF EXISTS panier CASCADE;
DROP TABLE IF EXISTS favoris CASCADE;
DROP TABLE IF EXISTS produit CASCADE;
DROP TABLE IF EXISTS categorie CASCADE;
DROP TABLE IF EXISTS code_promo CASCADE;
DROP TABLE IF EXISTS users CASCADE;

-- ========================================
-- CRÉATION DES TABLES
-- ========================================

-- Table users
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    nom VARCHAR(255),
    prenom VARCHAR(255),
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255),
    num_tel VARCHAR(50),
    date_naissance DATE,
    role VARCHAR(50)
);

-- Table categorie
CREATE TABLE categorie (
    id_cat BIGSERIAL PRIMARY KEY,
    nom_cat VARCHAR(255) UNIQUE NOT NULL
);

-- Table produit
CREATE TABLE produit (
    id_produit BIGSERIAL PRIMARY KEY,
    libelle VARCHAR(255),
    prix_unitaires DOUBLE PRECISION,
    image VARCHAR(500),
    description_courte VARCHAR(500),
    description_longue TEXT,
    marque VARCHAR(255),
    type_peau VARCHAR(100),
    pays_origine VARCHAR(100),
    hypoallergenique BOOLEAN,
    note DOUBLE PRECISION,
    ingredients TEXT,
    id_cat BIGINT,
    FOREIGN KEY (id_cat) REFERENCES categorie(id_cat)
);

-- Table code_promo
CREATE TABLE code_promo (
    code VARCHAR(50) PRIMARY KEY,
    pourcentage DOUBLE PRECISION,
    montant_fixe DOUBLE PRECISION,
    actif BOOLEAN
);

-- Table panier
CREATE TABLE panier (
    id_panier BIGSERIAL PRIMARY KEY,
    user_id BIGINT,
    total DOUBLE PRECISION,
    remise DOUBLE PRECISION,
    total_final DOUBLE PRECISION,
    code_promo_code VARCHAR(50),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (code_promo_code) REFERENCES code_promo(code)
);

-- Table ligne_panier
CREATE TABLE ligne_panier (
    id BIGSERIAL PRIMARY KEY,
    panier_id_panier BIGINT,
    produit_id_produit BIGINT,
    quantite INTEGER,
    sous_total DOUBLE PRECISION,
    FOREIGN KEY (panier_id_panier) REFERENCES panier(id_panier) ON DELETE CASCADE,
    FOREIGN KEY (produit_id_produit) REFERENCES produit(id_produit)
);

-- Table favoris
CREATE TABLE favoris (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    produit_id BIGINT NOT NULL,
    date_ajout TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (produit_id) REFERENCES produit(id_produit),
    UNIQUE (user_id, produit_id)
);

-- Table commande
CREATE TABLE commande (
    id_commande BIGSERIAL PRIMARY KEY,
    user_id BIGINT,
    total DOUBLE PRECISION,
    remise DOUBLE PRECISION,
    total_final DOUBLE PRECISION,
    date_cmd TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Table ligne_commande
CREATE TABLE ligne_commande (
    id BIGSERIAL PRIMARY KEY,
    commande_id_commande BIGINT,
    produit_id_produit BIGINT,
    quantite INTEGER,
    sous_total DOUBLE PRECISION,
    FOREIGN KEY (commande_id_commande) REFERENCES commande(id_commande),
    FOREIGN KEY (produit_id_produit) REFERENCES produit(id_produit)
);

-- ========================================
-- INSERTION DES DONNÉES
-- ========================================

-- Insertion des catégories
INSERT INTO categorie (nom_cat) VALUES 
('Soins du visage'),
('Maquillage'),
('Soins du corps'),
('Parfums'),
('Soins des cheveux');

-- Insertion des produits
-- Catégorie: Soins du visage (id_cat = 1)
INSERT INTO produit (libelle, prix_unitaires, image, description_courte, description_longue, marque, type_peau, pays_origine, hypoallergenique, note, ingredients, id_cat) VALUES
('Crème Hydratante Quotidienne', 29.99, 'https://images.unsplash.com/photo-1556228578-8c89e6adf883?w=400', 
 'Hydratation intense 24h', 
 'Crème hydratante enrichie en acide hyaluronique et vitamine E pour une peau douce et éclatante toute la journée. Texture légère et non grasse.',
 'La Roche-Posay', 'Tous types', 'France', true, 4.5, 
 'Aqua, Glycerin, Hyaluronic Acid, Vitamin E, Shea Butter', 1),

('Sérum Anti-Âge Vitamine C', 45.50, 'https://images.unsplash.com/photo-1620916566398-39f1143ab7be?w=400',
 'Éclat et fermeté', 
 'Sérum concentré en vitamine C pure à 15% pour réduire les rides et illuminer le teint. Résultats visibles en 4 semaines.',
 'Vichy', 'Mature', 'France', true, 4.7,
 'Ascorbic Acid 15%, Ferulic Acid, Vitamin E, Hyaluronic Acid', 1),

('Nettoyant Doux Visage', 18.90, 'https://images.unsplash.com/photo-1556228720-195a672e8a03?w=400',
 'Nettoie sans dessécher',
 'Gel nettoyant doux qui élimine les impuretés et le maquillage tout en respectant l''équilibre naturel de la peau.',
 'CeraVe', 'Sensible', 'USA', true, 4.6,
 'Aqua, Glycerin, Ceramides, Niacinamide, Hyaluronic Acid', 1),

('Masque Purifiant Argile', 22.00, 'https://images.unsplash.com/photo-1608248543803-ba4f8c70ae0b?w=400',
 'Purifie et matifie',
 'Masque à l''argile verte qui absorbe l''excès de sébum et resserre les pores. Idéal pour les peaux mixtes à grasses.',
 'L''Oréal Paris', 'Mixte', 'France', false, 4.3,
 'Kaolin, Green Clay, Zinc Oxide, Salicylic Acid', 1),

('Contour des Yeux Anti-Cernes', 35.00, 'https://images.unsplash.com/photo-1571875257727-256c39da42af?w=400',
 'Réduit cernes et poches',
 'Soin contour des yeux enrichi en caféine et peptides pour réduire les cernes et décongestionner les poches.',
 'Garnier', 'Tous types', 'France', true, 4.4,
 'Caffeine, Peptides, Vitamin K, Hyaluronic Acid', 1);

-- Catégorie: Maquillage (id_cat = 2)
INSERT INTO produit (libelle, prix_unitaires, image, description_courte, description_longue, marque, type_peau, pays_origine, hypoallergenique, note, ingredients, id_cat) VALUES
('Fond de Teint Longue Tenue', 32.50, 'https://images.unsplash.com/photo-1522335789203-aabd1fc54bc9?w=400',
 'Couvrance parfaite 24h',
 'Fond de teint haute couvrance avec fini mat naturel. Résiste à l''eau et à la transpiration. Disponible en 20 teintes.',
 'Maybelline', 'Tous types', 'USA', false, 4.5,
 'Cyclopentasiloxane, Titanium Dioxide, Iron Oxides, Dimethicone', 2),

('Mascara Volume Intense', 24.90, 'https://images.unsplash.com/photo-1631214524020-7e18db9a8f92?w=400',
 'Volume XXL sans paquets',
 'Mascara à la brosse volumatrice pour des cils épais et allongés. Formule enrichie en kératine.',
 'L''Oréal Paris', 'Tous types', 'France', false, 4.6,
 'Aqua, Cera Alba, Glycerin, Keratin, Panthenol', 2),

('Palette Fards à Paupières Nude', 38.00, 'https://images.unsplash.com/photo-1583241800698-c318e9c6f6f1?w=400',
 '12 teintes nude essentielles',
 'Palette de 12 fards à paupières aux tons nude et rosés. Textures mates et satinées hautement pigmentées.',
 'Urban Decay', 'Tous types', 'USA', false, 4.8,
 'Talc, Mica, Silica, Vitamin E, Jojoba Oil', 2),

('Rouge à Lèvres Mat Longue Durée', 19.99, 'https://images.unsplash.com/photo-1586495777744-4413f21062fa?w=400',
 'Couleur intense sans transfert',
 'Rouge à lèvres mat ultra-pigmenté qui tient jusqu''à 16h. Formule enrichie en huiles nourrissantes.',
 'MAC', 'Tous types', 'Canada', false, 4.7,
 'Dimethicone, Vitamin E, Jojoba Oil, Shea Butter, Pigments', 2);

-- Catégorie: Soins du corps (id_cat = 3)
INSERT INTO produit (libelle, prix_unitaires, image, description_courte, description_longue, marque, type_peau, pays_origine, hypoallergenique, note, ingredients, id_cat) VALUES
('Lait Corps Hydratant', 16.50, 'https://images.unsplash.com/photo-1556228578-0d85b1a4d571?w=400',
 'Hydratation 48h',
 'Lait corporel à absorption rapide qui hydrate intensément pendant 48h. Parfum délicat et frais.',
 'Nivea', 'Tous types', 'Allemagne', true, 4.4,
 'Aqua, Glycerin, Shea Butter, Vitamin E, Almond Oil', 3),

('Gommage Corps Sucre & Coco', 21.00, 'https://images.unsplash.com/photo-1608571423902-eed4a5ad8108?w=400',
 'Exfoliation douce et gourmande',
 'Gommage exfoliant au sucre et huile de coco pour une peau douce et parfumée. Texture fondante.',
 'The Body Shop', 'Tous types', 'UK', false, 4.5,
 'Sucrose, Coconut Oil, Vitamin E, Vanilla Extract', 3),

('Huile Sèche Multi-Usages', 28.00, 'https://images.unsplash.com/photo-1608571423902-eed4a5ad8108?w=400',
 'Nourrit corps, visage et cheveux',
 'Huile sèche précieuse aux 7 huiles végétales. Pénètre rapidement sans laisser de film gras.',
 'Nuxe', 'Sec', 'France', false, 4.7,
 'Argan Oil, Jojoba Oil, Macadamia Oil, Vitamin E, Camellia Oil', 3);

-- Catégorie: Parfums (id_cat = 4)
INSERT INTO produit (libelle, prix_unitaires, image, description_courte, description_longue, marque, type_peau, pays_origine, hypoallergenique, note, ingredients, id_cat) VALUES
('Eau de Parfum Florale 50ml', 65.00, 'https://images.unsplash.com/photo-1541643600914-78b084683601?w=400',
 'Notes florales et fruitées',
 'Parfum féminin aux notes de tête de bergamote, cœur de rose et fond de musc blanc. Tenue longue durée.',
 'Lancôme', 'Tous types', 'France', false, 4.6,
 'Alcohol Denat, Parfum, Bergamot, Rose, White Musk', 4),

('Eau de Toilette Homme Sport', 55.00, 'https://images.unsplash.com/photo-1594035910387-fea47794261f?w=400',
 'Fraîcheur et dynamisme',
 'Parfum masculin aux notes fraîches et boisées. Idéal pour le quotidien et le sport.',
 'Dior', 'Tous types', 'France', false, 4.7,
 'Alcohol Denat, Parfum, Citrus, Cedar Wood, Vetiver', 4);

-- Catégorie: Soins des cheveux (id_cat = 5)
INSERT INTO produit (libelle, prix_unitaires, image, description_courte, description_longue, marque, type_peau, pays_origine, hypoallergenique, note, ingredients, id_cat) VALUES
('Shampoing Réparateur Kératine', 14.90, 'https://images.unsplash.com/photo-1535585209827-a15fcdbc4c2d?w=400',
 'Répare les cheveux abîmés',
 'Shampoing enrichi en kératine et huile d''argan pour réparer les cheveux secs et abîmés.',
 'Schwarzkopf', 'Tous types', 'Allemagne', true, 4.5,
 'Aqua, Keratin, Argan Oil, Panthenol, Glycerin', 5),

('Masque Capillaire Nutrition Intense', 19.50, 'https://images.unsplash.com/photo-1608248597279-f99d160bfcbc?w=400',
 'Nutrition profonde',
 'Masque nourrissant intense pour cheveux très secs. Résultats visibles dès la première application.',
 'Kérastase', 'Sec', 'France', false, 4.8,
 'Aqua, Shea Butter, Coconut Oil, Keratin, Vitamin E', 5),

('Huile Capillaire Brillance', 26.00, 'https://images.unsplash.com/photo-1571875257727-256c39da42af?w=400',
 'Brillance et douceur',
 'Huile légère qui apporte brillance et douceur sans alourdir. Protège de la chaleur.',
 'Moroccanoil', 'Tous types', 'Israël', false, 4.7,
 'Argan Oil, Linseed Oil, Vitamin E, Silicones', 5),

('Spray Coiffant Fixation Forte', 12.90, 'https://images.unsplash.com/photo-1527799820374-dcf8d9d4a388?w=400',
 'Tenue 24h sans effet carton',
 'Laque fixation forte qui maintient la coiffure toute la journée. Séchage rapide.',
 'Elnett', 'Tous types', 'France', false, 4.4,
 'Alcohol Denat, Dimethyl Ether, Acrylates Copolymer, Parfum', 5);

-- ========================================
-- VÉRIFICATION
-- ========================================
-- Afficher le nombre de catégories et produits insérés
SELECT 'Catégories insérées:' AS info, COUNT(*) AS total FROM categorie
UNION ALL
SELECT 'Produits insérés:' AS info, COUNT(*) AS total FROM produit;

-- Afficher tous les produits avec leurs catégories
SELECT p.id_produit, p.libelle, p.prix_unitaires, p.marque, c.nom_cat 
FROM produit p 
JOIN categorie c ON p.id_cat = c.id_cat
ORDER BY c.nom_cat, p.libelle;
