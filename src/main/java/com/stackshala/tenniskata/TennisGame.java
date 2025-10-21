package com.stackshala.tenniskata;

/**
 * A tennis game implementation demonstrating domain-driven design,
 * type-driven development, and making illegal states unrepresentable.
 * 
 * <p>This implementation models tennis scoring as a state machine with
 * four distinct states: RegularPlay, Deuce, Advantage, and GameWon.
 * Each state encapsulates its own behavior and transitions.</p>
 * 
 * @author Stackshala Team
 * @version 1.0.0
 */

// ============================================================================
// PLAYER MODELING - Singles match has exactly 2 players
// ============================================================================

/**
 * Represents the two players in a singles tennis match.
 * Uses a Pair to enforce exactly 2 players, not N players.
 * 
 * @param player1 Name of the first player
 * @param player2 Name of the second player
 */
record PlayerPair(String player1, String player2) {
    public String getPlayer(Player player) {
        return player == Player.PLAYER_1 ? player1 : player2;
    }
    
    public Player opponent(Player player) {
        return player == Player.PLAYER_1 ? Player.PLAYER_2 : Player.PLAYER_1;
    }
}

/**
 * Which player we're referring to in a 2-player game.
 * Avoids stringly-typed code by using enums instead of strings.
 */
enum Player {
    PLAYER_1, 
    PLAYER_2
}

// ============================================================================
// POINT SCORE - Love, Fifteen, Thirty, Forty (before endgame)
// ============================================================================

/**
 * Regular point scores in tennis: Love (0), Fifteen (15), Thirty (30), Forty (40).
 * 
 * <p>This is NOT arithmetic - these are discrete states in the game.
 * Tennis scores don't support addition, multiplication, or other numeric operations.</p>
 */
enum PointScore {
    LOVE("Love"),
    FIFTEEN("Fifteen"),
    THIRTY("Thirty"),
    FORTY("Forty");
    
    private final String display;
    
    PointScore(String display) {
        this.display = display;
    }
    
    /**
     * @return The display string for this score
     */
    public String display() {
        return display;
    }
    
    /**
     * Returns the next point score in the sequence.
     * 
     * @return Next score, or FORTY if already at FORTY
     */
    public PointScore next() {
        return switch(this) {
            case LOVE -> FIFTEEN;
            case FIFTEEN -> THIRTY;
            case THIRTY -> FORTY;
            case FORTY -> FORTY; // Can't go beyond forty in regular scoring
        };
    }
}

// ============================================================================
// GAME STATE - The heart of tennis scoring
// ============================================================================

/**
 * Sealed interface representing all possible game states.
 * This ensures we model EXACTLY the states that exist in tennis.
 * 
 * <p>Tennis games exist in four conceptual states:</p>
 * <ul>
 *   <li>{@link RegularPlay} - Standard scoring (Love through Forty)</li>
 *   <li>{@link Deuce} - Tied at 40-40</li>
 *   <li>{@link Advantage} - One player is one point from winning</li>
 *   <li>{@link GameWon} - Terminal state, game is over</li>
 * </ul>
 */
sealed interface GameState permits RegularPlay, Deuce, Advantage, GameWon {
    /**
     * Transition to next state when a player wins a point.
     * 
     * @param player The player who won the point
     * @return The new game state
     * @throws IllegalStateException if game is already over
     */
    GameState pointWonBy(Player player);
    
    /**
     * Display the current score as a string.
     * 
     * @param players The player pair for name lookup
     * @return Score string suitable for display
     */
    String display(PlayerPair players);
    
    /**
     * Check if the game is over.
     * 
     * @return true if game has been won, false otherwise
     */
    default boolean isGameOver() {
        return false;
    }
}

// ============================================================================
// REGULAR PLAY - Both players below 40, or one at 40 but not deuce
// ============================================================================

/**
 * Regular scoring phase where we track both players' points.
 * Valid until we hit deuce (40-40) or someone wins.
 * 
 * <p>This state handles all combinations of Love, Fifteen, Thirty, and Forty
 * except when both players are at Forty (which is Deuce).</p>
 * 
 * @param player1Score Current score for player 1
 * @param player2Score Current score for player 2
 */
