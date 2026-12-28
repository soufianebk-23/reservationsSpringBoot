INSERT INTO `representations` (`show_id`, `when`, `location_id`)
SELECT `id`, '2027-03-12 20:30:00', `location_id` FROM `shows` WHERE `id` = 1;

INSERT INTO `representations` (`show_id`, `when`, `location_id`)
SELECT `id`, '2027-06-18 20:30:00', `location_id` FROM `shows` WHERE `id` = 1;

INSERT INTO `representations` (`show_id`, `when`, `location_id`)
SELECT `id`, '2027-04-02 20:00:00', `location_id` FROM `shows` WHERE `id` = 2;

INSERT INTO `representations` (`show_id`, `when`, `location_id`)
SELECT `id`, '2027-05-07 19:30:00', `location_id` FROM `shows` WHERE `id` = 3;

INSERT INTO `representations` (`show_id`, `when`, `location_id`)
SELECT `id`, '2027-09-24 20:00:00', `location_id` FROM `shows` WHERE `id` = 4;