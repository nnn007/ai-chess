@echo off
echo Checking for Maven...
where mvn >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo Maven not found. Installing Maven using Chocolatey...
    where choco >nul 2>nul
    if %ERRORLEVEL% NEQ 0 (
        echo Chocolatey not found. Please install Maven manually from https://maven.apache.org/download.cgi
        pause
        exit /b 1
    )
    choco install maven -y
    refreshenv
)

echo Building the application...
mvn clean package -DskipTests

echo Build complete!
pause
