# 🏥 Hospital Management System

A modern, full-stack hospital management application built with Vue.js frontend and Spring Boot backend, featuring comprehensive patient, doctor, appointment, and medical record management.

## ✨ Features

- **🔐 Secure Authentication**: JWT-based authentication with role-based access control (Admin, Doctor, Receptionist)
- **👥 Patient Management**: Complete patient registration, medical history, and profile management
- **👨‍⚕️ Doctor Management**: Doctor profiles, specialties, and department assignments
- **📅 Appointment Scheduling**: Interactive appointment booking and management system
- **🏢 Department Management**: Hospital department organization and administration
- **📋 Medical Records**: Comprehensive medical record keeping and history tracking
- **📊 Dashboard Analytics**: Real-time statistics and hospital overview
- **🔍 Advanced Search**: Search functionality across all entities
- **📱 Responsive Design**: Modern, mobile-friendly user interface

## 🛠️ Tech Stack

**Frontend:**
- Vue.js 3 with Composition API
- Pinia for state management
- Vue Router for navigation
- Tailwind CSS for styling
- Vite for build tooling

**Backend:**
- Spring Boot 3.2.0
- Spring Security with JWT
- Spring Data JPA
- H2 Database (development)
- Maven for dependency management

**Development Tools:**
- Swagger/OpenAPI for API documentation
- H2 Console for database management
- CORS configuration for cross-origin requests

## 🚀 Quick Start

### Prerequisites
- Java 17 or higher
- Node.js 16 or higher
- Maven (included in the project)

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/AbdelalimB1729/Hospital_Vue_Java.git
   cd Hospital_Vue_Java
   ```

2. **Start the Backend**
   ```bash
   cd backend
   java -jar target/hospital-management-system-1.0.0.jar --server.port=8081
   ```

3. **Start the Frontend**
   ```bash
   cd frontend
   npm install
   npm run dev
   ```

4. **Access the Application**
   - Frontend: http://localhost:5173
   - Backend API: http://localhost:8081
   - API Documentation: http://localhost:8081/swagger-ui.html
   - H2 Console: http://localhost:8081/h2-console

## 🔑 Demo Credentials

- **Admin**: `admin` / `admin123`
- **Doctor**: `doctor` / `doctor123`
- **Receptionist**: `receptionist` / `receptionist123`

## 📁 Project Structure

```
Hospital_Vue_Java/
├── frontend/                 # Vue.js frontend application
│   ├── src/
│   │   ├── components/      # Reusable Vue components
│   │   ├── views/          # Page components
│   │   ├── stores/         # Pinia state management
│   │   └── router/         # Vue Router configuration
│   ├── package.json
│   └── vite.config.js
├── backend/                 # Spring Boot backend application
│   ├── src/main/java/
│   │   ├── controller/     # REST API controllers
│   │   ├── entity/         # JPA entities
│   │   ├── repository/     # Data access layer
│   │   ├── service/        # Business logic
│   │   └── security/       # JWT authentication
│   ├── pom.xml
│   └── target/
├── start-backend.ps1       # Backend startup script
├── start-frontend-only.ps1 # Frontend startup script
├── start-project.ps1       # Full project startup script
└── README.md
```

## 🔧 Configuration

- **Database**: H2 in-memory database (configurable for production)
- **Ports**: Frontend (5173), Backend (8081)
- **CORS**: Configured for local development
- **Security**: JWT tokens with configurable expiration

## 📋 API Endpoints

### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/logout` - User logout

### Patients
- `GET /api/patients` - Get all patients
- `POST /api/patients` - Create new patient
- `PUT /api/patients/{id}` - Update patient
- `DELETE /api/patients/{id}` - Delete patient

### Doctors
- `GET /api/doctors` - Get all doctors
- `POST /api/doctors` - Create new doctor
- `PUT /api/doctors/{id}` - Update doctor
- `DELETE /api/doctors/{id}` - Delete doctor

### Departments
- `GET /api/departments` - Get all departments
- `POST /api/departments` - Create new department
- `PUT /api/departments/{id}` - Update department
- `DELETE /api/departments/{id}` - Delete department

### Appointments
- `GET /api/appointments` - Get all appointments
- `POST /api/appointments` - Create new appointment
- `PUT /api/appointments/{id}` - Update appointment
- `DELETE /api/appointments/{id}` - Delete appointment

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🆘 Support

If you encounter any issues or have questions, please open an issue on GitHub.

## 🔗 Links

- **Repository**: https://github.com/AbdelalimB1729/Hospital_Vue_Java.git
- **Issues**: https://github.com/AbdelalimB1729/Hospital_Vue_Java/issues

---

**Tags**: `vue.js`, `spring-boot`, `hospital-management`, `medical-system`, `full-stack`, `jwt-authentication`, `responsive-design`, `api-rest`
