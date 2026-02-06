# High-Performance Order Management System (Spring Boot + GemFire + MySQL)

## 📋 Project Overview
This project demonstrates a production-grade **distributed caching architecture** designed to handle high-volume e-commerce transactions. It implements a **Read-Through / Write-Through** caching pattern using **Spring Boot** as the backend service, **MySQL** as the persistent "Single Source of Truth," and **Apache Geode (GemFire)** as the high-speed in-memory data grid.

**Key Problem Solved:**
Traditional database systems often become bottlenecks under heavy load. This solution offloads read operations to GemFire, ensuring data consistency between the cache and the database. It features **PDX Serialization** for cross-language compatibility and a **Cache Warm-up** mechanism to instant restore memory state from the disk-based database.

---

## 🚀 Architecture

The application follows a layered architecture:
1.  **Client/API Layer**: REST Controllers exposed via Spring Boot.
2.  **Service Layer**: Handles business logic and synchronizes data between MySQL and GemFire.
3.  **Data Layer (MySQL)**: Persistent storage for Orders, Customers, and Items.
4.  **Cache Layer (GemFire)**: High-speed in-memory storage split into 3 Regions:
    * `/Orders`
    * `/Customers`
    * `/Products`

---

## 🛠️ Tech Stack

* **Backend:** Java 17 (Spring Boot Service) & Java 8 (GemFire Domain Objects)
* **Framework:** Spring Boot 2.7.18
* **Cache:** Apache Geode (GemFire) 1.15 with PDX Serialization
* **Database:** MySQL 8.0
* **DevOps:** Docker & Docker Compose

---

## ⚙️ Prerequisites

* **Docker Desktop** installed and running.
* **Java 17 SDK** (for the main application).
* **Maven** (`mvn`) installed.

---

## 📥 Setup & Installation

### 1. Build the Project Artifacts
Because GemFire runs on Java 8 and the Spring App runs on Java 17, we must build the dependencies correctly.

**Step A: Build the PDX Domain JAR**
```bash
cd Gemfirewithpdxandregions
mvn clean package

**Step B: Build the Main Spring Application**
```bash
cd ../gemfiremainexecutionwithpdx
mvn clean package

```

### 2. Start the Environment (Docker)

Run the following command in the **root** folder (where `docker-compose.yml` is located):

```bash
cd ..
docker-compose up -d --build

```

*Wait for about 60-90 seconds for GemFire to fully start, deploy the JARs, and initialize the regions.*

---

## 📡 API Endpoints

| Method | Endpoint | Description |
| --- | --- | --- |
| **POST** | `/api/orders` | Creates an order. Saves to MySQL **AND** updates `/Orders`, `/Customers`, `/Products` regions. |
| **GET** | `/api/orders/{id}` | Fetches order. Checks Cache -> if MISS -> Fetches from DB -> Updates Cache (Read-Through). |
| **POST** | `/api/orders/recover` | **Cache Warm-up:** Loads ALL data from MySQL into GemFire (useful after a fresh restart). |

### 📝 Sample Payload

**Create Order:** `POST /api/orders`

```json
{
  "orderId": "ORD-2026-X1",
  "totalPrice": 2450.00,
  "customer": {
    "customerId": "CUST-404",
    "fullName": "Elon Musk",
    "email": "elon@spacex.com"
  },
  "items": [
    {
      "productId": "PROD-MAC-01",
      "productName": "MacBook Pro M3",
      "quantity": 1,
      "price": 2000.00
    },
    {
      "productId": "PROD-MOUSE-02",
      "productName": "Magic Mouse",
      "quantity": 2,
      "price": 100.00
    }
  ]
}

```
---

## 🔍 Verifying Data

### 1. Check MySQL (Persistence)

Verify the data is physically stored in the database tables.

```bash
docker exec -it mysql-db mysql -u root -proot
use poc_db;
SELECT * FROM orders_sql;
SELECT * FROM order_items_sql;

```

### 2. Check GemFire (Cache)

Use `gfsh` (GemFire Shell) to verify data is distributed across regions.

**Connect to Shell:**

```bash
docker exec -it gemfire-server gfsh
connect --locator=gemfire[10334]

```

**Run Queries:**

```sql
-- See all Orders
query --query="SELECT * FROM /Orders"

-- See all Customers (Extracted separately!)
query --query="SELECT * FROM /Customers"

-- See all Products (Extracted separately!)
query --query="SELECT * FROM /Products"

```

---

## 🛡️ Key Features Explained

### 1. Multi-Region Synchronization

When an Order is saved, the service logic splits the object and saves it into three separate regions simultaneously. This allows for independent querying of Customers and Products without scanning the entire Order list.

### 2. PDX Persistence (Disk Store)

The `cache.xml` is configured with `PARTITION_PERSISTENT` and a custom Disk Store named `myDiskStore`.

* **What it does:** It saves all in-memory data to the Docker Volume (`gemfire-data`).
* **Benefit:** If the Docker container restarts, GemFire automatically recovers the data from disk, so you don't lose the cache.

### 3. Cache Warm-up API

A dedicated `/recover` endpoint allows admins to pull all historical data from MySQL and push it into GemFire. This is critical for "Day 1" scenarios or catastrophic recovery.

---

## 📂 Project Structure

* `docker-compose.yml`: Orchestrates GemFire, MySQL, and App containers. Includes health checks and startup order.
* `cache.xml`: GemFire server configuration (Regions, Disk Stores, PDX).
* `Gemfirewithpdxandregions/`: **(Child Module)** Contains the Domain classes (POJOs) shared between Server and App.
* `gemfiremainexecutionwithpdx/`: **(Main App)** Spring Boot Service, Controller, Repositories, and Configuration.

---

## 🤝 Troubleshooting

* **"Region is required" error:** Ensure `GemFireConfig.java` uses `@Qualifier` to inject regions into Templates properly.
* **"UnsupportedClassVersionError":** Ensure the `Gemfirewithpdxandregions` module is compiled with **Java 8** (`<java.version>1.8</java.version>` in pom.xml).
* **Cache is empty after restart:** Ensure `cache.xml` uses `<region ... refid="PARTITION_PERSISTENT"/>`.
