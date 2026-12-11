CREATE TABLE `representations` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `show_id` int(11) NOT NULL,
  `location_id` int(11) DEFAULT NULL,
  `when` datetime(6) NOT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

ALTER TABLE `representations`
  ADD KEY `fk_representations_show_id` (`show_id`),
  ADD KEY `fk_representations_location_id` (`location_id`);

ALTER TABLE `representations`
  ADD CONSTRAINT `fk_representations_show_id` FOREIGN KEY (`show_id`) REFERENCES `shows` (`id`)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  ADD CONSTRAINT `fk_representations_location_id` FOREIGN KEY (`location_id`) REFERENCES `locations` (`id`)
    ON UPDATE CASCADE ON DELETE RESTRICT;