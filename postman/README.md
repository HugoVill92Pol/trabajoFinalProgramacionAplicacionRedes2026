# Colección Postman: requisitos mínimos

Esta carpeta tiene peticiones a la API con tests automáticos que comprueban los requisitos R1 a R8 del enunciado.

| Archivo | Contenido |
|---|---|
| `Biblioteca-Requisitos-Minimos.postman_collection.json` | 90 peticiones en 11 carpetas, cada una con sus tests |
| `Biblioteca-Local.postman_environment.json` | `baseUrl`, origen del frontend y contraseñas de los usuarios de prueba |

## Cómo usarla

1. Levantar la base y el backend (`./script/levantar.sh --backend`).
2. En Postman: **Import**, elegir los dos archivos y seleccionar el entorno **Biblioteca-Local**.
3. Ejecutar la colección completa con el **Collection Runner**, en orden. La carpeta `00` inicia sesión con los 3 usuarios y guarda sus tokens, que usan las demás carpetas.

Desde la terminal:

```bash
npx newman run postman/Biblioteca-Requisitos-Minimos.postman_collection.json \
  -e postman/Biblioteca-Local.postman_environment.json
```

## Qué requisito valida cada carpeta

| Carpeta | Requisito |
|---|---|
| 00 Autenticación | R6: login con BCrypt y JWT, 401 y 400 |
| 01 a 05 CRUD de Libros, Lectores, Planes, Bloques y Usuarios | R2: verbos y códigos 201 con Location, 200, 204, 404 y 409 |
| 06 Relaciones y flujo de negocio | R1 y R3: Libro 1:N Ejemplar, Lector 1:N Suscripción 1:N Pago, Lector 1:N Préstamo, reglas de negocio en el servicio |
| 07 Validación y errores | R4: Bean Validation (400 con errores por campo), JSON mal formado, 404 y 405, siempre con el mismo formato de error |
| 08 Seguridad por rol | R6 y R8: 401 sin token o con token inválido, 403 cuando el rol no tiene permiso |
| 09 CORS | R7: solo se acepta el origen `http://localhost:4200`; cualquier otro origen recibe 403 |
| 10 Swagger | R5: `/v3/api-docs` y `/swagger-ui.html` son públicos |

## Notas

- Los datos que se crean llevan un sufijo con la hora, así que la colección se puede ejecutar varias veces seguidas.
- La carpeta 06 deja datos en la base, porque las reglas de negocio no permiten borrarlos: un lector "Flujo Postman" con una suscripción cancelada y un préstamo devuelto, y 2 ejemplares nuevos de *Breve historia del tiempo*.
- Bloques: si los bloques activos ya cubren todo el rango CDD 0-999.999, el alta del bloque de prueba debe responder 409. En ese caso la carpeta lo verifica y omite ver, editar y eliminar.
- CORS: hay que usar Postman de escritorio o newman. El agente web de Postman no deja fijar la cabecera `Origin`.
