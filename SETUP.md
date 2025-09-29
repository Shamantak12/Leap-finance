# 🚀 Quick Setup Guide

This guide will help you get the Ticketing System up and running quickly.

## 📋 Prerequisites

Before you begin, ensure you have the following installed:
- Java 17 or higher
- Node.js 18 or higher
- PostgreSQL 12 or higher
- Maven 3.6 or higher

## 🐳 Option 1: Docker Setup (Recommended)

The easiest way to run the application is using Docker Compose:

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd ticketing-system
   ```

2. **Start all services**
   ```bash
   docker-compose up -d
   ```

3. **Access the application**
   - Frontend: http://localhost:3000
   - Backend API: http://localhost:8080
   - Database: localhost:5432

4. **Stop the application**
   ```bash
   docker-compose down
   ```

## 🛠️ Option 2: Manual Setup

### Step 1: Database Setup

1. **Install PostgreSQL** (if not already installed)
   - Windows: Download from https://www.postgresql.org/download/windows/
   - macOS: `brew install postgresql`
   - Ubuntu: `sudo apt-get install postgresql postgresql-contrib`

2. **Create database and user**
   ```bash
   # Connect to PostgreSQL
   sudo -u postgres psql
   
   # Create database
   CREATE DATABASE ticketing_system;
   
   # Create user (optional)
   CREATE USER ticketing_user WITH PASSWORD 'your_password';
   GRANT ALL PRIVILEGES ON DATABASE ticketing_system TO ticketing_user;
   
   # Exit PostgreSQL
   \q
   ```

3. **Initialize database**
   ```bash
   psql -d ticketing_system -f database/init.sql
   ```

### Step 2: Backend Setup

1. **Navigate to backend directory**
   ```bash
   cd backend
   ```

2. **Update database configuration**
   Edit `src/main/resources/application.yml`:
   ```yaml
   spring:
     datasource:
       url: jdbc:postgresql://localhost:5432/ticketing_system
       username: your_username
       password: your_password
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

   The backend will start on http://localhost:8080

### Step 3: Frontend Setup

1. **Navigate to frontend directory**
   ```bash
   cd frontend
   ```

2. **Install dependencies**
   ```bash
   npm install
   ```

3. **Start development server**
   ```bash
   npm run dev
   ```

   The frontend will start on http://localhost:3000

## 🔐 Default Login Credentials

The system comes with pre-configured users:

| Role | Username | Password | Description |
|------|----------|----------|-------------|
| Admin | admin | admin123 | Full system access |
| Support Agent | support | support123 | Can manage tickets |
| User | user | user123 | Can create and view own tickets |

## 🧪 Testing the Application

1. **Login as Admin**
   - Go to http://localhost:3000
   - Login with `admin` / `admin123`
   - You should see the admin dashboard

2. **Create a Test User**
   - Go to Admin Panel → Users
   - Click "Add User"
   - Create a new user with role "User"

3. **Create a Test Ticket**
   - Login as the new user
   - Go to Tickets → New Ticket
   - Create a ticket with high priority

4. **Manage the Ticket**
   - Login as support agent (`support` / `support123`)
   - Go to Tickets
   - Assign the ticket to yourself
   - Change status to "In Progress"
   - Add comments

## 🔧 Configuration Options

### Email Notifications (Optional)

To enable email notifications, update the backend configuration:

1. **Gmail Setup**
   ```yaml
   spring:
     mail:
       host: smtp.gmail.com
       port: 587
       username: your-email@gmail.com
       password: your-app-password
   ```

2. **Generate App Password**
   - Go to Google Account settings
   - Enable 2-factor authentication
   - Generate an app password for the application

### JWT Configuration

Update JWT settings in `application.yml`:
```yaml
jwt:
  secret: your-secret-key-here
  expiration: 86400000 # 24 hours in milliseconds
```

## 🐛 Troubleshooting

### Common Issues

1. **Database Connection Error**
   - Ensure PostgreSQL is running
   - Check database credentials in `application.yml`
   - Verify database exists and is accessible

2. **Port Already in Use**
   - Backend (8080): Change port in `application.yml`
   - Frontend (3000): Use `npm run dev -- -p 3001`
   - Database (5432): Change port in PostgreSQL config

3. **Frontend Can't Connect to Backend**
   - Check if backend is running on port 8080
   - Verify `NEXT_PUBLIC_API_URL` in frontend configuration
   - Check CORS settings in backend

4. **Build Errors**
   - Ensure Java 17+ is installed
   - Check Node.js version (18+)
   - Clear Maven cache: `mvn clean`
   - Clear npm cache: `npm cache clean --force`

### Logs

- **Backend logs**: Check console output or application logs
- **Frontend logs**: Check browser console and terminal output
- **Database logs**: Check PostgreSQL logs

## 📞 Support

If you encounter any issues:

1. Check the troubleshooting section above
2. Review the full README.md for detailed documentation
3. Check the application logs for error messages
4. Ensure all prerequisites are properly installed

## 🎯 Next Steps

Once the application is running:

1. **Explore the Features**
   - Create tickets with different priorities
   - Test role-based access control
   - Try the search and filter functionality

2. **Customize the Application**
   - Modify the UI theme in Tailwind CSS
   - Add new ticket statuses or priorities
   - Implement additional features

3. **Deploy to Production**
   - Set up a production database
   - Configure environment variables
   - Use a reverse proxy (nginx)
   - Set up SSL certificates

---

**Happy Ticketing! 🎫**
