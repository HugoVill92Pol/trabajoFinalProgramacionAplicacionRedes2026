PROGRAMACIÓN DE APLICACIONES EN REDES · FP-UNA · 2026 PROYECTO FINAL
UNIVERSIDAD NACIONAL DE ASUNCIÓN
FACULTAD POLITÉCNICA
Licenciatura en Ciencias Informáticas
PROGRAMACIÓN DE APLICACIONES EN REDES
PROYECTO FINAL
Aplicación web con API REST (Spring Boot), SPA (Angular) y PostgreSQL
Período Segundo período 2026
Modalidad Grupos de 2 integrantes
Entrega del código Miércoles 02/12/2026, 23:59 hs, por Educa
Jueves 03/12/2026 — demostración en vivo y cambios de código en el
Defensa
momento (sin diapositivas)
Docente Prof. Lic. Gustavo Galeano · ggaleano@pol.una.py
1. Descripción y objetivo
Cada grupo construye una aplicación web completa y desacoplada: un backend que expone
una API REST, un frontend de página única (SPA) que la consume y una base de datos
relacional. El proyecto integra los contenidos de las cinco unidades de la asignatura:
• Unidad I: HTTP, métodos y códigos de estado, cabeceras, CORS.
• Unidad II: arquitectura de aplicaciones y atributos de calidad.
• Unidad III: diseño y consumo de APIs REST, modelado del dominio.
• Unidad IV: separación en capas, patrón MVC, acceso a datos y seguridad.
• Unidad V: cliente web con JavaScript, AJAX y SPA.
¿Por qué estas herramientas?
Servlets, JSP y JDBC, que vemos en clase, son la base sobre la que funcionan los frameworks
actuales: un controlador de Spring Boot es, por dentro, un servlet. El proyecto te pide aplicar
esas ideas con herramientas que vas a encontrar en proyectos reales de la industria.
2. Condiciones generales
• Grupos de 2 integrantes. Los dos deben aportar commits al repositorio.
• Tema libre, con un dominio propio de al menos 3 entidades relacionadas (por ejemplo:
biblioteca, taller mecánico, reservas, inventario, agenda médica). Comunicá el tema al docente
hasta el jueves 15/10/2026.
• Control de versiones obligatorio: repositorio Git (GitHub o GitLab) con historial real de
trabajo.
• Uso de IA: podés usar agentes de IA, pero debés declarar cuáles usaste (gratuitos o pagos) y
adjuntar los prompts sin editar en un archivo AI.md del repositorio, igual que en el TP1.
• Todo el código debe ser explicable por ambos integrantes. En la defensa tenés que
poder explicar y modificar cualquier parte de la aplicación.
• Consultas: de manera informal, en clase y por Educa. No hay revisiones formales de avance.
Prof. Lic. Gustavo Galeano · ggaleano@pol.una.py Página 1 de 4

