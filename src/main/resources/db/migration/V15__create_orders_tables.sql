CREATE TABLE `orders` (
                          `id` int(11) NOT NULL AUTO_INCREMENT,
                          `user_id` int(11) NOT NULL,
                          `status` varchar(20) NOT NULL,
                          `delivery_method` varchar(20) NOT NULL,
                          `total` decimal(10,2) NOT NULL,
                          `stripe_session_id` varchar(255) DEFAULT NULL,
                          `created_at` datetime NOT NULL,
                          `paid_at` datetime DEFAULT NULL,
                          PRIMARY KEY (`id`),
                          CONSTRAINT `fk_orders_user_id` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `order_items` (
                               `id` int(11) NOT NULL AUTO_INCREMENT,
                               `order_id` int(11) NOT NULL,
                               `representation_id` int(11) NOT NULL,
                               `places` int(11) NOT NULL,
                               `unit_price` decimal(10,2) NOT NULL,
                               PRIMARY KEY (`id`),
                               CONSTRAINT `fk_order_items_order_id` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE,
                               CONSTRAINT `fk_order_items_representation_id` FOREIGN KEY (`representation_id`) REFERENCES `representations` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

ALTER TABLE `reservations`
    ADD COLUMN `order_id` int(11) DEFAULT NULL,
  ADD CONSTRAINT `fk_reservations_order_id` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE SET NULL;