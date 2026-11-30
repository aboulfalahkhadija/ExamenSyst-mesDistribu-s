# Examen Systèmes Distribués & DevOps

## Description du Projet
Système distribué basé sur les micro-services utilisant une architecture orientée événements (EDA) conforme aux patterns **CQRS** (Command Query Responsibility Segregation) et **Event Sourcing**. L'application assure la gestion de clients, de catalogues de produits et de commandes avec analyse temps réel via Kafka Streams.

---

## 1. Architecture Technique

L'architecture globale de l'application repose sur les composants suivants :
* **Spring Cloud Gateway** (`:8888`) : Point d'entrée unique de l'ensemble des requêtes (Reverse Proxy & Load Balancing).
* **Eureka Discovery Service** (`:8761`) : Annuaire de services pour l'enregistrement et la découverte dynamique des instances.
* **Axon Server** (`:8024` HTTP / `:8124` gRPC) : Event Store centralisé et bus de messages (CommandBus, EventBus, QueryBus) pour l'implémentation de CQRS et de l'Event Sourcing.
* **Apache Kafka** (`:9092`) : Broker d'événements pour la communication asynchrone inter-services et le streaming temps réel.
* **Microservices Métier** :
  * **Customer-Service** (`:8081`) : Gestion des clients (Parties Command & Query).
  * **Inventory-Service** (`:8082`) : Gestion des catégories et produits avec suivi des états (Disponible, Rupture, Production, Abandon).
  * **Order-Service** (`:8083`) : Gestion des commandes, calcul des totaux, cycle de vie et publication des événements sur Kafka.
* **Analytics Service** (`:8084`) : Traitement et calcul en temps réel à l'aide de **Kafka Streams** (fenêtre glissante de 5 secondes sur le nombre et montant total des commandes).
* **Sécurité Keycloak** (`:8080`) : Serveur d'authentification et d'autorisation basé sur OpenID Connect / OAuth2 / JWT.
* **Frontend Angular** (`:4200`) : Application cliente consommant les APIs REST via la Gateway.

```mermaid
flowchart TB
    Client["Client / Frontend Angular (:4200)"]

    subgraph Socle["Services Techniques & Sécurité"]
        GW["Spring Cloud Gateway (:8888)"]
        EUR["Eureka Service Discovery (:8761)"]
        KC["Keycloak Auth Server (:8080)"]
    end

    subgraph Messaging["Message & Event Brokers"]
        AXON["Axon Server (:8124 / :8024)\n(Command Bus / Event Store / Query Bus)"]
        KAFKA["Apache Kafka (:9092)"]
    end

    subgraph Services["Microservices Métier (CQRS / Event Sourcing)"]
        subgraph CS["Customer Service (:8081)"]
            CS_CMD["Command (Aggregate)"]
            CS_QRY["Query (Projection)"]
            CS_DB[("MySQL Customer DB :3307")]
        end

        subgraph IS["Inventory Service (:8082)"]
            IS_CMD["Command (Aggregate)"]
            IS_QRY["Query (Projection)"]
            IS_DB[("MySQL Inventory DB :3308")]
        end

        subgraph OS["Order Service (:8083)"]
            OS_CMD["Command (Aggregate)"]
            OS_QRY["Query (Projection)"]
            OS_DB[("MySQL Order DB :3309")]
        end
    end

    subgraph Streaming["Analyse Temps Réel"]
        KST["Order Analytics Service (:8084)\nKafka Streams (Fenêtre 5s)"]
    end

    Client --> GW
    GW --> EUR
    GW --> CS
    GW --> IS
    GW --> OS
    GW --> KST

    CS_CMD --> AXON
    AXON --> CS_QRY
    CS_QRY --> CS_DB

    IS_CMD --> AXON
    AXON --> IS_QRY
    IS_QRY --> IS_DB

    OS_CMD --> AXON
    AXON --> OS_QRY
    OS_QRY --> OS_DB

    OS_CMD -.->|Événements Commande| KAFKA
    KAFKA --> KST
```

---

## 2. Diagramme de Classes Global

```mermaid
classDiagram
    direction TB

    class Customer {
        +String id
        +String name
        +String address
        +String email
        +String phone
    }

    class Category {
        +String id
        +String name
        +String description
        +List~Product~ products
    }

    class Product {
        +String id
        +String name
        +double price
        +int stockQuantity
        +ProductStatus status
        +Category category
    }

    class ProductStatus {
        <<enumeration>>
        DISPONIBLE
        RUPTURE
        PRODUCTION
        ABANDON
    }

    class Order {
        +String id
        +Date orderDate
        +Date deliveryDate
        +String deliveryAddress
        +OrderStatus status
        +String customerId
        +List~OrderLineItem~ lineItems
        +double totalAmount
    }

    class OrderLineItem {
        +String id
        +String productId
        +int quantity
        +double unitPrice
        +double discount
    }

    class OrderStatus {
        <<enumeration>>
        CREE
        ACTIVEE
        ABANDONNEE
        EN_PREPARATION
        EXPEDIEE
        LIVREE
    }

    Category "1" *-- "0..*" Product : regroupe
    Product --> ProductStatus : possède
    Order "1" *-- "1..*" OrderLineItem : contient
    Order --> OrderStatus : état
    Order ..> Customer : référence (customerId)
    OrderLineItem ..> Product : référence (productId)
```

---

## 3. Sécurité (Keycloak OAuth2 / OIDC)

* **Realm** : `distributed-realm`
* **Clients configurés** :
  * `angular-client` (Public client pour le SPA)
  * `gateway-client` (Confidential client)
* **Utilisateurs de test** :
  * `admin` / `admin` (Rôles: `ADMIN`, `USER`)
  * `user1` / `1234` (Rôle: `USER`)
* Les requêtes de consultation (`GET`) sont autorisées et les commandes de mutation (`POST`, `PUT`, `DELETE`) exigent un token Bearer JWT valide émis par Keycloak.

---

## 4. Déploiement avec Docker Compose

Pour compiler l'ensemble des modules Spring Boot :
```bash
mvn clean package -DskipTests
```

Pour lancer l'intégralité du système distribué (Middleware, Bases de données, Microservices, Keycloak et Frontend) :
```bash
docker compose up --build -d
```

### URLs d'accès :
* **Frontend Angular** : `http://localhost:4200`
* **Spring Cloud Gateway** : `http://localhost:8888`
* **Eureka Dashboard** : `http://localhost:8761`
* **Axon Server Dashboard** : `http://localhost:8024`
* **Keycloak Admin Console** : `http://localhost:8080` (admin / admin)
* **Kafka Streams Analytics SSE** : `http://localhost:8888/analytics/stream`
