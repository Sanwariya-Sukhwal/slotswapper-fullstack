# SlotSwapper – Full Stack Time-Slot Swapping App
# Overview

SlotSwapper is a peer-to-peer time-slot scheduling application that lets users mark their busy calendar events as swappable and exchange them with other users.
Built as part of a Full Stack Internship Challenge at ServiceHive, the project demonstrates skills in Spring Boot, JWT security, RESTful APIs, and React-based frontend state management.

# Core Features

JWT Authentication – Sign-Up / Login using secure tokens
Event Management – Create, update, delete events with statuses: BUSY, SWAPPABLE, SWAP_PENDING
Swapping System – Request, accept, or reject event swaps between users
Marketplace – View other users’ swappable slots
Dynamic State – Dashboard and request views update automatically after swaps
Protected Routes – Only authenticated users can access the main pages


# Tech Stack
Layer	    Technology
Frontend	React 18, Axios, React Router DOM, Vite
Backend	    Spring Boot 3, Spring Security, JPA (Hibernate), Lombok
Database	PostgreSQL
Auth	    JWT (JSON Web Token)
Build Tools	Maven (Backend), npm / Vite (Frontend)
IDE	IntelliJ IDEA + VS Code


# Project Structure

SlotSwapper/
├── backend/                 # Spring Boot backend (IntelliJ)
│   ├── src/main/java/com/slotswapper/
│   │   ├── controller/      # REST controllers (Auth, Event, Swap)
│   │   ├── service/         # Business logic
│   │   ├── repository/      # JPA repositories
│   │   ├── entity/          # Entities (User, Event, SwapRequest)
│   │   ├── dto/             # DTOs for request/response
│   │   ├── security/        # JWT config & filters
│   │   └── exception/       # Global exception handler
│   └── resources/
│       └── application.properties
│
├── frontend/                # React frontend (VS Code)
│   ├── src/
│   │   ├── api/axiosInstance.js
│   │   ├── components/Navbar.jsx
│   │   ├── pages/
│   │   │   ├── Dashboard.jsx
│   │   │   ├── EventCreate.jsx
│   │   │   ├── EventUpdate.jsx
│   │   │   ├── Marketplace.jsx
│   │   │   ├── Requests.jsx
│   │   │   ├── Login.jsx
│   │   │   └── Signup.jsx
│   │   ├── App.jsx
│   │   └── index.css
│   └── package.json
│
└── README.md


# Backend Setup (Spring Boot + PostgreSQL)
1. Prerequisites
Java 17+
Maven
PostgreSQL (running locally)
IntelliJ IDEA

2️. Configure Database
Edit backend/src/main/resources/application.properties:

spring.datasource.url=jdbc:postgresql://localhost:5432/slotswapper
spring.datasource.username=postgres
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update

jwt.secret=your_jwt_secret_key
jwt.expiration=86400000

3️. Run Backend
In IntelliJ:
simply click ▶ Run Application.

The API runs on
http://localhost:8080



# Frontend Setup (React + Vite)
1️. Prerequisites
Node.js 18+ and npm
VS Code

2️. Install & Run
cd frontend
npm install
npm run dev


The app runs on
http://localhost:5173

# Authentication Flow
User signs up → data stored in PostgreSQL.
User logs in → backend issues JWT token.
Token stored in localStorage.
All protected requests send:
Authorization: Bearer <token>
X-USER-ID: <userId>

# Key API Endpoints
Method	   Endpoint	                    Description
# Auth		
POST	   /api/auth/signup	            Register a new user
POST	   /api/auth/login         	    Login, returns JWT

# Events		
GET	       /api/events/me	            Fetch current user’s events
POST	   /api/events	                Create event
PUT	       /api/events/{id}	            Update event
DELETE	   /api/events/{id}	            Delete event
GET	       /api/events/swappable	    Get all swappable events (except self)

# Swap Requests		
POST	   /api/swap/request	        Request swap { myEventId, theirEventId }
GET	       /api/swap/incoming	        Incoming swap requests
GET	       /api/swap/outgoing	        Outgoing swap requests
POST	   `/api/swap/response/{id}?accept=true	false`

# Frontend Pages Overview
Page	                   Route	                       Purpose
Login / Signup	           /login, /signup	               Auth forms
Dashboard	               /	                           View, edit, delete own events
EventCreate	               /create-event	               Add new event
EventUpdate	               /update-event/:id	           Update event details
Marketplace	               /marketplace	                   Browse & request other users’ swappable slots
Requests	               /requests	                   Manage incoming & outgoing swap requests
