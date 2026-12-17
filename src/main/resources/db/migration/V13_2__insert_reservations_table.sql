INSERT INTO `reservations` (`user_id`, `representation_id`, `places`)
SELECT u.id, 1, 3 FROM `users` u WHERE u.login = 'anna';

INSERT INTO `reservations` (`user_id`, `representation_id`, `places`)
SELECT u.id, 2, 5 FROM `users` u WHERE u.login = 'anna';