record RegularPlay(PointScore player1Score, PointScore player2Score) implements GameState {
    
    @Override
    public GameState pointWonBy(Player player) {
        // Update the score for the player who won the point
        PointScore newPlayer1Score = player == Player.PLAYER_1 
            ? player1Score.next() 
            : player1Score;
        PointScore newPlayer2Score = player == Player.PLAYER_2 
            ? player2Score.next() 
            : player2Score;
        
        // Check for deuce (both at forty)
        if (newPlayer1Score == PointScore.FORTY && newPlayer2Score == PointScore.FORTY) {
            return new Deuce();
        }
        
        // Check if someone won (reached forty while opponent was below forty)
        if (player == Player.PLAYER_1 && player1Score == PointScore.FORTY) {
            return new GameWon(Player.PLAYER_1);
        }
        if (player == Player.PLAYER_2 && player2Score == PointScore.FORTY) {
            return new GameWon(Player.PLAYER_2);
        }
        
        // Continue regular play
        return new RegularPlay(newPlayer1Score, newPlayer2Score);
    }
    
    @Override
    public String display(PlayerPair players) {
        // Equal scores show as "X-All"
        if (player1Score == player2Score) {
            return player1Score.display() + "-All";
        }
        // Otherwise show both scores
        return player1Score.display() + "-" + player2Score.display();
    }
}

// ============================================================================
// DEUCE - The state machine between Deuce and Advantage
// ============================================================================

/**
 * Deuce state: 40-40, players are tied.
 * 
 * <p>From deuce, winning a point gives you advantage. This creates the
 * characteristic Deuce ↔ Advantage state machine in tennis.</p>
 * 
 * <p>State transitions:</p>
 * <ul>
 *   <li>Either player scores → {@link Advantage} for that player</li>
 * </ul>
 */
record Deuce() implements GameState {
    
    @Override
    public GameState pointWonBy(Player player) {
        // From Deuce, winning a point gives you Advantage
        return new Advantage(player);
    }
    
    @Override
    public String display(PlayerPair players) {
        return "Deuce";
    }
}

// ============================================================================
// ADVANTAGE - One player is one point from winning
// ============================================================================

/**
 * Advantage state: One player has won a point from Deuce.
 * 
 * <p>State transitions:</p>
 * <ul>
 *   <li>Leading player scores → {@link GameWon}</li>
 *   <li>Opponent scores → {@link Deuce}</li>
 * </ul>
 * 
 * @param leadingPlayer The player who has advantage
 */
record Advantage(Player leadingPlayer) implements GameState {
    
    @Override
    public GameState pointWonBy(Player player) {
        if (player == leadingPlayer) {
            // Leading player wins the point → Game Over
            return new GameWon(player);
        } else {
            // Opponent wins → Back to Deuce
            return new Deuce();
        }
    }
    
    @Override
    public String display(PlayerPair players) {
        return "Advantage " + players.getPlayer(leadingPlayer);
    }
}

// ============================================================================
// GAME WON - Terminal state
// ============================================================================

/**
 * Game is over, someone has won.
 * 
 * <p>This is a terminal state - no further transitions are possible.</p>
 * 
 * @param winner The player who won the game
 */
record GameWon(Player winner) implements GameState {
    
    @Override
    public GameState pointWonBy(Player player) {
        // Game is over, can't score more points
        throw new IllegalStateException(
            "Game is already won by " + winner + ". Cannot score more points."
        );
    }
    
    @Override
    public String display(PlayerPair players) {
        return "Win for " + players.getPlayer(winner);
    }
    
    @Override
    public boolean isGameOver() {
        return true;
    }
}

// ============================================================================
// TENNIS GAME - Main Public API
// ============================================================================

