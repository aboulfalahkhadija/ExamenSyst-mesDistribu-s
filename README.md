# Examen Systèmes Distribués & DevOps

## Description du Projet
Système distribué basé sur les micro-services utilisant une architecture orientée événements (EDA) conforme aux patterns **CQRS** (Command Query Responsibility Segregation) et **Event Sourcing**. L'application assure la gestion de clients, de catalogues de produits et de commandes.

---

## 1. Architecture Technique

L'architecture globale de l'application repose sur les composants suivants :
* **Spring Cloud Gateway** : Point d'entrée unique de l'ensemble des requêtes (Reverse Proxy & Load Balancing).
* **Eureka Discovery Service** : Annuaire de services pour l'enregistrement et la découverte dynamique des instances.
* **Axon Server** : Event Store centralisé et bus de messages (CommandBus, EventBus, QueryBus) pour l'implémentation de CQRS et de l'Event Sourcing.
* **Apache Kafka** : Broker d'événements pour la communication asynchrone inter-services et le streaming temps réel.
* **Microservices Métier** (Customer-Service, Inventory-Service, Order-Service) :
  * **Partie Command (Write Model)** : Traitement des commandes métier, validation des règles de gestion via les agrégats Axon, génération et persistance des événements dans l'Event Store.
  * **Partie Query (Read Model)** : Écoute des événements via des Event Handlers pour alimenter des bases de données de lecture (MySQL) optimisées pour les requêtes.
* **Analytics Service** : Traitement et calcul en temps réel de métriques sur les commandes à l'aide de **Kafka Streams** (fenêtre de 5 secondes).
* **Sécurité** : Serveur d'authentification et d'autorisation basé sur **Keycloak** (OpenID Connect / OAuth2 / JWT).
* **Frontend** : Application cliente (Angular) consommant les APIs REST via la Gateway.

```mermaid
flowchart TB
    Client["Client / Frontend (Angular)"]

    subgraph Socle["Services Techniques"]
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
            CS_DB[("MySQL Customer DB")]
        end

        subgraph IS["Inventory Service (:8082)"]
            IS_CMD["Command (Aggregate)"]
            IS_QRY["Query (Projection)"]
            IS_DB[("MySQL Inventory DB")]
        end

        subgraph OS["Order Service (:8083)"]
            OS_CMD["Command (Aggregate)"]
            OS_QRY["Query (Projection)"]
            OS_DB[("MySQL Order DB")]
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

Le modèle de données métier est décomposé en entités principales, en cohérence avec les frontières de chaque microservice :

```mermaid
classDiagram
    direction TB

    %% Customer Service
    class Customer {
        +String id
        +String name
        +String address
        +String email
        +String phone
    }

    %% Inventory Service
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

    %% Order Service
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

### Découplage CQRS par Microservice :
1. **Commands (Modèle d'écriture)** :
   * `CreateCustomerCommand`, `UpdateCustomerCommand`
   * `CreateCategoryCommand`, `CreateProductCommand`, `UpdateProductStockCommand`
   * `CreateOrderCommand`, `ChangeOrderStatusCommand`
2. **Events (Événements du domaine stockés dans Axon Server)** :
   * `CustomerCreatedEvent`, `CustomerUpdatedEvent`
   * `CategoryCreatedEvent`, `ProductCreatedEvent`, `ProductStockUpdatedEvent`
   * `OrderCreatedEvent`, `OrderStatusChangedEvent`
3. **Queries (Modèle de lecture)** :
   * `GetAllCustomersQuery`, `GetCustomerByIdQuery`
   * `GetAllProductsQuery`, `GetProductByIdQuery`, `GetProductsByCategoryQuery`
   * `GetAllOrdersQuery`, `GetOrderByIdQuery`, `GetOrdersByCustomerQuery`
