# ER Diagram

```mermaid
erDiagram
    USERS {
        long id PK
        string name
        string email UK
        string password
        string role
        datetime created_at
    }

    SUPPLIERS {
        long id PK
        string name
        string email UK
        string phone
        string address
        datetime created_at
    }

    PRODUCTS {
        long id PK
        string name
        string sku UK
        string category
        decimal price
        int quantity
        int reorder_level
        long supplier_id FK
        datetime created_at
    }

    STOCK_MOVEMENTS {
        long id PK
        long product_id FK
        string type
        int quantity
        int previous_quantity
        int new_quantity
        string reason
        datetime created_at
    }

    PURCHASE_ORDERS {
        long id PK
        long supplier_id FK
        long product_id FK
        int quantity
        decimal unit_cost
        string status
        datetime ordered_at
        datetime received_at
    }

    CUSTOMER_ORDERS {
        long id PK
        string customer_name
        string customer_email
        long product_id FK
        int quantity
        decimal unit_price
        string status
        datetime ordered_at
    }

    SUPPLIERS ||--o{ PRODUCTS : supplies
    PRODUCTS ||--o{ STOCK_MOVEMENTS : has
    SUPPLIERS ||--o{ PURCHASE_ORDERS : receives
    PRODUCTS ||--o{ PURCHASE_ORDERS : ordered
    PRODUCTS ||--o{ CUSTOMER_ORDERS : sold
```
