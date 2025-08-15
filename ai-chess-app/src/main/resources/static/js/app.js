// Main application logic
class ChessApp {
    constructor() {
        this.api = new GameAPI();
        this.chessBoard = new ChessBoard('chessBoard');
        this.currentGame = null;
        this.playerName = '';
        this.gameUpdateInterval = null;
        
        this.initializeEventListeners();
        this.showWelcomeSection();
        
        // Set up board move callback
        this.chessBoard.setOnMoveCallback((fromRow, fromCol, toRow, toCol) => {
            this.handlePlayerMove(fromRow, fromCol, toRow, toCol);
        });
    }

    initializeEventListeners() {
        // Modal controls
        document.getElementById('newGameBtn').addEventListener('click', () => this.showGameSetupModal());
        document.getElementById('startNewGameBtn').addEventListener('click', () => this.showGameSetupModal());
        document.getElementById('closeSetupModal').addEventListener('click', () => this.hideGameSetupModal());
        document.getElementById('gamesListBtn').addEventListener('click', () => this.showGamesList());
        
        // Game setup form
        document.getElementById('gameSetupForm').addEventListener('submit', (e) => this.handleGameSetup(e));
        
        // Game controls
        document.getElementById('resignBtn').addEventListener('click', () => this.handleResign());
        document.getElementById('refreshGamesBtn').addEventListener('click', () => this.loadPlayerGames());
        
        // Close modal when clicking outside
        document.getElementById('gameSetupModal').addEventListener('click', (e) => {
            if (e.target.id === 'gameSetupModal') {
                this.hideGameSetupModal();
            }
        });
    }

    showWelcomeSection() {
        this.hideAllSections();
        document.getElementById('welcomeSection').classList.remove('hidden');
    }

    showGameSetupModal() {
        document.getElementById('gameSetupModal').classList.remove('hidden');
        document.getElementById('playerName').focus();
    }

    hideGameSetupModal() {
        document.getElementById('gameSetupModal').classList.add('hidden');
    }

    showGameSection() {
        this.hideAllSections();
        document.getElementById('gameSection').classList.remove('hidden');
    }

    showGamesList() {
        this.hideAllSections();
        document.getElementById('gamesListSection').classList.remove('hidden');
        this.loadPlayerGames();
    }

    hideAllSections() {
        document.getElementById('welcomeSection').classList.add('hidden');
        document.getElementById('gameSection').classList.add('hidden');
        document.getElementById('gamesListSection').classList.add('hidden');
    }

    async handleGameSetup(event) {
        event.preventDefault();
        
        const formData = new FormData(event.target);
        const playerName = formData.get('playerName').trim();
        const playerColor = formData.get('playerColor');
        const aiModel = formData.get('aiModel');

        if (!playerName) {
            this.showToast('Please enter your name', 'error');
            return;
        }

        this.playerName = playerName;
        this.showLoading('Creating game...');

        try {
            const game = await this.api.createGame(playerName, playerColor, aiModel);
            this.currentGame = game;
            this.hideGameSetupModal();
            this.showGameSection();
            this.updateGameDisplay();
            this.startGameUpdates();
            this.showToast('Game created successfully!', 'success');
        } catch (error) {
            this.showToast(this.api.handleError(error), 'error');
        } finally {
            this.hideLoading();
        }
    }

    async handlePlayerMove(fromRow, fromCol, toRow, toCol) {
        if (!this.currentGame || !this.currentGame.isPlayerTurn()) {
            this.showToast('It\'s not your turn!', 'warning');
            return;
        }

        this.showLoading('Making move...');

        try {
            const updatedGame = await this.api.makeMove(
                this.currentGame.gameId, 
                fromRow, fromCol, toRow, toCol
            );
            this.currentGame = updatedGame;
            this.updateGameDisplay();
            this.addMoveToHistory(fromRow, fromCol, toRow, toCol, false);
            
            // Check if game ended
            if (this.currentGame.isGameOver()) {
                this.handleGameEnd();
            } else {
                this.showToast('Move made successfully!', 'success');
                // Wait a bit for AI response
                setTimeout(() => this.checkForGameUpdates(), 1000);
            }
        } catch (error) {
            this.showToast(this.api.handleError(error), 'error');
        } finally {
            this.hideLoading();
        }
    }

