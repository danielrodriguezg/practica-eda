# Patrón Saga con Spring Boot y Kafka

**Realizado por Daniel Alejandro Rodriguez Gomez**

Este proyecto es una implementación práctica del **Patrón Saga** utilizando **Spring Boot** y **Apache Kafka**. El objetivo es demostrar cómo manejar **transacciones distribuidas** en una arquitectura de microservicios basada en eventos.

## 🚀 **Características principales**
- Implementación del **Patrón Saga** (Coreografiada).
- Uso de **Kafka** como sistema de mensajería para la comunicación entre servicios.
- Manejo de **errores y compensaciones** para garantizar la consistencia de los datos.
- Ejemplo práctico de un sistema de pedidos en línea con los siguientes servicios:
  - **CompanyMessageBroker**: Envia ordenes recibidas por usuarios en el broker de mensajeria.
  - **CompanyClient**: Obtiene las ordenes enviadas por los usuarios al broker de mensajeria.

## 🛠 **Tecnologías utilizadas**
- **Java**: Lenguaje de programación.
- **Spring Boot**: Framework principal para la construcción de microservicios.
- **Apache Kafka**: Broker de mensajes para la comunicación asíncrona.
- **Spring Cloud Stream**: Integración de Kafka con Spring Boot.
- **PostgreSQL**: Base de datos SQL con el modelo de datos del Broker.
- **Lombok**: Para reducir el código boilerplate.
- **MongoDB**: Base de datos NoSQL con el modelo de datos del cliente.
- **Docker**: plataforma de software que permite crear, probar, implementar, actualizar y gestionar aplicaciones en contenedores.


## 📂 **Estructura del proyecto**
El proyecto está dividido en los siguientes módulos:
1. **docker**: Directorio con los docker compose del producer (CompanyMessageBroker) y consumer (CompanyClient).
2. **microservices**: Microservicios para la implementacion del broker de mensajeria y el cliente que obtiene los mensajes de las ordenes de compra. Se componen de CompanyClient y CompanyMessageBroker.
3. **mongo**: Directorio con los scripts de la base de datos NoSQL del cliente (CompanyClient).
4. **postgres**: Directorio con los scripts SQL de la base de datos con el modelo de datos de Broker de mensajeria (CompanyMessageBroker).
5. **Diagrama de arquitectura sencilla.png**: Contiene el diagrama de componentes del proyecto.
6. **Librerias en Spring Boot Initializr - consumer.png**: Contiene las dependencias usadas para crear el proyecto del cliente (CompanyClient) usando Spring Boot.
7.  **Librerias en Spring Boot Initializr - producer.png**: Contiene las dependencias usadas para crear el proyecto del Broker de mensajeria (CompanyMessageBroker) usando Spring Boot.
8.  **Links utiles EDA.md**: Contiene Links utiles para estudiar mas a fondo los temas tocados en los videos.

## 🚀 **Cómo ejecutar el proyecto**

### **Requisitos previos**
- JDK 17 (Gradle 8.13 no arranca con versiones muy nuevas, como la 27).
- Docker.
- Git.
- IntelliJ Community (o Ultimate en caso que tengas licencia paga).

### **Pasos para ejecutar**
1. Clona el repositorio:
   ```bash
   git clone https://github.com/danielrodriguezg/practica-eda
   cd practica-eda
   ```
2. Levanta Postgres, Kafka y Mongo (las tablas se crean solas la primera vez):
   ```bash
   docker compose -f docker/producer/docker-compose.yaml up -d
   docker compose -f docker/consumer/docker-compose.yml up -d
   ```
3. Arranca cada microservicio en su propia terminal:
   ```bash
   cd microservices/CompanyMessageBroker/eda && ./gradlew bootRun
   ```
   ```bash
   cd microservices/CompanyClient/eda && ./gradlew bootRun
   ```
4. Crea órdenes y mira cómo termina la saga en Postgres y en Mongo:
   ```bash
   curl -X POST localhost:8090/orders -H 'Content-Type: application/json' -d '{"amount": 500}'   # se confirma
   curl -X POST localhost:8090/orders -H 'Content-Type: application/json' -d '{"amount": 5000}'  # se rechaza y se cancela
   docker exec postgres psql -U admin practicando-eda -c 'select * from purchase_order'
   docker exec mongodb mongosh -u root -p root --quiet --eval 'db.getSiblingDB("practicando-eda-mongo").orders.find()'
   ```

### **Flujo de la saga**
`POST /orders` → `OrderService` guarda la orden y el evento en Postgres (misma transacción) → `OrderEventPublisher` (**producer**) envía el evento a `orders-topic` y lo borra de `outbox_event` → `OrderEventListener` (**consumer**) lo recibe → `OrderService` acepta la orden (monto hasta 1000) o la rechaza, y lo guarda en Mongo → la respuesta viaja por `orders-result-topic` → `OrderSaga` en CompanyMessageBroker deja la orden en `CONFIRMED` o la compensa dejándola en `CANCELLED`.

Si tu base de Postgres se creó antes de que existiera `amount`, agrega la columna:
```bash
docker exec postgres psql -U admin practicando-eda -c 'ALTER TABLE purchase_order ADD COLUMN IF NOT EXISTS amount NUMERIC NOT NULL DEFAULT 0'
```

### **Videos y canales**
- Canal de YouTube: https://www.youtube.com/@hustlebones16
- Canal de Twitch: https://www.twitch.tv/hustlebones16
- Video con la explicación teórica: https://www.youtube.com/watch?v=0fat8nAsntg&t=1315s
