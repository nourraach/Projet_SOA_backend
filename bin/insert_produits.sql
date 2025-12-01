-- Script SQL pour insérer des catégories et produits cosmétiques
-- Base de données: DBprojet

-- Insertion des catégories
INSERT INTO categorie (nom_cat) VALUES 
('Soins du visage'),
('Maquillage'),
('Soins du corps'),
('Parfums'),
('Soins des cheveux')
ON CONFLICT (nom_cat) DO NOTHING;

-- Insertion des produits

-- Catégorie: Soins du visage (idCat = 1)
INSERT INTO produit (libelle, prix_unitaires, image, descriptioncourte, descriptionlongue, marque, typepeau, paysorigine, hypoallergenique, note, ingredients, idcat) VALUES
('Crème Hydratante Quotidienne', 29.99, 'https://images.unsplash.com/photo-1556228578-0d85b1a4d571?w=400', 'Hydratation intense 24h', 'Crème hydratante enrichie en acide hyaluronique et vitamine E pour une peau douce et éclatante toute la journée.', 'La Roche-Posay', 'Tous types', 'France', true, 4.5, 'Aqua, Glycerin, Hyaluronic Acid, Vitamin E', 1),
('Sérum Anti-Âge', 49.99, 'https://images.unsplash.com/photo-1620916566398-39f1143ab7be?w=400', 'Réduit les rides visibles', 'Sérum concentré au rétinol et peptides pour réduire les signes de l''âge et raffermir la peau.', 'Vichy', 'Mature', 'France', true, 4.7, 'Retinol, Peptides, Niacinamide, Aqua', 1),
('Nettoyant Doux Visage', 15.99, 'https://images.unsplash.com/photo-1556228720-195a672e8a03?w=400', 'Nettoie sans dessécher', 'Gel nettoyant doux qui élimine les impuretés tout en respectant l''équilibre naturel de la peau.', 'CeraVe', 'Sensible', 'USA', true, 4.6, 'Ceramides, Glycerin, Aqua', 1),
('Masque Purifiant Argile', 19.99, 'https://images.unsplash.com/photo-1608248543803-ba4f8c70ae0b?w=400', 'Purifie et matifie', 'Masque à l''argile verte qui absorbe l''excès de sébum et resserre les pores.', 'L''Oréal Paris', 'Mixte à grasse', 'France', false, 4.3, 'Kaolin, Bentonite, Aloe Vera', 1),
('Contour des Yeux Anti-Cernes', 34.99, 'https://images.unsplash.com/photo-1571875257727-256c39da42af?w=400', 'Illumine le regard', 'Soin contour des yeux qui réduit les cernes et les poches pour un regard reposé.', 'Clinique', 'Tous types', 'USA', true, 4.4, 'Caffeine, Vitamin K, Hyaluronic Acid', 1);

-- Catégorie: Maquillage (idCat = 2)
INSERT INTO produit (libelle, prix_unitaires, image, descriptioncourte, descriptionlongue, marque, typepeau, paysorigine, hypoallergenique, note, ingredients, idcat) VALUES
('Fond de Teint Longue Tenue', 39.99, 'https://images.unsplash.com/photo-1522335789203-aabd1fc54bc9?w=400', 'Couvrance parfaite 16h', 'Fond de teint haute couvrance qui unifie le teint et tient toute la journée sans effet masque.', 'MAC', 'Tous types', 'Canada', false, 4.8, 'Dimethicone, Titanium Dioxide, Iron Oxides', 2),
('Mascara Volume Intense', 24.99, 'https://images.unsplash.com/photo-1631214524020-7e18db9a8f92?w=400', 'Cils XXL', 'Mascara qui donne du volume et de la longueur aux cils sans paquets.', 'Maybelline', 'Tous types', 'USA', false, 4.5, 'Cera Alba, Carbon Black, Panthenol', 2),
('Rouge à Lèvres Mat', 22.99, 'https://images.unsplash.com/photo-1586495777744-4413f21062fa?w=400', 'Couleur intense mat', 'Rouge à lèvres mat longue tenue avec formule hydratante enrichie en huiles végétales.', 'NYX', 'Tous types', 'USA', false, 4.6, 'Ricinus Oil, Vitamin E, Pigments', 2),
('Palette Fards à Paupières', 44.99, 'https://images.unsplash.com/photo-1512496015851-a90fb38ba796?w=400', '12 teintes modulables', 'Palette de 12 fards à paupières mats et nacrés pour créer des looks variés.', 'Urban Decay', 'Tous types', 'USA', false, 4.7, 'Mica, Talc, Silica, Vitamin E', 2),
('Blush Poudre Naturel', 18.99, 'https://images.unsplash.com/photo-1596704017254-9b121068ec31?w=400', 'Effet bonne mine', 'Blush poudre qui apporte une touche de couleur naturelle aux joues.', 'NARS', 'Tous types', 'France', false, 4.4, 'Mica, Iron Oxides, Silica', 2);

