INSERT INTO agence (nom,ville,adresse,telephone) VALUES
  ('AutoLoc Tunis Centre','Tunis','12 Avenue Habib Bourguiba','+216 71 240 100'),
  ('AutoLoc Sousse','Sousse','5 Boulevard 14 Janvier','+216 73 225 300'),
  ('AutoLoc Sfax','Sfax','48 Route de Tunis','+216 74 410 200');
INSERT INTO employe (nom,prenom,role,id_agence) VALUES
  ('Ben Salah','Amine','MANAGER',1),
  ('Trabelsi','Ines','AGENT',1),
  ('Gharbi','Karim','MANAGER',2),
  ('Mejri','Salma','AGENT',3);
INSERT INTO equipement (libelle) VALUES
  ('GPS'),
  ('Child seat'),
  ('Air conditioning'),
  ('Roof rack');
INSERT INTO vehicule (immatriculation,marque,modele,categorie,tarif_journalier,statut,id_agence) VALUES
  ('214 TU 3021','Kia','Picanto','CITADINE',75,'DISPONIBLE',1),
  ('208 TU 7745','Peugeot','208','CITADINE',90,'LOUE',1),
  ('219 TU 1188','Volkswagen','Passat','BERLINE',160,'DISPONIBLE',1),
  ('221 TU 5509','Hyundai','Tucson','SUV',190,'LOUE',2),
  ('205 TU 9034','Dacia','Duster','SUV',130,'DISPONIBLE',2),
  ('198 TU 4412','Renault','Kangoo','UTILITAIRE',110,'MAINTENANCE',3),
  ('223 TU 0067','Toyota','Corolla','BERLINE',140,'DISPONIBLE',3);
INSERT INTO vehicule_equipement (id_vehicule,id_equipement) VALUES
  (1,3),
  (3,1),
  (3,3),
  (4,1),
  (4,4),
  (5,3),
  (7,1),
  (7,2);
INSERT INTO client (nom,prenom,email,telephone,num_permis,date_inscription) VALUES
  ('Aouadi','Sarra','sarra.aouadi@example.com','+216 20 111 222','TN-104233',DATEADD('DAY',-220,CURRENT_DATE)),
  ('Jaziri','Mehdi','mehdi.jaziri@example.com','+216 55 333 444','TN-118870',DATEADD('DAY',-140,CURRENT_DATE)),
  ('Khelifi','Nour','nour.khelifi@example.com','+216 98 555 666','TN-097551',DATEADD('DAY',-60,CURRENT_DATE)),
  ('Bouzid','Youssef','youssef.bouzid@example.com','+216 23 777 888','TN-131002',DATEADD('DAY',-12,CURRENT_DATE));
INSERT INTO reservation (date_debut,date_fin,statut,id_vehicule,id_client) VALUES
  (DATEADD('DAY',-2,CURRENT_DATE),DATEADD('DAY',3,CURRENT_DATE),'CONFIRMEE',2,1),
  (DATEADD('DAY',-1,CURRENT_DATE),DATEADD('DAY',1,CURRENT_DATE),'CONFIRMEE',4,2),
  (DATEADD('DAY',6,CURRENT_DATE),DATEADD('DAY',10,CURRENT_DATE),'EN_ATTENTE',3,3),
  (DATEADD('DAY',-30,CURRENT_DATE),DATEADD('DAY',-24,CURRENT_DATE),'TERMINEE',5,1),
  (DATEADD('DAY',12,CURRENT_DATE),DATEADD('DAY',14,CURRENT_DATE),'EN_ATTENTE',7,4);
INSERT INTO contrat (date_signature,montant_total,valide,id_reservation) VALUES
  (DATEADD('DAY',-3,CURRENT_DATE),450,TRUE,1),
  (DATEADD('DAY',-2,CURRENT_DATE),380,TRUE,2),
  (DATEADD('DAY',-32,CURRENT_DATE),780,TRUE,4);
INSERT INTO paiement (montant,date_paiement,mode_paiement,id_contrat) VALUES
  (450,DATEADD('DAY',-3,CURRENT_DATE),'CARTE',1),
  (200,DATEADD('DAY',-2,CURRENT_DATE),'ESPECES',2),
  (780,DATEADD('DAY',-32,CURRENT_DATE),'VIREMENT',3);
INSERT INTO maintenance (date_debut,date_fin,description,id_vehicule) VALUES
  (DATEADD('DAY',-1,CURRENT_DATE),DATEADD('DAY',2,CURRENT_DATE),'Brake pads and oil change',6),
  (DATEADD('DAY',-75,CURRENT_DATE),DATEADD('DAY',-74,CURRENT_DATE),'Annual inspection',1);
