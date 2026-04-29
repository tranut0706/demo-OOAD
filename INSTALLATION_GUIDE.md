# Installation Guide for Appointment Management System

## Complete Step-by-Step Guide

### Step 1: Verify Prerequisites ✅

Open Command Prompt/PowerShell and verify installations:

```bash
# Check Java version (should be 11+)
java -version

# Check Maven version (should be 3.6+)
mvn -version

# Check Node.js version (should be 16+)
node -v

# Check npm version (should be 8+)
npm -v
```

**Missing any?** Install from:

- Java: https://www.oracle.com/java/technologies/javase-jdk11-downloads.html
- Maven: https://maven.apache.org/download.cgi
- Node.js: https://nodejs.org

### Step 2: Setup SQL Server Database 🗄️

1. **Install SQL Server**
   - Download from: https://www.microsoft.com/sql-server/sql-server-downloads
   - Choose **SQL Server Express** (free edition)
   - Follow installation wizard

2. **Install SQL Server Management Studio**
   - Download from: https://learn.microsoft.com/en-us/sql/ssms/download-sql-server-management-studio-ssms
   - Install or just use SSMS from VS Code

3. **Create Database**
   - Open SQL Server Management Studio
   - Connect to your local SQL Server instance
   - Open file: `database/scripts/schema.sql`
   - Execute the script (F5)
   - Verify: Database `AppointmentDB` appears in Object Explorer

4. **Note Your Connection Details**
   ```
   Server: localhost (or .)
   Username: sa
   Password: [Your password set during installation]
   Database: AppointmentDB
   Port: 1433 (default)
   ```

### Step 3: Configure & Build Backend 🚀

1. **Navigate to Backend Directory**

   ```bash
   cd backend/appointment-management-backend
   ```

2. **Update Database Configuration**
   - Edit: `src/main/resources/application.properties`
   - Update these lines:

   ```properties
   spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=AppointmentDB;encrypt=true;trustServerCertificate=true
   spring.datasource.username=sa
   spring.datasource.password=YOUR_PASSWORD_HERE
   ```

3. **Build Backend**

   ```bash
   mvn clean install
   ```

   _This will download all dependencies (may take a few minutes on first run)_

4. **Run Backend**

   ```bash
   mvn spring-boot:run
   ```

   **Success indicators:**
   - Console shows: `Tomcat started on port(s): 8080`
   - Last line: `Started AppointmentManagementApplication`

5. **Test Backend** (leave it running)
   - Open browser: `http://localhost:8080/api/users/USER001`
   - Should see user details in JSON format

### Step 4: Setup & Run Frontend 💻

**Open NEW Command Prompt/Terminal** (keep backend running in previous one)

1. **Navigate to Frontend Directory**

   ```bash
   cd frontend/appointment-management-frontend
   ```

2. **Install Dependencies**

   ```bash
   npm install
   ```

   _First time can take 2-5 minutes_

3. **Start Development Server**

   ```bash
   npm start
   ```

   **Success indicators:**
   - Console shows: `Compiled successfully!`
   - Browser opens automatically to `http://localhost:3000`
   - Application interface appears

### Step 5: Test the Application ✨

1. **Main Page Should Show:**
   - Title: "📅 Appointment Management System"
   - User ID displayed
   - Button: "➕ Add Calendar Appointment"
   - Empty appointments list or existing appointments

2. **Add an Appointment:**
   - Click "➕ Add Calendar Appointment"
   - Fill form:
     - Name: "Team Meeting"
     - Location: "Room A"
     - Start: Select any future date/time
     - End: Select time 1 hour later
   - Click "✓ Create Appointment"

3. **Verify Success:**
   - Appointment appears in the list
   - Shows all entered details
   - Can see delete button

## Running the Complete System

### Quick Start (if everything is installed)

**Terminal 1 - Backend:**

```bash
cd backend/appointment-management-backend
mvn spring-boot:run
# Runs at http://localhost:8080
```

**Terminal 2 - Frontend:**

```bash
cd frontend/appointment-management-frontend
npm start
# Runs at http://localhost:3000
```

**SQL Server:** Must be running in background

## Stopping the Application

**Backend Terminal:** Press `Ctrl + C`

**Frontend Terminal:** Press `Ctrl + C`

**SQL Server:** Usually runs as service (no action needed)

## Common Issues & Solutions

### Issue: "Cannot connect to SQL Server"

**Solution:**

1. Verify SQL Server is running: Start → SQL Server Configuration Manager → Check services
2. Check connection string in `application.properties`
3. Verify username/password are correct

### Issue: "Port 8080 already in use"

**Solution:**

- Option 1: Kill the process using port 8080
  ```bash
  # Windows
  netstat -ano | findstr :8080
  taskkill /PID <PID> /F
  ```
- Option 2: Change port in `application.properties`
  ```properties
  server.port=8081
  ```

### Issue: "Port 3000 already in use"

**Solution:**

```bash
# Windows
netstat -ano | findstr :3000
taskkill /PID <PID> /F

# Mac/Linux
lsof -i :3000
kill -9 <PID>

# Or use different port
PORT=3001 npm start
```

### Issue: Maven build fails

**Solution:**

```bash
# Clear cache
mvn clean

# Try again
mvn clean install
```

### Issue: npm install fails

**Solution:**

```bash
# Clear npm cache
npm cache clean --force

# Delete node_modules
rm -rf node_modules
# or on Windows: rmdir /s /q node_modules

# Try again
npm install
```

### Issue: "No appointments showing"

**Solution:**

1. Check browser console (F12) for errors
2. Ensure backend is running
3. Verify database has sample data
4. Refresh page manually

## Project Structure Reminder

```
OOAD/
├── backend/                    ← Spring Boot (port 8080)
│   └── appointment-management-backend/
├── frontend/                   ← React (port 3000)
│   └── appointment-management-frontend/
├── database/                   ← SQL Server scripts
│   └── scripts/schema.sql
└── README.md
```

## Next Steps

1. Explore the application UI
2. Create multiple appointments
3. Test validation (try invalid times, etc.)
4. Review code structure in both backend and frontend
5. Check database tables in SQL Server Management Studio

## Useful Commands

```bash
# Backend
mvn clean install          # Build
mvn spring-boot:run       # Run
mvn test                  # Run tests

# Frontend
npm install               # Install dependencies
npm start                 # Run dev server
npm build                 # Build for production
npm test                  # Run tests
npm eject                 # Eject from create-react-app

# SQL Server (Windows)
sqlcmd -S localhost -U sa -P password
```

## Documentation Files

- **Main Guide**: `/README.md` - Complete project overview
- **Backend Guide**: `/backend/README_BACKEND.md` - Backend setup & API docs
- **Frontend Guide**: `/frontend/README_FRONTEND.md` - Frontend setup & features
- **Database Schema**: `/database/scripts/schema.sql` - Database structure

## Support

If you encounter issues:

1. Check the Documentation Files above
2. Review console output for error messages
3. Verify all prerequisites are installed and correct versions
4. Ensure services (SQL Server, backend, frontend) are all running

---

**Happy coding! 🎉**
