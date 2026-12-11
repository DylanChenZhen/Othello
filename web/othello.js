"use strict";

/*
 * Web version of the JavaFX Othello game. Each class below matches one of
 * the Java classes: Constants, Board, Move, HumanPlayer, ComputerPlayer,
 * Referee, SetupGame and Controls.
 */

const Constants = {
    WHITE: 0,
    BLACK: 1,
    EMPTY: -1,

    BOARD_SIZE: 8,
    MOVE_DELAY: 0.5, // Seconds before each player moves.

    // Both arrays are indexed by piece color, so WHITE is Ben and BLACK is Tom.
    PLAYER_NAMES: ["Ben (White)", "Tom (Black)"],
    PIECE_IMAGES: ["images/ben_othello_piece.png", "images/tom_othello_piece.png"],
    COLOR_NAMES: ["White", "Black"],

    HUMAN_MODE: 0, // Menu modes 1-3 are computer levels.
    MAX_COMPUTER_LEVEL: 3,
    NO_SQUARE: -1,

    // Value of a finished game to its winner, larger than any sum of weights.
    WIN_VALUE: 100000,

    // Corners are the best squares and the squares next to them are the worst.
    BOARD_WEIGHTS: [
        [200, -70, 30, 25, 25, 30, -70, 200],
        [-70, -100, -10, -10, -10, -10, -100, -70],
        [30, -10, 2, 2, 2, 2, -10, 30],
        [25, -10, 2, 2, 2, 2, -10, 25],
        [25, -10, 2, 2, 2, 2, -10, 25],
        [30, -10, 2, 2, 2, 2, -10, 30],
        [-70, -100, -10, -10, -10, -10, -100, -70],
        [200, -70, 30, 25, 25, 30, -70, 200],
    ],
};

/**
 * The 8x8 board. A board made with an element draws itself; a board made
 * with Board.copy() only holds the numbers, for the computer to test moves on.
 */
class Board {

    /**
     * @param {HTMLElement|null} boardElement the element to draw on, or null
     */
    constructor(boardElement) {
        const size = Constants.BOARD_SIZE;
        this.pieces = Array.from({length: size}, () => new Array(size).fill(Constants.EMPTY));
        this.boardElement = boardElement;
        this.squares = null;
        this.pieceViews = null;
        this.clickHandler = null;
        if (boardElement) {
            this.setupGraphics();
            this.reset();
        }
    }

    /**
     * Makes a test board by copying only the numbers.
     * @param {Board} other the board to copy
     * @returns {Board} the copy
     */
    static copy(other) {
        const board = new Board(null);
        board.pieces = other.pieces.map((row) => row.slice());
        return board;
    }

    /**
     * Adds a square for every board space, with an image on it that shows
     * the piece placed there.
     */
    setupGraphics() {
        const size = Constants.BOARD_SIZE;
        this.squares = [];
        this.pieceViews = [];
        for (let row = 0; row < size; row++) {
            this.squares.push([]);
            this.pieceViews.push([]);
            for (let col = 0; col < size; col++) {
                const square = document.createElement("button");
                square.type = "button";
                square.className = "square";
                square.setAttribute("role", "gridcell");
                square.addEventListener("click", () => {
                    if (this.clickHandler) {
                        this.clickHandler(row, col);
                    }
                });

                const pieceView = document.createElement("img");
                pieceView.alt = "";
                pieceView.hidden = true;
                square.appendChild(pieceView);

                this.squares[row].push(square);
                this.pieceViews[row].push(pieceView);
                this.boardElement.appendChild(square);
            }
        }
    }

    /**
     * Clears the board and places the four starting pieces in the middle.
     */
    reset() {
        for (let row = 0; row < Constants.BOARD_SIZE; row++) {
            for (let col = 0; col < Constants.BOARD_SIZE; col++) {
                this.setPiece(row, col, Constants.EMPTY);
            }
        }
        const middle = Constants.BOARD_SIZE / 2;
        this.setPiece(middle - 1, middle - 1, Constants.BLACK);
        this.setPiece(middle, middle, Constants.BLACK);
        this.setPiece(middle - 1, middle, Constants.WHITE);
        this.setPiece(middle, middle - 1, Constants.WHITE);
    }

    /**
     * Changes what is on one square. Every change goes through here, so the
     * picture on screen always matches the array.
     */
    setPiece(row, col, color) {
        this.pieces[row][col] = color;
        if (this.pieceViews) {
            const view = this.pieceViews[row][col];
            if (color === Constants.EMPTY) {
                view.hidden = true;
                view.removeAttribute("src");
            } else {
                view.src = Constants.PIECE_IMAGES[color];
                view.hidden = false;
            }
            this.updateLabel(row, col, false);
        }
    }

