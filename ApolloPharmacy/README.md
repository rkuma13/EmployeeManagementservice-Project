# PharmacyPro

Enterprise-style pharmacy retail management system. This repository contains the Medicine Inventory implementation and the React/Vite dashboard foundation.

## Prerequisites

- Java 17+
- Maven 3.9+
- Node.js 20+
- Docker Desktop

## Start Docker MySQL

Port `3306` is commonly occupied by an existing Windows MySQL service. PharmacyPro Docker MySQL therefore uses host port `3307`.

```powershell
docker compose up -d
docker compose ps
```

Database: `pharmacypro`  
Host: `localhost`  
Port: `3307`  
Username: `root`  
Password: `root`

## Start the backend

```powershell
mvn spring-boot:run
```

API: `http://localhost:8080/api/medicines`  
Swagger UI: `http://localhost:8080/swagger-ui.html`

## Start the frontend

```powershell
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`.

## Inventory API

- `GET /api/medicines?page=0&size=10`
- `GET /api/medicines?name=paracetamol`
- `GET /api/medicines?barcode=BAR-100`
- `POST /api/medicines`
- `PUT /api/medicines/{id}`
- `DELETE /api/medicines/{id}`

## Tests

```powershell
mvn test
```
