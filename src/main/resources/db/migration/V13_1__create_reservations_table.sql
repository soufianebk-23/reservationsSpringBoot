CREATE TABLE `reservations` (
                                `id` int(11) NOT NULL AUTO_INCREMENT,
                                `user_id` int(11) NOT NULL,
                                `representation_id` int(11) NOT NULL,
                                `places` int(11) NOT NULL DEFAULT 1,
                                PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

ALTER TABLE `reservations`
    ADD KEY `fk_reservations_user_id` (`user_id`),
  ADD KEY `fk_reservations_representation_id` (`representation_id`);

ALTER TABLE `reservations`
    ADD CONSTRAINT `fk_reservations_user_id` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
        ON UPDATE CASCADE ON DELETE CASCADE,
  ADD CONSTRAINT `fk_reservations_representation_id` FOREIGN KEY (`representation_id`) REFERENCES `representations` (`id`)
    ON UPDATE CASCADE ON DELETE RESTRICT;