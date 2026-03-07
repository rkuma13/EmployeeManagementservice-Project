
EMPLOYEE MANAGEMENT SYSTEM – RUNNING GUIDE
(Spring Boot + Angular + MongoDB)

1. PREREQUISITES
Install:
- Java 17 or 21
- Node.js (LTS)
- Angular CLI  -> npm install -g @angular/cli
- MongoDB Community Server
- MongoDB Compass
- IntelliJ IDEA
- VS Code
- Postman

--------------------------------------------------
2. START MONGODB
Open Command Prompt and run:

mongod

You should see:
Waiting for connections on port 27017

Optional: Use MongoDB Compass
Connection string:
mongodb://localhost:27017

--------------------------------------------------
3. RUN SPRING BOOT (INTELLIJ)
Open IntelliJ → File → Open
Select backend project.

Run main class:
EmployeeManagementApplication.java

Spring Boot will start at:

http://localhost:8080

--------------------------------------------------
4. TEST BACKEND IN POSTMAN

POST
http://localhost:8080/employees

Body (JSON):

{
"name": "Rajan",
"department": "Tech",
"yearlyCTC": 500000
}

Click Send.

Test GET:

GET
http://localhost:8080/employees

--------------------------------------------------
5. CHECK DATA IN MONGODB

Open MongoDB Compass.

Database:
employee_db

Collection:
employees

Example document:

{
"name": "Rajan",
"department": "Tech",
"yearlyCTC": 500000
}

--------------------------------------------------
6. RUN ANGULAR FRONTEND (VS CODE)

Open VS Code.
Open folder: employee-management-frontend

Run:

npm install
ng serve

Frontend URL:

http://localhost:4200

--------------------------------------------------
7. COMPLETE FLOW

Browser
↓
Angular Frontend (4200)
↓
Spring Boot API (8080)
↓
MongoDB Database (27017)

--------------------------------------------------
END
