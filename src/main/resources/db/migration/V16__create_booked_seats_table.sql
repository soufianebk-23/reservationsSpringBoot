CREATE TABLE `booked_seats` (
                                `id` int(11) NOT NULL AUTO_INCREMENT,
                                `order_item_id` int(11) NOT NULL,
                                `representation_id` int(11) NOT NULL,
                                `reservation_id` int(11) DEFAULT NULL,
                                `code` varchar(5) NOT NULL,
                                PRIMARY KEY (`id`),
                                UNIQUE KEY `booked_seats_representation_code` (`representation_id`, `code`),
                                CONSTRAINT `fk_booked_seats_order_item_id` FOREIGN KEY (`order_item_id`) REFERENCES `order_items` (`id`) ON DELETE CASCADE,
                                CONSTRAINT `fk_booked_seats_representation_id` FOREIGN KEY (`representation_id`) REFERENCES `representations` (`id`),
                                CONSTRAINT `fk_booked_seats_reservation_id` FOREIGN KEY (`reservation_id`) REFERENCES `reservations` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;