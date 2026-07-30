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

```bash

```

```bash

```

```mermaid
```

