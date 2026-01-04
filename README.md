# Chase for Business ACH Payment System

A complete **USD-only payment system** using **Chase for Business ACH transfers** with Angular frontend, Spring Boot backend, and MySQL database.

## 🎯 Features

- ✅ USD-only payments via ACH bank transfers
- ✅ Unique Reference ID generation for each payment
- ✅ Manual and CSV-based payment verification
- ✅ Wallet system with automatic crediting
- ✅ JWT-based authentication
- ✅ Role-based access control (USER/ADMIN)
- ✅ Complete audit logging
- ✅ Responsive Angular UI
- ✅ RESTful API backend

## 🏗️ Architecture

```
┌─────────────┐
│  Angular UI │ (Port 4200)
└──────┬──────┘
       │
       │ HTTP/REST
       │
┌──────▼──────────┐
│  Spring Boot    │ (Port 8080)
│  REST API       │
└──────┬──────────┘
       │
       │ JPA/Hibernate
       │
┌──────▼──────┐
│   MySQL     │ (Port 3306)
│  Database   │
└─────────────┘
```

## 📋 Prerequisites

- **Java 17+** (JDK)
- **Maven 3.6+**
- **MySQL 8.0+**
- **Node.js 18+** and **npm**
- **Git**

## 🚀 Quick Start

### 1. Database Setup

```bash
# Start MySQL (if not running)
# Windows: Start MySQL service
# Linux/Mac: sudo systemctl start mysql

# Create database and user (optional)
mysql -u root -p
```

```sql
CREATE DATABASE chase_payment_system;
-- The application will create tables automatically, or run:
-- source database/schema.sql
```

### 2. Backend Setup

```bash
# Navigate to backend directory
cd backend

# Update database credentials in:
# src/main/resources/application.properties
# - spring.datasource.username=root
# - spring.datasource.password=your_password

# Update Chase bank details in:
# src/main/resources/application.properties
# - chase.account.name=Your Business Name
# - chase.account.number=1234567890
# - chase.routing.number=021000021

# Build and run
mvn clean install
mvn spring-boot:run
```

Backend will start on: `http://localhost:8080/api`

### 3. Frontend Setup

```bash
# Navigate to frontend directory
cd frontend

# Install dependencies
npm install

# Start development server
npm start
# or
ng serve
```

Frontend will start on: `http://localhost:4200`

## 🔐 Default Credentials

The database schema includes default test users:

| Role | Username | Password |
|------|----------|----------|
| Admin | `admin` | `admin123` |
| User | `testuser` | `user123` |

**⚠️ IMPORTANT:** Change these passwords in production!

## 📁 Project Structure

```
.
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/chase/payments/
│   │   │   │   ├── entity/          # JPA entities
│   │   │   │   ├── dto/             # Data Transfer Objects
│   │   │   │   ├── repository/      # JPA repositories
│   │   │   │   ├── service/         # Business logic
│   │   │   │   ├── controller/      # REST controllers
│   │   │   │   ├── config/          # Configuration
│   │   │   │   ├── security/        # Security components
│   │   │   │   └── exception/       # Exception handlers
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/
│   └── pom.xml
├── frontend/
│   ├── src/
│   │   ├── app/
│   │   │   ├── components/      # Angular components
│   │   │   ├── pages/           # Page components
│   │   │   ├── services/        # API services
│   │   │   ├── guards/          # Route guards
│   │   │   └── app.module.ts
│   │   ├── index.html
│   │   ├── main.ts
│   │   └── styles.css
│   ├── package.json
│   ├── angular.json
│   └── tsconfig.json
├── database/
│   └── schema.sql           # Database schema
└── README.md
```

## 🔌 API Endpoints

### Authentication
- `POST /api/auth/login` - User login

### Payments
- `POST /api/payments/create` - Create payment request
- `GET /api/payments/{referenceId}` - Get payment by reference ID
- `GET /api/payments/my-payments` - Get user's payment history
- `POST /api/payments/verify` - Verify payment (Admin only)

### Wallet
- `GET /api/wallet/balance` - Get wallet balance

### Admin
- `POST /api/admin/upload-bank-statement` - Upload CSV for reconciliation (Admin only)

## 📊 Database Schema

### Tables

1. **users** - User accounts
2. **wallet** - User wallets
3. **payment_request** - Payment requests
4. **bank_transactions** - Bank transactions
5. **audit_logs** - Audit trail

See `database/schema.sql` for complete schema.

## 💳 Payment Flow

1. **User creates payment request**
   - System generates unique Reference ID (e.g., `CHASE-20231215-143022-12345`)
   - Payment status: `PENDING`

2. **User receives bank details**
   - Chase account name, number, routing number
   - Instructions to include Reference ID in memo

3. **User initiates ACH transfer**
   - User sends money via their bank
   - Must include Reference ID in description/memo

