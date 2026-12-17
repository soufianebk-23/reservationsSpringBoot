CREATE TABLE `artist_type_show` (
                                    `id` int(11) NOT NULL AUTO_INCREMENT,
                                    `artist_type_id` int(11) NOT NULL,
                                    `show_id` int(11) NOT NULL,
                                    PRIMARY KEY (id),
                                    UNIQUE KEY `uk_artist_type_show` (`artist_type_id`, `show_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

ALTER TABLE `artist_type_show`
    ADD KEY `fk_artist_type_show_artist_type_id` (`artist_type_id`),
  ADD KEY `fk_artist_type_show_show_id` (`show_id`);

ALTER TABLE `artist_type_show`
    ADD CONSTRAINT `fk_artist_type_show_artist_type_id` FOREIGN KEY (`artist_type_id`) REFERENCES `artist_type` (`id`)
        ON UPDATE CASCADE ON DELETE RESTRICT,
  ADD CONSTRAINT `fk_artist_type_show_show_id` FOREIGN KEY (`show_id`) REFERENCES `shows` (`id`)
    ON UPDATE CASCADE ON DELETE RESTRICT;