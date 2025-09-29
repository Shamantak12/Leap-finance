# 🎓 Ticketing System

A full-stack ticketing system built for IT support and customer service scenarios. This system allows users to raise, manage, and resolve support tickets with proper role-based access control and admin management.

## 🧰 Tech Stack

### Backend
- **Java 17** with **Spring Boot 3.2.0**
- **PostgreSQL** database
- **Spring Security** with JWT authentication
- **Spring Data JPA** for data persistence
- **Spring Mail** for email notifications

### Frontend
- **Next.js 14** with **React 18**
- **TypeScript** for type safety
- **Tailwind CSS** for styling
- **React Hook Form** for form management
- **Axios** for API communication

## ✅ Features

### Must-Have Features
1. **Authentication & Authorization**
   - Login and logout functionality
   - Role-based access control (User, Admin, Support Agent)
   - Users can only manage their own tickets

2. **User Dashboard**
   - Raise new tickets (with subject, description, priority)
   - View list of tickets and current status
   - Add comments to tickets
   - See ticket status (Open, In Progress, Resolved, Closed)
   - View ticket history with all comments

3. **Ticket Management**
   - Ticket lifecycle: Open → In Progress → Resolved → Closed
   - Reassign tickets to support agents
   - Comment thread on each ticket with timestamps
   - Track ticket owner and assignee

4. **Admin Panel**
   - User management (add/remove users, assign roles)
   - Ticket management (view all tickets, force reassign/resolve)
   - Monitor ticket statuses across users

5. **Access Control**
   - Only admins can manage users and override tickets
   - Support agents can be assigned to tickets, add comments, change statuses
   - Regular users can only manage their own tickets

### Good-to-Have Features
1. **Email Notifications**
   - On ticket creation, assignment, status change, or resolution
   - Basic templating for notifications

2. **Search & Filter**
   - Search tickets by subject, status, priority, or user
   - Filter tickets by status or assigned agent

3. **Ticket Prioritization**
   - Manage ticket priorities (Low, Medium, High, Urgent)
   - Sort or filter tickets based on priority

4. **File Attachments**
   - Allow users to attach files/screenshots to tickets
   - Secure file upload and download mechanism

5. **Rate Ticket Resolution**
   - Let users rate the resolution of a ticket (1-5 stars)
   - Optional feedback for ratings

## 🚀 Getting Started

### Prerequisites
Before you begin, make sure you have the following installed:
- Java 17 or higher (I recommend using OpenJDK)
- Node.js 18 or higher (LTS version preferred)
- PostgreSQL 12 or higher
- Maven 3.6 or higher
- Git (for cloning the repository)

### Backend Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd ticketing-system/backend
   ```

2. **Set up PostgreSQL database**
   ```bash
   # Create database
   createdb ticketing_system
   
   # Run initialization script
   psql -d ticketing_system -f ../database/init.sql
   ```

3. **Configure application properties**
   Update `src/main/resources/application.yml` with your database credentials:
   ```yaml
   spring:
     datasource:
       url: jdbc:postgresql://localhost:5432/ticketing_system
       username: your_username
       password: your_password
   ```
   
   **Note:** Make sure your PostgreSQL server is running before starting the application.

4. **Configure email settings (optional)**
   Update email configuration in `application.yml`:
   ```yaml
   spring:
     mail:
       username: your-email@gmail.com
       password: your-app-password
   ```

5. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

   The backend will be available at `http://localhost:8080`

### Frontend Setup

1. **Navigate to frontend directory**
   ```bash
   cd ../frontend
   ```

2. **Install dependencies**
   ```bash
   npm install
   ```

3. **Run the development server**
   ```bash
   npm run dev
   ```

   The frontend will be available at `http://localhost:3000`

## 🔐 Default Users

The system comes with pre-configured users for testing:

| Username | Password | Role | Email |
|----------|----------|------|-------|
| admin | admin123 | ADMIN | admin@ticketingsystem.com |
| support | support123 | SUPPORT_AGENT | support@ticketingsystem.com |
| user | user123 | USER | user@ticketingsystem.com |

## 📚 API Documentation

### Authentication Endpoints
- `POST /api/auth/signin` - User login
- `POST /api/auth/signup` - User registration

### Ticket Endpoints
- `GET /api/tickets` - Get all tickets (with filters)
- `POST /api/tickets` - Create new ticket
- `GET /api/tickets/{id}` - Get ticket by ID
- `PUT /api/tickets/{id}` - Update ticket
- `PUT /api/tickets/{id}/assign` - Assign ticket to agent
- `PUT /api/tickets/{id}/status` - Update ticket status
- `POST /api/tickets/{id}/comments` - Add comment to ticket
- `GET /api/tickets/{id}/comments` - Get ticket comments
- `POST /api/tickets/{id}/rating` - Rate ticket resolution

### User Management Endpoints (Admin only)
- `GET /api/users` - Get all users
- `POST /api/users` - Create new user
- `PUT /api/users/{id}` - Update user
- `PUT /api/users/{id}/role` - Change user role
- `DELETE /api/users/{id}` - Delete user

### Admin Endpoints
- `GET /api/admin/dashboard` - Get dashboard statistics
- `GET /api/admin/tickets/overview` - Get all tickets overview
- `GET /api/admin/users/overview` - Get all users overview

## 🏗️ Project Structure

```
ticketing-system/
├── backend/
│   ├── src/main/java/com/leapfinance/ticketingsystem/
│   │   ├── controller/          # REST controllers
│   │   ├── model/              # JPA entities
│   │   ├── repository/         # Data repositories
│   │   ├── service/            # Business logic
│   │   ├── security/           # Security configuration
│   │   └── dto/                # Data transfer objects
│   └── src/main/resources/
│       └── application.yml     # Application configuration
├── frontend/
│   ├── app/                    # Next.js app directory
│   │   ├── auth/              # Authentication pages
│   │   ├── dashboard/         # Dashboard page
│   │   ├── tickets/           # Ticket management pages
│   │   └── admin/             # Admin panel pages
│   ├── components/            # Reusable components
│   ├── contexts/              # React contexts
│   └── lib/                   # Utility libraries
├── database/
│   └── init.sql               # Database initialization script
└── README.md
```

## 🔧 Configuration

### Environment Variables

#### Backend
- `JWT_SECRET` - Secret key for JWT tokens
- `MAIL_USERNAME` - Email username for notifications
- `MAIL_PASSWORD` - Email password for notifications

#### Frontend
- `NEXT_PUBLIC_API_URL` - Backend API URL (default: http://localhost:8080/api)

### Database Configuration
The application uses PostgreSQL with the following default configuration:
- Database: `ticketing_system`
- Port: `5432`
- Username: `postgres`
- Password: `password`

## 🧪 Testing

### Backend Testing
```bash
cd backend
mvn test
```

### Frontend Testing
```bash
cd frontend
npm test
```

## 🚀 Deployment

### Backend Deployment
1. Build the JAR file:
   ```bash
   mvn clean package
   ```

2. Run the JAR file:
   ```bash
   java -jar target/ticketing-system-0.0.1-SNAPSHOT.jar
   ```

### Frontend Deployment
1. Build the application:
   ```bash
   npm run build
   ```

2. Start the production server:
   ```bash
   npm start
   ```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📝 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 📞 Support

For support, email support@ticketingsystem.com or create a ticket in the system.

---

**Built with ❤️ for Leap Finance Assignment**
