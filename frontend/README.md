# 💰 FinAdvisor – AI Personal Finance Advisor

FinAdvisor is an AI-powered Personal Finance Management System that analyzes bank statements, tracks expenses, detects unusual spending patterns, and provides intelligent financial suggestions using a smart chatbot.

Built using **React (Frontend) + Spring Boot (Backend) + PostgreSQL (Database)**.

---

## 🚀 Features

### 📊 Bank Statement Analysis
- Upload CSV / PDF bank statements
- Automatic transaction parsing
- Category-wise expense classification
- Monthly spending analysis
- Dynamic category detection
- Smart date parsing (e.g., this month, last 3 months)

### 🤖 AI-Based Financial Advisor
- Personalized saving tips
- Expense reduction recommendations
- Budget optimization suggestions
- Monthly financial health score
- Unusual spending detection (Anomaly detection)
- Natural language formatted responses
- Context-aware chatbot using user transaction data

### 🔐 Security
- JWT-based Authentication
- Spring Security
- Password encryption using BCrypt
- Role-based authorization
- User-specific financial data isolation

---

## 🛠️ Tech Stack

### 🔹 Frontend
- React.js
- Axios
- React Router
- Bootstrap / Tailwind CSS

### 🔹 Backend
- Spring Boot
- Spring Security
- JPA / Hibernate
- REST APIs
- Lombok

### 🔹 Database
- PostgreSQL

### 🔹 AI Integration
- OpenAI API (for intelligent financial suggestions & chatbot responses)

---

## ⚙️ Backend Setup (Spring Boot)

### 1️⃣ Clone Repository

```bash
git clone https://github.com/BhumilVasoya/finadvisor.git
cd finadvisor/backend
```

### 2️⃣ Create PostgreSQL Database

```sql
CREATE DATABASE finance_db;
```

### 3️⃣ Configure `application.properties`

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/finance_db
spring.datasource.username=postgres
spring.datasource.password=your_password

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

jwt.secret=your_secret_key

openai.api.key=your_openai_api_key
```

### 4️⃣ Run Backend

```bash
mvn clean install
mvn spring-boot:run
```

Backend runs on:

```
http://localhost:8080
```

---

## ⚛️ Frontend Setup (React)

```bash
cd frontend
npm install
npm run dev
```

Frontend runs on:

```
http://localhost:5173
```

Make sure backend is running before starting frontend.

---

## 🧠 Financial Score Calculation

Financial Health Score is calculated based on:

- Savings Ratio
- Essential vs Non-essential Spending
- Spending Consistency
- Unusual Expense Detection
- Budget Adherence

Score Range: **0 - 100**

---

## 📈 How It Works

1. User registers & logs in  
2. Uploads bank statement  
3. System parses and stores transactions  
4. Categorizes expenses  
5. Generates monthly summaries  
6. Detects anomalies  
7. Calculates financial score  
8. AI chatbot provides personalized financial advice  

---

## 🔒 Security Implementation

- JWT Token authentication
- Spring Security configuration
- BCrypt password hashing
- Protected REST APIs
- CORS configuration for frontend-backend communication

---

## 📦 Future Enhancements

- Investment recommendation engine
- Credit score prediction
- Real-time bank API integration
- Machine learning spending prediction
- Mobile application version
- Dashboard with advanced analytics

---

## 👨‍💻 Author

**Bhumil Vasoya**  
AI & Full Stack Developer  

---

## ⭐ Support

If you like this project, give it a ⭐ on GitHub!

---