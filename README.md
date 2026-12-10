# Prueba Simulada: Consumo de API Externa, Docker y CI/CD

## Descripción
Esta evaluación práctica simula el flujo completo de desarrollo en parejas utilizando **Spring Boot**, **Java Records**, concurrencia con `CompletableFuture`, **Docker** y un pipeline de **CI/CD en GitHub Actions**.

El objetivo es construir una API REST que consuma datos desde la **Rick and Morty API**, los procese y exponga endpoints propios con respuestas limpias y estructuradas.

---

## Configuración General

* **API Externa Base URL:** `https://rickandmortyapi.com/api/`
* **Tecnología:** Spring Boot (Maven, Java 21, dependencia `Spring Web`)
* **Paquete base sugerido:** `com.isoft.rickmorty`
* **Puerto del servicio:** `server.port=${APP_PORT:3001}`
* **Ruta base del controlador:** `/rickmorty`

---

## Flujo de Ramas Obligatorio

1. **`main`**: Proyecto Spring Boot vacío recién generado desde `start.spring.io` (sin modelos, servicios ni controladores).
2. **`develop`**: Creada desde `main`. Contiene la configuración base (`AppConfig` con `RestTemplate`, `ApiService` con el método genérico `solicitudApi`, `application.properties` y controlador base).
3. **Etapa 1 (Features en paralelo desde `develop`)**:
   * `etapa1_desafio1`
   * `etapa1_desafio2`
   * `etapa1_desafio3`
   * `etapa1_desafio4`
   * *Al finalizar cada desafío, integrar a `develop` mediante Pull Request.*
4. **Etapa 2 (DevOps en paralelo desde `develop`)**:
   * `docker` (rama normal, no eliminar tras integrar a `develop`)
   * `pipeline` (rama normal, no eliminar tras integrar a `develop`)

---

## Etapa 1: Desafíos API REST

### Desafío 1 (`etapa1_desafio1`) — Personajes Veteranos
* **Endpoint:** `GET /rickmorty/veteranos`
* **Requerimientos:**
  * Consultar en paralelo los personajes con ID del `1` al `60` (`character/{id}`) usando `CompletableFuture`.
  * Filtrar únicamente aquellos cuyo `status` sea `"Alive"` y que aparezcan en **más de 20 episodios**.
  * Devolver una lista de objetos JSON respetando el **orden exacto** de campos con `@JsonPropertyOrder`:
    ```json
    [
      {
        "id": 1,
        "name": "Rick Sanchez",
        "species": "Human",
        "cantidad_episodios": 51,
        "ubicacion_actual": "Citadel of Ricks"
      }
    ]
    ```
  * Si no hay resultados, devolver código HTTP `204 No Content`.

---

### Desafío 2 (`etapa1_desafio2`) — Especie Dominante
* **Endpoint:** `GET /rickmorty/especie-dominante/{species}`
* **Requerimientos:**
  * Consultar el endpoint externo `character/?species={species}`.
  * Si la especie no existe o la API externa devuelve error (`null`), responder con `404 Not Found`.
  * Obtener el total global de personajes de esa especie (`info.count`).
  * Entre los personajes retornados en `results`, encontrar al personaje que aparece en la **mayor cantidad de episodios**.
  * Devolver un JSON con la siguiente estructura:
    ```json
    {
      "especie": "human",
      "total_personajes": 434,
      "mas_recurrente": {
        "id": 1,
        "name": "Rick Sanchez",
        "cantidad_episodios": 51
      }
    }
    ```

---

