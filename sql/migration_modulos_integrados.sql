-- Migración GA8-220501096-AA1-EV02
-- Aplicar manualmente en un entorno aislado y después autorizar su aplicación en producción.
-- Seleccionar sena_login antes de ejecutar.

-- Paso seguro: conserva todos los registros y agrega el estado con valor activo por defecto.
ALTER TABLE usuarios
    ADD COLUMN activo TINYINT(1) NOT NULL DEFAULT 1;

-- Verificación:
-- SELECT id, usuario, rol, activo FROM usuarios;

-- Reversión segura solo después de confirmar que ningún módulo depende de activo:
-- ALTER TABLE usuarios DROP COLUMN activo;
