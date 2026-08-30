
# Restaurant Kitchen Order System

## Description

A Spring Boot REST API for managing restaurant kitchen orders, kitchen stations, order items, preparation workflow, order status, and kitchen order history.

The system models a real-world restaurant kitchen workflow where orders are received, assigned to kitchen stations, prepared, marked ready, or cancelled.

The project focuses on enum-based state management, transaction management, REST API design, JPA entity relationships, DTOs, validation, custom repository queries, JPA auditing, PostgreSQL, and global exception handling.

---

# Features

- Receive Orders
- Create Order Items
- View Orders
- Assign Kitchen Station
- Manage Kitchen Stations
- Activate Kitchen Stations
- Deactivate Kitchen Stations
- Update Preparation Status
- Start Order Preparation
- Mark Order Ready
- Cancel Orders
- Kitchen Order History
- Filter Orders by Status
- Pagination
- Sorting
- Enum State Management
- Controlled State Transitions
- Custom Repository Queries
- JPQL
- `JOIN FETCH`
- DTO Pattern
- Jakarta Validation
- Transaction Management
- JPA Auditing
- PostgreSQL Persistence
- Global Exception Handling
- Business Rule Validation

---

# Concepts Learned

- Spring Boot REST APIs
- Spring Web
- Spring Data JPA
- Entity Relationships
- `@OneToMany`
- `@ManyToOne`
- DTO Pattern
- Request DTOs
- Response DTOs
- Jakarta Validation
- `@Valid`
- `@NotBlank`
- `@NotNull`
- `@NotEmpty`
- `@Min`
- Service Layer
- Repository Layer
- Business Logic
- Enum State Management
- State Machine Design
- Custom Repository Queries
- JPQL
- `@Query`
- `JOIN FETCH`
- Pagination
- `Page`
- `Pageable`
- Sorting
- Transaction Management
- `@Transactional`
- JPA Auditing
- `@EnableJpaAuditing`
- `@CreatedDate`
- `@LastModifiedDate`
- `@MappedSuperclass`
- `AuditingEntityListener`
- PostgreSQL
- REST API Design
- Global Exception Handling
- Business Rule Validation

---

# Technologies

- Java 17
- Spring Boot
- Spring Web
- Spring Data JPA
- PostgreSQL
- Maven
- Lombok
- Jakarta Validation

---

# Package

```text
com.restaurant
````

---

# Project Structure

```text
src/main/java/com/restaurant
│
├── controller
│   ├── GlobalExceptionHandler.java
│   ├── KitchenOrderController.java
│   └── KitchenStationController.java
│
├── dto
│   ├── KitchenOrderRequest.java
│   ├── KitchenOrderResponse.java
│   ├── KitchenStationRequest.java
│   ├── KitchenStationResponse.java
│   ├── OrderItemRequest.java
│   └── OrderItemResponse.java
│
├── entity
│   ├── AuditableEntity.java
│   ├── KitchenOrder.java
│   ├── KitchenStation.java
│   └── OrderItem.java
│
├── enums
│   ├── OrderStatus.java
│   └── StationType.java
│
├── repository
│   ├── KitchenOrderRepository.java
│   ├── KitchenStationRepository.java
│   └── OrderItemRepository.java
│
├── service
│   ├── KitchenOrderService.java
│   └── KitchenStationService.java
│
└── RestaurantKitchenOrderSystemApplication.java
```

---

# Architecture

```text
Client
   ↓
Controller
   ↓
DTO + Validation
   ↓
Service
   ↓
Repository
   ↓
PostgreSQL
```

For order status management:

```text
Client
   ↓
Business Operation
   ↓
Service Layer
   ↓
Validate Current State
   ↓
Allowed?
   ├── YES → Update State → Save
   └── NO  → Exception
```

---

# Entity Relationships

```text
KitchenStation
      │
      │ 1:N
      ↓
KitchenOrder
      │
      │ 1:N
      ↓
