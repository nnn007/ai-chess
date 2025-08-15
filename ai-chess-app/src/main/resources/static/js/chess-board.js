// Chess board management and interaction
class ChessBoard {
    constructor(containerId) {
        this.container = document.getElementById(containerId);
        this.board = this.createEmptyBoard();
        this.selectedSquare = null;
        this.validMoves = [];
        this.onMoveCallback = null;
        this.playerColor = 'WHITE';
        this.isPlayerTurn = true;
        
        this.initializeBoard();
    }

    createEmptyBoard() {
        return Array(8).fill(null).map(() => Array(8).fill(null));
    }

    initializeBoard() {
        this.container.innerHTML = '';
        
        for (let row = 0; row < 8; row++) {
            for (let col = 0; col < 8; col++) {
                const square = document.createElement('div');
                square.className = `chess-square ${(row + col) % 2 === 0 ? 'light' : 'dark'}`;
                square.dataset.row = row;
                square.dataset.col = col;
                
                square.addEventListener('click', (e) => this.handleSquareClick(e));
                
                this.container.appendChild(square);
            }
        }
    }

    updateBoard(pieces) {
        // Clear the board
        this.board = this.createEmptyBoard();
        
        // Clear all squares
        const squares = this.container.querySelectorAll('.chess-square');
        squares.forEach(square => {
            square.innerHTML = '';
            square.classList.remove('selected', 'valid-move', 'capture-move');
        });

        // Place pieces
        if (pieces && pieces.length > 0) {
            pieces.forEach(piece => {
                this.board[piece.row][piece.col] = piece;
                const square = this.getSquareElement(piece.row, piece.col);
                if (square) {
                    const pieceElement = ChessPieces.createElement(piece);
                    square.appendChild(pieceElement);
                }
            });
        }

        this.selectedSquare = null;
        this.validMoves = [];
    }

    getSquareElement(row, col) {
        return this.container.querySelector(`[data-row="${row}"][data-col="${col}"]`);
    }

    handleSquareClick(event) {
        if (!this.isPlayerTurn) {
            this.showMessage('It\'s not your turn!', 'warning');
            return;
        }

        const square = event.currentTarget;
        const row = parseInt(square.dataset.row);
        const col = parseInt(square.dataset.col);
        const piece = this.board[row][col];

        // If a square is already selected
        if (this.selectedSquare) {
            const selectedRow = this.selectedSquare.row;
            const selectedCol = this.selectedSquare.col;

            // If clicking the same square, deselect
            if (row === selectedRow && col === selectedCol) {
                this.clearSelection();
                return;
            }

            // If clicking a valid move square
            const validMove = this.validMoves.find(move => move.row === row && move.col === col);
            if (validMove) {
                this.makeMove(selectedRow, selectedCol, row, col);
                return;
            }

            // If clicking another piece of the same color, select it
            if (piece && piece.color === this.playerColor) {
                this.selectSquare(row, col);
                return;
            }

            // Otherwise, clear selection
            this.clearSelection();
        } else {
            // If clicking a piece of the player's color, select it
            if (piece && piece.color === this.playerColor) {
                this.selectSquare(row, col);
            }
        }
    }

    selectSquare(row, col) {
        this.clearSelection();
        
        const piece = this.board[row][col];
        if (!piece || piece.color !== this.playerColor) {
            return;
        }

        this.selectedSquare = { row, col };
        const square = this.getSquareElement(row, col);
        square.classList.add('selected');

        // Calculate and show valid moves
        this.validMoves = ChessPieces.getValidMoves(piece, row, col, this.board);
        this.showValidMoves();
    }

    clearSelection() {
        // Remove selection highlighting
        const squares = this.container.querySelectorAll('.chess-square');
        squares.forEach(square => {
            square.classList.remove('selected', 'valid-move', 'capture-move');
        });

        this.selectedSquare = null;
        this.validMoves = [];
    }

    showValidMoves() {
        this.validMoves.forEach(move => {
            const square = this.getSquareElement(move.row, move.col);
            if (move.capture) {
                square.classList.add('capture-move');
            } else {
                square.classList.add('valid-move');
            }
        });
    }

    makeMove(fromRow, fromCol, toRow, toCol) {
        if (this.onMoveCallback) {
            this.onMoveCallback(fromRow, fromCol, toRow, toCol);
        }
        this.clearSelection();
    }

    setOnMoveCallback(callback) {
        this.onMoveCallback = callback;
    }

    setPlayerColor(color) {
        this.playerColor = color;
    }

    setPlayerTurn(isPlayerTurn) {
        this.isPlayerTurn = isPlayerTurn;
        
        if (!isPlayerTurn) {
            this.clearSelection();
        }
    }

    showMessage(message, type = 'info') {
        // This will be handled by the main app
        if (window.showToast) {
            window.showToast(message, type);
        }
    }

    // Highlight the last move
    highlightLastMove(fromRow, fromCol, toRow, toCol) {
        // Remove previous highlights
        const squares = this.container.querySelectorAll('.chess-square');
        squares.forEach(square => {
            square.classList.remove('last-move');
        });

        // Add new highlights
        if (fromRow !== undefined && fromCol !== undefined) {
            const fromSquare = this.getSquareElement(fromRow, fromCol);
            const toSquare = this.getSquareElement(toRow, toCol);
            
            if (fromSquare) fromSquare.classList.add('last-move');
            if (toSquare) toSquare.classList.add('last-move');
        }
    }

    // Get board position in FEN-like notation
    getBoardState() {
        let state = '';
        for (let row = 0; row < 8; row++) {
            let emptyCount = 0;
            for (let col = 0; col < 8; col++) {
                const piece = this.board[row][col];
                if (piece) {
                    if (emptyCount > 0) {
                        state += emptyCount;
                        emptyCount = 0;
                    }
                    let symbol = piece.type.charAt(0);
                    if (piece.color === 'BLACK') {
                        symbol = symbol.toLowerCase();
                    }
                    state += symbol;
                } else {
                    emptyCount++;
                }
            }
            if (emptyCount > 0) {
                state += emptyCount;
            }
            if (row < 7) {
                state += '/';
            }
        }
        return state;
    }

    // Animate piece movement
    animateMove(fromRow, fromCol, toRow, toCol, callback) {
        const fromSquare = this.getSquareElement(fromRow, fromCol);
        const toSquare = this.getSquareElement(toRow, toCol);
        const piece = fromSquare.querySelector('.chess-piece');

        if (!piece) {
            if (callback) callback();
            return;
        }

        // Calculate movement
        const fromRect = fromSquare.getBoundingClientRect();
        const toRect = toSquare.getBoundingClientRect();
        const deltaX = toRect.left - fromRect.left;
        const deltaY = toRect.top - fromRect.top;

        // Apply animation
        piece.style.transition = 'transform 0.3s ease';
        piece.style.transform = `translate(${deltaX}px, ${deltaY}px)`;
        piece.style.zIndex = '1000';

        setTimeout(() => {
            piece.style.transition = '';
            piece.style.transform = '';
            piece.style.zIndex = '';
            if (callback) callback();
        }, 300);
    }
}

