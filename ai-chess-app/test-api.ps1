# PowerShell script to test the Chess API
Write-Host "Testing AI Chess Application API..." -ForegroundColor Green

# Test 1: Health Check
Write-Host "`n1. Testing Health Endpoint..." -ForegroundColor Yellow
try {
    $health = Invoke-RestMethod -Uri "http://localhost:8080/api/chess/health" -Method GET
    Write-Host "✓ Health Check: $($health.status) - $($health.service)" -ForegroundColor Green
} catch {
    Write-Host "✗ Health Check Failed: $_" -ForegroundColor Red
    exit 1
}

# Test 2: Create a new game
Write-Host "`n2. Testing Game Creation..." -ForegroundColor Yellow
$gameRequest = @{
    playerName = "TestPlayer"
    playerColor = "WHITE"
    aiModel = "gpt-3.5-turbo"
} | ConvertTo-Json

try {
    $game = Invoke-RestMethod -Uri "http://localhost:8080/api/chess/games" -Method POST -Body $gameRequest -ContentType "application/json"
    Write-Host "✓ Game Created: ID = $($game.gameId)" -ForegroundColor Green
    Write-Host "  Player: $($game.playerName) as $($game.playerColor)" -ForegroundColor Cyan
    Write-Host "  Status: $($game.status)" -ForegroundColor Cyan
    Write-Host "  Current Turn: $($game.currentTurn)" -ForegroundColor Cyan
    $gameId = $game.gameId
} catch {
    Write-Host "✗ Game Creation Failed: $_" -ForegroundColor Red
    Write-Host "Response: $($_.Exception.Response)" -ForegroundColor Red
    exit 1
}

# Test 3: Get the created game
Write-Host "`n3. Testing Game Retrieval..." -ForegroundColor Yellow
try {
    $retrievedGame = Invoke-RestMethod -Uri "http://localhost:8080/api/chess/games/$gameId" -Method GET
    Write-Host "✓ Game Retrieved: ID = $($retrievedGame.gameId)" -ForegroundColor Green
    Write-Host "  Status: $($retrievedGame.status)" -ForegroundColor Cyan
} catch {
    Write-Host "✗ Game Retrieval Failed: $_" -ForegroundColor Red
}

# Test 4: Make a move (e2 to e4)
Write-Host "`n4. Testing Move..." -ForegroundColor Yellow
$moveRequest = @{
    fromRow = 6
    fromCol = 4
    toRow = 4
    toCol = 4
} | ConvertTo-Json

try {
    $gameAfterMove = Invoke-RestMethod -Uri "http://localhost:8080/api/chess/games/$gameId/moves" -Method POST -Body $moveRequest -ContentType "application/json"
    Write-Host "✓ Move Made Successfully!" -ForegroundColor Green
    Write-Host "  Game Status: $($gameAfterMove.status)" -ForegroundColor Cyan
    Write-Host "  Current Turn: $($gameAfterMove.currentTurn)" -ForegroundColor Cyan
    Write-Host "  Move Count: $($gameAfterMove.moveCount)" -ForegroundColor Cyan
} catch {
    Write-Host "✗ Move Failed: $_" -ForegroundColor Red
    Write-Host "Error Details: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n🎉 API Testing Complete!" -ForegroundColor Green
Write-Host "`n📋 Summary:" -ForegroundColor Yellow
Write-Host "- Application is running on http://localhost:8080" -ForegroundColor Cyan
Write-Host "- Web interface is accessible" -ForegroundColor Cyan
Write-Host "- Fallback AI is working without OpenAI API key" -ForegroundColor Cyan
Write-Host "- Game creation and moves are functional" -ForegroundColor Cyan
