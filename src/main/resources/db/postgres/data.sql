INSERT INTO vets (first_name, last_name) SELECT 'James', 'Carter' WHERE NOT EXISTS (SELECT * FROM vets WHERE id=1);
INSERT INTO vets (first_name, last_name) SELECT 'Helen', 'Leary' WHERE NOT EXISTS (SELECT * FROM vets WHERE id=2);
INSERT INTO vets (first_name, last_name) SELECT 'Linda', 'Douglas' WHERE NOT EXISTS (SELECT * FROM vets WHERE id=3);
INSERT INTO vets (first_name, last_name) SELECT 'Rafael', 'Ortega' WHERE NOT EXISTS (SELECT * FROM vets WHERE id=4);
INSERT INTO vets (first_name, last_name) SELECT 'Henry', 'Stevens' WHERE NOT EXISTS (SELECT * FROM vets WHERE id=5);
INSERT INTO vets (first_name, last_name) SELECT 'Sharon', 'Jenkins' WHERE NOT EXISTS (SELECT * FROM vets WHERE id=6);

INSERT INTO specialties (name) SELECT 'radiology' WHERE NOT EXISTS (SELECT * FROM specialties WHERE name='radiology');
INSERT INTO specialties (name) SELECT 'surgery' WHERE NOT EXISTS (SELECT * FROM specialties WHERE name='surgery'); 
INSERT INTO specialties (name) SELECT 'dentistry' WHERE NOT EXISTS (SELECT * FROM specialties WHERE name='dentistry');

INSERT INTO vet_specialties VALUES (2, 1) ON CONFLICT (vet_id, specialty_id) DO NOTHING;
INSERT INTO vet_specialties VALUES (3, 2) ON CONFLICT (vet_id, specialty_id) DO NOTHING;
INSERT INTO vet_specialties VALUES (3, 3) ON CONFLICT (vet_id, specialty_id) DO NOTHING;
INSERT INTO vet_specialties VALUES (4, 2) ON CONFLICT (vet_id, specialty_id) DO NOTHING;
INSERT INTO vet_specialties VALUES (5, 1) ON CONFLICT (vet_id, specialty_id) DO NOTHING;

INSERT INTO types (name) SELECT 'cat' WHERE NOT EXISTS (SELECT * FROM types WHERE name='cat');
INSERT INTO types (name) SELECT 'dog' WHERE NOT EXISTS (SELECT * FROM types WHERE name='dog');
INSERT INTO types (name) SELECT 'lizard' WHERE NOT EXISTS (SELECT * FROM types WHERE name='lizard');
INSERT INTO types (name) SELECT 'snake' WHERE NOT EXISTS (SELECT * FROM types WHERE name='snake');
INSERT INTO types (name) SELECT 'bird' WHERE NOT EXISTS (SELECT * FROM types WHERE name='bird');
INSERT INTO types (name) SELECT 'hamster' WHERE NOT EXISTS (SELECT * FROM types WHERE name='hamster');

INSERT INTO owners (first_name, last_name, address, city, telephone) SELECT 'George', 'Franklin', '110 W. Liberty St.', 'Madison', '6085551023' WHERE NOT EXISTS (SELECT * FROM owners WHERE id=1);
INSERT INTO owners (first_name, last_name, address, city, telephone) SELECT 'Betty', 'Davis', '638 Cardinal Ave.', 'Sun Prairie', '6085551749' WHERE NOT EXISTS (SELECT * FROM owners WHERE id=2);
INSERT INTO owners (first_name, last_name, address, city, telephone) SELECT 'Eduardo', 'Rodriquez', '2693 Commerce St.', 'McFarland', '6085558763' WHERE NOT EXISTS (SELECT * FROM owners WHERE id=3);
INSERT INTO owners (first_name, last_name, address, city, telephone) SELECT 'Harold', 'Davis', '563 Friendly St.', 'Windsor', '6085553198' WHERE NOT EXISTS (SELECT * FROM owners WHERE id=4);
INSERT INTO owners (first_name, last_name, address, city, telephone) SELECT 'Peter', 'McTavish', '2387 S. Fair Way', 'Madison', '6085552765' WHERE NOT EXISTS (SELECT * FROM owners WHERE id=5);
INSERT INTO owners (first_name, last_name, address, city, telephone) SELECT 'Jean', 'Coleman', '105 N. Lake St.', 'Monona', '6085552654' WHERE NOT EXISTS (SELECT * FROM owners WHERE id=6);
INSERT INTO owners (first_name, last_name, address, city, telephone) SELECT 'Jeff', 'Black', '1450 Oak Blvd.', 'Monona', '6085555387' WHERE NOT EXISTS (SELECT * FROM owners WHERE id=7);
INSERT INTO owners (first_name, last_name, address, city, telephone) SELECT 'Maria', 'Escobito', '345 Maple St.', 'Madison', '6085557683' WHERE NOT EXISTS (SELECT * FROM owners WHERE id=8);
INSERT INTO owners (first_name, last_name, address, city, telephone) SELECT 'David', 'Schroeder', '2749 Blackhawk Trail', 'Madison', '6085559435' WHERE NOT EXISTS (SELECT * FROM owners WHERE id=9);
INSERT INTO owners (first_name, last_name, address, city, telephone) SELECT 'Carlos', 'Estaban', '2335 Independence La.', 'Waunakee', '6085555487' WHERE NOT EXISTS (SELECT * FROM owners WHERE id=10);

