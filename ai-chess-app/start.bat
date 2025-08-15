@echo off
echo Starting AI Chess Application...
echo.

REM Check if Java is installed
java -version >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Java is not installed or not in PATH
    echo Please install Java 17 or higher and try again
    pause
    exit /b 1
)

REM Check if JAR file exists
if not exist "target\ai-chess-app-1.0.0.jar" (
    echo JAR file not found. Building the application...
    echo.
    if exist "maven\apache-maven-3.9.6\bin\mvn.cmd" (
        .\maven\apache-maven-3.9.6\bin\mvn.cmd clean package -DskipTests
    ) else (
        echo ERROR: Maven not found. Please run setup-maven.ps1 first
        pause
        exit /b 1
    )
)

echo Starting the chess application...
echo The application will be available at: http://localhost:8080
echo.
echo Features:
echo - Play chess against AI (no API key required)
echo - Beautiful web interface
echo - Game history and move tracking
echo - Responsive design for mobile and desktop
echo.
echo Press Ctrl+C to stop the application
echo.

java -jar target\ai-chess-app-1.0.0.jar

echo.
echo Application stopped.
pause