PROGRAMACIÓN DE APLICACIONES EN REDES · FP-UNA · 2026 PROYECTO FINAL
3. Tecnologías obligatorias
Capa Tecnología Observaciones
Java (JDK 21 o superior, LTS) + API REST con Spring Web. Arquitectura en
Backend
Spring Boot + Maven capas.
Acceso con Spring Data JPA (o
Base de datos PostgreSQL JdbcTemplate). Incluí el script SQL de
creación o migraciones con Flyway.
Contraseñas con BCrypt. Autenticación con
Seguridad Spring Security
JWT o con sesión, a elección del grupo.
Documentación OpenAPI / Swagger (springdoc) API navegable desde el navegador.
Angular + TypeScript + Angular Router, HttpClient, formularios y guards de
Frontend
CLI rutas.
README con instrucciones de ejecución.
Repositorio Git (GitHub) Agregar al ggaleanopy como colaborador del
repo.
Las versiones exactas de Spring Boot, Angular y PostgreSQL se publican en Educa al inicio del proyecto.
Todos los grupos usan las mismas.
4. Requisitos mínimos
La aplicación debe cumplir todos los requisitos de esta lista. Usala como checklist.
Backend y API REST
Modelo de datos con al menos 3 entidades relacionadas (al menos una relación 1:N),
R1
persistidas en PostgreSQL.
CRUD completo (crear, listar, ver, actualizar y eliminar) en al menos 2 entidades, expuesto
R2 como recursos REST con los verbos y códigos de estado HTTP correctos (200, 201, 204, 400,
401, 403, 404).
Arquitectura en capas: controlador, servicio y repositorio, con DTOs de entrada y salida. La
R3
lógica de negocio no va en los controladores.
Validación de los datos de entrada (Bean Validation) y respuestas de error uniformes en
R4
JSON.
R5 API documentada con OpenAPI / Swagger y navegable desde el navegador.
Seguridad
Login con usuario y contraseña (hash BCrypt) y al menos 2 roles (por ejemplo ADMIN y
R6
USUARIO), con endpoints protegidos según el rol.
CORS configurado solo para el origen del frontend. No se acepta abrirlo a todos los orígenes
R7
con *.
En el frontend, rutas protegidas según sesión y rol (guards), y credencial enviada en cada
R8
petición a la API.
Frontend (SPA)
SPA en Angular con al menos 4 pantallas: login, listado, formulario de alta y edición, y
R9
detalle o panel.
Consumo de la API con HttpClient, estados de carga y de error visibles al usuario, y
R10
formularios con validación.
General
R11 Repositorio Git con commits de ambos integrantes y un README que explique cómo levantar
Prof. Lic. Gustavo Galeano · ggaleano@pol.una.py Página 2 de 4

PROGRAMACIÓN DE APLICACIONES EN REDES · FP-UNA · 2026 PROYECTO FINAL
la base de datos, el backend y el frontend.
La aplicación levanta en una máquina limpia siguiendo el README. El día de la defensa se
R12
ejecuta en la computadora del grupo.
Extras opcionales (no reemplazan ningún requisito, se valoran en calidad): docker-compose, pruebas
automáticas, paginación y filtros, despliegue en la nube.
5. Entrega
Subí a Educa, antes del miércoles 02/12/2026 a las 23:59 hs (para la defensa en el primer final,
si la defensa será en el segundo final, la fecha de entrega será otra), un único texto con:
• El enlace al repositorio Git y el nombre del tag o commit final (entrega-final).
• Los integrantes del grupo y el tema elegido.
• El archivo AI.md con la declaración de uso de IA (dentro del repositorio).
Se evalúa la versión etiquetada como entrega-final. Los cambios posteriores no se tienen en cuenta.
6. Defensa — jueves 03/12/2026
La defensa es una demostración en vivo, sin diapositivas. Tiene tres partes:
• Demostración: recorrido del flujo completo de la aplicación funcionando (login, operaciones
con distintos roles, errores).
• Cambios de código en el momento: se te pedirá modificar o agregar algo pequeño (un
campo nuevo, un endpoint, un filtro, una validación) sobre tu propio código.
• Preguntas conceptuales: sobre las decisiones de diseño y sobre cómo funciona lo que
escribiste.
La nota de defensa es individual
Ambos integrantes deben poder explicar y modificar cualquier parte de la aplicación. El resultado
de la dimensión «Defensa individual» se asigna a cada uno por separado.
7. Criterios de evaluación
Dimensión Peso Pts Criterio
Completo ✓: La demo recorre el flujo completo sin errores y
cumple los requisitos funcionales (R1, R2, R9, R10).
Funcionamiento 25% 25
Parcial: Funciona con fallas o faltan requisitos funcionales.
Ausente ✗: No levanta o no hay un flujo completo.
Completo ✓: Verbos y códigos HTTP correctos, DTOs, validación,
errores uniformes, Swagger y modelo coherente (R1 a R5).
API REST y datos 20% 20
Parcial: Cumple parte de R1 a R5 o con errores de diseño.
Ausente ✗: API incompleta o sin persistencia.
Completo ✓: Login con BCrypt, 2 roles, endpoints y rutas
protegidos, CORS restringido (R6 a R8).
Seguridad 10% 10
Parcial: Login sin roles o protección parcial.
Ausente ✗: Sin autenticación o con claves en texto plano.
Completo ✓: Al menos 4 pantallas, rutas, formularios validados y
estados de carga y error (R9, R10).
Frontend SPA 15% 15
Parcial: Pantallas incompletas o sin manejo de errores.
Ausente ✗: No consume la API o no hay SPA.
Prof. Lic. Gustavo Galeano · ggaleano@pol.una.py Página 3 de 4

