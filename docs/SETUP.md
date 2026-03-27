# Setup Instructions - Estimate Management System

Detailed step-by-step guide for setting up and running the entire system.

## Table of Contents
1. [Environment Setup](#environment-setup)
2. [Database Configuration](#database-configuration)
3. [Backend Setup](#backend-setup)
4. [Frontend Setup](#frontend-setup)
5. [Verification](#verification)
6. [Troubleshooting](#troubleshooting)

## Environment Setup

### Windows Users

#### Java Installation
1. Download Java 21 from https://www.oracle.com/java/technologies/downloads/
2. Run the installer and follow the installation wizard
3. Set JAVA_HOME environment variable:
   - Right-click "This PC" → Properties
   - Click "Advanced system settings"
   - Click "Environment Variables"
   - Add new System variable: `JAVA_HOME = C:\Program Files\Java\jdk-21`
4. Verify installation:
   ```cmd
   java -version
   ```

#### Maven Installation
1. Download Maven from https://maven.apache.org/download.cgi
2. Extract to a folder (e.g., C:\apache-maven-3.9.0)
3. Set M2_HOME environment variable:
   - Add System variable: `M2_HOME = C:\apache-maven-3.9.0`
4. Add Maven to PATH:
   - In Path variable, add: `%M2_HOME%\bin`
5. Verify installation:
   ```cmd
   mvn --version
   ```

#### Node.js Installation
1. Download Node.js from https://nodejs.org/ (LTS version recommended)
2. Run the installer and follow the wizard
3. Verify installation:
   ```cmd
   node --version
   npm --version
   ```

#### MySQL Installation
1. Download MySQL from https://dev.mysql.com/downloads/mysql/
2. Run the installer and complete the MySQL Server Configuration Wizard
3. Default credentials: Username: `root`, Password: `root`
4. Verify installation:
   ```cmd
   mysql --version
   ```

### macOS Users

Using Homebrew (recommended):

```bash
# Install Homebrew if not installed
/bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"

# Install Java 21
brew install openjdk@21

# Install Maven
brew install maven

# Install Node.js
brew install node

# Install MySQL
brew install mysql
```

Verify installations:
```bash
java -version
mvn --version
node --version
npm --version
mysql --version
```

### Linux Users (Ubuntu/Debian)

```bash
# Update package manager
sudo apt-get update

# Install Java 21
sudo apt-get install openjdk-21-jdk

# Install Maven
sudo apt-get install maven

# Install Node.js
sudo apt-get install nodejs npm

# Install MySQL
sudo apt-get install mysql-server

# Verify installations
java -version
mvn --version
node --version
npm --version
mysql --version
```

## Database Configuration

### Step 1: Start MySQL Service

**Windows:**
- MySQL typically starts automatically
- Check Services app (services.msc) to ensure MySQL80 is running

**macOS:**
```bash
mysql.server start
```

**Linux:**
```bash
sudo systemctl start mysql
```

### Step 2: Create Database and Tables

Open Command Prompt/Terminal and run:

```bash
cd "path/to/Estimate Management System"
mysql -u root -p < docs/database_schema.sql
```

Enter password when prompted (default: `root`)

### Step 3: Verify Database Creation

```bash
mysql -u root -p
```

In MySQL prompt:
```sql
SHOW DATABASES;
USE estimate_management_db;
SHOW TABLES;
```

Should display:
- estimates table
- estimate_services table

## Backend Setup

### Step 1: Navigate to Backend Directory

```bash
cd backend
```

### Step 2: Update Database Credentials (Optional)

If using different MySQL credentials, edit:
`src/main/resources/application.properties`

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/estimate_management_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root    # Change this
spring.datasource.password=root    # Change this
```

### Step 3: Build Project

```bash
mvn clean install
```

This will:
- Download all dependencies (first time may take 2-5 minutes)
- Compile Java code
- Run tests (if any)
- Create executable JAR file

### Step 4: Run Spring Boot Application

```bash
mvn spring-boot:run
```

Expected output:
```
...
Tomcat started on port(s): 8080 (http)
Started EstimateManagementSystemApplication in X.XXX seconds
```

### Step 5: Verify Backend

Open browser and navigate to:
```
http://localhost:8080/api/estimates
```

Should return JSON response (possibly empty array if no data)

## Frontend Setup

### Step 1: Navigate to Frontend Directory

```bash
cd frontend
```

### Step 2: Install Dependencies

```bash
npm install
```

This will:
- Create node_modules directory
- Install all packages from package.json
- Generate package-lock.json

### Step 3: Verify Vite Configuration

Check that `vite.config.js` has correct proxy settings:

```javascript
server: {
    port: 5173,
    proxy: {
        '/api': {
            target: 'http://localhost:8080',
            changeOrigin: true,
            rewrite: (path) => path.replace(/^\/api/, '/api')
        }
    }
}
```

### Step 4: Start Development Server

```bash
npm run dev
```

Expected output:
```
VITE v5.0.0  ready in 123 ms

➜  Local:   http://localhost:5173/
➜  press h + enter to show help
```

### Step 5: Verify Frontend

Open browser and navigate to:
```
http://localhost:5173
```

Should see Estimate Management System interface

## Verification

### Checklist

- [ ] Java 21 installed and configured
- [ ] Maven installed and working
- [ ] Node.js and npm installed
- [ ] MySQL running and database created
- [ ] Backend compiled successfully
- [ ] Frontend dependencies installed
- [ ] Backend running on http://localhost:8080
- [ ] Frontend running on http://localhost:5173

### Full System Test

1. **Create an Estimate:**
   - Click "Create Estimate" in navigation
   - Fill in all fields:
     - Chain ID: CHAIN001
     - Group Name: Test Group
     - Brand Name: Test Brand
     - Zone Name: Test Zone
     - Delivery Date: Any future date
   - Click "Add Service"
   - Add service details:
     - Service Name: Testing Service
     - Quantity: 5
     - Cost per Unit: 100
   - Click "Create Estimate"
   - Should see success message

2. **View Estimates:**
   - Go to Dashboard
   - Should see created estimate in table
   - Verify total cost is calculated (5 × 100 = 500)

3. **Update Estimate:**
   - Click "Edit" button on estimate
   - Modify a field (e.g., quantity to 10)
   - Click "Update Estimate"
   - Go back to Dashboard
   - Verify total cost updated (10 × 100 = 1000)

4. **Delete Estimate:**
   - Click "Delete" button
   - Confirm deletion
   - Estimate should disappear from list

## Troubleshooting

### Issue: MySQL Connection Error

**Error Message:** 
```
Access denied for user 'root'@'localhost'
```

**Solution:**
1. Verify MySQL is running
2. Check credentials in `application.properties`
3. Reset MySQL password:
   ```bash
   mysql -u root
   ALTER USER 'root'@'localhost' IDENTIFIED BY 'root';
   FLUSH PRIVILEGES;
   ```

### Issue: Port 8080 Already in Use

**Solution:**
1. On Windows:
   ```cmd
   netstat -ano | findstr :8080
   taskkill /PID <PID> /F
   ```
2. Or change port in `application.properties`:
   ```properties
   server.port=8081
   ```

### Issue: Port 5173 Already in Use

**Solution:**
1. Change port in `vite.config.js`:
   ```javascript
   server: {
       port: 5174,
       ...
   }
   ```

### Issue: Maven Dependencies Not Downloaded

**Solution:**
```bash
mvn clean
mvn dependency:resolve
mvn clean install
```

### Issue: npm install fails

**Solution:**
```bash
# Clear cache
npm cache clean --force

# Delete node_modules
rm -rf node_modules
rm package-lock.json

# Reinstall
npm install
```

### Issue: CORS Error

**Symptoms:** Frontend requests to backend fail with CORS error

**Solution:**
- Ensure backend is running on http://localhost:8080
- Check CORS configuration in `CorsConfig.java`
- For production, update allowed origins

### Issue: Blank Page / 404 Error

**Solution:**
1. Check browser console for errors (F12)
2. Verify frontend running on http://localhost:5173
3. Verify backend running on http://localhost:8080
4. Check network tab in DevTools for failed requests
5. Clear browser cache and reload

### Issue: Database Tables Not Created

**Solution:**
```bash
# Run schema script directly
mysql -u root -p estimate_management_db < docs/database_schema.sql

# Or manually create in MySQL
mysql -u root -p
> USE estimate_management_db;
> SOURCE path/to/database_schema.sql;
```

## Development Tips

### Hot Reload
- Backend: Changes require restart (`mvn spring-boot:run`)
- Frontend: Changes auto-reload in browser during development

### Debugging
- Backend: Use IDE debugger or add logging
- Frontend: Use browser DevTools (F12)

### Database Inspection
```bash
# Connect to MySQL
mysql -u root -p

# Select database
USE estimate_management_db;

# View tables
SHOW TABLES;
DESCRIBE estimates;
DESCRIBE estimate_services;

# View data
SELECT * FROM estimates;
SELECT * FROM estimate_services;
```

### Build for Production

**Frontend:**
```bash
cd frontend
npm run build
```
Creates optimized build in `dist/` folder

**Backend:**
```bash
cd backend
mvn clean package
```
Creates executable JAR in `target/` folder

---

For more information, see README.md
