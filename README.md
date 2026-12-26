# DevOps Build Health Tracker

**CodeAlpha DevOps Internship — Task 3**

A Java application built with Gradle that analyzes build execution records, evaluates pipeline health, and generates structured JSON reports. GitHub Actions automates compilation, testing, verification, and artifact delivery.

## Features

- Automated Java builds with Gradle
- Dependency management using Maven Central
- Build success and failure analysis
- Pipeline health classification
- CSV input validation
- JSON report generation using Gson
- Nine automated JUnit test cases
- Executable JAR packaging
- GitHub Actions CI/CD automation

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 17 | Application development |
| Gradle 8.14.3 | Build automation |
| Gson | JSON report generation |
| JUnit 5 | Automated testing |
| GitHub Actions | Continuous integration and delivery |
| Git and GitHub | Version control |

## Architecture

```mermaid
flowchart TD
    A[CSV Build Records] --> B[Input Validation]
    B --> C[Build Health Tracker]
    C --> D[Statistical Analysis]
    D --> E[Health Classification]
    E --> F[Terminal Dashboard]
    E --> G[JSON Report]
```

## CI/CD Workflow

```mermaid
flowchart TD
    A[Push to GitHub] --> B[GitHub Actions]
    B --> C[Configure Java and Gradle]
    C --> D[Compile and Build]
    D --> E[Automated JUnit Tests]
    E --> F[Package Executable JAR]
    F --> G[Execute Application]
    G --> H[Verify JSON Report]
    H --> I[Publish Build Artifacts]
```

## Project Structure

```text
CodeAlpha_JavaGradle/
├── .github/
│   └── workflows/
│       └── gradle-ci.yml
├── app/
│   ├── src/
│   │   ├── main/java/com/codealpha/buildtracker/
│   │   │   ├── App.java
│   │   │   └── BuildHealthTracker.java
│   │   └── test/java/com/codealpha/buildtracker/
│   │       └── AppTest.java
│   └── build.gradle
├── data/
│   └── builds.csv
├── gradle/
├── gradlew
├── gradlew.bat
├── settings.gradle
└── README.md
```

## Getting Started

### Prerequisites

- Java Development Kit 17
- Git

Gradle is automatically managed through the included Gradle Wrapper.

### Clone the Repository

```bash
git clone https://github.com/bhoopalansinfo-max/CodeAlpha_JavaGradle.git
cd CodeAlpha_JavaGradle
```

### Build and Test

Windows:

```powershell
.\gradlew.bat clean build
```

Linux and macOS:

```bash
./gradlew clean build
```

### Run the Application

```bash
java -jar app/build/libs/app-1.0.0.jar data/builds.csv reports/build-report.json
```

## Sample Output

| Metric | Result |
|---|---|
| Total Builds | 10 |
| Successful Builds | 8 |
| Failed Builds | 2 |
| Success Rate | 80% |
| Average Build Duration | 50 seconds |
| Pipeline Health | WARNING |

## Generated JSON Report

```json
{
  "totalBuilds": 10,
  "successfulBuilds": 8,
  "failedBuilds": 2,
  "successRate": 80.0,
  "averageDurationSeconds": 50.0,
  "healthStatus": "WARNING"
}
```

## Pipeline Health Classification

| Success Rate | Health Status |
|---|---|
| 90% and above | HEALTHY |
| 70% to below 90% | WARNING |
| Below 70% | CRITICAL |
| No build records | NO DATA |

## Automated Testing

The application includes tests for statistical accuracy, pipeline health classification, empty build history, invalid durations, CSV validation, duplicate build IDs, and invalid statuses.

## Continuous Integration and Delivery

Every push to the main branch triggers an automated workflow that builds the application, executes tests, validates the generated report, and publishes downloadable artifacts.

## Learning Outcomes

- Java application development
- Gradle build lifecycle
- Dependency management
- Unit testing and validation
- Executable application packaging
- CI/CD pipeline implementation
- Automated artifact delivery

## Author

**Bhoopalan Sampathkumar**

CodeAlpha DevOps Intern

GitHub: https://github.com/bhoopalansinfo-max