INSERT INTO pets (name, birth_date, type_id, owner_id) SELECT 'Leo', '2000-09-07', 1, 1 WHERE NOT EXISTS (SELECT * FROM pets WHERE id=1);
INSERT INTO pets (name, birth_date, type_id, owner_id) SELECT 'Basil', '2002-08-06', 6, 2 WHERE NOT EXISTS (SELECT * FROM pets WHERE id=2);
INSERT INTO pets (name, birth_date, type_id, owner_id) SELECT 'Rosy', '2001-04-17', 2, 3 WHERE NOT EXISTS (SELECT * FROM pets WHERE id=3);
INSERT INTO pets (name, birth_date, type_id, owner_id) SELECT 'Jewel', '2000-03-07', 2, 3 WHERE NOT EXISTS (SELECT * FROM pets WHERE id=4);
INSERT INTO pets (name, birth_date, type_id, owner_id) SELECT 'Iggy', '2000-11-30', 3, 4 WHERE NOT EXISTS (SELECT * FROM pets WHERE id=5);
INSERT INTO pets (name, birth_date, type_id, owner_id) SELECT 'George', '2000-01-20', 4, 5 WHERE NOT EXISTS (SELECT * FROM pets WHERE id=6);
INSERT INTO pets (name, birth_date, type_id, owner_id) SELECT 'Samantha', '1995-09-04', 1, 6 WHERE NOT EXISTS (SELECT * FROM pets WHERE id=7);
INSERT INTO pets (name, birth_date, type_id, owner_id) SELECT 'Max', '1995-09-04', 1, 6 WHERE NOT EXISTS (SELECT * FROM pets WHERE id=8);
INSERT INTO pets (name, birth_date, type_id, owner_id) SELECT 'Lucky', '1999-08-06', 5, 7 WHERE NOT EXISTS (SELECT * FROM pets WHERE id=9);
INSERT INTO pets (name, birth_date, type_id, owner_id) SELECT 'Mulligan', '1997-02-24', 2, 8 WHERE NOT EXISTS (SELECT * FROM pets WHERE id=10);
INSERT INTO pets (name, birth_date, type_id, owner_id) SELECT 'Freddy', '2000-03-09', 5, 9 WHERE NOT EXISTS (SELECT * FROM pets WHERE id=11);
INSERT INTO pets (name, birth_date, type_id, owner_id) SELECT 'Lucky', '2000-06-24', 2, 10 WHERE NOT EXISTS (SELECT * FROM pets WHERE id=12);
INSERT INTO pets (name, birth_date, type_id, owner_id) SELECT 'Sly', '2002-06-08', 1, 10 WHERE NOT EXISTS (SELECT * FROM pets WHERE id=13);

INSERT INTO visits (pet_id, visit_date, description) SELECT 7, '2010-03-04', 'rabies shot' WHERE NOT EXISTS (SELECT * FROM visits WHERE id=1);
INSERT INTO visits (pet_id, visit_date, description) SELECT 8, '2011-03-04', 'rabies shot' WHERE NOT EXISTS (SELECT * FROM visits WHERE id=2);
INSERT INTO visits (pet_id, visit_date, description) SELECT 8, '2009-06-04', 'neutered' WHERE NOT EXISTS (SELECT * FROM visits WHERE id=3);
INSERT INTO visits (pet_id, visit_date, description) SELECT 7, '2008-09-04', 'spayed' WHERE NOT EXISTS (SELECT * FROM visits WHERE id=4);

