-- Run against the existing production database after taking a backup.
-- This only creates the missing table; it does not delete or seed application data.
CREATE TABLE IF NOT EXISTS `usuarios` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `activo` BIT(1) DEFAULT NULL,
  `contrasena` VARCHAR(255) NOT NULL,
  `email` VARCHAR(255) DEFAULT NULL,
  `fecha_creacion` DATETIME(6) DEFAULT NULL,
  `nombre_usuario` VARCHAR(255) NOT NULL,
  `ultimo_acceso` DATETIME(6) DEFAULT NULL,
  `catalogo_id` BIGINT DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK8dkipwy99aawkju9osdrifqyx` (`catalogo_id`),
  CONSTRAINT `FKdyxlhgik718fl9iqoavkd3mpn`
    FOREIGN KEY (`catalogo_id`) REFERENCES `catalogo` (`id`)
) ENGINE=InnoDB;

SHOW CREATE TABLE `usuarios`;
