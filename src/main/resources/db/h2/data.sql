INSERT INTO vets VALUES (default, 'James', 'Carter');
INSERT INTO vets VALUES (default, 'Helen', 'Leary');
INSERT INTO vets VALUES (default, 'Linda', 'Douglas');
INSERT INTO vets VALUES (default, 'Rafael', 'Ortega');
INSERT INTO vets VALUES (default, 'Henry', 'Stevens');
INSERT INTO vets VALUES (default, 'Sharon', 'Jenkins');

INSERT INTO specialties VALUES (default, 'radiology');
INSERT INTO specialties VALUES (default, 'surgery');
INSERT INTO specialties VALUES (default, 'dentistry');

INSERT INTO vet_specialties VALUES (2, 1);
INSERT INTO vet_specialties VALUES (3, 2);
INSERT INTO vet_specialties VALUES (3, 3);
INSERT INTO vet_specialties VALUES (4, 2);
INSERT INTO vet_specialties VALUES (5, 1);

INSERT INTO types VALUES (default, 'cat');
INSERT INTO types VALUES (default, 'dog');
INSERT INTO types VALUES (default, 'lizard');
INSERT INTO types VALUES (default, 'snake');
INSERT INTO types VALUES (default, 'bird');
INSERT INTO types VALUES (default, 'hamster');

INSERT INTO owners VALUES (default, 'George', 'Franklin', '110 W. Liberty St.', 'Madison', '6085551023');
INSERT INTO owners VALUES (default, 'Betty', 'Davis', '638 Cardinal Ave.', 'Sun Prairie', '6085551749');
INSERT INTO owners VALUES (default, 'Eduardo', 'Rodriquez', '2693 Commerce St.', 'McFarland', '6085558763');
INSERT INTO owners VALUES (default, 'Harold', 'Davis', '563 Friendly St.', 'Windsor', '6085553198');
INSERT INTO owners VALUES (default, 'Peter', 'McTavish', '2387 S. Fair Way', 'Madison', '6085552765');
INSERT INTO owners VALUES (default, 'Jean', 'Coleman', '105 N. Lake St.', 'Monona', '6085552654');
INSERT INTO owners VALUES (default, 'Jeff', 'Black', '1450 Oak Blvd.', 'Monona', '6085555387');
INSERT INTO owners VALUES (default, 'Maria', 'Escobito', '345 Maple St.', 'Madison', '6085557683');
INSERT INTO owners VALUES (default, 'David', 'Schroeder', '2749 Blackhawk Trail', 'Madison', '6085559435');
INSERT INTO owners VALUES (default, 'Carlos', 'Estaban', '2335 Independence La.', 'Waunakee', '6085555487');

INSERT INTO pets VALUES (default, 'Leo', '2010-09-07', 1, 1);
INSERT INTO pets VALUES (default, 'Basil', '2012-08-06', 6, 2);
INSERT INTO pets VALUES (default, 'Rosy', '2011-04-17', 2, 3);
INSERT INTO pets VALUES (default, 'Jewel', '2010-03-07', 2, 3);
INSERT INTO pets VALUES (default, 'Iggy', '2010-11-30', 3, 4);
INSERT INTO pets VALUES (default, 'George', '2010-01-20', 4, 5);
INSERT INTO pets VALUES (default, 'Samantha', '2012-09-04', 1, 6);
INSERT INTO pets VALUES (default, 'Max', '2012-09-04', 1, 6);
INSERT INTO pets VALUES (default, 'Lucky', '2011-08-06', 5, 7);
INSERT INTO pets VALUES (default, 'Mulligan', '2007-02-24', 2, 8);
INSERT INTO pets VALUES (default, 'Freddy', '2010-03-09', 5, 9);
INSERT INTO pets VALUES (default, 'Lucky', '2010-06-24', 2, 10);
INSERT INTO pets VALUES (default, 'Sly', '2012-06-08', 1, 10);

INSERT INTO visits (pet_id, visit_date, description) VALUES (7, '2013-01-01', 'rabies shot');
INSERT INTO visits (pet_id, visit_date, description) VALUES (8, '2013-01-02', 'rabies shot');
INSERT INTO visits (pet_id, visit_date, description) VALUES (8, '2013-01-03', 'neutered');
INSERT INTO visits (pet_id, visit_date, description) VALUES (7, '2013-01-04', 'spayed');

