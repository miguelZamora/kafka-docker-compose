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
mvn clean install 
mvn spring-boot:run
```


La API quedará disponible en:
http://localhost:8080/lyrics

📡 Endpoints principales
POST /lyrics  
Envía un objeto JSON con la letra de una canción.
Ejemplo:

```bash
json
{
  "title": "Mi canción",
  "author": "Miguel",
  "content": "Esta es la letra..."
}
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

