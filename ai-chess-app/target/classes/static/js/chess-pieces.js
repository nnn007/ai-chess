// Chess piece definitions and utilities
const ChessPieces = {
    // Unicode chess piece symbols
    symbols: {
        WHITE: {
            KING: '♔',
            QUEEN: '♕',
            ROOK: '♖',
            BISHOP: '♗',
            KNIGHT: '♘',
            PAWN: '♙'
        },
        BLACK: {
            KING: '♚',
            QUEEN: '♛',
            ROOK: '♜',
            BISHOP: '♝',
            KNIGHT: '♞',
            PAWN: '♟'
        }
    },

    // Get piece symbol
    getSymbol(type, color) {
        return this.symbols[color][type];
    },

    // Create piece element
    createElement(piece) {
        const element = document.createElement('div');
        element.className = `chess-piece ${piece.color.toLowerCase()}`;
        element.textContent = this.getSymbol(piece.type, piece.color);
        element.dataset.type = piece.type;
        element.dataset.color = piece.color;
        element.dataset.row = piece.row;
        element.dataset.col = piece.col;
        return element;
    },

    // Get piece value for evaluation
    getValue(type) {
        const values = {
            PAWN: 1,
            KNIGHT: 3,
            BISHOP: 3,
            ROOK: 5,
            QUEEN: 9,
            KING: 1000
        };
        return values[type] || 0;
    },

    // Check if piece can move to target square (basic validation)
    canMoveTo(piece, fromRow, fromCol, toRow, toCol, board) {
        const rowDiff = Math.abs(toRow - fromRow);
        const colDiff = Math.abs(toCol - fromCol);

        switch (piece.type) {
            case 'PAWN':
                return this.validatePawnMove(piece, fromRow, fromCol, toRow, toCol, board);
            case 'ROOK':
                return this.validateRookMove(fromRow, fromCol, toRow, toCol, board);
            case 'KNIGHT':
                return this.validateKnightMove(rowDiff, colDiff);
            case 'BISHOP':
                return this.validateBishopMove(fromRow, fromCol, toRow, toCol, board);
            case 'QUEEN':
                return this.validateQueenMove(fromRow, fromCol, toRow, toCol, board);
            case 'KING':
                return this.validateKingMove(rowDiff, colDiff);
            default:
                return false;
        }
    },

    validatePawnMove(piece, fromRow, fromCol, toRow, toCol, board) {
        const direction = piece.color === 'WHITE' ? -1 : 1;
        const startRow = piece.color === 'WHITE' ? 6 : 1;
        const rowDiff = toRow - fromRow;
        const colDiff = Math.abs(toCol - fromCol);

        // Forward move
        if (fromCol === toCol) {
            // One square forward
            if (rowDiff === direction && !board[toRow][toCol]) {
                return true;
            }
            // Two squares forward from starting position
            if (fromRow === startRow && rowDiff === 2 * direction && 
                !board[toRow][toCol] && !board[fromRow + direction][fromCol]) {
                return true;
            }
        }
        // Diagonal capture
        else if (colDiff === 1 && rowDiff === direction) {
            return board[toRow][toCol] && board[toRow][toCol].color !== piece.color;
        }

        return false;
    },

    validateRookMove(fromRow, fromCol, toRow, toCol, board) {
        // Must move in straight line
        if (fromRow !== toRow && fromCol !== toCol) {
            return false;
        }

        return this.isPathClear(fromRow, fromCol, toRow, toCol, board);
    },

    validateKnightMove(rowDiff, colDiff) {
        return (rowDiff === 2 && colDiff === 1) || (rowDiff === 1 && colDiff === 2);
    },

    validateBishopMove(fromRow, fromCol, toRow, toCol, board) {
        // Must move diagonally
        if (Math.abs(toRow - fromRow) !== Math.abs(toCol - fromCol)) {
            return false;
        }

        return this.isPathClear(fromRow, fromCol, toRow, toCol, board);
    },

    validateQueenMove(fromRow, fromCol, toRow, toCol, board) {
        return this.validateRookMove(fromRow, fromCol, toRow, toCol, board) ||
               this.validateBishopMove(fromRow, fromCol, toRow, toCol, board);
    },

    validateKingMove(rowDiff, colDiff) {
        return rowDiff <= 1 && colDiff <= 1 && (rowDiff + colDiff > 0);
    },

    isPathClear(fromRow, fromCol, toRow, toCol, board) {
        const rowDirection = Math.sign(toRow - fromRow);
        const colDirection = Math.sign(toCol - fromCol);

        let currentRow = fromRow + rowDirection;
        let currentCol = fromCol + colDirection;

        while (currentRow !== toRow || currentCol !== toCol) {
            if (board[currentRow][currentCol]) {
                return false;
            }
            currentRow += rowDirection;
            currentCol += colDirection;
        }

        return true;
    },

    // Get all valid moves for a piece
    getValidMoves(piece, row, col, board) {
        const validMoves = [];

        for (let toRow = 0; toRow < 8; toRow++) {
            for (let toCol = 0; toCol < 8; toCol++) {
                if (toRow === row && toCol === col) continue;

                // Check if target square is occupied by same color
                const targetPiece = board[toRow][toCol];
                if (targetPiece && targetPiece.color === piece.color) {
                    continue;
                }

                // Check if move is valid for this piece type
                if (this.canMoveTo(piece, row, col, toRow, toCol, board)) {
                    validMoves.push({ row: toRow, col: toCol, capture: !!targetPiece });
                }
            }
        }

        return validMoves;
    }
};

