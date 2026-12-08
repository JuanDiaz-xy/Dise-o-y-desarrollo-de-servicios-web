# Preparación segura de migración y despliegue

## Estado previo
No se realizará ninguna operación de producción hasta recibir autorización explícita.

## Secuencia de migración
1. Congelar temporalmente cambios administrativos no relacionados.
2. Crear copia o snapshot disponible en TiDB Cloud conforme a su procedimiento.
3. Verificar que `usuarios.activo` no exista.
4. Ejecutar `sql/migration_modulos_integrados.sql`.
5. Ejecutar `SELECT id, usuario, rol, activo FROM usuarios LIMIT 100;`.
6. Confirmar que el conteo total de usuarios y el conteo de cuentas existentes antes/después son iguales.
7. Confirmar que todas las filas existentes tienen `activo = 1`.

## Secuencia de despliegue
1. Integrar únicamente el commit aprobado a `main`.
2. Confirmar que Render reconstruye el commit aprobado.
3. Verificar `GET /health`.
4. Ejecutar prueba sintética de registro, login, perfil y administración.
5. Verificar TiDB con consulta no destructiva.
6. Revisar logs sin credenciales ni datos sensibles.

## Recuperación
- Si falla la aplicación después del despliegue: revertir el cambio de `main` al commit anterior confirmado y esperar el redeploy automático.
- Si falla la migración: verificar si `activo` fue creado y las filas conservaron su información. Ejecutar únicamente `ALTER TABLE usuarios DROP COLUMN activo;` si la columna fue creada por esta operación y el módulo nuevo no está activo.
- Si falla una parte posterior: conservar datos, detener la promoción a `main`, documentar el fallo y restaurar el commit anterior.

## Evidencia preproducción completada
- Docker construido para el commit efc3fa1.
- Contenedor final respondió HTTP 200 en `/health`.
- Migración aplicada y revertida en MySQL 8.4 aislado.
- Migración aplicada y revertida en TiDB Server local v8.5.3.
- 12 pruebas Maven ejecutadas, sin fallos.
- Prueba concurrente real: nunca quedan cero administradores activos al desactivar dos administradores en paralelo.
- Flujo HTTP sintético: registro, login correcto/incorrecto, perfil, contraseña, CSRF, rol, búsqueda y desactivación de sesión validados.
