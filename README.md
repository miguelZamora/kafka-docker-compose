# Proyecto Spring Boot + Kafka

Este repositorio contiene dos componentes principales:

1. **kafka-server-docker**  
   Configuración de **Apache Kafka** y **Zookeeper** mediante `docker-compose`.  
   Aquí se define el entorno de mensajería que se instalará en las máquinas locales.

2. **spring-producer-kafka**  
   Aplicación **Spring Boot** que actúa como **Producer**.  
   Expone una API REST (`/lyrics`) que permite crear canciones y publicarlas en un tópico de Kafka.

---

## 🚀 Requisitos

- [Docker Desktop](ca://s?q=Instalar_Docker_Desktop_en_Windows o linux es igual)  
- [Java 17+](ca://s?q=Instalar_Java_17)  
- [Maven](ca://s?q=Instalar_Maven) o Gradle

---

## ⚙️ Instalación y ejecución

### 1. Levantar Kafka con Docker
Dentro de la carpeta `kafka-server-docker`:

```bash
docker-compose up -d
```

Esto iniciará:

Kafka en localhost:9092

2. Ejecutar la aplicación Spring Boot
Dentro de la carpeta spring-producer-kafka:

```bash
bash
# 1. Limpia el proyecto
mvn clean

# 2. Compila
mvn compile

# 3. Ejecuta
mvn spring-boot:run


```


Prueba tu API REST en:

```bash
http://localhost:8080/lyrics
```

📡 Endpoints principales
POST /lyrics  
Envía un objeto JSON con la letra de una canción.


Crear una canción (POST)

```bash
curl -X POST http://localhost:8080/api/lyrics \
  -H "Content-Type: application/json" \
  -d "{
    \"title\": \"Bohemian Rhapsody\",
    \"artist\": \"Queen\",
    \"album\": \"A Night at the Opera\",
    \"lyrics\": \"Is this the real life? Is this just fantasy?\",
    \"genre\": \"Rock\",
    \"year\": 1975,
    \"language\": \"English\"
  }"
```

Obtener todas (GET)

```bash

curl -X GET http://localhost:8080/api/lyrics


```

Buscar por artista (GET)

```bash

curl -X GET "http://localhost:8080/api/lyrics/artist/Queen"

```


El mensaje se publica en el tópico songs-topic de Kafka.

Estructura del proyecto

```Código
.
├── kafka-server-docker
│   └── docker-compose.yml
├── spring-producer-kafka
│   └── src/main/java/com/example/kafka
├── .gitignore
└── README.md
```




Diagrama de Flujo REST Completo

```mermaid
sequenceDiagram
    actor Usuario
    participant Curl as cURL / Postman
    participant Controller as LyricsController
    participant Service as LyricsService
    participant Repository as LyricsRepository
    participant DB as Base de Datos H2
    participant Kafka as Kafka (lyrics-topic)

    Usuario->>Curl: Envía POST /api/lyrics con JSON
    Curl->>Controller: HTTP Request (JSON)
    
    Controller->>Controller: @PostMapping recibe la petición
    Controller->>Controller: @RequestBody convierte JSON → SongLyrics
    Controller->>Service: createLyrics(songLyrics)
    
    Service->>Service: log.info("Guardando letras...")
    Service->>Repository: findByTitleIgnoreCaseAndArtistIgnoreCase()
    Repository->>DB: SELECT * FROM song_lyrics WHERE...
    DB-->>Repository: Optional<SongLyrics>
    Repository-->>Service: Optional<SongLyrics>
    
    alt Canción ya existe
        Service->>Service: log.warn("Ya existen letras...")
        Service->>Service: songLyrics.setId(existing.get().getId())
    end
    
    Service->>Repository: save(songLyrics)
    Repository->>DB: INSERT / UPDATE INTO song_lyrics
    DB-->>Repository: SongLyrics guardado
    Repository-->>Service: SongLyrics con ID
    
    Service->>Kafka: kafkaTemplate.send(lyricsTopic, saved)
    Kafka-->>Service: Confirmación (async)
    Service->>Service: log.info("Mensaje enviado a Kafka")
    
    Service-->>Controller: SongLyrics guardado
    Controller-->>Curl: ResponseEntity (201 CREATED + JSON)
    Curl-->>Usuario: Respuesta JSON con la canción creada

```

Diagrama de Componentes del Proyecto


```mermaid
graph TB
    subgraph "Cliente"
        A[Usuario]
        B[cURL / Postman]
    end

    subgraph "Spring Boot Application"
        subgraph "Capa de Presentación"
            C[LyricsController]
            D[Endpoints REST]
        end

        subgraph "Capa de Negocio"
            E[LyricsService]
            F[Validación y Lógica]
        end

        subgraph "Capa de Persistencia"
            G[LyricsRepository]
            H[H2 Database]
        end

        subgraph "Integración"
            I[Kafka Producer]
            J[Kafka Topic: lyrics-topic]
        end
    end

    A -->|Envía JSON| B
    B -->|POST /api/lyrics| C
    C -->|Inyecta| D
    
    D -->|Llama a| E
    E -->|Guarda| F
    E -->|Consulta| G
    G -->|Operaciones CRUD| H
    H -->|Devuelve datos| G
    G -->|Devuelve| E
    E -->|Publica mensaje| I
    I -->|Envia| J
    E -->|Devuelve respuesta| D
    D -->|Devuelve| C
    C -->|Devuelve JSON| B
    B -->|Muestra| A

```

Flujo de Datos con Kafka

```bash
flowchart LR
    A[Cliente] -->|POST /api/lyrics| B[LyricsController]
    B -->|SongLyrics| C[LyricsService]
    
    C -->|saveLyrics| D[ H2 Database ]
    C -->|kafkaTemplate.send| E[Kafka Producer]
    
    E -->|Mensaje| F[Topic: lyrics-topic]
    
    D -->|Canción guardada| C
    C -->|201 CREATED + JSON| A
    
    F -->|Mensaje disponible| G[Consumidor<br/><i>Próximo paso</i>]
    
    style F fill:#f9f,stroke:#333,stroke-width:2px
    style G fill:#bbf,stroke:#333,stroke-width:2px
    style D fill:#bfb,stroke:#333,stroke-width:2px

```

Arquitectura de Capas (Vista Estructura)

```mermaid
graph TD
    Client[Cliente HTTP] --> Controller[LyricsController]
    Controller --> Service[LyricsService]
    Service --> Repository[LyricsRepository]
    Repository --> H2[(H2 Database)]
    Service --> Kafka[Kafka Producer]
    Kafka --> Topic[lyrics-topic]

```



Diagrama de Secuencia - Creación de Canción (Detallado)

```mermaid
sequenceDiagram
    participant U as Usuario
    participant C as cURL
    participant Ctrl as LyricsController
    participant S as LyricsService
    participant R as LyricsRepository
    participant DB as H2 Database
    participant K as Kafka

    U->>C: curl -X POST /api/lyrics
    C->>Ctrl: POST /api/lyrics (JSON)
    activate Ctrl
    
    Ctrl->>Ctrl: @RequestBody → SongLyrics
    Ctrl->>S: saveLyrics(songLyrics)
    activate S
    
    S->>S: log.info("Guardando...")
    S->>R: findByTitleIgnoreCaseAndArtistIgnoreCase()
    activate R
    
    R->>DB: SELECT * FROM song_lyrics...
    DB-->>R: Optional<SongLyrics>
    R-->>S: Optional (existente o vacío)
    deactivate R
    
    alt Si existe
        S->>S: songLyrics.setId(existing.get().getId())
        S->>S: log.warn("Actualizando...")
    end
    
    S->>R: save(songLyrics)
    activate R
    R->>DB: INSERT/UPDATE
    DB-->>R: SongLyrics guardado
    R-->>S: SongLyrics con ID
    deactivate R
    
    S->>K: kafkaTemplate.send(lyricsTopic, saved)
    activate K
    K-->>S: Future (async)
    deactivate K
    
    S->>S: log.info("Mensaje enviado a Kafka")
    S-->>Ctrl: SongLyrics guardado
    deactivate S
    
    Ctrl-->>C: 201 CREATED + JSON
    deactivate Ctrl
    C-->>U: Respuesta JSON
```

# 🎵 Lyrics Service API

## 📋 Endpoints Disponibles

| Método | URL | Descripción |
|--------|-----|-------------|
| `POST` | `/api/lyrics` | Crear una nueva canción |
| `GET` | `/api/lyrics` | Obtener todas las canciones |
| `GET` | `/api/lyrics/{id}` | Obtener una canción por ID |
| `GET` | `/api/lyrics/artist/{artist}` | Buscar canciones por artista |
| `GET` | `/api/lyrics/search/title` | Buscar canciones por título |
| `GET` | `/api/lyrics/search/keyword` | Buscar canciones por palabra clave en la letra |
| `GET` | `/api/lyrics/genre/{genre}` | Buscar canciones por género |
| `GET` | `/api/lyrics/recent` | Obtener las 10 canciones más recientes |
| `DELETE` | `/api/lyrics/{id}` | Eliminar una canción por ID |
| `GET` | `/api/lyrics/count` | Contar el total de canciones |

## 🚀 Ejemplos de Uso

### Crear una canción (POST)
```bash
curl -X POST http://localhost:8080/api/lyrics \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Bohemian Rhapsody",
    "artist": "Queen",
    "album": "A Night at the Opera",
    "lyrics": "Is this the real life?",
    "genre": "Rock",
    "year": 1975,
    "language": "English"
  }'
```


