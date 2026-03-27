# Quick Start Guide - Estimate Management System

Get up and running in 5 minutes!

## Prerequisites Checklist

- [ ] Java 21 installed (`java -version`)
- [ ] Maven 3.8+ installed (`mvn --version`)
- [ ] Node.js v16+ installed (`node --version`)
- [ ] MySQL 8.0+ running (`mysql --version`)
- [ ] Git installed (optional)

## 5-Minute Setup

### 1. Database Setup (1 minute)

```bash
# Connect to MySQL
mysql -u root -p

# Enter password: root
# Then run in MySQL:
CREATE DATABASE IF NOT EXISTS estimate_management_db;
USE estimate_management_db;
SOURCE path/to/database_schema.sql;
EXIT;
```

### 2. Start Backend (2 minutes)

```bash
# Navigate to backend
cd backend

# Start Spring Boot
mvn spring-boot:run

# Wait for message: "Started EstimateManagementSystemApplication..."
```

✅ Backend ready at: `http://localhost:8080/api`

### 3. Start Frontend (2 minutes)

```bash
# In a new terminal, navigate to frontend
cd frontend

# Install dependencies (first time only)
npm install

# Start development server
npm run dev

# You should see: "Local: http://localhost:5173/"
```

✅ Frontend ready at: `http://localhost:5173`

## Access the Application

Open your browser:
```
http://localhost:5173
```

## Create Your First Estimate

1. Click **"Create Estimate"** button
2. Fill in the form:
   - Chain ID: `CHAIN001`
   - Group Name: `Test Group`
   - Brand Name: `Test Brand`
   - Zone: `Test Zone`
   - Delivery Date: Any future date
3. Click **"Add Service"**:
   - Service Name: `Consulting`
   - Quantity: `10`
   - Cost per Unit: `500`
4. Click **"Create Estimate"**
5. Check **Dashboard** to see your estimate!

## Common Troubleshooting

### Port Already in Use?
```bash
# Windows - Find process using port 8080
netstat -ano | findstr :8080

# Kill process
taskkill /PID <PID> /F

# Or use different port in application.properties
```

### MySQL Connection Error?
```bash
# Test connection
mysql -u root -p

# If password 'root' doesn't work, set it:
ALTER USER 'root'@'localhost' IDENTIFIED BY 'root';
FLUSH PRIVILEGES;
```

### Dependencies Not Found?
```bash
# Backend
mvn clean install

# Frontend
npm cache clean --force
rm -rf node_modules
npm install
```

## Next Steps

- Read [README.md](../README.md) for detailed documentation
- Check [SETUP.md](SETUP.md) for comprehensive setup guide
- Review [API_REFERENCE.md](API_REFERENCE.md) for API details
- See [DEVELOPMENT_GUIDE.md](DEVELOPMENT_GUIDE.md) for development info

## Project Structure at Glance

```
├── backend/          ← Spring Boot (port 8080)
│   ├── src/main/java/com/estimatesystem/
│   │   ├── controller/
│   │   ├── service/
│   │   ├── repository/
│   │   ├── entity/
│   │   ├── dto/
│   │   └── exception/
│   └── pom.xml
│
├── frontend/         ← React (port 5173)
│   ├── src/
│   │   ├── components/
│   │   ├── api/
│   │   └── utils/
│   └── package.json
│
└── docs/            ← Documentation
    ├── database_schema.sql
    ├── README.md
    ├── SETUP.md
    ├── API_REFERENCE.md
    └── DEVELOPMENT_GUIDE.md
```

## Useful Commands

### Backend Commands
```bash
# Start server
mvn spring-boot:run

# Build jar
mvn clean package

# Run tests
mvn test

# Clean build
mvn clean install
```

### Frontend Commands
```bash
# Start dev server
npm run dev

# Build for production
npm run build

# Preview production build
npm run preview

# Lint code
npm run lint
```

### Database Commands
```bash
# Connect to MySQL
mysql -u root -p

# Export database
mysqldump -u root -p estimate_management_db > backup.sql

# Import database
mysql -u root -p estimate_management_db < backup.sql
```

## API Testing (cURL)

```bash
# Get all estimates
curl "http://localhost:8080/api/estimates"

# Create estimate
curl -X POST "http://localhost:8080/api/estimates" \
  -H "Content-Type: application/json" \
  -d '{"chainId":"CHAIN001","groupName":"Group A","brandName":"Brand X","zoneName":"Zone North","deliveryDate":"2025-04-15T10:00:00","services":[{"serviceName":"Consulting","quantity":10,"costPerUnit":500}]}'

# Get estimate by ID
curl "http://localhost:8080/api/estimates/1"

# Update estimate
curl -X PUT "http://localhost:8080/api/estimates/1" \
  -H "Content-Type: application/json" \
  -d '{"chainId":"CHAIN001",...}'

# Delete estimate
curl -X DELETE "http://localhost:8080/api/estimates/1"
```

## Features at a Glance

✅ Create estimates with multiple services
✅ Search by Chain ID or Brand
✅ Filter by date range
✅ Real-time cost calculation
✅ Pagination
✅ Edit and delete estimates
✅ Responsive design
✅ Form validation
✅ Confirmation dialogs
✅ Error handling

## Configuration

### Backend (application.properties)
```properties
server.port=8080
spring.datasource.url=jdbc:mysql://localhost:3306/estimate_management_db
spring.datasource.username=root
spring.datasource.password=root
```

### Frontend (vite.config.js)
```javascript
server: {
    port: 5173,
    proxy: {
        '/api': {
            target: 'http://localhost:8080'
        }
    }
}
```

## Support

For detailed information:
- **Setup Issues**: See [SETUP.md](SETUP.md)
- **API Details**: See [API_REFERENCE.md](API_REFERENCE.md)
- **Development**: See [DEVELOPMENT_GUIDE.md](DEVELOPMENT_GUIDE.md)
- **General Info**: See [README.md](../README.md)

---

**Enjoy building!** 🚀
