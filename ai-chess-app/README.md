# AI Chess Application

A complete Java SpringBoot web application that allows users to play chess against AI opponents. The application features a **fallback AI** that works without requiring an OpenAI API key, making it ready to use locally.

## 🎯 Features

- **Interactive Chess Board**: Beautiful, responsive chess board with drag-and-drop piece movement
- **Fallback AI**: Built-in chess AI that doesn't require external API keys
- **OpenAI Integration**: Optional integration with GPT-3.5 Turbo or GPT-4 (when API key is provided)
- **Real-time Updates**: Game state synchronization with automatic move updates
- **Game Management**: Create, save, and resume chess games
- **Modern UI**: Professional, mobile-responsive interface with smooth animations
- **Move History**: Track all moves with algebraic notation
- **Game Status**: Real-time game status including check, checkmate, and draw detection

## 🚀 Quick Start

### Prerequisites
- **Java 17** or higher
- **Maven 3.6+** (included in the project)
- No OpenAI API key required (fallback AI included)

### Running the Application

1. **Clone and navigate to the project:**
   ```bash
   cd ai-chess-app
   ```

2. **Build the application:**
   ```bash
   ./maven/apache-maven-3.9.6/bin/mvn clean package -DskipTests
   ```
   Or on Windows:
   ```cmd
   .\maven\apache-maven-3.9.6\bin\mvn.cmd clean package -DskipTests
   ```

3. **Run the application:**
   ```bash
   java -jar target/ai-chess-app-1.0.0.jar
   ```

4. **Open your browser and go to:**
   ```
   http://localhost:8080
   ```

## 🎮 How to Play

1. Click "Start Your First Game" or "New Game"
2. Enter your name
3. Choose your color (White or Black)
4. Select AI difficulty:
   - **GPT-3.5 Turbo (Balanced)**: Uses fallback AI (no API key needed)
   - **GPT-4 (Advanced)**: Uses fallback AI (no API key needed)
5. Click "Start Game"
6. Make moves by clicking and dragging pieces
7. The AI will automatically respond with its move

## 🤖 AI Implementation

### Fallback AI (Default)
The application includes a sophisticated fallback AI that:
- Evaluates piece values and position control
- Implements opening principles (center control, piece development)
- Considers piece safety and captures
- Provides check and checkmate detection
- Makes strategic decisions without external dependencies

### OpenAI Integration (Optional)
When an OpenAI API key is provided via environment variable:
```bash
export OPENAI_API_KEY="your-openai-api-key-here"
java -jar target/ai-chess-app-1.0.0.jar
```

The application will attempt to use OpenAI first, falling back to the local AI if unavailable.

## 🏗️ Project Structure

```
ai-chess-app/
├── src/main/java/com/aichess/
│   ├── ai/                          # AI implementations
│   │   ├── ChessAIService.java      # Main AI service with fallback
│   │   ├── FallbackChessAI.java     # Local chess AI implementation
│   │   └── OpenAIClient.java        # OpenAI API client
│   ├── chess/                       # Chess game logic
│   │   ├── ChessBoard.java          # Board representation
│   │   └── MoveValidator.java       # Move validation and rules
│   ├── controller/                  # REST API endpoints
│   ├── service/                     # Business logic
│   ├── model/                       # JPA entities
│   ├── dto/                         # Data transfer objects
│   └── config/                      # Configuration classes
├── src/main/resources/
│   ├── static/                      # Frontend assets
│   │   ├── index.html              # Main web interface
│   │   ├── css/styles.css          # Styling
│   │   └── js/                     # JavaScript files
│   └── application.properties       # Application configuration
├── maven/                          # Portable Maven installation
├── target/                         # Build output
└── README.md                       # This file
```

## 🔧 Configuration

### Application Properties
The application can be configured via `src/main/resources/application.properties`:

```properties
# Server Configuration
server.port=8080

# Database Configuration (H2 for development)
spring.datasource.url=jdbc:h2:mem:testdb
spring.h2.console.enabled=true

# OpenAI API Configuration (optional)
openai.api.key=${OPENAI_API_KEY:}
openai.api.base-url=https://api.openai.com/v1
```

### Environment Variables
- `OPENAI_API_KEY`: Your OpenAI API key (optional - fallback AI used if not provided)

## 🌐 API Endpoints

### Game Management
- `POST /api/chess/games` - Create a new game
- `GET /api/chess/games/{gameId}` - Get game details
- `GET /api/chess/games?playerName={name}` - Get player's games
- `GET /api/chess/games/active` - Get active games

### Game Actions
- `POST /api/chess/games/{gameId}/moves` - Make a move
- `POST /api/chess/games/{gameId}/resign` - Resign game

### System
- `GET /api/chess/health` - Health check

## 🧪 Testing

### API Testing
Use the included test script:
```bash
# PowerShell
.\test-api.ps1
```

### Manual Testing
1. Health check: `curl http://localhost:8080/api/chess/health`
2. Create game: Use the web interface or API
3. Make moves: Use the interactive chess board

## 🚀 Deployment

### Local Development
```bash
java -jar target/ai-chess-app-1.0.0.jar
```

### Production Deployment
1. Build the application: `mvn clean package -DskipTests`
2. Copy the JAR file to your server
3. Run with production settings:
   ```bash
   java -jar ai-chess-app-1.0.0.jar --server.port=8080
   ```

### Docker Deployment
```dockerfile
FROM openjdk:17-jre-slim
WORKDIR /app
COPY target/ai-chess-app-1.0.0.jar app.jar
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]
```

## 🎯 Key Features Implemented

✅ **Complete Chess Engine**: Full implementation of chess rules including castling, en passant, and pawn promotion  
✅ **Fallback AI**: Sophisticated local AI that doesn't require external APIs  
✅ **Database Integration**: H2 database with proper schema and relationships  
✅ **REST API**: Complete RESTful API for game management  
✅ **Modern Web UI**: Responsive, interactive chess board with drag-and-drop  
✅ **Real-time Updates**: Live game state synchronization  
✅ **Move Validation**: Complete move validation with check/checkmate detection  
✅ **Game Persistence**: Save and resume games  
✅ **Cross-platform**: Runs on Windows, macOS, and Linux  

## 🛠️ Development

### Building from Source
```bash
# Clone the repository
git clone <repository-url>
cd ai-chess-app

# Build the application
./maven/apache-maven-3.9.6/bin/mvn clean package

# Run tests
./maven/apache-maven-3.9.6/bin/mvn test

# Run in development mode
./maven/apache-maven-3.9.6/bin/mvn spring-boot:run
```

### Database Console
Access the H2 database console at: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: `password`

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

## 📝 License

This project is licensed under the MIT License.

## 🎉 Acknowledgments

- Spring Boot community for the excellent framework
- H2 Database for the embedded database solution
- Font Awesome for the chess piece icons
- The chess community for inspiration and rule references

---

**Ready to play chess against AI? Just run the application and start playing!** 🏁