OrderItem
```

---

# Relationship Summary

## KitchenStation → KitchenOrder

One kitchen station can handle many orders.

```text
KitchenStation 1 ─────── N KitchenOrder
```

Implemented using:

```java
@OneToMany
```

and:

```java
@ManyToOne
```

---

## KitchenOrder → OrderItem

One kitchen order can contain multiple items.

```text
KitchenOrder 1 ─────── N OrderItem
```

Implemented using:

```java
@OneToMany(
    cascade = CascadeType.ALL,
    orphanRemoval = true
)
```

This means order items belong to the order lifecycle.

---

# Entity Details

## KitchenStation

```text
id
name
type
active
orders
createdAt
updatedAt
```

---

## KitchenOrder

```text
id
orderNumber
customerName
status
station
items
createdAt
updatedAt
```

---

## OrderItem

```text
id
itemName
quantity
order
createdAt
updatedAt
```

---

# Order Status

The project uses:

```text
PENDING
PREPARING
READY
CANCELLED
```

---

# Station Type

Kitchen stations use:

```text
GRILL
FRYER
PIZZA
DESSERT
SALAD
BEVERAGE
GENERAL
```

---

# Order State Machine

The main workflow is:

```text
PENDING
   │
   ├────────────→ CANCELLED
   │
   ↓
PREPARING
   │
   ├────────────→ CANCELLED
   │
   ↓
READY
```

---

# Valid State Transitions

```text
PENDING → PREPARING      ✓
PENDING → CANCELLED      ✓

PREPARING → READY        ✓
PREPARING → CANCELLED    ✓
```

---

# Invalid State Transitions

```text
READY → PENDING           ✗
READY → PREPARING         ✗
READY → CANCELLED         ✗

CANCELLED → PENDING       ✗
CANCELLED → PREPARING     ✗
CANCELLED → READY         ✗

PENDING → READY           ✗
```

---

# Why Enum State Management?

Instead of using:

```java
private String status;
```

the project uses:

```java
@Enumerated(EnumType.STRING)
private OrderStatus status;
```

This restricts the status to predefined values:

```text
PENDING
PREPARING
READY
CANCELLED
```

This prevents invalid arbitrary values such as:

```text
"finished"
"done"
"cooking_now"
"abc"
```

---

# Controlled Status Operations

The project intentionally does not expose:

```text
PUT /api/orders/{id}/status
```

with an arbitrary status in the request.

Instead, the API provides business operations:

```text
PUT /api/orders/{orderId}/start
PUT /api/orders/{orderId}/ready
PUT /api/orders/{orderId}/cancel
```

The service layer determines whether the operation is allowed.

This is a safer REST API design for workflow-based systems.

---

# Business Rules

* Order number must be unique.
* Order number is required.
* Customer name is required.
* Every order must contain at least one item.
* Item name is required.
* Quantity must be at least 1.
* Kitchen station name must be unique.
* Station type is required.
* An inactive station cannot receive an order.
* A cancelled order cannot be prepared.
* A cancelled order cannot be marked ready.
* A ready order cannot change status.
* A cancelled order cannot change status.
* A station must be assigned before preparation starts.
* Only pending orders can start preparation.
* Only preparing orders can be marked ready.
* Pending or preparing orders can be cancelled.
* Duplicate order numbers are rejected.

---

# DTO Pattern

The project separates API models from database entities.

## Request DTOs

```text
KitchenOrderRequest
OrderItemRequest
KitchenStationRequest
```

## Response DTOs

```text
KitchenOrderResponse
OrderItemResponse
KitchenStationResponse
```

---

# Order Request Example

```json
{
  "orderNumber": "ORD-001",
  "customerName": "Aman",
  "items": [
    {
      "itemName": "Chicken Burger",
      "quantity": 2
    },
    {
      "itemName": "French Fries",
      "quantity": 1
    }
  ]
}
```

---

# Validation

The project uses Jakarta Validation.

Examples:

```java
@NotBlank
```

```java
@NotNull
```

```java
@NotEmpty
```

```java
@Min(1)
```

Nested items are also validated using:

```java
@Valid
```

---

# Transaction Management

Business operations are handled using:

```java
@Transactional
```

Example station assignment:

```text
Find Order
    ↓
Find Station
    ↓
Validate Station
    ↓
Validate Order State
    ↓
Assign Station
    ↓
Save Order
```

Preparation:

```text
Find Order
    ↓
Validate State
    ↓
Check Station
    ↓
Change Status
    ↓
Save Order
```

Mark Ready:

```text
Find Order
    ↓
Validate State
    ↓
Change Status
    ↓
Save Order
```

Cancellation:

```text
Find Order
    ↓
Validate State
    ↓
Change Status
    ↓