    /**
     * Gives a square a screen-reader name, such as "C4, Ben (White)".
     */
    updateLabel(row, col, valid) {
        const name = String.fromCharCode(65 + col) + (row + 1);
        const color = this.pieces[row][col];
        let text = name + ", ";
        if (color === Constants.EMPTY) {
            text += valid ? "empty, valid move" : "empty";
        } else {
            text += Constants.PLAYER_NAMES[color];
        }
        this.squares[row][col].setAttribute("aria-label", text);
    }

    getOpponent(color) {
        return color === Constants.WHITE ? Constants.BLACK : Constants.WHITE;
    }

    isOnBoard(row, col) {
        return row >= 0 && row < Constants.BOARD_SIZE && col >= 0 && col < Constants.BOARD_SIZE;
    }

    /**
     * Counts the opponent pieces that would be sandwiched in one direction
     * if the given color played on the given square.
     */
    countFlips(row, col, rowStep, colStep, color) {
        const opponent = this.getOpponent(color);
        let count = 0;
        let currentRow = row + rowStep;
        let currentCol = col + colStep;
        while (this.isOnBoard(currentRow, currentCol)
                && this.pieces[currentRow][currentCol] === opponent) {
            count++;
            currentRow += rowStep;
            currentCol += colStep;
        }
        if (this.isOnBoard(currentRow, currentCol)
                && this.pieces[currentRow][currentCol] === color) {
            return count;
        }
        return 0;
    }

    /**
     * A move is valid on an empty square that sandwiches at least one
     * opponent piece.
     */
    isValidMove(row, col, color) {
        if (!this.isOnBoard(row, col) || this.pieces[row][col] !== Constants.EMPTY) {
            return false;
        }
        for (let rowStep = -1; rowStep <= 1; rowStep++) {
            for (let colStep = -1; colStep <= 1; colStep++) {
                if (this.countFlips(row, col, rowStep, colStep, color) > 0) {
                    return true;
                }
            }
        }
        return false;
    }

