# AI Chess Application

A modern web-based chess application that allows you to play chess against an AI opponent. Built with Spring Boot, featuring a beautiful responsive web interface and intelligent AI gameplay.

## 🎯 Features

- **AI Chess Opponent**: Play against a sophisticated AI that uses advanced chess algorithms
- **Multiple AI Models**: Choose between local system AI or OpenAI GPT models (GPT-3.5 Turbo, GPT-4)
- **Beautiful Web Interface**: Modern, responsive design that works on desktop and mobile
- **Real-time Gameplay**: Interactive chess board with drag-and-drop piece movement
- **Game History**: Track and review your previous games
- **Move Validation**: Automatic validation of chess moves according to standard rules
- **Game State Management**: Persistent game state with H2 database
- **RESTful API**: Complete API for game management and integration

## 🚀 Quick Start

### Prerequisites

- **Java 11 or higher** (JDK 17 recommended)
- **Maven 3.6+** (included in the project)
- **Web browser** (Chrome, Firefox, Safari, Edge)

### Installation & Running

#### Option 1: Using the provided scripts (Recommended)

1. **Clone or download the project**
   ```bash
   git clone https://github.com/nnn007/ai-chess.git
   cd ai-chess-app
   ```

2. **Run the application**
   ```bash
   # On Windows
   start.bat
   
   # On Linux/Mac
   ./start.sh
   ```

3. **Open your browser** and navigate to `http://localhost:8080`

#### Option 2: Manual build and run

1. **Build the application**
   ```bash
   # Using included Maven
   maven/apache-maven-3.9.6/bin/mvn clean package -DskipTests
   
   # Or using system Maven
   mvn clean package -DskipTests
   ```

2. **Run the application**
   ```bash
   java -jar target/ai-chess-app-1.0.0.jar
   ```

3. **Access the application** at `http://localhost:8080`

## 🎮 How to Play

1. **Start a New Game**: Click "New Game" and enter your name
2. **Choose Your Color**: Select whether you want to play as White or Black
3. **Select AI Model**: Choose your preferred AI opponent
4. **Make Moves**: Click and drag pieces to make your moves
5. **Track Progress**: Monitor game status, turn information, and move history
6. **Review Games**: Access your game history to review past matches

## 🔧 Configuration

### Environment Variables

The application can be configured using environment variables:

```bash
# OpenAI API Configuration (optional)
export OPENAI_API_KEY=your-openai-api-key-here

# Server Configuration
export SERVER_PORT=8080

# Database Configuration
export SPRING_DATASOURCE_URL=jdbc:h2:mem:testdb
```

### Application Properties

Key configuration options in `application.properties`:

```properties
# Server port
server.port=8080

# Database (H2 in-memory)
spring.datasource.url=jdbc:h2:mem:testdb

# OpenAI API
openai.api.key=${OPENAI_API_KEY:your-openai-api-key-here}
openai.api.base-url=https://api.openai.com/v1

# CORS (enabled for all origins)
spring.web.cors.allowed-origins=*
```

## 📡 API Documentation

### REST Endpoints

#### Game Management

- `POST /api/chess/games` - Create a new game
- `GET /api/chess/games/{gameId}` - Get game details
- `GET /api/chess/games?playerName={name}` - Get player's games
- `GET /api/chess/games/active` - Get all active games

#### Game Actions

- `POST /api/chess/games/{gameId}/moves` - Make a move
- `POST /api/chess/games/{gameId}/resign` - Resign game

#### Health Check

- `GET /api/chess/health` - Application health status

### Example API Usage

#### Create a new game
```bash
curl -X POST http://localhost:8080/api/chess/games \
  -H "Content-Type: application/json" \
  -d '{
    "playerName": "John",
    "playerColor": "WHITE",
    "aiModel": "system"
  }'
```

#### Make a move
```bash
curl -X POST http://localhost:8080/api/chess/games/{gameId}/moves \
  -H "Content-Type: application/json" \
  -d '{
    "fromSquare": "e2",
    "toSquare": "e4"
  }'
```

## 🏗️ Project Structure

```
ai-chess-app/
├── src/main/java/com/aichess/
│   ├── ai/                    # AI implementation
│   │   ├── ChessAIService.java
│   │   ├── FallbackChessAI.java
│   │   └── OpenAIClient.java
│   ├── chess/                 # Chess game logic
│   │   ├── ChessBoard.java
│   │   └── MoveValidator.java
│   ├── controller/            # REST API controllers
│   │   └── ChessGameController.java
│   ├── dto/                   # Data transfer objects
│   ├── model/                 # Domain models
│   ├── repository/            # Data access layer
│   ├── service/               # Business logic
│   └── config/                # Configuration classes
├── src/main/resources/
│   ├── static/                # Web assets
│   │   ├── css/
│   │   ├── js/
│   │   └── index.html
│   └── application.properties
├── maven/                     # Embedded Maven
├── target/                    # Build output
├── start.bat                  # Windows startup script
├── start.sh                   # Linux/Mac startup script
└── pom.xml                    # Maven configuration
```

## 🛠️ Technology Stack

- **Backend**: Spring Boot 2.7.18, Java 11
- **Database**: H2 (in-memory)
- **Frontend**: HTML5, CSS3, JavaScript (Vanilla)
- **Build Tool**: Maven 3.9.6
- **AI Integration**: OpenAI GPT API (optional)
- **WebSocket**: Spring WebSocket for real-time communication

## 🎨 Features in Detail

### AI Opponents

1. **System AI** (Default)
   - Local chess AI implementation
   - No API key required
   - Always available
   - Good for casual play

2. **OpenAI GPT Models**
   - GPT-3.5 Turbo: Balanced performance
   - GPT-4: Advanced gameplay (requires API key)
   - Natural language move descriptions

### Game Features

- **Move Validation**: Automatic validation of legal chess moves
- **Game State Tracking**: Persistent game state with move history
- **Multiple Game Support**: Play multiple games simultaneously
- **Responsive Design**: Works on desktop, tablet, and mobile devices
- **Visual Feedback**: Clear indication of valid moves and game status

## 🔍 Development

### Building from Source

```bash
# Clone the repository
git clone <repository-url>
cd ai-chess-app

# Build with Maven
maven/apache-maven-3.9.6/bin/mvn clean package

# Run tests
maven/apache-maven-3.9.6/bin/mvn test
```

### Development Tools

- **H2 Console**: Access at `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:testdb`
  - Username: `sa`
  - Password: `password`

### Logging

The application uses Spring Boot's logging with DEBUG level for development:
- Application logs: `com.aichess` package
- Web request logs: `org.springframework.web` package

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📝 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🆘 Support

If you encounter any issues:

1. Check the application logs for error messages
2. Verify Java version (Java 11+ required)
3. Ensure port 8080 is available
4. For OpenAI features, verify your API key is correctly set

## 🎯 Roadmap

- [ ] Add multiplayer support
- [ ] Implement chess puzzles
- [ ] Add game analysis tools
- [ ] Support for different chess variants
- [ ] Mobile app version
- [ ] Tournament mode
- [ ] Advanced AI training

---

**Enjoy playing chess against AI!** ♟️
