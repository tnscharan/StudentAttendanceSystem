# 🎓 Student Attendance System (SAS)

A full-featured, professional Java Swing desktop application for tracking student attendance, managing marks, and generating reports. Built with a modern dark theme, secure authentication, and robust database operations.

---

## 🎨 Features
- **Aesthetic UI**: Deep Navy & Cyan professional dark theme designed using Java Swing.
- **Role-Based Access**: Specialized dashboards for Admins, Faculty, and Students.
- **Admin Panel**: Add and manage students, branches, subjects, view comprehensive reports, and post announcements.
- **Faculty Portal**: Record student attendance and enter grades/marks dynamically pulled from the database.
- **Student Portal**: Check attendance metrics, subject marks, and latest announcements.
- **Secure Hashing**: SHA-256 password hashing with salt to prevent credential exposure.
- **Performance**: Non-blocking database calls using `SwingWorker` threads.

---

## 🏗️ Project Structure

```text
StudentAttendanceSystem-main/
├── SAS/
│   ├── src/
│   │   └── com/attendance/
│   │       ├── Main.java                  # Application entry point
│   │       ├── dao/                       # Database access layer (DAOs)
│   │       ├── model/                     # Object models
│   │       ├── ui/                        # Swing UI frames and panels
│   │       └── util/                      # Helpers, DB connection, and Theme
│   ├── lib/
│   │   └── mysql-connector-j-8.4.0.jar   # MySQL Database Driver
│   ├── absents-bd.sql                     # MySQL database schema and mock data
│   ├── build.sh / build.bat               # Platform compilation scripts
│   └── run.sh                             # Run script for Unix systems
└── README.md                              # Project documentation (This file)
```

---

## 🚀 Setup & Installation

### 1. Prerequisites
- **JDK 11 or later** installed.
- **MySQL Server 8.x** running locally (port `3306`).

### 2. Database Setup
Import the database schema and seed data into your MySQL server:
```bash
mysql -u root -p < SAS/absents-bd.sql
```

### 3. Database Credentials Configuration
Open [DBConnection.java](file:///c:/Users/CHARAN/Downloads/StudentAttendanceSystem-main/SAS/src/com/attendance/util/DBConnection.java) and configure your MySQL username and password:
```java
private static final String URL = "jdbc:mysql://localhost:3306/attendance_db";
private static final String USER = "root";
private static final String PASS = "YOUR_PASSWORD"; // Update this
```

### 4. Build & Launch

#### On Windows:
Double-click `SAS/build.bat` or run:
```cmd
cd SAS
build.bat
java -cp "out;lib\mysql-connector-j-8.4.0.jar" com.attendance.Main
```

#### On Linux / macOS:
```bash
cd SAS
chmod +x build.sh run.sh
./build.sh
./run.sh
```

---

## 🔐 Default Logins

| Role | Username | Password |
|------|----------|----------|
| **Admin** | `admin` | `admin123` |
| **Faculty** | `faculty1` | `faculty123` |
| **Student** | `student1` | `pass123` |
| **Student** | `student2` | `pass123` |

---

## 🛠️ Tech Stack
- **Frontend**: Java Swing & AWT
- **Backend**: Core Java (JDBC, Multi-threading)
- **Database**: MySQL 8.0+
- **Driver**: MySQL Connector/J 8.4.0
