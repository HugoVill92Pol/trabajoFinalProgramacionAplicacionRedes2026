# Definición del proyecto: Sistema de Gestión de Biblioteca

> **Versión 2, alcance reducido**

El proyecto es un sistema para una biblioteca que gestiona el inventario de libros (obras, copias físicas y su ubicación en los bloques) y las suscripciones y préstamos de los lectores.

Esta versión reemplaza a la definición anterior. Se redujo el alcance para que el sistema sea chico, sólido, operable de punta a punta y entendible por completo por una sola persona. Las funcionalidades que quedaron afuera se listan al final, en [Fuera de alcance](#e-fuera-de-alcance).

---

## A. Criterios generales

1. El sistema lo usa el personal de la biblioteca. El lector no inicia sesión: es atendido en el mostrador por un gestor, que registra sus suscripciones, pagos y préstamos.
2. La fecha de referencia ("hoy") es la fecha actual del servidor.
3. Un dato que se puede calcular a partir de otros no se guarda: se calcula. Por ejemplo, el stock de un libro, el espacio libre de una fila, si una suscripción está vigente o si un préstamo está vencido.
4. No se borra información que forme parte del historial. Un registro con historial (préstamos, pagos o ejemplares) no se elimina, se desactiva.

---

## B. Entidades

Las entidades del sistema son diez:

- **Usuario**: persona del personal de la biblioteca que inicia sesión en el sistema.
- **Rol**: función que tiene un usuario dentro del sistema.
- **Lector**: persona que se asocia a la biblioteca para tomar libros en préstamo.
- **Plan**: condiciones de una suscripción (precio, máximo de libros, días de préstamo y multa).
- **Suscripción**: relación entre un lector y un plan durante un período pagado.
- **Pago**: cada pago que realiza el lector por su suscripción.
- **Libro**: la obra (título); se registra una sola vez aunque existan varias copias.
- **Bloque**: sector de la biblioteca, formado por filas, donde se guardan los ejemplares.
- **Ejemplar**: cada copia física de un libro; es lo que efectivamente se presta.
- **Préstamo**: registro del préstamo de un ejemplar a un lector.

**Relaciones principales:**

- Usuario N:M Rol.
- Lector 1:N Suscripción; Plan 1:N Suscripción; Suscripción 1:N Pago.
- Libro 1:N Ejemplar; Bloque 1:N Ejemplar.
- Lector 1:N Préstamo; Ejemplar 1:N Préstamo.

### 1. Usuario

1. Representa a una persona del personal que puede iniciar sesión.
2. La contraseña se guarda cifrada con BCrypt; nunca se devuelve en las respuestas de la API.
3. Un usuario desactivado no puede iniciar sesión.
4. Al instalar el sistema existe un usuario administrador inicial, creado por la migración de la base de datos. Sus credenciales se indican en el README.
5. Atributos:
   - `idUsuario`: identificador único.
   - `nombreUsuario`: nombre con el que inicia sesión (único).
   - `contrasena`: contraseña cifrada.
   - `nombre`.
   - `apellido`.
   - `email` (único).
   - `activo`: indica si puede iniciar sesión.
   - `roles`: roles asignados (referencia a Rol).

### 2. Rol

1. Los roles son fijos y predefinidos: se crean con la migración y no se pueden crear, modificar ni eliminar desde el sistema.
2. Roles:
   - **ADMINISTRADOR**: gestiona los usuarios (alta, modificación, activación/desactivación y asignación de roles). Además, puede realizar todas las operaciones de los otros dos roles.
   - **GESTOR_INVENTARIO**: gestiona libros, bloques y ejemplares.
   - **GESTOR_MEMBRESIAS**: gestiona lectores, planes, suscripciones, pagos y préstamos (la atención al lector en el mostrador).
3. Un usuario puede tener uno o varios roles y debe tener al menos uno.
4. Reglas sobre el rol ADMINISTRADOR:
   - Un administrador no puede modificar sus propios roles ni desactivarse a sí mismo; solo lo puede hacer otro administrador.
   - Siempre debe existir al menos un administrador activo: el sistema no permite quitar el rol ni desactivar al último.
5. Atributos:
   - `idRol`: identificador único.
   - `nombre`: ADMINISTRADOR, GESTOR_INVENTARIO o GESTOR_MEMBRESIAS.
   - `descripcion`: texto que explica qué permite el rol.

### 3. Lector

1. Es la persona que toma libros en préstamo. No es un usuario del sistema (no inicia sesión).
2. Puede tomar libros en préstamo solamente mientras tenga una suscripción vigente.
3. Solo se puede eliminar si no tiene suscripciones ni préstamos registrados; en caso contrario se desactiva. Un lector inactivo no puede suscribirse ni tomar préstamos.
4. Atributos:
   - `idLector`: identificador único.
   - `numeroSocio`: número de socio, generado por el sistema (único).
   - `nombre`.
   - `apellido`.
   - `documento`: número de documento de identidad (único).
   - `email`.
   - `telefono`.
   - `fechaAlta`: fecha en que se registró.
   - `activo`.

### 4. Plan

1. Lo crea y modifica el gestor de membresías.
2. Modificar un plan no afecta a los préstamos ya registrados: cada préstamo guarda su fecha de devolución prevista y la multa por día vigentes al momento de registrarse.
3. Solo se puede eliminar si no tiene suscripciones; en caso contrario se desactiva. Un plan inactivo no se puede elegir en nuevas suscripciones.
4. Atributos:
   - `idPlan`: identificador único.
   - `nombre`: por ejemplo, básico o premium (único).
   - `precioMensual`: monto que paga el lector por mes (mayor a 0).
   - `maxLibros`: cantidad máxima de libros en préstamo al mismo tiempo (mayor a 0).
   - `diasPrestamo`: cantidad máxima de días por préstamo (mayor a 0).
   - `multaPorDia`: monto por cada día de retraso en la devolución (mayor o igual a 0).
   - `activo`.

### 5. Suscripción

1. Relaciona a un lector con un plan.
2. Se crea junto con su primer pago: el gestor elige el lector, el plan y la cantidad de meses que se pagan. La fecha de inicio es hoy y la fecha de vencimiento es hoy más los meses pagados.
3. Un lector puede tener solamente una suscripción en estado ACTIVA. Para cambiar de plan se cancela la suscripción actual y se crea una nueva.
4. Estado guardado: ACTIVA o CANCELADA.
5. "Vigente" no se guarda, se calcula: una suscripción está vigente si su estado es ACTIVA y la fecha de vencimiento es mayor o igual a hoy. Si está ACTIVA pero la fecha de vencimiento ya pasó, se muestra como "vencida" y se puede renovar con un nuevo pago.
6. Una suscripción CANCELADA no admite más pagos.
7. Atributos:
   - `idSuscripcion`: identificador único.
   - `lector` (referencia a Lector).
   - `plan` (referencia a Plan).
   - `fechaInicio`.
   - `fechaVencimiento`: fecha hasta la cual está pagada.
   - `estado`: ACTIVA o CANCELADA.
   - `pagos`: pagos realizados (referencia a Pago).

### 6. Pago

1. Cada pago cubre una cantidad entera de meses (de 1 a 12).
2. El monto lo calcula el sistema: meses × precioMensual del plan. No se ingresa a mano.
3. Al registrarse un pago, la fecha de vencimiento se extiende tantos meses como se pagaron, contados desde la fecha de vencimiento actual si todavía no pasó, o desde hoy si ya pasó (así el lector no paga por días en los que no estuvo suscripto).
4. Los pagos no se modifican ni se eliminan.
5. Atributos:
   - `idPago`: identificador único.
   - `suscripcion` (referencia a Suscripción).
   - `fechaPago`.
   - `meses`: cantidad de meses pagados.
   - `monto`: importe pagado.
   - `medioPago`: EFECTIVO, TARJETA o TRANSFERENCIA.

### 7. Libro

1. Lo gestiona el gestor de inventario.
2. Todas las copias de un libro tienen las mismas dimensiones, por eso las dimensiones se guardan en el libro y no en cada ejemplar.
3. El stock no se guarda, se calcula a partir de sus ejemplares:
   - `stockTotal`: ejemplares que no están RETIRADOS.
   - `stockDisponible`: ejemplares en estado DISPONIBLE.
4. Si el stockTotal es menor que el stockMinimo, el libro aparece en el listado de "libros bajo stock mínimo" del panel, para que el personal gestione la compra por fuera del sistema.
5. Solo se puede eliminar si no tiene ejemplares registrados.
6. Si el libro tiene ejemplares ubicados en bloques, no se puede modificar su clasificación CDD ni sus dimensiones (esos ejemplares quedarían en un bloque o fila que ya no les corresponde).
7. Atributos:
   - `idLibro`: identificador único.
   - `isbn` (único).
   - `titulo`.
   - `autor`.
   - `editorial`.
   - `anioPublicacion`.
   - `genero`.
   - `idioma`.
   - `clasificacionCDD`: código de la Clasificación Decimal de Dewey, número entre 000.000 y 999.999 (por ejemplo, 863.000). Determina el bloque donde se ubican sus ejemplares.
   - `altura`: altura del libro, en centímetros.
   - `profundidad`: anchura de la tapa, en centímetros (lo que el libro ocupa hacia el fondo del estante).
   - `grosor`: grosor del lomo, en centímetros (lo que ocupa cada ejemplar a lo largo de una fila).
   - `stockMinimo`: cantidad mínima de ejemplares deseada (mayor o igual a 0).

### 8. Bloque

1. Lo gestiona el gestor de inventario.
2. Cada bloque abarca un rango de la clasificación CDD (de cddInicio a cddFin, ambos inclusive). Los rangos de los bloques activos no se pueden superponer. Puede haber rangos sin bloque; los ejemplares de esos rangos quedan pendientes de ubicación.
3. Cada bloque tiene una cantidad de filas, numeradas desde 1, y todas tienen las mismas dimensiones. Un ejemplar cabe en una fila si:
   - la altura del libro no supera la alturaFila,
   - la profundidad del libro no supera la profundidadFila, y
   - el grosor del libro no supera el espacio libre de la fila.
4. Valores calculados (no se guardan):
   - `espacioOcupado` de una fila: suma del grosor de los ejemplares asignados a esa fila en estado DISPONIBLE, PRESTADO o DANADO. Los prestados se cuentan para reservar su lugar hasta que se devuelvan; los dañados se cuentan hasta que se retiran.
   - `espacioLibre` de una fila: anchuraFila − espacioOcupado.
   - `cantidadEjemplares` del bloque: ejemplares asignados en esos mismos estados.
   - `lleno`: ninguna fila tiene espacio libre.
5. El rango CDD, la cantidad de filas y las dimensiones de las filas solo se pueden modificar si el bloque no tiene ejemplares asignados (para no dejar ejemplares mal ubicados). La ubicación física se puede modificar siempre.
6. Un bloque solo se puede desactivar o eliminar si no tiene ejemplares asignados. Un bloque inactivo no recibe ejemplares y su rango no se tiene en cuenta para la regla de superposición.
7. Atributos:
   - `idBloque`: identificador interno, generado por el sistema.
   - `codigo`: identificador alfanumérico ingresado por el usuario (por ejemplo, "A1"; único).
   - `ubicacion`: descripción física (piso, pasillo, estante).
   - `cddInicio`.
   - `cddFin` (mayor o igual a cddInicio).
   - `cantidadFilas` (mayor a 0).
   - `anchuraFila`: longitud de cada fila, en centímetros.
   - `alturaFila`: altura de cada fila, en centímetros.
   - `profundidadFila`: profundidad de cada fila, en centímetros.
   - `activo`.

### 9. Ejemplar

1. Es cada copia física de un libro; lo registra el gestor de inventario. Se pueden registrar varios ejemplares de un libro en una sola operación (indicando la cantidad).
2. Estados:
   - **PENDIENTE_UBICACION**: registrado pero sin lugar en un bloque. No se puede prestar.
   - **DISPONIBLE**: ubicado en un bloque y fila. Se puede prestar.
   - **PRESTADO**: en manos de un lector. Conserva su bloque y fila para reservar su lugar.
   - **DANADO**: sigue en su bloque y fila (ocupando espacio), pero no se puede prestar.
   - **RETIRADO**: dado de baja del inventario. Ya no tiene bloque ni fila. Es un estado final.
3. **Ubicación automática**: al registrarse un ejemplar, el sistema intenta ubicarlo:
   1. busca el bloque activo cuyo rango CDD contiene la clasificación del libro;
   2. recorre sus filas en orden (1, 2, 3...) y lo asigna a la primera en la que quepa;
   3. si lo ubica, el ejemplar queda DISPONIBLE con su bloque y fila;
   4. si no lo puede ubicar, queda PENDIENTE_UBICACION y se guarda el motivo: `SIN_BLOQUE_PARA_CDD`, `SUPERA_ALTURA`, `SUPERA_PROFUNDIDAD` o `SIN_ESPACIO`.
4. **Reintento de ubicación**: el gestor de inventario puede ejecutar la acción "Ubicar pendientes", que vuelve a intentar ubicar todos los ejemplares PENDIENTE_UBICACION, del más antiguo al más nuevo. Se usa después de crear un bloque o de retirar ejemplares. El sistema devuelve cuántos se ubicaron y cuáles siguen pendientes, con su motivo.
5. **Transiciones permitidas**:

   | Desde               | Hacia      | Cuándo                                                        |
   |---------------------|------------|---------------------------------------------------------------|
   | PENDIENTE_UBICACION | DISPONIBLE | Por ubicación automática o "Ubicar pendientes".               |
   | DISPONIBLE          | PRESTADO   | Al registrar un préstamo.                                     |
   | PRESTADO            | DISPONIBLE | Al registrar la devolución.                                   |
   | PRESTADO            | DANADO     | Al registrar la devolución indicando que volvió dañado.       |
   | DISPONIBLE          | DANADO     | El gestor de inventario lo marca como dañado.                 |
   | DANADO              | RETIRADO   | El gestor de inventario lo retira (se libera su lugar en la fila). |
   | PENDIENTE_UBICACION | RETIRADO   | El gestor de inventario lo retira.                            |

   Cualquier otra transición es rechazada por el sistema.
6. Los ejemplares no se eliminan (forman parte del historial de préstamos); se retiran.
7. Atributos:
   - `idEjemplar`: identificador único.
   - `codigo`: código de la copia, por ejemplo el código de barras (único, generado por el sistema).
   - `libro` (referencia a Libro).
   - `bloque` (referencia a Bloque): vacío si está pendiente o retirado.
   - `fila`: número de fila; vacío si está pendiente o retirado.
   - `estado`.
   - `motivoSinUbicar`: vacío salvo que esté pendiente.
   - `fechaIngreso`.

### 10. Préstamo

1. Lo registra el gestor de membresías.
2. Solo se puede registrar si se cumplen todas estas condiciones:
   - el lector está activo y tiene una suscripción vigente;
   - la cantidad de préstamos ACTIVOS del lector es menor que el maxLibros de su plan;
   - el lector no tiene préstamos vencidos sin devolver;
   - el ejemplar está DISPONIBLE.

   Si alguna no se cumple, el sistema rechaza el préstamo e indica el motivo.
3. Al registrarse: fechaPrestamo = hoy; fechaDevolucionPrevista = hoy + diasPrestamo del plan; se guarda la multaPorDia del plan; el ejemplar pasa a PRESTADO.
4. Devolución: se registra la fecha de devolución real (hoy) y si el ejemplar volvió dañado. Si se devuelve después de la fecha prevista, la multa es: días de retraso × multaPorDia guardada en el préstamo. El ejemplar pasa a DISPONIBLE (o a DANADO). La multa queda registrada en el préstamo; su cobro se realiza por fuera del sistema.
5. Estado guardado: ACTIVO o DEVUELTO. "Vencido" no se guarda, se calcula: un préstamo ACTIVO cuya fecha de devolución prevista es anterior a hoy.
6. Los préstamos no se eliminan.
7. Atributos:
   - `idPrestamo`: identificador único.
   - `lector` (referencia a Lector).
   - `ejemplar` (referencia a Ejemplar).
   - `fechaPrestamo`.
   - `fechaDevolucionPrevista`.
   - `fechaDevolucionReal`: vacía mientras no se devuelva.
   - `multaPorDia`: copia de la multa del plan al momento del préstamo.
   - `multa`: monto calculado al devolver (0 si no hubo retraso).
   - `estado`: ACTIVO o DEVUELTO.

---

## C. Permisos por rol

| Funcionalidad                                   | ADMIN | INVENTARIO | MEMBRESIAS |
|-------------------------------------------------|:-----:|:----------:|:----------:|
| Usuarios (CRUD, roles, activar/desactivar)      |  Sí   |     No     |     No     |
| Libros, bloques, ejemplares (crear/modificar)   |  Sí   |     Sí     |     No     |
| Libros y ejemplares (consultar)                 |  Sí   |     Sí     |     Sí     |
| Lectores, planes, suscripciones, pagos          |  Sí   |     No     |     Sí     |
| Préstamos y devoluciones                        |  Sí   |     No     |     Sí     |
| Panel (resumen)                                 |  Sí   |     Sí     |     Sí     |

El gestor de membresías puede consultar libros y ejemplares porque los necesita para buscar un ejemplar disponible al registrar un préstamo.

---

## D. Pantallas de la aplicación

1. **Login**.
2. **Panel**: préstamos activos, préstamos vencidos, ejemplares pendientes de ubicación y libros bajo stock mínimo (cada usuario ve lo que corresponde a su rol).
3. **Libros**: listado con búsqueda, formulario de alta/edición y detalle con sus ejemplares, stock y alta de ejemplares.
4. **Bloques**: listado, formulario de alta/edición y detalle con la ocupación de cada fila.
5. **Ejemplares pendientes**: listado con el motivo y botón "Ubicar pendientes".
6. **Lectores**: listado con búsqueda, formulario de alta/edición y detalle con suscripción, pagos y préstamos.
7. **Planes**: listado y formulario.
8. **Préstamos**: listado (filtro por activos, vencidos y devueltos), registro de préstamo y registro de devolución.
9. **Usuarios** (solo administrador): listado y formulario con asignación de roles.

---

## E. Fuera de alcance

Quedan fuera de esta versión, como posibles extensiones futuras:

1. Compras, proveedores y solicitudes de compra. El sistema solo informa los libros bajo stock mínimo.
2. Reestructuración periódica de bloques (con suspensión de préstamos, reubicación masiva y redistribución automática de rangos CDD). Se reemplaza por la ubicación automática al registrar ejemplares y por la acción "Ubicar pendientes".
3. Estado "perdido" de los ejemplares.
4. Acceso de los lectores al sistema (autogestión, consulta de sus préstamos).
5. Creación de roles y permisos configurables. Los roles son fijos.
6. Cobro de multas y reservas de libros.