    async handleResign() {
        if (!this.currentGame || this.currentGame.isGameOver()) {
            return;
        }

        if (!confirm('Are you sure you want to resign?')) {
            return;
        }

        this.showLoading('Resigning...');

        try {
            const updatedGame = await this.api.resignGame(this.currentGame.gameId);
            this.currentGame = updatedGame;
            this.updateGameDisplay();
            this.handleGameEnd();
            this.showToast('You have resigned the game', 'info');
        } catch (error) {
            this.showToast(this.api.handleError(error), 'error');
        } finally {
            this.hideLoading();
        }
    }

    updateGameDisplay() {
        if (!this.currentGame) return;

        const game = this.api.formatGameData(this.currentGame);

        // Update game info
        document.getElementById('gameId').textContent = game.gameId.substring(0, 8) + '...';
        document.getElementById('gameStatus').textContent = game.statusDisplay;
        document.getElementById('currentTurn').textContent = game.currentTurnDisplay;
        document.getElementById('moveCount').textContent = game.moveCount;

        // Update board
        this.chessBoard.setPlayerColor(game.playerColor);
        this.chessBoard.setPlayerTurn(game.isPlayerTurn());
        this.chessBoard.updateBoard(game.pieces);

        // Update move history
        this.updateMoveHistory(game.recentMoves);

        // Show check status
        if (game.isInCheck) {
            this.showToast('Check!', 'warning');
        }
    }

    updateMoveHistory(moves) {
        const historyContainer = document.getElementById('moveHistory');
        historyContainer.innerHTML = '';

        if (!moves || moves.length === 0) {
            historyContainer.innerHTML = '<div class="text-center" style="color: #6b7280;">No moves yet</div>';
            return;
        }

        moves.forEach(move => {
            const moveElement = document.createElement('div');
            moveElement.className = `move-item ${move.isAiMove ? 'ai-move' : ''}`;
            moveElement.textContent = `${move.moveNumber}. ${this.api.formatMove(move)}`;
            historyContainer.appendChild(moveElement);
        });

        // Scroll to bottom
        historyContainer.scrollTop = historyContainer.scrollHeight;
    }

    addMoveToHistory(fromRow, fromCol, toRow, toCol, isAiMove) {
        const historyContainer = document.getElementById('moveHistory');
        const moveElement = document.createElement('div');
        moveElement.className = `move-item ${isAiMove ? 'ai-move' : ''}`;
        
        const fromPos = this.api.positionToAlgebraic(fromRow, fromCol);
        const toPos = this.api.positionToAlgebraic(toRow, toCol);
        moveElement.textContent = `${fromPos}-${toPos}`;
        
        historyContainer.appendChild(moveElement);
        historyContainer.scrollTop = historyContainer.scrollHeight;
    }

    handleGameEnd() {
        this.stopGameUpdates();
        
        const status = this.currentGame.status;
        let message = '';
        
        switch (status) {
            case 'WHITE_WINS':
                message = this.currentGame.playerColor === 'WHITE' ? 'You won!' : 'AI won!';
                break;
            case 'BLACK_WINS':
                message = this.currentGame.playerColor === 'BLACK' ? 'You won!' : 'AI won!';
                break;
            case 'DRAW':
            case 'STALEMATE':
                message = 'Game ended in a draw';
                break;
            default:
                message = 'Game ended';
        }
        
        this.addGameMessage(message, 'info');
        this.showToast(message, 'info');
    }

    addGameMessage(message, type = 'info') {
        const messagesContainer = document.getElementById('gameMessages');
        const messageElement = document.createElement('div');
        messageElement.className = `message ${type}`;
        
        const icon = type === 'success' ? 'check-circle' : 
                    type === 'error' ? 'exclamation-circle' :
                    type === 'warning' ? 'exclamation-triangle' : 'info-circle';
        
        messageElement.innerHTML = `<i class="fas fa-${icon}"></i>${message}`;
        messagesContainer.appendChild(messageElement);
        messagesContainer.scrollTop = messagesContainer.scrollHeight;
    }

    async loadPlayerGames() {
        if (!this.playerName) {
            this.showToast('Please start a game first', 'warning');
            return;
        }

        this.showLoading('Loading games...');

        try {
            const games = await this.api.getPlayerGames(this.playerName);
            this.displayGamesList(games);
        } catch (error) {
            this.showToast(this.api.handleError(error), 'error');
        } finally {
            this.hideLoading();
        }
    }