-- Vet appointments relative to the current week (Monday = start of week);
-- the unique (vet_id, visit_date, start_time) constraint makes re-runs idempotent
INSERT INTO visits (pet_id, visit_date, start_time, vet_id, description) VALUES
  (1, CAST(date_trunc('week', CURRENT_DATE) AS DATE) + 0, TIME '08:30', 1, 'annual check-up'),
  (3, CAST(date_trunc('week', CURRENT_DATE) AS DATE) + 0, TIME '09:00', 2, 'vaccination'),
  (5, CAST(date_trunc('week', CURRENT_DATE) AS DATE) + 0, TIME '10:30', 3, 'dental cleaning'),
  (10, CAST(date_trunc('week', CURRENT_DATE) AS DATE) + 0, TIME '14:00', 4, 'limping on front leg'),
  (12, CAST(date_trunc('week', CURRENT_DATE) AS DATE) + 0, TIME '15:30', 6, 'skin rash'),
  (2, CAST(date_trunc('week', CURRENT_DATE) AS DATE) + 1, TIME '08:00', 1, 'weight check'),
  (4, CAST(date_trunc('week', CURRENT_DATE) AS DATE) + 1, TIME '09:30', 5, 'x-ray follow-up'),
  (6, CAST(date_trunc('week', CURRENT_DATE) AS DATE) + 1, TIME '11:00', 3, 'surgery consultation'),
  (9, CAST(date_trunc('week', CURRENT_DATE) AS DATE) + 1, TIME '13:30', 2, 'feather plucking'),
  (13, CAST(date_trunc('week', CURRENT_DATE) AS DATE) + 1, TIME '16:00', 6, 'vaccination'),
  (11, CAST(date_trunc('week', CURRENT_DATE) AS DATE) + 2, TIME '08:00', 4, 'wing injury'),
  (12, CAST(date_trunc('week', CURRENT_DATE) AS DATE) + 2, TIME '09:00', 1, 'annual check-up'),
  (1, CAST(date_trunc('week', CURRENT_DATE) AS DATE) + 2, TIME '10:00', 2, 'ear infection'),
  (3, CAST(date_trunc('week', CURRENT_DATE) AS DATE) + 2, TIME '11:30', 5, 'radiology screening'),
  (10, CAST(date_trunc('week', CURRENT_DATE) AS DATE) + 2, TIME '14:30', 3, 'tooth extraction'),
  (5, CAST(date_trunc('week', CURRENT_DATE) AS DATE) + 2, TIME '16:30', 6, 'shedding problems'),
  (4, CAST(date_trunc('week', CURRENT_DATE) AS DATE) + 3, TIME '08:30', 6, 'deworming'),
  (13, CAST(date_trunc('week', CURRENT_DATE) AS DATE) + 3, TIME '10:00', 3, 'post-surgery check'),
  (6, CAST(date_trunc('week', CURRENT_DATE) AS DATE) + 3, TIME '11:00', 1, 'scale rot treatment'),
  (2, CAST(date_trunc('week', CURRENT_DATE) AS DATE) + 3, TIME '13:00', 4, 'nail trimming'),
  (9, CAST(date_trunc('week', CURRENT_DATE) AS DATE) + 3, TIME '15:00', 5, 'x-ray of wing'),
  (10, CAST(date_trunc('week', CURRENT_DATE) AS DATE) + 4, TIME '08:00', 2, 'allergy test'),
  (1, CAST(date_trunc('week', CURRENT_DATE) AS DATE) + 4, TIME '09:30', 4, 'stitches removal'),
  (11, CAST(date_trunc('week', CURRENT_DATE) AS DATE) + 4, TIME '10:30', 1, 'beak check'),
  (3, CAST(date_trunc('week', CURRENT_DATE) AS DATE) + 4, TIME '12:00', 6, 'microchipping'),
  (12, CAST(date_trunc('week', CURRENT_DATE) AS DATE) + 4, TIME '14:00', 5, 'ultrasound'),
  (4, CAST(date_trunc('week', CURRENT_DATE) AS DATE) + 4, TIME '16:00', 3, 'dental check'),
  (5, CAST(date_trunc('week', CURRENT_DATE) AS DATE) + 7, TIME '09:00', 1, 'follow-up check'),
  (2, CAST(date_trunc('week', CURRENT_DATE) AS DATE) + 7, TIME '10:00', 3, 'vaccination'),
  (13, CAST(date_trunc('week', CURRENT_DATE) AS DATE) + 8, TIME '11:00', 2, 'annual check-up'),
  (6, CAST(date_trunc('week', CURRENT_DATE) AS DATE) + 8, TIME '14:30', 5, 'radiology follow-up')
ON CONFLICT DO NOTHING;