-- Catégorie: Soins du corps (idCat = 3)
INSERT INTO produit (libelle, prix_unitaires, image, descriptioncourte, descriptionlongue, marque, typepeau, paysorigine, hypoallergenique, note, ingredients, idcat) VALUES
('Lait Corps Nourrissant', 16.99, 'https://images.unsplash.com/photo-1556228578-8c89e6adf883?w=400', 'Nourrit intensément', 'Lait corporel enrichi en beurre de karité qui nourrit et adoucit la peau.', 'Nivea', 'Sèche', 'Allemagne', true, 4.5, 'Shea Butter, Glycerin, Aqua', 3),
('Gommage Corps Exfoliant', 21.99, 'https://images.unsplash.com/photo-1608571423902-eed4a5ad8108?w=400', 'Peau douce et lisse', 'Gommage aux grains naturels qui élimine les cellules mortes et lisse la peau.', 'The Body Shop', 'Tous types', 'UK', false, 4.3, 'Sugar, Coconut Oil, Vitamin E', 3),
('Huile Sèche Multi-Usage', 27.99, 'https://images.unsplash.com/photo-1608571423902-eed4a5ad8108?w=400', 'Nourrit sans graisser', 'Huile sèche qui nourrit la peau et les cheveux sans laisser de film gras.', 'Nuxe', 'Tous types', 'France', false, 4.6, 'Macadamia Oil, Argan Oil, Vitamin E', 3),
('Crème Mains Réparatrice', 9.99, 'https://images.unsplash.com/photo-1585652757173-57de5e9fab42?w=400', 'Répare et protège', 'Crème mains qui répare les mains sèches et abîmées et protège contre les agressions.', 'Neutrogena', 'Sèche', 'USA', true, 4.4, 'Glycerin, Panthenol, Allantoin', 3);

-- Catégorie: Parfums (idCat = 4)
INSERT INTO produit (libelle, prix_unitaires, image, descriptioncourte, descriptionlongue, marque, typepeau, paysorigine, hypoallergenique, note, ingredients, idcat) VALUES
('Eau de Parfum Florale', 79.99, 'https://images.unsplash.com/photo-1541643600914-78b084683601?w=400', 'Notes florales élégantes', 'Parfum féminin aux notes de rose, jasmin et musc blanc pour une fragrance délicate.', 'Chanel', 'Tous types', 'France', false, 4.9, 'Alcohol, Parfum, Aqua', 4),
('Eau de Toilette Fraîche', 59.99, 'https://images.unsplash.com/photo-1592945403244-b3fbafd7f539?w=400', 'Fraîcheur agrumes', 'Eau de toilette légère aux notes d''agrumes et de menthe pour une sensation de fraîcheur.', 'Dior', 'Tous types', 'France', false, 4.7, 'Alcohol, Parfum, Limonene', 4),
('Parfum Boisé Masculin', 89.99, 'https://images.unsplash.com/photo-1595425970377-c9703cf48b6d?w=400', 'Notes boisées intenses', 'Parfum masculin aux notes de cèdre, vétiver et ambre pour un sillage puissant.', 'Yves Saint Laurent', 'Tous types', 'France', false, 4.8, 'Alcohol, Parfum, Coumarin', 4);

-- Catégorie: Soins des cheveux (idCat = 5)
INSERT INTO produit (libelle, prix_unitaires, image, descriptioncourte, descriptionlongue, marque, typepeau, paysorigine, hypoallergenique, note, ingredients, idcat) VALUES
('Shampooing Réparateur', 14.99, 'https://images.unsplash.com/photo-1535585209827-a15fcdbc4c2d?w=400', 'Répare les cheveux abîmés', 'Shampooing enrichi en kératine qui répare et renforce les cheveux fragilisés.', 'Kérastase', 'Cheveux abîmés', 'France', false, 4.6, 'Keratin, Aqua, Glycerin', 5),
('Après-Shampooing Démêlant', 12.99, 'https://images.unsplash.com/photo-1608248597279-f99d160bfcbc?w=400', 'Démêle et adoucit', 'Après-shampooing qui facilite le démêlage et laisse les cheveux doux et brillants.', 'Garnier', 'Tous types', 'France', false, 4.4, 'Cetearyl Alcohol, Glycerin, Panthenol', 5),
('Masque Capillaire Nutrition', 19.99, 'https://images.unsplash.com/photo-1571875257727-256c39da42af?w=400', 'Nutrition intense', 'Masque nourrissant qui répare en profondeur les cheveux secs et abîmés.', 'L''Oréal Professionnel', 'Cheveux secs', 'France', false, 4.7, 'Shea Butter, Argan Oil, Keratin', 5),
('Huile Capillaire Brillance', 24.99, 'https://images.unsplash.com/photo-1608571423902-eed4a5ad8108?w=400', 'Brillance et douceur', 'Huile légère qui apporte brillance et douceur sans alourdir les cheveux.', 'Moroccanoil', 'Tous types', 'Israël', false, 4.8, 'Argan Oil, Linseed Oil, Vitamin E', 5),
('Spray Protecteur Chaleur', 17.99, 'https://images.unsplash.com/photo-1608571423902-eed4a5ad8108?w=400', 'Protège du brushing', 'Spray thermoprotecteur qui protège les cheveux de la chaleur des appareils coiffants.', 'Tresemmé', 'Tous types', 'USA', false, 4.3, 'Dimethicone, Panthenol, Aqua', 5);