Save Order
```

---

# Why Transactions Matter

A business operation may involve several database operations.

For example:

```text
Find Order
+
Find Station
+
Validate
+
Update Order
+
Save
```

These operations should behave as one business transaction.

If an operation fails, the transaction can be rolled back rather than leaving partially completed data.

---

# Custom Repository Queries

The project uses custom repository queries with `@Query`.

Example:

```java
@Query("""
        SELECT DISTINCT o
        FROM KitchenOrder o
        LEFT JOIN FETCH o.station
        LEFT JOIN FETCH o.items
        WHERE o.id = :orderId
        """)
Optional<KitchenOrder> findOrderWithDetails(
        Long orderId
);
```

This retrieves:

```text
KitchenOrder
    +
KitchenStation
    +
OrderItems
```

together.

---

# Orders by Status Query

```java
@Query("""
        SELECT DISTINCT o
        FROM KitchenOrder o
        LEFT JOIN FETCH o.station
        WHERE o.status = :status
        ORDER BY o.createdAt ASC
        """)
Page<KitchenOrder> findOrdersByStatusOrdered(
        OrderStatus status,
        Pageable pageable
);
```

This allows the application to retrieve kitchen orders according to their workflow state.

---

# Pagination

Kitchen order history supports pagination.

Example:

```http
GET /api/orders/history?page=0&size=10
```

---

# Pagination + Sorting

```http
GET /api/orders/history?page=0&size=10&sort=createdAt,desc
```

This allows the kitchen to retrieve the most recent orders first.

---

# Orders by Status + Pagination

```http
GET /api/orders/status/PENDING?page=0&size=10
```

Preparing:

```http
GET /api/orders/status/PREPARING?page=0&size=10
```

Ready:

```http
GET /api/orders/status/READY?page=0&size=10
```

Cancelled:

```http
GET /api/orders/status/CANCELLED?page=0&size=10
```

---

# JPA Auditing

The project uses Spring Data JPA Auditing.

Main application:

```java
@EnableJpaAuditing
```

Base entity:

```java
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class AuditableEntity
```

Fields:

```java
@CreatedDate
private LocalDateTime createdAt;

@LastModifiedDate
private LocalDateTime updatedAt;
```

---

# REST API

# Kitchen Station APIs

## Create Station

```http
POST /api/stations
```

Request:

```json
{
  "name": "Grill Station",
  "type": "GRILL"
}
```

---

## Get All Stations

```http
GET /api/stations
```

---

## Get Active Stations

```http
GET /api/stations/active
```

---

## Activate Station

```http
PUT /api/stations/{id}/activate
```

Example:

```text
PUT /api/stations/1/activate
```

---

## Deactivate Station

```http
PUT /api/stations/{id}/deactivate
```

Example:

```text
PUT /api/stations/1/deactivate
```

---

# Kitchen Order APIs

## Receive Order

```http
POST /api/orders
```

Request:

```json
{
  "orderNumber": "ORD-001",
  "customerName": "Aman",
  "items": [
    {
      "itemName": "Chicken Burger",
      "quantity": 2
    },
    {
      "itemName": "French Fries",
      "quantity": 1
    }
  ]
}
```

Initial status:

```text
PENDING
```

---

## Get Order

```http
GET /api/orders/{id}
```

Example:

```text
GET /api/orders/1
```

---

## Kitchen Order History

```http
GET /api/orders/history
```

Pagination:

```text
GET /api/orders/history?page=0&size=10
```

Sorting:

```text
GET /api/orders/history?page=0&size=10&sort=createdAt,desc
```

---

## Orders by Status

```http
GET /api/orders/status/{status}
```

Examples:

```text
GET /api/orders/status/PENDING
GET /api/orders/status/PREPARING
GET /api/orders/status/READY
GET /api/orders/status/CANCELLED
```

---

## Assign Kitchen Station

```http
PUT /api/orders/{orderId}/station/{stationId}
```

Example:

```text
PUT /api/orders/1/station/1
```

---

## Start Preparation

```http
PUT /api/orders/{orderId}/start
```

Example:

```text
PUT /api/orders/1/start
```

Transition:

```text
PENDING → PREPARING
```

---

## Mark Order Ready

```http
PUT /api/orders/{orderId}/ready
```

Example:

```text
PUT /api/orders/1/ready
```

Transition:

```text
PREPARING → READY
```

---

## Cancel Order

```http
PUT /api/orders/{orderId}/cancel
```

Example:

```text
PUT /api/orders/1/cancel
```

Possible transitions:

```text
PENDING → CANCELLED
```

or:

```text
PREPARING → CANCELLED
```

---

# Complete Postman Workflow

## Step 1 — Create Kitchen Station

```http
POST /api/stations
```

```json
{
  "name": "Grill Station",
  "type": "GRILL"
}
```

---

## Step 2 — Create More Stations

```json
{
  "name": "Fryer Station",
  "type": "FRYER"
}
```

```json
{
  "name": "Pizza Station",
  "type": "PIZZA"
}
```

---

## Step 3 — Receive Order

```http
POST /api/orders
```

```json
{
  "orderNumber": "ORD-001",
  "customerName": "Aman",
  "items": [
    {
      "itemName": "Chicken Burger",
      "quantity": 2
    },
    {
      "itemName": "French Fries",
      "quantity": 1
    }
  ]
}
```

Initial state:

```text
PENDING
```

---

## Step 4 — Assign Station

```http
PUT /api/orders/1/station/1
```

---

## Step 5 — Start Preparation

```http
PUT /api/orders/1/start
```

State:

```text
PENDING → PREPARING
```

---

## Step 6 — Mark Ready

```http
PUT /api/orders/1/ready
```

State:

```text
PREPARING → READY
```

---

## Step 7 — View Order

```http
GET /api/orders/1
```

---

## Step 8 — View Kitchen History

```http
GET /api/orders/history?page=0&size=10&sort=createdAt,desc
```

---

# Cancellation Workflow

Create another order:

```text
ORD-002
```

Then:

```text
PENDING
   ↓
