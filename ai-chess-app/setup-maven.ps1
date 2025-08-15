# PowerShell script to download and setup Maven
$mavenVersion = "3.9.6"
$mavenUrl = "https://archive.apache.org/dist/maven/maven-3/$mavenVersion/binaries/apache-maven-$mavenVersion-bin.zip"
$downloadPath = "$env:TEMP\apache-maven-$mavenVersion-bin.zip"
$extractPath = "$PWD\maven"

Write-Host "Downloading Maven $mavenVersion..."
try {
    Invoke-WebRequest -Uri $mavenUrl -OutFile $downloadPath
    Write-Host "Maven downloaded successfully."
    
    Write-Host "Extracting Maven..."
    Expand-Archive -Path $downloadPath -DestinationPath $extractPath -Force
    
    # Set up Maven environment
    $mavenHome = "$extractPath\apache-maven-$mavenVersion"
    $env:MAVEN_HOME = $mavenHome
    $env:PATH = "$mavenHome\bin;$env:PATH"
    
    Write-Host "Maven setup complete!"
    Write-Host "Maven Home: $mavenHome"
    
    # Test Maven installation
    & "$mavenHome\bin\mvn.cmd" --version
    
    Write-Host "Now building the project..."
    & "$mavenHome\bin\mvn.cmd" clean package -DskipTests
    
} catch {
    Write-Host "Error: $_"
    exit 1
}