    hasValidMove(color) {
        for (let row = 0; row < Constants.BOARD_SIZE; row++) {
            for (let col = 0; col < Constants.BOARD_SIZE; col++) {
                if (this.isValidMove(row, col, color)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Places a piece and flips every sandwiched opponent piece in all eight
     * directions.
     */
    makeMove(row, col, color) {
        this.setPiece(row, col, color);
        for (let rowStep = -1; rowStep <= 1; rowStep++) {
            for (let colStep = -1; colStep <= 1; colStep++) {
                const flips = this.countFlips(row, col, rowStep, colStep, color);
                for (let i = 1; i <= flips; i++) {
                    this.setPiece(row + i * rowStep, col + i * colStep, color);
                }
            }
        }
    }

    /** The game is over when neither player can move. */
    isGameOver() {
        return !this.hasValidMove(Constants.WHITE) && !this.hasValidMove(Constants.BLACK);
    }

    countPieces(color) {
        let count = 0;
        for (const row of this.pieces) {
            for (const piece of row) {
                if (piece === color) {
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * Scores the board for one color: the weights of that color's squares
     * minus the weights of the opponent's squares.
     */
    evaluate(color) {
        let value = 0;
        for (let row = 0; row < Constants.BOARD_SIZE; row++) {
            for (let col = 0; col < Constants.BOARD_SIZE; col++) {
                if (this.pieces[row][col] === color) {
                    value += Constants.BOARD_WEIGHTS[row][col];
                } else if (this.pieces[row][col] !== Constants.EMPTY) {
                    value -= Constants.BOARD_WEIGHTS[row][col];
                }
            }
        }
        return value;
    }

    /**
     * Starts a human player's turn: valid squares turn khaki and clicks are
     * sent to the player.
     */
    listen(player, color) {
        for (let row = 0; row < Constants.BOARD_SIZE; row++) {
            for (let col = 0; col < Constants.BOARD_SIZE; col++) {
                if (this.isValidMove(row, col, color)) {
                    this.squares[row][col].classList.add("valid");
                    this.updateLabel(row, col, true);
                }
            }
        }
        this.clickHandler = (row, col) => player.onSquareClicked(row, col);
    }

    /** Ends a human player's turn by ignoring clicks and removing the highlights. */
    unlisten() {
        this.clickHandler = null;
        for (let row = 0; row < Constants.BOARD_SIZE; row++) {
            for (let col = 0; col < Constants.BOARD_SIZE; col++) {
                this.squares[row][col].classList.remove("valid");
                this.updateLabel(row, col, false);
            }
        }
    }
}

/** A square the computer could play on, with how good it thinks the move is. */
class Move {
    constructor(row, col, value) {
        this.row = row;
        this.col = col;
        this.value = value;
    }
}

class HumanPlayer {
    constructor(referee, board, color) {
        this.referee = referee;
        this.board = board;
        this.color = color;
    }

    makeMove() {
        this.board.listen(this, this.color);
    }

    /** Invalid moves are ignored. */
    onSquareClicked(row, col) {
        if (this.board.isValidMove(row, col, this.color)) {
            // Stop listening first so extra clicks cannot make a second move.
            this.board.unlisten();
            this.board.makeMove(row, col, this.color);
            this.referee.turnOver();
        }
    }
}

/** The level is how many moves ahead the computer looks. */
class ComputerPlayer {
    constructor(referee, board, color, level) {
        this.referee = referee;
        this.board = board;
        this.color = color;
        this.level = level;
    }

    makeMove() {
        const bestMove = this.getBestMove(this.board, this.level, this.color);
        this.board.makeMove(bestMove.row, bestMove.col, this.color);
        this.referee.turnOver();
    }

    /**
     * Recursive minimax. Tries each valid move on a copy of the board. At the
     * last level it scores the copy with the board weights; otherwise it
     * negates the value of the opponent's best reply.
     */
    getBestMove(board, level, color) {
        const opponent = board.getOpponent(color);

        // A finished game is worth more (or less) than any unfinished board.
        if (board.isGameOver()) {
            const difference = board.countPieces(color) - board.countPieces(opponent);
            if (difference > 0) {
                return this.noSquareMove(Constants.WIN_VALUE);
            } else if (difference < 0) {
                return this.noSquareMove(-Constants.WIN_VALUE);
            }
            return this.noSquareMove(0);
        }

        // With no valid move the turn is skipped, so the opponent moves next.
        if (!board.hasValidMove(color)) {
            if (level === 1) {
                return this.noSquareMove(board.evaluate(color));
            }
            return this.noSquareMove(-this.getBestMove(board, level - 1, opponent).value);
        }

        let bestMove = null;
        for (let row = 0; row < Constants.BOARD_SIZE; row++) {
            for (let col = 0; col < Constants.BOARD_SIZE; col++) {
                if (board.isValidMove(row, col, color)) {
                    const testBoard = Board.copy(board);
                    testBoard.makeMove(row, col, color);
                    let value;
                    if (level === 1) {
                        value = testBoard.evaluate(color);
                    } else {
                        value = -this.getBestMove(testBoard, level - 1, opponent).value;
                    }
                    if (bestMove === null || value >= bestMove.value) {
                        bestMove = new Move(row, col, value);
                    }
                }
            }
        }
        return bestMove;
    }

    noSquareMove(value) {
        return new Move(Constants.NO_SQUARE, Constants.NO_SQUARE, value);
    }
}

/** Runs the turn taking and keeps the score and turn labels up to date. */
class Referee {
    constructor(board, scoreLabel, turnLabel) {
        this.board = board;
        this.scoreLabel = scoreLabel;
        this.turnLabel = turnLabel;
        this.players = null; // Indexed by color; null until settings are applied.
        this.currentColor = Constants.WHITE;
        this.timer = null; // Stands in for the JavaFX Timeline.
        this.reset();
    }

    /** Waits MOVE_DELAY seconds, then starts the current player's turn. */
    play() {
        this.stop();
        this.timer = setTimeout(() => this.startTurn(), Constants.MOVE_DELAY * 1000);
    }

    stop() {
        clearTimeout(this.timer);
        this.timer = null;
    }

    startTurn() {
        this.timer = null;
        this.players[this.currentColor].makeMove();
    }

    /** Called by a player once its move is on the board. */
    turnOver() {
        const opponent = this.board.getOpponent(this.currentColor);
        this.updateScore();
        if (this.board.isGameOver()) {
            this.announceWinner();
        } else {
            if (this.board.hasValidMove(opponent)) {
                this.currentColor = opponent;
                this.showTurn("");
            } else {
                this.showTurn(Constants.PLAYER_NAMES[opponent] + " has no moves.\n");
            }
            this.play();
        }
    }

    /**
     * Swaps in new players and carries on from the current board, so this
     * both starts a new game and changes the players in the middle of one.
     */
    setPlayers(whitePlayer, blackPlayer) {
        // Cancel the old player's turn in case it was a human waiting to click.
        this.stop();
        this.board.unlisten();
        this.players = [whitePlayer, blackPlayer];
        if (!this.board.isGameOver()) {
            this.showTurn("");
            this.play();
        }
    }

    /** Stops the game and puts the board and labels back to the start. */
    reset() {
        this.stop();
        this.board.unlisten();
        this.board.reset();
        this.players = null;
        this.currentColor = Constants.WHITE;
        this.updateScore();
        this.turnLabel.textContent = "Press Apply Settings to start";
    }

    showTurn(prefix) {
        this.turnLabel.textContent = prefix + "Turn: " + Constants.PLAYER_NAMES[this.currentColor];
    }

    updateScore() {
        this.scoreLabel.textContent =
                Constants.PLAYER_NAMES[Constants.WHITE] + ": "
                + this.board.countPieces(Constants.WHITE) + "\n"
                + Constants.PLAYER_NAMES[Constants.BLACK] + ": "
                + this.board.countPieces(Constants.BLACK);
    }

    announceWinner() {
        const whiteCount = this.board.countPieces(Constants.WHITE);
        const blackCount = this.board.countPieces(Constants.BLACK);
        if (whiteCount === blackCount) {
            this.turnLabel.textContent = "Game over: it's a tie!";
        } else {
            const winner = whiteCount > blackCount ? Constants.WHITE : Constants.BLACK;
            this.turnLabel.textContent = "Game over: " + Constants.PLAYER_NAMES[winner] + " wins!";
        }
    }
}

/** Creates the board and the referee, and makes the players. */
class SetupGame {
    constructor(boardElement, scoreLabel, turnLabel) {
        this.board = new Board(boardElement);
        this.referee = new Referee(this.board, scoreLabel, turnLabel);
    }

    setPlayers(whiteMode, blackMode) {
        this.referee.setPlayers(this.createPlayer(whiteMode, Constants.WHITE),
                this.createPlayer(blackMode, Constants.BLACK));
    }

    createPlayer(mode, color) {
        if (mode === Constants.HUMAN_MODE) {
            return new HumanPlayer(this.referee, this.board, color);
        }
        return new ComputerPlayer(this.referee, this.board, color, mode);
    }

    reset() {
        this.referee.reset();
    }
}

/** The menu on the right: player choices plus Apply Settings, Reset and Quit. */
class Controls {
    constructor(game) {
        this.game = game;
        this.setupPlayersMenu();
        this.setupGameButtons();
    }

    /** Adds Human and Computer 1-3 radio buttons to each color's menu. */
    setupPlayersMenu() {
        for (const fieldset of document.querySelectorAll("#players fieldset")) {
            const color = Number(fieldset.dataset.color);
            for (let mode = 0; mode <= Constants.MAX_COMPUTER_LEVEL; mode++) {
                const label = document.createElement("label");
                const input = document.createElement("input");
                input.type = "radio";
                input.name = "mode-" + color;
                input.value = String(mode);
                input.checked = mode === Constants.HUMAN_MODE;
                label.append(input, mode === Constants.HUMAN_MODE ? "Human" : "Computer " + mode);
                fieldset.appendChild(label);
            }
        }
    }

    setupGameButtons() {
        document.getElementById("apply").addEventListener("click", () => this.applySettings());
        document.getElementById("reset").addEventListener("click", () => this.game.reset());
        document.getElementById("quit").addEventListener("click", () => this.quit());
        document.getElementById("reopen").addEventListener("click", () => this.reopen());
    }

    applySettings() {
        this.game.setPlayers(this.getSelectedMode(Constants.WHITE),
                this.getSelectedMode(Constants.BLACK));
    }

    getSelectedMode(color) {
        const checked = document.querySelector(`input[name="mode-${color}"]:checked`);
        return checked ? Number(checked.value) : Constants.HUMAN_MODE;
    }

    /**
     * A web page cannot close a tab it did not open, so Quit stops the game
     * and hides it. The window closes too when the browser allows it.
     */
    quit() {
        this.game.reset();
        document.getElementById("app").hidden = true;
        document.getElementById("quit-screen").hidden = false;
        window.close();
    }

    reopen() {
        document.getElementById("quit-screen").hidden = true;
        document.getElementById("app").hidden = false;
    }
}

const game = new SetupGame(document.getElementById("board"),
        document.getElementById("score"), document.getElementById("turn"));
new Controls(game);
