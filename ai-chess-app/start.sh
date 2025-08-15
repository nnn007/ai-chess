#!/bin/bash

echo "Starting AI Chess Application..."
echo

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "ERROR: Java is not installed or not in PATH"
    echo "Please install Java 17 or higher and try again"
    exit 1
fi

# Check if JAR file exists
if [ ! -f "target/ai-chess-app-1.0.0.jar" ]; then
    echo "JAR file not found. Building the application..."
    echo
    if [ -f "maven/apache-maven-3.9.6/bin/mvn" ]; then
        ./maven/apache-maven-3.9.6/bin/mvn clean package -DskipTests
    else
        echo "ERROR: Maven not found. Please run setup-maven.ps1 first"
        exit 1
    fi
fi

echo "Starting the chess application..."
echo "The application will be available at: http://localhost:8080"
echo
echo "Features:"
echo "- Play chess against AI (no API key required)"
echo "- Beautiful web interface"
echo "- Game history and move tracking"
echo "- Responsive design for mobile and desktop"
echo
echo "Press Ctrl+C to stop the application"
echo

java -jar target/ai-chess-app-1.0.0.jar

echo
echo "Application stopped."