-- Vet appointments relative to the current week (Monday = start of week)
INSERT INTO visits (pet_id, visit_date, start_time, vet_id, description) VALUES
  (1, DATEADD('DAY', 0 + 1 - ISO_DAY_OF_WEEK(CURRENT_DATE), CURRENT_DATE), '08:30', 1, 'annual check-up'),
  (3, DATEADD('DAY', 0 + 1 - ISO_DAY_OF_WEEK(CURRENT_DATE), CURRENT_DATE), '09:00', 2, 'vaccination'),
  (5, DATEADD('DAY', 0 + 1 - ISO_DAY_OF_WEEK(CURRENT_DATE), CURRENT_DATE), '10:30', 3, 'dental cleaning'),
  (10, DATEADD('DAY', 0 + 1 - ISO_DAY_OF_WEEK(CURRENT_DATE), CURRENT_DATE), '14:00', 4, 'limping on front leg'),
  (12, DATEADD('DAY', 0 + 1 - ISO_DAY_OF_WEEK(CURRENT_DATE), CURRENT_DATE), '15:30', 6, 'skin rash'),
  (2, DATEADD('DAY', 1 + 1 - ISO_DAY_OF_WEEK(CURRENT_DATE), CURRENT_DATE), '08:00', 1, 'weight check'),
  (4, DATEADD('DAY', 1 + 1 - ISO_DAY_OF_WEEK(CURRENT_DATE), CURRENT_DATE), '09:30', 5, 'x-ray follow-up'),
  (6, DATEADD('DAY', 1 + 1 - ISO_DAY_OF_WEEK(CURRENT_DATE), CURRENT_DATE), '11:00', 3, 'surgery consultation'),
  (9, DATEADD('DAY', 1 + 1 - ISO_DAY_OF_WEEK(CURRENT_DATE), CURRENT_DATE), '13:30', 2, 'feather plucking'),
  (13, DATEADD('DAY', 1 + 1 - ISO_DAY_OF_WEEK(CURRENT_DATE), CURRENT_DATE), '16:00', 6, 'vaccination'),
  (11, DATEADD('DAY', 2 + 1 - ISO_DAY_OF_WEEK(CURRENT_DATE), CURRENT_DATE), '08:00', 4, 'wing injury'),
  (12, DATEADD('DAY', 2 + 1 - ISO_DAY_OF_WEEK(CURRENT_DATE), CURRENT_DATE), '09:00', 1, 'annual check-up'),
  (1, DATEADD('DAY', 2 + 1 - ISO_DAY_OF_WEEK(CURRENT_DATE), CURRENT_DATE), '10:00', 2, 'ear infection'),
  (3, DATEADD('DAY', 2 + 1 - ISO_DAY_OF_WEEK(CURRENT_DATE), CURRENT_DATE), '11:30', 5, 'radiology screening'),
  (10, DATEADD('DAY', 2 + 1 - ISO_DAY_OF_WEEK(CURRENT_DATE), CURRENT_DATE), '14:30', 3, 'tooth extraction'),
  (5, DATEADD('DAY', 2 + 1 - ISO_DAY_OF_WEEK(CURRENT_DATE), CURRENT_DATE), '16:30', 6, 'shedding problems'),
  (4, DATEADD('DAY', 3 + 1 - ISO_DAY_OF_WEEK(CURRENT_DATE), CURRENT_DATE), '08:30', 6, 'deworming'),
  (13, DATEADD('DAY', 3 + 1 - ISO_DAY_OF_WEEK(CURRENT_DATE), CURRENT_DATE), '10:00', 3, 'post-surgery check'),
  (6, DATEADD('DAY', 3 + 1 - ISO_DAY_OF_WEEK(CURRENT_DATE), CURRENT_DATE), '11:00', 1, 'scale rot treatment'),
  (2, DATEADD('DAY', 3 + 1 - ISO_DAY_OF_WEEK(CURRENT_DATE), CURRENT_DATE), '13:00', 4, 'nail trimming'),
  (9, DATEADD('DAY', 3 + 1 - ISO_DAY_OF_WEEK(CURRENT_DATE), CURRENT_DATE), '15:00', 5, 'x-ray of wing'),
  (10, DATEADD('DAY', 4 + 1 - ISO_DAY_OF_WEEK(CURRENT_DATE), CURRENT_DATE), '08:00', 2, 'allergy test'),
  (1, DATEADD('DAY', 4 + 1 - ISO_DAY_OF_WEEK(CURRENT_DATE), CURRENT_DATE), '09:30', 4, 'stitches removal'),
  (11, DATEADD('DAY', 4 + 1 - ISO_DAY_OF_WEEK(CURRENT_DATE), CURRENT_DATE), '10:30', 1, 'beak check'),
  (3, DATEADD('DAY', 4 + 1 - ISO_DAY_OF_WEEK(CURRENT_DATE), CURRENT_DATE), '12:00', 6, 'microchipping'),
  (12, DATEADD('DAY', 4 + 1 - ISO_DAY_OF_WEEK(CURRENT_DATE), CURRENT_DATE), '14:00', 5, 'ultrasound'),
  (4, DATEADD('DAY', 4 + 1 - ISO_DAY_OF_WEEK(CURRENT_DATE), CURRENT_DATE), '16:00', 3, 'dental check'),
  (5, DATEADD('DAY', 7 + 1 - ISO_DAY_OF_WEEK(CURRENT_DATE), CURRENT_DATE), '09:00', 1, 'follow-up check'),
  (2, DATEADD('DAY', 7 + 1 - ISO_DAY_OF_WEEK(CURRENT_DATE), CURRENT_DATE), '10:00', 3, 'vaccination'),
  (13, DATEADD('DAY', 8 + 1 - ISO_DAY_OF_WEEK(CURRENT_DATE), CURRENT_DATE), '11:00', 2, 'annual check-up'),
  (6, DATEADD('DAY', 8 + 1 - ISO_DAY_OF_WEEK(CURRENT_DATE), CURRENT_DATE), '14:30', 5, 'radiology follow-up');