PROGRAMACIÓN DE APLICACIONES EN REDES · FP-UNA · 2026 PROYECTO FINAL
| Dimensión | Peso Pts | Criterio |     |
| --------- | -------- | -------- | --- |
Completo ✓: Código legible, capas respetadas, Git con aportes de
ambos, README reproducible, declaración de IA (R3, R11, R12).
Calidad y
|     | 10% 10 |     |     |
| --- | ------ | --- | --- |
repositorio Parcial: Estructura desordenada o README incompleto.
Ausente ✗: Sin Git ni README, o sin declaración de IA.
Completo ✓: Realiza el cambio pedido en vivo y responde con
fundamento sobre su código y sus decisiones.
Parcial: Resuelve el cambio con ayuda o responde de forma
Defensa
|     | 20% 20 | parcial. |     |
| --- | ------ | -------- | --- |
individual
Ausente ✗: No puede explicar ni modificar su propio código.
Nota Importante: Si no se defiende el puntaje es 0 (cero).
Trabajo que no se defiende es igual a trabajo no entregado.
100
TOTAL 100 Las dimensiones 1 a 5 son grupales; la dimensión 6 es individual.
%
8. Cronograma sugerido
Salvo el tema (15/10) y la entrega (30/11), los hitos son orientativos y no se evalúan: sirven
para que llegues a tiempo.
| Fecha | Hito |     | Resultado esperado |
| ----- | ---- | --- | ------------------ |
Repositorio creado, proyecto Spring Boot y
| Sáb 10/10 | Arranque |     | proyecto Angular generados, PostgreSQL  |
| --------- | -------- | --- | --------------------------------------- |
funcionando en tu máquina.
Tema comunicado al docente, con las
| Jue 15/10 | Tema y modelo de datos |     |     |
| --------- | ---------------------- | --- | --- |
entidades y sus relaciones.
CRUD completo de una entidad en la API,
| Jue 22/10 | Primera entidad |     |     |
| --------- | --------------- | --- | --- |
conectada a PostgreSQL.
Requisitos R1 a R5: al menos 2 entidades
| Jue 05/11 | API completa |     |     |
| --------- | ------------ | --- | --- |
con CRUD, validación y Swagger.
| Jue 12/11 | Segundo Parcial |     | Sin hito: semana de examen. |
| --------- | --------------- | --- | --------------------------- |
Login, roles y CORS (R6, R7). La SPA
Jue 19/11 Seguridad y SPA conectada muestra el login y al menos un listado
desde la API.
Todos los requisitos cumplidos. Resto del
Jue 26/11 Funcionalidad completa tiempo: pulido, README y ensayo de la
demo.
| Mié 02/12 | ENTREGA |     | Subida a Educa antes de las 23:59 hs.     |
| --------- | ------- | --- | ----------------------------------------- |
| Jue 03/12 | DEFENSA |     | Demostración en vivo y cambios de código. |
9. Recursos
• Generador de proyectos Spring Boot: https://start.spring.io (dependencias sugeridas: Spring Web,
Spring Data JPA, PostgreSQL Driver, Validation, Spring Security).
• Spring Boot: https://spring.io/projects/spring-boot · Swagger para Spring Boot:
https://springdoc.org
• Angular: https://angular.dev · PostgreSQL: https://www.postgresql.org · Maven:
https://maven.apache.org
Página 4 de 4
Prof. Lic. Gustavo Galeano · ggaleano@pol.una.py
