# Declaración de uso de Inteligencia Artificial

## Herramientas utilizadas

| Herramienta | Modelo | Tipo | Uso |
|---|---|---|---|
| Claude Code (extensión de VS Code) | Claude Opus 5.5 (Anthropic) | Pago | Análisis del enunciado, reducción del alcance y redacción de la definición v2 del sistema, generación del código del backend y del frontend, scripts SQL, README, resolución de problemas al probar la API con Postman |
| Claude (claude.ai) | — | — | Redacción de la primera definición del proyecto de biblioteca (archivo `definion_proyecto_a_trabajar.docx`, ya eliminado del repositorio) |

Todo el código fue revisado por el integrante, que debe poder explicarlo y modificarlo en la defensa.

## Prompts utilizados (sin editar)

### Sesión con Claude Code (09/11/2026)

**Prompt 1** (con los archivos `definicion_proyecto_biblioteca.txt` y `enunciado_proyecto.md` adjuntos):

```
Los enunciados @definicion_proyecto_biblioteca.txt  y @enunciado_proyecto.md definen como tiene que ser este proyecto de biblioteca, que necesito presentar.
```

**Prompt 2:**

```
En realidad soy yo solo. El profesor considero que voy a hacer solo el trabajo.
```

**Prompt 3:**

```
Me gusta la idea. Me gusta que el proyecto sea chico, solido y que se entienda por completo. Mi definición de biblioteca tenia el fin de crear un sistema sólido y que sea operable. El archivo @definicion_proyecto_biblioteca.txt  es donde defino como funciona la biblioteca, el archivo @definion_proyecto_a_trabajar.docx era solamente para definir un proyecto de biblioteca con Claude. Aqui necesito que me ayudes y me entregues en un nuevo archivo .txt la definicion actualizada de la biblioteca, de tal manera a que se cumpla el plazo y que tengamos un proyecto chico facil de entender, solido y que sea operable. Voy a leer dicha nueva definición, y si me parece ok, creas el proyecto.
```

**Prompt 4:**

```
Me convenció lo definido en @definicion_proyecto_biblioteca_v2.md . ¿Podrias construir el proyecto por favor?
```

**Prompt 5:**

```
Cuales son los usuarios de prueba?
```

**Prompt 6:**

```
Se puede actualizar el AI.md?
```

### Sesión con Claude Code (30/11/2026)

**Prompt 1:**

```
Me aparece este mensaje en el postman Error:getaddrinfo ENOTFOUND {{baseurl}}
```

**Prompt 2:**

```
Podes actualizarme el documento AI.md?
```

### Sesión anterior con Claude (definición inicial)

<!-- TODO: pegar aquí, sin editar, los prompts usados para generar definion_proyecto_a_trabajar.docx -->