    displayGamesList(games) {
        const gamesContainer = document.getElementById('gamesList');
        gamesContainer.innerHTML = '';

        if (games.length === 0) {
            gamesContainer.innerHTML = '<div class="text-center" style="color: #6b7280;">No games found</div>';
            return;
        }

        games.forEach(game => {
            const gameCard = this.createGameCard(game);
            gamesContainer.appendChild(gameCard);
        });
    }

    createGameCard(game) {
        const formattedGame = this.api.formatGameData(game);
        
        const card = document.createElement('div');
        card.className = 'game-card';
        card.addEventListener('click', () => this.loadGame(game.gameId));

        const statusClass = game.status === 'IN_PROGRESS' ? 'in-progress' : 'completed';
        
        card.innerHTML = `
            <div class="game-card-header">
                <div class="game-card-title">Game ${game.gameId.substring(0, 8)}...</div>
                <div class="game-card-status ${statusClass}">${formattedGame.statusDisplay}</div>
            </div>
            <div class="game-card-info">
                <div>Playing as: ${formattedGame.playerColorDisplay}</div>
                <div>AI Model: ${this.formatAIModelName(game.aiModel)}</div>
                <div>Moves: ${game.moveCount}</div>
                <div>Created: ${formattedGame.createdAtFormatted}</div>
            </div>
        `;

        return card;
    }

    async loadGame(gameId) {
        this.showLoading('Loading game...');

        try {
            const game = await this.api.getGame(gameId);
            this.currentGame = game;
            this.showGameSection();
            this.updateGameDisplay();
            
            if (!game.isGameOver()) {
                this.startGameUpdates();
            }
            
            this.showToast('Game loaded successfully!', 'success');
        } catch (error) {
            this.showToast(this.api.handleError(error), 'error');
        } finally {
            this.hideLoading();
        }
    }

    startGameUpdates() {
        this.stopGameUpdates();
        this.gameUpdateInterval = setInterval(() => {
            this.checkForGameUpdates();
        }, 3000); // Check every 3 seconds
    }

    stopGameUpdates() {
        if (this.gameUpdateInterval) {
            clearInterval(this.gameUpdateInterval);
            this.gameUpdateInterval = null;
        }
    }

    async checkForGameUpdates() {
        if (!this.currentGame || this.currentGame.isGameOver()) {
            this.stopGameUpdates();
            return;
        }

        try {
            const updatedGame = await this.api.getGame(this.currentGame.gameId);
            
            // Check if there are new moves
            if (updatedGame.moveCount > this.currentGame.moveCount) {
                this.currentGame = updatedGame;
                this.updateGameDisplay();
                
                if (updatedGame.isGameOver()) {
                    this.handleGameEnd();
                }
            }
        } catch (error) {
            console.error('Error checking for game updates:', error);
        }
    }

    showLoading(message = 'Loading...') {
        const overlay = document.getElementById('loadingOverlay');
        const text = overlay.querySelector('p');
        text.textContent = message;
        overlay.classList.remove('hidden');
    }

    hideLoading() {
        document.getElementById('loadingOverlay').classList.add('hidden');
    }

    formatAIModelName(aiModel) {
        const modelNames = {
            'system': 'System AI (Local)',
            'gpt-3.5-turbo': 'GPT-3.5 Turbo',
            'gpt-4': 'GPT-4'
        };
        return modelNames[aiModel] || aiModel;
    }

    showToast(message, type = 'info') {
        const container = document.getElementById('toastContainer');
        const toast = document.createElement('div');
        toast.className = `toast ${type}`;
        
        const icon = type === 'success' ? 'check-circle' : 
                    type === 'error' ? 'exclamation-circle' :
                    type === 'warning' ? 'exclamation-triangle' : 'info-circle';
        
        toast.innerHTML = `<i class="fas fa-${icon}"></i><span>${message}</span>`;
        container.appendChild(toast);

        // Auto remove after 5 seconds
        setTimeout(() => {
            if (toast.parentNode) {
                toast.parentNode.removeChild(toast);
            }
        }, 5000);
    }
}

// Global function for toast notifications
window.showToast = function(message, type) {
    if (window.chessApp) {
        window.chessApp.showToast(message, type);
    }
};

// Initialize the application when DOM is loaded
document.addEventListener('DOMContentLoaded', () => {
    window.chessApp = new ChessApp();
});

