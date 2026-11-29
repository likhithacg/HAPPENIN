# 🎉 HAPPENIN – Event Discovery and Management Platform

**HAPPENIN** is a full-stack event discovery and management platform developed using Java, Spring Boot, PostgreSQL, HTML, CSS, and JavaScript.

The platform connects event attendees, organizers, and administrators through a centralized system for discovering events, managing bookings, processing payments, and handling event operations.

## ✨ Features

### For Attendees
- Browse and discover events.
- Search and filter events.
- Personalized event recommendations.
- Add events to favourites and wishlist.
- Book event tickets.
- Secure online payments using Razorpay.
- Digital QR-code tickets.
- Booking notifications and email reminders.
- Submit event reviews and ratings.
- View event locations and directions.

### For Organizers
- Create and manage events.
- View and manage attendee bookings.
- Track ticket sales and revenue through analytics.
- Scan QR tickets for attendee check-in.

### For Administrators
- Admin dashboard.
- Manage users and platform activities.
- Monitor event and booking information.

### Additional Functionality
- Email integration.
- QR-code ticket generation and validation.
- Booking and ticket fraud-prevention checks.

## 🛠️ Technology Stack

| Component | Technology |
|---|---|
| Frontend | HTML, CSS, JavaScript |
| Backend | Java, Spring Boot |
| Database | PostgreSQL |
| ORM | Spring Data JPA / Hibernate |
| Build Tool | Maven |
| Payment Gateway | Razorpay |
| Email Service | Gmail SMTP |
| QR Code | ZXing |
| Maps | Google Maps |
| Development Tools | Antigravity , Git, GitHub |

## 📁 Project Structure

```text
HAPPENIN/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/happenin/backend/
│   │   │   │   ├── config/
│   │   │   │   ├── controller/
│   │   │   │   ├── dto/
│   │   │   │   ├── entity/
│   │   │   │   ├── repository/
│   │   │   │   └── service/
│   │   │   │
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   │
│   │   └── test/
│   ├── pom.xml
│   └── mvnw
│
├── frontend/
│   ├── index.html
│   ├── organizer-dashboard.html
│   └── scanner.html
│
└── .gitignore
```

## ⚙️ Installation and Setup

### Prerequisites

- Java JDK 17 or later
- PostgreSQL
- Maven (or use the included Maven Wrapper)
- Visual Studio Code or another Java IDE
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/likhithacg/HAPPENIN.git
cd HAPPENIN
```

### 2. Create the Database

Open PostgreSQL and execute:

```sql
CREATE DATABASE happenin_db;
```

### 3. Configure Environment Variables

Configure the following environment variables on your system:

```text
DB_PASSWORD=your_database_password
RAZORPAY_KEY_ID=your_razorpay_key_id
RAZORPAY_KEY_SECRET=your_razorpay_key_secret
HAPPENIN_EMAIL=your_email
HAPPENIN_EMAIL_APP_PASSWORD=your_email_app_password
```

Never commit actual passwords, API keys, or other credentials to GitHub.

### 4. Run the Backend

Open Terminal:

```bash
cd backend
./mvnw spring-boot:run
```

The backend runs at:

```text
http://localhost:8080
```

### 5. Run the Frontend

Open the frontend entry page:

```text
frontend/index.html
```

You can open it in your browser or use the VS Code Live Server extension.

## 🔐 Security

- Sensitive credentials are configured through environment variables.
- Payment processing is integrated with Razorpay.
- QR-code ticket validation supports event check-in.
- Booking validation helps prevent fraudulent booking activity.

## 🚀 Future Enhancements

- Cloud deployment.
- Improved mobile responsiveness.
- Enhanced reporting and analytics.
- Additional event discovery capabilities.

## 👩‍💻 Developer

**Likhitha C G**

GitHub: [@likhithacg](https://github.com/likhithacg)

## 📄 License

This project is developed for academic and educational purposes.

## 📸 Project Screenshots

### Screenshot 1
![HAPPENIN Screenshot 1](HAPPENIN_1.png)

### Screenshot 2
![HAPPENIN Screenshot 2](HAPPENIN_2.png)

### Screenshot 3
![HAPPENIN Screenshot 3](HAPPENIN_3.png)

### Screenshot 4
![HAPPENIN Screenshot 4](HAPPENIN_4.png)

### Screenshot 5
![HAPPENIN Screenshot 5](HAPPENIN_5.png)
