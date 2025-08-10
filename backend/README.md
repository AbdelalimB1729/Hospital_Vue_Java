# Hospital Management System - Backend

This is the Spring Boot backend for the Hospital Management System.

## Features

- **RESTful API** with Spring Boot 3.x
- **SQLite Database** for local storage
- **JWT Authentication** with Spring Security
- **Role-based Authorization** (Admin, Doctor, Receptionist)
- **Swagger/OpenAPI Documentation**
- **Data Validation** and Error Handling
- **CORS Configuration** for frontend integration

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

## Quick Start

1. **Clone the repository** (if not already done)
2. **Navigate to the backend directory:**
   ```bash
   cd backend
   ```

3. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```

4. **Access the application:**
   - API Base URL: `http://localhost:8080`
   - Swagger UI: `http://localhost:8080/swagger-ui.html`
   - API Documentation: `http://localhost:8080/api-docs`

## Database

The application uses SQLite as the database, which is automatically created at `hospital.db` in the backend directory. The database will be populated with sample data on first run.

## API Endpoints

### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/logout` - User logout

### Patients
- `GET /api/patients` - Get all patients
- `GET /api/patients/{id}` - Get patient by ID
- `POST /api/patients` - Create new patient
- `PUT /api/patients/{id}` - Update patient
- `DELETE /api/patients/{id}` - Delete patient

### Doctors
- `GET /api/doctors` - Get all doctors
- `GET /api/doctors/{id}` - Get doctor by ID
- `POST /api/doctors` - Create new doctor
- `PUT /api/doctors/{id}` - Update doctor
- `DELETE /api/doctors/{id}` - Delete doctor

### Appointments
- `GET /api/appointments` - Get all appointments
- `GET /api/appointments/{id}` - Get appointment by ID
- `POST /api/appointments` - Create new appointment
- `PUT /api/appointments/{id}` - Update appointment
- `DELETE /api/appointments/{id}` - Delete appointment

### Departments
- `GET /api/departments` - Get all departments
- `GET /api/departments/{id}` - Get department by ID
- `POST /api/departments` - Create new department
- `PUT /api/departments/{id}` - Update department
- `DELETE /api/departments/{id}` - Delete department

### Medical Records
- `GET /api/medical-records` - Get all medical records
- `GET /api/medical-records/{id}` - Get medical record by ID
- `POST /api/medical-records` - Create new medical record
- `PUT /api/medical-records/{id}` - Update medical record
- `DELETE /api/medical-records/{id}` - Delete medical record

## Default Users

The system comes with pre-configured users:

- **Admin**: username: `admin`, password: `admin123`
- **Doctor**: username: `doctor`, password: `doctor123`
- **Receptionist**: username: `receptionist`, password: `receptionist123`

## Project Structure

```
backend/
├── src/
│   ├── main/
│   │   ├── java/com/hospital/
│   │   │   ├── config/          # Configuration classes
│   │   │   ├── controller/      # REST controllers
│   │   │   ├── dto/            # Data Transfer Objects
│   │   │   ├── entity/         # JPA entities
│   │   │   ├── repository/     # Data access layer
│   │   │   ├── security/       # Security configuration
│   │   │   ├── service/        # Business logic
│   │   │   └── HospitalManagementApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/                   # Test files
├── pom.xml                     # Maven dependencies
└── README.md
```

## Configuration

The application configuration is in `src/main/resources/application.properties`:

- **Server Port**: 8080
- **Database**: SQLite (hospital.db)
- **JWT Secret**: Configured in properties
- **CORS**: Enabled for frontend integration

## Security

- JWT-based authentication
- Role-based authorization
- Password encryption using BCrypt
- Input validation and sanitization
- CORS configuration for frontend integration

## Development

### Building the Project
```bash
mvn clean compile
```

### Running Tests
```bash
mvn test
```

### Creating JAR
```bash
mvn clean package
```

## Troubleshooting

1. **Port already in use**: Change the port in `application.properties`
2. **Database issues**: Delete `hospital.db` and restart the application
3. **CORS issues**: Check the CORS configuration in `SecurityConfig.java`

## API Documentation

Once the application is running, visit `http://localhost:8080/swagger-ui.html` to see the interactive API documentation.