### Desafío 3 (`etapa1_desafio3`) — Detalle de Origen y Debut
* **Endpoint:** `GET /rickmorty/origen-detalle/{id}`
* **Requerimientos:**
  * Consultar `character/{id}`. Si no existe, responder con `404 Not Found`.
  * Leer el campo `origin.url` del personaje:
    * Si la URL **no está vacía**, realizar una segunda petición a esa URL para obtener `dimension` y la cantidad de residentes (`residents.size()`).
    * Si la URL **está vacía** (por ejemplo, origen `"unknown"`), asignar `"Desconocida"` como dimensión y `0` como total de residentes sin que el servicio falle.
  * Realizar una petición a la primera URL de la lista `episode` (`episode.get(0)`) para obtener el nombre del primer episodio donde apareció el personaje.
  * Devolver un JSON con la siguiente estructura:
    ```json
    {
      "personaje": "Rick Sanchez",
      "origen": "Earth (C-137)",
      "dimension": "Dimension C-137",
      "total_residentes": 27,
      "primer_episodio": "Pilot"
    }
    ```

---

### Desafío 4 (`etapa1_desafio4`) — Elenco por Episodio con Caché
* **Endpoint:** `GET /rickmorty/episodio/{numero}/elenco`
* **Requerimientos:**
  * Validar que `numero` esté en el rango del `1` al `51`. Si está fuera de rango, responder con `404 Not Found` y el siguiente cuerpo JSON:
    ```json
    {
      "error": "Episodio '99' no válido. Rango permitido: 1 a 51"
    }
    ```
  * Consultar `episode/{numero}` para obtener la lista de URLs en `characters`.
  * Consultar el detalle de todos los personajes en paralelo utilizando un `ExecutorService` con un pool fijo de hilos (ej. 10 hilos).
  * Ordenar el resultado por `id` de forma ascendente.
  * Implementar una **caché en memoria** con `ConcurrentHashMap` para que las consultas repetidas al mismo episodio respondan sin volver a llamar a la API externa.
  * Devolver una lista JSON con la siguiente estructura:
    ```json
    [
      {
        "id": 1,
        "nombre": "Rick Sanchez",
        "estado": "Alive",
        "especie": "Human"
      }
    ]
    ```

---

## Etapa 2: Docker y CI/CD

### Desafío 5 (`docker`) — Contenedorización
* Crear un `Dockerfile` **multi-stage** en la raíz del proyecto:
  * **Etapa 1 (Build):** Imagen de Maven con Java 21 para compilar y generar el `.jar` (`mvn clean package -DskipTests`).
  * **Etapa 2 (Runtime):** Imagen liviana de Java 21 (JRE/JDK slim o alpine) que ejecute el `.jar` generado.
* Exponer y configurar el contenedor para correr en el puerto `3001` (`APP_PORT=3001`).
* **Verificación local:**
  ```bash
  docker build -t rickmorty-api .
  docker run -p 3001:3001 rickmorty-api
  ```

---

### Desafío 6 (`pipeline`) — GitHub Actions CI/CD
* Crear el archivo `.github/workflows/ci-cd.yml` con los siguientes 3 jobs:
  1. **`test`**: Ejecuta `mvn clean test` (corre en `push` y `pull_request`).
  2. **`build`**: Depende de `test` (`needs: test`). Ejecuta `mvn package -DskipTests`.
  3. **`docker-build`**: Depende de `build` (`needs: build`). Construye la imagen Docker únicamente cuando se hace merge/push a `develop`:
     ```yaml
     if: github.ref == 'refs/heads/develop' && github.event_name == 'push'
     ```
* **Verificación en GitHub:**
  * Al abrir un Pull Request hacia `develop`, deben ejecutarse `test` y `build`, mientras `docker-build` aparece como *skipped*.
  * Al aprobar y hacer Merge en `develop`, los 3 jobs deben ejecutarse y terminar en verde.

---

## Checklist de Auto-Evaluación

- [ ] `main` contiene únicamente el proyecto Spring Boot vacío.
- [ ] `develop` compila y pasa `mvn clean test` antes de crear las ramas de desafíos.
- [ ] Todos los endpoints manejan correctamente respuestas `404` o `204` sin lanzar excepciones 500.
- [ ] El `Dockerfile` levanta la app en el puerto `3001` y todos los endpoints responden correctamente.
- [ ] El pipeline pasa en verde tanto en Pull Request como en Merge a `develop`.