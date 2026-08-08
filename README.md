# Job Portal Application

Full-stack job portal with:
- ReactJS + Vite frontend
- Java Spring Boot REST API
- MongoDB
- Register/Login
- JOB SEEKER, EMPLOYER and ADMIN roles
- Job seeker dashboard
- Employer dashboard
- Apply to jobs
- My Applications
- Employer application management
- Admin dashboard
- Job CRUD
- Search and filters

## Demo accounts

After starting the backend, register your own accounts. The first admin can be created by registering with the role ADMIN.

For a real production deployment, ADMIN registration should be disabled and passwords/JWT secrets should be configured securely.

## Requirements
- Java 17+
- Maven 3.9+
- Node.js 18+
- MongoDB running at localhost:27017

## Start backend
```powershell
cd backend
mvn spring-boot:run
```

## Start frontend in a second terminal
```powershell
cd frontend
npm install
npm run dev
```

Open http://localhost:5173
