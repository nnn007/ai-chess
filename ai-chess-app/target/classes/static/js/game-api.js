// API communication for chess game
class GameAPI {
    constructor(baseUrl = '/api/chess') {
        this.baseUrl = baseUrl;
    }

    async createGame(playerName, playerColor, aiModel = 'system') {
        try {
            const response = await fetch(`${this.baseUrl}/games`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({
                    playerName,
                    playerColor,
                    aiModel
                })
            });

            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }

            return await response.json();
        } catch (error) {
            console.error('Error creating game:', error);
            throw error;
        }
    }

    async getGame(gameId) {
        try {
            const response = await fetch(`${this.baseUrl}/games/${gameId}`);
            
            if (!response.ok) {
                if (response.status === 404) {
                    throw new Error('Game not found');
                }
                throw new Error(`HTTP error! status: ${response.status}`);
            }

            return await response.json();
        } catch (error) {
            console.error('Error getting game:', error);
            throw error;
        }
    }

    async getPlayerGames(playerName) {
        try {
            const response = await fetch(`${this.baseUrl}/games?playerName=${encodeURIComponent(playerName)}`);
            
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }

            return await response.json();
        } catch (error) {
            console.error('Error getting player games:', error);
            throw error;
        }
    }

    async getActiveGames() {
        try {
            const response = await fetch(`${this.baseUrl}/games/active`);
            
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }

            return await response.json();
        } catch (error) {
            console.error('Error getting active games:', error);
            throw error;
        }
    }

    async makeMove(gameId, fromRow, fromCol, toRow, toCol) {
        try {
            const response = await fetch(`${this.baseUrl}/games/${gameId}/moves`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({
                    fromRow,
                    fromCol,
                    toRow,
                    toCol
                })
            });

            const data = await response.json();

            if (!response.ok) {
                throw new Error(data.error || `HTTP error! status: ${response.status}`);
            }

            return data;
        } catch (error) {
            console.error('Error making move:', error);
            throw error;
        }
    }

    async resignGame(gameId) {
        try {
            const response = await fetch(`${this.baseUrl}/games/${gameId}/resign`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                }
            });

            const data = await response.json();

            if (!response.ok) {
                throw new Error(data.error || `HTTP error! status: ${response.status}`);
            }

            return data;
        } catch (error) {
            console.error('Error resigning game:', error);
            throw error;
        }
    }

    async checkHealth() {
        try {
            const response = await fetch(`${this.baseUrl}/health`);
            
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }

            return await response.json();
        } catch (error) {
            console.error('Error checking health:', error);
            throw error;
        }
    }

    // Utility method to handle API errors
    handleError(error) {
        if (error.message.includes('Failed to fetch')) {
            return 'Unable to connect to the server. Please check your connection.';
        } else if (error.message.includes('404')) {
            return 'The requested resource was not found.';
        } else if (error.message.includes('500')) {
            return 'Server error. Please try again later.';
        } else {
            return error.message || 'An unexpected error occurred.';
        }
    }

    // Format game data for display
    formatGameData(game) {
        return {
            ...game,
            createdAtFormatted: this.formatDate(game.createdAt),
            startedAtFormatted: game.startedAt ? this.formatDate(game.startedAt) : null,
            endedAtFormatted: game.endedAt ? this.formatDate(game.endedAt) : null,
            statusDisplay: this.formatGameStatus(game.status),
            currentTurnDisplay: this.formatPlayerColor(game.currentTurn),
            playerColorDisplay: this.formatPlayerColor(game.playerColor)
        };
    }

    formatDate(dateString) {
        const date = new Date(dateString);
        return date.toLocaleString();
    }

    formatGameStatus(status) {
        const statusMap = {
            'WAITING_FOR_PLAYER': 'Waiting for Player',
            'IN_PROGRESS': 'In Progress',
            'WHITE_WINS': 'White Wins',
            'BLACK_WINS': 'Black Wins',
            'DRAW': 'Draw',
            'STALEMATE': 'Stalemate',
            'CHECKMATE': 'Checkmate',
            'ABANDONED': 'Abandoned',
            'PAUSED': 'Paused'
        };
        return statusMap[status] || status;
    }

    formatPlayerColor(color) {
        return color === 'WHITE' ? 'White' : 'Black';
    }

    // Get move notation for display
    formatMove(move) {
        const fromPos = this.positionToAlgebraic(move.fromRow, move.fromCol);
        const toPos = this.positionToAlgebraic(move.toRow, move.toCol);
        const piece = this.formatPieceType(move.pieceType);
        const capture = move.capturedPieceType ? 'x' : '-';
        
        return `${piece}${fromPos}${capture}${toPos}`;
    }

    positionToAlgebraic(row, col) {
        const file = String.fromCharCode('a'.charCodeAt(0) + col);
        const rank = 8 - row;
        return `${file}${rank}`;
    }

    formatPieceType(type) {
        const typeMap = {
            'KING': 'K',
            'QUEEN': 'Q',
            'ROOK': 'R',
            'BISHOP': 'B',
            'KNIGHT': 'N',
            'PAWN': ''
        };
        return typeMap[type] || '';
    }
}