CANCELLED
```

API:

```http
PUT /api/orders/2/cancel
```

---

# Preparation Cancellation

An order can also be cancelled while preparing:

```text
PENDING
   ↓
PREPARING
   ↓
CANCELLED
```

---

# Error Testing

## Duplicate Order Number

Try creating:

```json
{
  "orderNumber": "ORD-001",
  "customerName": "Test",
  "items": [
    {
      "itemName": "Burger",
      "quantity": 1
    }
  ]
}
```

Expected:

```text
Order number already exists: ORD-001
```

---

## Missing Order

```http
GET /api/orders/999
```

Expected:

```text
Kitchen order not found with id: 999
```

---

## Missing Station

```http
PUT /api/orders/1/station/999
```

Expected:

```text
Kitchen station not found with id: 999
```

---

## Inactive Station

Deactivate:

```http
PUT /api/stations/1/deactivate
```

Then try:

```http
PUT /api/orders/1/station/1
```

Expected:

```text
Cannot assign an inactive kitchen station
```

---

## Start Without Station

Create a new order and immediately call:

```http
PUT /api/orders/3/start
```

Expected:

```text
Kitchen station must be assigned before preparation
```

---

## READY → PREPARING

After:

```text
PREPARING → READY
```

try:

```http
PUT /api/orders/1/start
```

Expected:

```text
Ready order cannot change status
```

---

## CANCELLED → PREPARING

After:

```text
PENDING → CANCELLED
```

try:

```http
PUT /api/orders/2/start
```

Expected:

```text
Cancelled order cannot change status
```

---

## CANCELLED → READY

Try:

```http
PUT /api/orders/2/ready
```

Expected:

```text
Cancelled order cannot change status
```

---

## Invalid Quantity

Request:

```json
{
  "orderNumber": "ORD-999",
  "customerName": "Test",
  "items": [
    {
      "itemName": "Burger",
      "quantity": 0
    }
  ]
}
```

Expected:

```text
Quantity must be at least 1
```

---

# PostgreSQL

Database:

```text
restaurant_kitchen_db
```

Connect:

```sql
\c restaurant_kitchen_db
```

Show tables:

```sql
\dt
```

Expected:

```text
kitchen_orders
kitchen_stations
order_items
```

---

# View Kitchen Stations

```sql
SELECT * FROM kitchen_stations;
```

---

# View Orders

```sql
SELECT * FROM kitchen_orders;
```

---

# View Order Items

```sql
SELECT * FROM order_items;
```

---

# Verify Orders + Stations

```sql
SELECT
    o.order_number,
    o.customer_name,
    o.status,
    s.name AS station_name,
    s.type AS station_type,
    s.active
FROM kitchen_orders o
LEFT JOIN kitchen_stations s
    ON o.station_id = s.id