4. **Admin verification**
   - **Manual:** Admin verifies payment by Reference ID
   - **CSV:** Admin uploads bank statement CSV
   - System matches transactions using Reference ID

5. **Wallet credited**
   - Payment status: `SUCCESS`
   - User wallet automatically credited
   - Audit log created

## 📄 CSV Format

The system accepts CSV files with the following format:

```csv
Date,Amount,Description,Reference
12/15/2023,1000.00,Payment CHASE-20231215-143022-12345,TXN123
12/16/2023,500.00,Another payment CHASE-20231216-090000-54321,TXN124
```

**Required columns:**
- `Date` - Transaction date (MM/dd/yyyy, yyyy-MM-dd, etc.)
- `Amount` - Transaction amount (with or without $)
- `Description` - Transaction description (must contain Reference ID)

**Optional columns:**
- `Reference` - Bank reference number

The system automatically extracts Reference IDs from the description field using pattern matching: `CHASE-YYYYMMDD-HHMMSS-XXXXX`

## 🛠️ Configuration

### Backend Configuration (`application.properties`)

```properties
# Database
spring.datasource.url=jdbc:mysql://localhost:3306/chase_payment_system
spring.datasource.username=root
spring.datasource.password=your_password

# JWT
jwt.secret=your-secret-key-min-256-bits
jwt.expiration=86400000

# Chase Bank Details
chase.bank.name=JPMorgan Chase Bank
chase.account.name=Your Business Name
chase.account.number=1234567890
chase.routing.number=021000021
chase.account.type=Business Checking
chase.instructions=Please include the Reference ID in the memo/description field.
```

### Frontend Configuration

The frontend is configured to proxy API requests to `http://localhost:8080/api` (see `proxy.conf.json`).

## 🔒 Security Features

- ✅ JWT token-based authentication
- ✅ Password hashing with BCrypt
- ✅ Role-based access control (RBAC)
- ✅ Input validation
- ✅ SQL injection protection (JPA)
- ✅ CORS configuration
- ✅ Audit logging for all actions

## 🧪 Testing

### Manual Testing

1. **Login** as user (`testuser` / `user123`)
2. **Create payment request** with amount
3. **View payment details** - note the Reference ID
4. **Login** as admin (`admin` / `admin123`)
5. **Verify payment** using Reference ID
6. **Check wallet balance** - should be credited

### CSV Testing

1. Create a CSV file with sample transactions
2. Include Reference IDs in descriptions
3. Upload via Admin Panel
4. System will auto-match and verify payments

## 📝 Sample API Requests

### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"user123"}'
```

### Create Payment
```bash
curl -X POST http://localhost:8080/api/payments/create \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{"amount":1000.00,"description":"Test payment"}'
```

### Get Payment
```bash
curl -X GET http://localhost:8080/api/payments/CHASE-20231215-143022-12345 \
  -H "Authorization: Bearer YOUR_TOKEN"
```

## 🐛 Troubleshooting

### Backend won't start
- Check MySQL is running
- Verify database credentials in `application.properties`
- Check port 8080 is not in use

### Frontend can't connect to backend
- Verify backend is running on port 8080
- Check CORS configuration
- Verify proxy settings in `proxy.conf.json`

### Database connection errors
- Ensure MySQL is running
- Check database exists: `chase_payment_system`
- Verify username/password in `application.properties`

### CSV upload fails
- Check CSV format matches expected structure
- Ensure Reference IDs are in description field
- Verify file is valid CSV

## 🚀 Production Deployment

### Backend
1. Update `application.properties` for production database
2. Change JWT secret to strong random value
3. Update Chase bank details
4. Set `spring.jpa.hibernate.ddl-auto=validate` (don't auto-create tables)
5. Build JAR: `mvn clean package`
6. Run: `java -jar target/chase-payment-system-1.0.0.jar`

### Frontend
1. Build: `npm run build`
2. Deploy `dist/` folder to web server (Nginx, Apache, etc.)
3. Configure reverse proxy to backend API

### Security Checklist
- [ ] Change default passwords
- [ ] Use strong JWT secret (256+ bits)
- [ ] Enable HTTPS
- [ ] Configure firewall rules
- [ ] Set up database backups
- [ ] Enable audit logging
- [ ] Review CORS settings
- [ ] Use environment variables for secrets

## 📄 License

This project is for demonstration purposes. Modify as needed for your use case.

## 🤝 Support

For issues or questions:
1. Check the troubleshooting section
2. Review logs in backend console
3. Check browser console for frontend errors

## 📚 Technologies Used

- **Frontend:** Angular 15.2.11, Angular Router, HttpClient, TypeScript
- **Backend:** Spring Boot 3.2, Spring Security, Spring Data JPA
- **Database:** MySQL 8.0
- **Authentication:** JWT (jjwt)
- **CSV Processing:** OpenCSV
- **Build Tools:** Maven, npm, Angular CLI

---

**Built with ❤️ for Chase for Business ACH payments**

