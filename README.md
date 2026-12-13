# 🚀 SATELLITE WATCH
### Satellite Health Monitoring and Emergency Alert System

**SATELLITE WATCH** is a Java-based desktop application that simulates satellite health monitoring through an interactive space-themed mission control dashboard.

The system monitors important satellite parameters, evaluates their health conditions, and generates emergency alerts when abnormal readings are detected.

It provides a visual representation of satellite monitoring using Java Swing, Java Graphics, and animated orbital elements.

---

## 🌌 Project Overview

Satellites operate in space and need continuous monitoring to ensure their systems function properly.

SATELLITE WATCH demonstrates how satellite health can be monitored by checking important parameters such as battery level, fuel capacity, temperature, signal strength, and orbital altitude.

The application uses simulated satellite data to identify whether a satellite is in a NORMAL, WARNING, or CRITICAL condition.

## ✨ Features

- **Interactive Mission Control Dashboard:** Space-themed interface with an animated background.
- **Satellite Selection:** Monitor three simulated satellites – INSAT-01, GSAT-02, and NAVIC-03.
- **Orbital Animation:** Animated satellite moving around an illustrated Earth.
- **Telemetry Monitoring:** Displays battery, fuel, temperature, signal strength, and altitude.
- **Health Status Detection:** Automatically classifies satellite health.
- **Emergency Alerts:** Displays alerts when critical conditions are detected.
- **Data Update:** Allows users to enter and update satellite readings.
- **Reset Function:** Restores the original satellite readings.
- **Mission Event Log:** Records important user actions and monitoring events.
- **Animation Controls:** Pause and resume the orbital animation.

## 🛰️ Satellites Included

| Satellite | Battery | Fuel | Temperature | Signal | Initial Status |
|---|---:|---:|---:|---:|---|
| INSAT-01 | 85% | 72% | 28°C | 95% | NORMAL |
| GSAT-02 | 18% | 45% | 85°C | 25% | CRITICAL |
| NAVIC-03 | 55% | 15% | 60°C | 75% | WARNING |

*All readings are sample simulation values.*

## ⚙️ Health Monitoring Logic

The application evaluates satellite health using conditional statements.

| Condition | Health Status |
|---|---|
| Battery below 20%, fuel below 10%, temperature above 70°C, or signal below 30% | CRITICAL |
| Battery below 40%, fuel below 20%, temperature above 55°C, or signal below 60% | WARNING |
| None of the above conditions | NORMAL |

A CRITICAL condition triggers an emergency alert.

## 🛠️ Technologies Used

- **Programming Language:** Java
- **GUI Framework:** Java Swing
- **Graphics:** Java AWT and Java 2D
- **Animation:** Swing Timer
- **IDE:** Visual Studio Code
- **JDK:** Java 21

## 📂 Project Structure

```text
SATELLITE-WATCH/
│
├── SatelliteWatchGUI.java
├── README.md
└── .gitignore
```

## ▶️ How to Run the Project

### Prerequisites

- Java Development Kit (JDK 21 or compatible version)
- Visual Studio Code or any Java-supported IDE

### Step 1: Clone the repository

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
```

### Step 2: Open the project folder

```bash
cd SATELLITE-WATCH
```

### Step 3: Compile the Java program

```bash
javac SatelliteWatchGUI.java
```

### Step 4: Run the application

```bash
java -cp . SatelliteWatchGUI
```

## 🧪 Testing

The following scenarios can be tested:

1. Select INSAT-01 and verify NORMAL status.
2. Select GSAT-02 and verify CRITICAL status and emergency alert.
3. Select NAVIC-03 and verify WARNING status.
4. Modify telemetry values and click Update Data.
5. Enter invalid values to test input validation.
6. Reset satellite readings.
7. Pause and resume orbital animation.

## 🎓 Java Concepts Demonstrated

- Classes and Objects
- Constructors
- Arrays
- Methods
- Conditional Statements
- Exception Handling
- Java Swing Components
- Event Handling
- Timers
- Graphics Programming

## 🔮 Future Enhancements

- Integration with real satellite telemetry sources.
- Database storage for historical satellite readings.
- Graphical representation of telemetry trends.
- Advanced satellite tracking and monitoring.
- More detailed emergency notification mechanisms.

## ⚠️ Important Note

This project is an educational Java simulation developed for academic purposes.

The satellite readings, orbital animation, and health conditions are simulated. The application does not connect to real satellites or receive live ISRO telemetry.

## 👩‍💻 Project Purpose

Developed as a Java micro project to demonstrate object-oriented programming, graphical user interface development, event handling, animation, and conditional-based health monitoring.

---

<<<<<<< HEAD
**SATELLITE WATCH – Monitoring Satellite Health, One Orbit at a Time.** 🚀
=======
**SATELLITE WATCH – Monitoring Satellite Health, One Orbit at a Time.** 🚀
>>>>>>> 68e20481730edec4b5d9095d990e82f9326b386f