ORDER BY o.created_at;
```

---

# Verify Orders + Items

```sql
SELECT
    o.order_number,
    o.customer_name,
    o.status,
    i.item_name,
    i.quantity
FROM kitchen_orders o
JOIN order_items i
    ON o.id = i.order_id
ORDER BY o.id, i.id;
```

---

# Complete Kitchen View

```sql
SELECT
    o.order_number,
    o.customer_name,
    o.status,
    s.name AS station,
    s.type AS station_type,
    i.item_name,
    i.quantity
FROM kitchen_orders o
LEFT JOIN kitchen_stations s
    ON o.station_id = s.id
LEFT JOIN order_items i
    ON o.id = i.order_id
ORDER BY o.created_at, i.id;
```

---

# Verify Order Status Distribution

```sql
SELECT
    status,
    COUNT(*) AS total_orders
FROM kitchen_orders
GROUP BY status
ORDER BY status;
```

Example:

```text
CANCELLED    2
PENDING      1
PREPARING    0
READY        2
```

---

# Complete Kitchen Workflow

```text
                    RECEIVE ORDER
                          ↓
                       PENDING
                          │
                          ↓
                ASSIGN KITCHEN STATION
                          │
                          ↓
                  START PREPARATION
                          │
                          ↓
                     PREPARING
                          │
                 ┌────────┴────────┐
                 ↓                 ↓
              READY            CANCELLED
```

Alternative cancellation:

```text
PENDING
   ↓
CANCELLED
```

---

# State Machine Implementation

The state transition logic is handled in:

```text
KitchenOrderService
```

The service checks:

```text
Current State
+
Requested Operation
```

before modifying the order.

Conceptually:

```text
Current State
      +
Requested State
      ↓
Transition Rules
      ↓
Allowed?
   ↙       ↘
 YES        NO
 ↓           ↓
Update      Exception
```

This prevents clients from bypassing business rules.

---

# Why This Design Is Useful

State-machine-based backend logic is useful for many real-world systems:

```text
Restaurant Orders
Payment Processing
Delivery Orders
Hospital Workflows
Ticket Systems
Approval Systems
Inventory Workflows
Booking Systems
```

The same concept can be reused whenever an entity has a controlled lifecycle.

---

# Project Information

**Project:**

```text
Restaurant Kitchen Order System
```

**Base Package:**

```text
com.restaurant
```

**Database:**

```text
restaurant_kitchen_db
```

**Java:**

```text
17
```

**Build Tool:**

```text
Maven
```

**Database:**

```text
PostgreSQL
```

---

# Important Classes

## Controllers

```text
KitchenOrderController
KitchenStationController
GlobalExceptionHandler
```

## Services

```text
KitchenOrderService
KitchenStationService
```

## Entities

```text
KitchenOrder
KitchenStation
OrderItem
AuditableEntity
```

## Repositories

```text
KitchenOrderRepository
KitchenStationRepository
OrderItemRepository
```

## DTOs

```text
KitchenOrderRequest
KitchenOrderResponse

KitchenStationRequest
KitchenStationResponse

OrderItemRequest
OrderItemResponse
```

## Enums

```text
OrderStatus
StationType
```

---

# Project Highlights

```text
✓ Receive Orders
✓ Order Items
✓ Kitchen Station Management
✓ Station Assignment
✓ Station Activation
✓ Station Deactivation
✓ Preparation Workflow
✓ Enum State Management
✓ Controlled State Transitions
✓ Order Cancellation
✓ Mark Order Ready
✓ Kitchen Order History
✓ Orders by Status
✓ Pagination
✓ Sorting
✓ DTO Pattern
✓ DTO Mapping
✓ Jakarta Validation
✓ @Valid
✓ @NotBlank
✓ @NotNull
✓ @NotEmpty
✓ @Min
✓ @Transactional
✓ Transaction Management
✓ Custom Repository Queries
✓ JPQL
✓ @Query
✓ JOIN FETCH
✓ JPA Relationships
✓ @OneToMany
✓ @ManyToOne
✓ JPA Auditing
✓ @EnableJpaAuditing
✓ @CreatedDate
✓ @LastModifiedDate
✓ @MappedSuperclass
✓ AuditingEntityListener
✓ PostgreSQL
✓ Global Exception Handling
✓ REST API Design
✓ Business Rule Validation
```

---
