# Preparación segura de migración y despliegue

## Estado de producción
La autorización explícita para migración e integración fue recibida. El propietario informa que ejecutó manualmente la migración en TiDB Cloud el 8 de diciembre de 2026. **No volver a ejecutar la migración.** Antes de integrar o desplegar todavía se deben verificar independientemente el esquema, la integridad de los datos y un mecanismo de recuperación.

Según la confirmación recibida: clúster `senajuanf`, instancia `10654449596311237459`, TiDB v8.5.3, base `sena_login`, tabla `usuarios`; `activo` fue creado con `ALTER TABLE`. El propietario reporta 2 usuarios antes y después, 2 activos y 0 inactivos. Estos resultados no se han inspeccionado directamente en TiDB Cloud.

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

## Verificación de producción — 8 de diciembre de 2026
- Render CLI autenticado. El servicio `sena-login` usa Docker, observa `main` y tiene auto-deploy por commit habilitado.
- El despliegue live consultado es `dep-dbv35lbrjlhs73e1rbrg`, commit `e7aa1f447c571cfb67f625b6d92add11e49f9413`; `/health` respondió HTTP 200. La pantalla de login aún muestra la evidencia GA7, por lo que este health check no valida los módulos nuevos.
- En la sesión previa a la migración manual comunicada, una solicitud de login con credenciales sintéticas no válidas obtuvo la respuesta normal de credenciales incorrectas, sin error SQL. Fue una lectura de la aplicación antigua; no creó ni modificó cuentas.
- El propietario informa que aplicó manualmente la migración y reporta que los conteos se conservaron. No se repitió la migración. El asistente no pudo autenticar en TiDB Cloud para comprobar la columna, conteos, integridad ni backup/restaurabilidad.
- No se integró el PR ni se disparó un despliegue; Render sigue en el commit anterior. La integración permanece detenida hasta validar acceso de solo lectura al cluster correcto, los datos y un punto de recuperación restaurable.
- Intervención requerida: iniciar sesión en `https://tidbcloud.com/console/clusters` con la cuenta autorizada, completar SSO/MFA y habilitar acceso de lectura al cluster `senajuanf` y a sus backups. Confirmar el estado de recuperación antes de continuar. No compartir credenciales por chat.
