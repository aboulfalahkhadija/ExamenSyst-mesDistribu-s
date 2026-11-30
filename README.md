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

Pour lancer l'intégralité du système distribué :
```bash
docker compose up --build -d
```

### URLs d'accès aux services :
* **Frontend Angular** : `http://localhost:4200`
* **Spring Cloud Gateway** : `http://localhost:8888`
* **Eureka Dashboard** : `http://localhost:8761`
* **Axon Server Dashboard** : `http://localhost:8024`
* **Keycloak Admin Console** : `http://localhost:8080` (admin / admin)
* **Kafka Streams Analytics SSE** : `http://localhost:8888/analytics/stream`

---

## 5. Tests et Captures d'Écran

Cette section présente les résultats des tests fonctionnels et d'intégration validant chaque étape du sujet.

### 5.1 Déploiement des Conteneurs Docker
Vérification de l'état de démarrage des conteneurs :
```bash
docker ps
```
![Conteneurs Docker en cours d'exécution](screens/01-docker-ps.png)

---

### 5.2 Enregistrement des Services sur Eureka Discovery
Consultation du dashboard Eureka (`http://localhost:8761`) :
![Dashboard Eureka](screens/02-eureka-dashboard.png)

---

### 5.3 Axon Server (Event Store & Command Bus)
Visualisation des microservices connectés et des événements stockés dans l'Event Store d'Axon Server (`http://localhost:8024`) :
![Axon Server Dashboard](screens/03-axon-dashboard.png)
![Axon Event Store](screens/04-axon-event-store.png)

---

### 5.4 Keycloak (Sécurité OAuth2 / OpenID Connect)
Interface d'administration de Keycloak avec le realm `distributed-realm`, les clients et les utilisateurs :
![Keycloak Realm et Utilisateurs](screens/05-keycloak-realm.png)

---

### 5.5 Tests du micro-service Customer-Service (CQRS & Base MySQL)
* Création d'un client (Command) et consultation (Query).
* Vérification de la projection dans la table `customers` de MySQL (`mysql-customers`).
![Test Customer Service Postman](screens/06-customer-postman.png)
![Table MySQL Customers](screens/07-customer-mysql.png)

---

### 5.6 Tests du micro-service Inventory-Service (Catégories et Produits)
* Création de catégories et de produits avec vérification des 4 états métier (`DISPONIBLE`, `RUPTURE`, `PRODUCTION`, `ABANDON`).
![Test Inventory Postman](screens/08-inventory-postman.png)
![Table MySQL Products](screens/09-inventory-mysql.png)

---

### 5.7 Tests du micro-service Order-Service et Pont Kafka
* Création d'une commande avec lignes d'articles et calcul automatique du montant total.
* Vérification de la publication dans le topic Kafka `orders-topic`.
![Test Order Creation](screens/10-order-postman.png)
![Kafka Topic Orders](screens/11-kafka-topic-orders.png)

---

### 5.8 Real-time Analytics avec Kafka Streams (Fenêtre de 5s)
* Logs du microservice `analytics-service` montrant le calcul continu par fenêtre de 5 secondes.
* Flux SSE reçu en temps réel (`/analytics/stream`).
![Logs Kafka Streams Analytics](screens/12-kafka-streams-logs.png)
![Flux SSE Analytics](screens/13-analytics-sse-stream.png)

---

### 5.9 Application Frontend Angular
* Gestion des clients :
![Frontend Clients](screens/14-frontend-customers.png)
* Gestion du catalogue de produits et catégories :
![Frontend Inventaire](screens/15-frontend-inventory.png)
* Passation et suivi des commandes :
![Frontend Commandes](screens/16-frontend-orders.png)
* Dashboard d'Analytics temps réel (Fenêtre 5s) :
![Frontend Dashboard Analytics](screens/17-frontend-analytics.png)