/**
 * A single game in a tennis match.
 * 
 * <p>Orchestrates the state machine and provides the public API for
 * tennis game scoring. Handles the conversion from player names (strings)
 * to player enums at the system boundary.</p>
 * 
 * <h2>Usage Example:</h2>
 * <pre>{@code
 * TennisGame game = new TennisGame("Alice", "Bob");
 * 
 * game.wonPoint("Alice");  // Fifteen-Love
 * game.wonPoint("Alice");  // Thirty-Love
 * game.wonPoint("Bob");    // Thirty-Fifteen
 * game.wonPoint("Bob");    // Thirty-All
 * game.wonPoint("Alice");  // Forty-Thirty
 * game.wonPoint("Bob");    // Deuce
 * game.wonPoint("Alice");  // Advantage Alice
 * game.wonPoint("Bob");    // Deuce
 * game.wonPoint("Bob");    // Advantage Bob
 * game.wonPoint("Bob");    // Win for Bob
 * 
 * System.out.println(game.getScore());  // "Win for Bob"
 * }</pre>
 */
public class TennisGame {
    private final PlayerPair players;
    private GameState state;
    
    /**
     * Creates a new tennis game with two players.
     * Game starts at Love-All.
     * 
     * @param player1Name Name of the first player
     * @param player2Name Name of the second player
     */
    public TennisGame(String player1Name, String player2Name) {
        this.players = new PlayerPair(player1Name, player2Name);
        // Game starts at Love-All
        this.state = new RegularPlay(PointScore.LOVE, PointScore.LOVE);
    }
    
    /**
     * Record that a player won a point.
     * 
     * @param playerName Name of the player who won the point
     * @throws IllegalArgumentException if player name is not recognized
     * @throws IllegalStateException if game is already over
     */
    public void wonPoint(String playerName) {
        Player player = identifyPlayer(playerName);
        state = state.pointWonBy(player);
    }
    
    /**
     * Get the current score as a string.
     * 
     * @return Current score formatted for display (e.g., "Thirty-Fifteen", "Deuce", "Advantage Alice")
     */
    public String getScore() {
        return state.display(players);
    }
    
    /**
     * Check if the game is over.
     * 
     * @return true if someone has won the game, false otherwise
     */
    public boolean isGameOver() {
        return state.isGameOver();
    }
    
    /**
     * Identify which player enum corresponds to the player name.
     * Converts from string (external API) to enum (internal representation).
     * 
     * @param playerName The name to look up
     * @return The corresponding Player enum
     * @throws IllegalArgumentException if player name doesn't match either player
     */
    private Player identifyPlayer(String playerName) {
        if (playerName.equals(players.player1())) {
            return Player.PLAYER_1;
        } else if (playerName.equals(players.player2())) {
            return Player.PLAYER_2;
        } else {
            throw new IllegalArgumentException(
                "Unknown player: '" + playerName + "'. " +
                "Expected '" + players.player1() + "' or '" + players.player2() + "'"
            );
        }
    }
    
    /**
     * Example usage demonstrating the game flow.
     */
    public static void main(String[] args) {
        TennisGame game = new TennisGame("Alice", "Bob");
        
        System.out.println("Starting game between Alice and Bob\n");
        
        game.wonPoint("Alice");
        System.out.println("Alice scores: " + game.getScore());
        
        game.wonPoint("Alice");
        System.out.println("Alice scores: " + game.getScore());
        
        game.wonPoint("Bob");
        System.out.println("Bob scores: " + game.getScore());
        
        game.wonPoint("Bob");
        System.out.println("Bob scores: " + game.getScore());
        
        game.wonPoint("Alice");
        System.out.println("Alice scores: " + game.getScore());
        
        game.wonPoint("Bob");
        System.out.println("Bob scores: " + game.getScore());
        
        game.wonPoint("Alice");
        System.out.println("Alice scores: " + game.getScore());
        
        game.wonPoint("Bob");
        System.out.println("Bob scores: " + game.getScore());
        
        game.wonPoint("Bob");
        System.out.println("Bob scores: " + game.getScore());
        
        game.wonPoint("Bob");
        System.out.println("Bob scores: " + game.getScore());
        
        System.out.println("\nGame over: " + game.isGameOver());
    }
}
