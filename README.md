# 🚚 Thunder Food Truck - Ordering System

A full-stack web application for managing food orders at Thunder Food Truck.

## 📋 Features

### Customer Interface
- Browse menu items with categories
- Add items to cart with quantity control
- Place orders with special instructions
- Receive order confirmation with order number

### Kitchen Display
- View all pending orders in real-time
- Auto-refresh every 10 seconds
- Update order status (Pending → Preparing → Ready → Completed)
- Time-elapsed indicators for each order
- Statistics dashboard

## 🛠️ Tech Stack

### Backend
- **Java 17**
- **Spring Boot 3.2.1**
- **Spring Data JPA**
- **MySQL 8.0**
- **Swagger/OpenAPI** for API documentation

### Frontend
- **HTML5**
- **CSS3**
- **Vanilla JavaScript**

### DevOps
- **Docker** & **Docker Compose**
- **Maven** for build management

## 🚀 Getting Started

### Prerequisites
- Docker Desktop installed
- Java 17+ installed
- Maven installed

### Installation

1. **Clone the repository**
```bash
   git clone https://github.com/YOUR_USERNAME/thunder-food-truck.git
   cd thunder-food-truck
```

2. **Start MySQL Database**
```bash
   docker-compose up -d mysql
```

3. **Start Backend Server**
```bash
   cd backend
   ./mvnw spring-boot:run
```

4. **Access the Application**
    - Customer Interface: Open `frontend/customer/index.html` in browser
    - Kitchen Display: Open `frontend/kitchen/index.html` in browser
    - Swagger API Docs: http://localhost:8080/swagger-ui.html

## 📊 Database Schema

The application uses 3 main tables:
- **menu_items** - Food items with prices and categories
- **orders** - Customer orders with status tracking
- **order_items** - Junction table linking orders and menu items

## 🎯 API Endpoints

### Menu Endpoints
- `GET /api/menu/available` - Get all available menu items
- `GET /api/menu/category/{category}` - Get items by category
- `GET /api/menu/{id}` - Get single menu item

### Order Endpoints
- `POST /api/orders` - Create new order
- `GET /api/orders/pending` - Get pending orders
- `PATCH /api/orders/{id}/status` - Update order status

Full API documentation available at: http://localhost:8080/swagger-ui.html

## 🏗️ Project Structure
```
food-truck-app/
├── backend/                 # Spring Boot application
│   ├── src/main/java/
│   │   └── com/suhas/foodtruck/
│   │       ├── model/       # Entity classes
│   │       ├── repository/  # Data access layer
│   │       ├── service/     # Business logic
│   │       └── controller/  # REST API endpoints
│   └── pom.xml
├── frontend/
│   ├── customer/            # Customer ordering interface
│   └── kitchen/             # Kitchen display system
├── docker-compose.yml       # Docker configuration
└── init.sql                 # Database initialization
```

## 🔧 Configuration

### Database Configuration
Default database credentials (can be changed in `docker-compose.yml`):
- Database: `food_truck_db`
- Username: `foodtruck`
- Password: `password123`

### Application Configuration
Backend configuration in `backend/src/main/resources/application.properties`

## 📝 Menu Items

The application comes pre-loaded with 20 menu items:
- Veg Rolls (5 items)
- Non-Veg Rolls (4 items)
- Veg Burgers (2 items)
- Non-Veg Burgers (2 items)
- Beverages (5 items)
- Pasta (1 item)

## 🎨 Screenshots

*(You can add screenshots later)*

## 🤝 Contributing

This is a personal learning project, but suggestions are welcome!

## 📄 License

This project is open source and available under the MIT License.

## 👤 Author

**Your Name**
- GitHub: [@suhasm07](https://github.com/suhasm07)
- LinkedIn: [Your LinkedIn](https://linkedin.com/in/your-profile)

## 🙏 Acknowledgments

- Built as a learning project for full-stack development
- Thunder Food Truck, Nagasandra, Karnataka

---

**Version:** 1.0.0  
**Last Updated:** January 2026