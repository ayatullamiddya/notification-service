CREATE TABLE `paypal`.`notification` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `user_id` VARCHAR(45) NOT NULL,
  `message` VARCHAR(45) NOT NULL,
  `sent_at` DATETIME NOT NULL,
  PRIMARY KEY (`id`));
