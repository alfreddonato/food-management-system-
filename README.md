# Food Management System API

A backend REST API for managing food ordering operations including customers, menu items, orders, order items, and payments using Spring Boot and JPA/Hibernate.

---

## 🚀 Features

- Customer Management
- Menu Item Management
- Order Placement
- Order Item Tracking
- Payment Integration
- Order Status Handling
- Total Amount Calculation
- RESTful APIs
- Layered Architecture
- JPA Entity Relationships
- Exception Handling
- JSON Serialization Handling

---

## 🛠 Tech Stack

- Java 17
- Spring Boot
- Spring Data JPA
- Hibernate
- MySQL
- Maven
- Jackson

---

## 📂 Project Structure

```text
src/main/java/com/alf/foodmanagement
│
├── controller
├── service
├── repository
├── entity
├── dto
├── exception
└── config
```

---

## 🗃 Database Relationships

```text
Customer
   │
   └── OneToMany
            │
          Order
            │
    ┌───────┴────────┐
    │                │
OneToMany        OneToOne
    │                │
OrderItem       Payment
    │
ManyToOne
    │
MenuItem
```

---

## 📌 Entities

### Customer
Stores customer information.

### MenuItem
Stores food/menu item details.

### Order
Stores customer order details.

### OrderItem
Represents individual items inside an order.

### Payment
Stores payment details.

---

## 📦 Business Logic

### Order Creation Rules

- Customer must exist
- Order must contain at least one item
- Quantity must be greater than zero
- Menu item must exist
- Subtotal is calculated in backend
- Total amount is calculated automatically
- Payment is linked to the order
- Order timestamp is generated automatically

---

## 🔗 API Endpoints

### Customer APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/customers` | Create customer |
| GET | `/customers/{id}` | Get customer |
| GET | `/customers` | Get all customers |
| PUT | `/customers/{id}` | Update customer |
| DELETE | `/customers/{id}` | Delete customer |

---

### Menu APIs

| Method | Endpoint |
|--------|----------|
| POST | `/menu-items` |
| GET | `/menu-items` |
| GET | `/menu-items/{id}` |
| PUT | `/menu-items/{id}` |
| DELETE | `/menu-items/{id}` |

---

### Order APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/orders/{customerId}` | Create order |
| GET | `/orders/{id}` | Get order |
| GET | `/orders` | Get all orders |
| PUT | `/orders/{id}` | Update order status |
| DELETE | `/orders/{id}` | Cancel/Delete order |

---

## 📥 Sample Order Request

```json
{
  "orderItems": [
    {
      "quantity": 2,
      "menuItem": {
        "itemId": 1
      }
    },
    {
      "quantity": 1,
      "menuItem": {
        "itemId": 2
      }
    }
  ],
  "payment": {
    "paymentMode": "UPI"
  }
}
```

---

## ⚙️ Setup Instructions

### Clone Repository

```bash
git clone <repository-url>
```

### Configure Database

Update `application.properties`

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/food_management
spring.datasource.username=root
spring.datasource.password=yourpassword

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

### Run Application

```bash
mvn spring-boot:run
```

Application starts on:

```text
http://localhost:8080
```

---

## 👨‍💻 Author

Developed by Alfred Donato M
