package com.stackshala.tenniskata;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Tennis Game Scoring")
class TennisGameTest {
    
    @Test
    @DisplayName("Game starts at Love-All")
    void gameStartsAtLoveAll() {
        TennisGame game = new TennisGame("Alice", "Bob");
        assertThat(game.getScore()).isEqualTo("Love-All");
    }
    
    @ParameterizedTest(name = "After {0} points by player1 and {1} points by player2, score should be {2}")
    @CsvSource({
        "0, 0, Love-All",
        "1, 0, Fifteen-Love",
        "0, 1, Love-Fifteen",
        "1, 1, Fifteen-All",
        "2, 0, Thirty-Love",
        "0, 2, Love-Thirty",
        "2, 1, Thirty-Fifteen",
        "1, 2, Fifteen-Thirty",
        "2, 2, Thirty-All",
        "3, 0, Forty-Love",
        "0, 3, Love-Forty",
        "3, 1, Forty-Fifteen",
        "1, 3, Fifteen-Forty",
        "3, 2, Forty-Thirty",
        "2, 3, Thirty-Forty",
        "3, 3, Deuce",
    })
    void regularScoring(int player1Points, int player2Points, String expectedScore) {
        TennisGame game = new TennisGame("Alice", "Bob");
        
        for (int i = 0; i < player1Points; i++) {
            game.wonPoint("Alice");
        }
        for (int i = 0; i < player2Points; i++) {
            game.wonPoint("Bob");
        }
        
        assertThat(game.getScore()).isEqualTo(expectedScore);
    }
    
    @Test
    @DisplayName("Player wins from forty-love")
    void playerWinsFromFortyLove() {
        TennisGame game = new TennisGame("Alice", "Bob");
        
        game.wonPoint("Alice"); // 15-0
        game.wonPoint("Alice"); // 30-0
        game.wonPoint("Alice"); // 40-0
        game.wonPoint("Alice"); // Win
        
        assertThat(game.getScore()).isEqualTo("Win for Alice");
        assertThat(game.isGameOver()).isTrue();
    }
    
    @Test
    @DisplayName("Deuce transitions to Advantage")
    void deuceToAdvantage() {
        TennisGame game = new TennisGame("Alice", "Bob");
        
        // Get to deuce
        game.wonPoint("Alice"); // 15-0
        game.wonPoint("Alice"); // 30-0
        game.wonPoint("Alice"); // 40-0
        game.wonPoint("Bob");   // 40-15
        game.wonPoint("Bob");   // 40-30
        game.wonPoint("Bob");   // Deuce
        
        assertThat(game.getScore()).isEqualTo("Deuce");
        
        game.wonPoint("Alice"); // Advantage Alice
        assertThat(game.getScore()).isEqualTo("Advantage Alice");
    }
    
    @Test
    @DisplayName("Advantage transitions back to Deuce when opponent scores")
    void advantageBackToDeuce() {
        TennisGame game = new TennisGame("Alice", "Bob");
        
        // Get to advantage Alice
        game.wonPoint("Alice");
        game.wonPoint("Alice");
        game.wonPoint("Alice");
        game.wonPoint("Bob");
        game.wonPoint("Bob");
        game.wonPoint("Bob");   // Deuce
        game.wonPoint("Alice"); // Advantage Alice
        
        game.wonPoint("Bob");   // Back to Deuce
        
        assertThat(game.getScore()).isEqualTo("Deuce");
    }
    
    @Test
    @DisplayName("Player wins from Advantage")
    void playerWinsFromAdvantage() {
        TennisGame game = new TennisGame("Alice", "Bob");
        
        // Get to advantage Bob
        game.wonPoint("Alice");
        game.wonPoint("Alice");
        game.wonPoint("Alice");
        game.wonPoint("Bob");
        game.wonPoint("Bob");
        game.wonPoint("Bob");   // Deuce
        game.wonPoint("Bob");   // Advantage Bob
        game.wonPoint("Bob");   // Win
        
        assertThat(game.getScore()).isEqualTo("Win for Bob");
        assertThat(game.isGameOver()).isTrue();
    }
    
    @Test
    @DisplayName("Multiple deuce-advantage cycles")
    void multipleDeuceAdvantageCycles() {
        TennisGame game = new TennisGame("Alice", "Bob");
        
        // Get to deuce
        for (int i = 0; i < 3; i++) {
            game.wonPoint("Alice");
            game.wonPoint("Bob");
        }
        assertThat(game.getScore()).isEqualTo("Deuce");
        
        // Cycle 1: Alice gets advantage, Bob brings it back
        game.wonPoint("Alice");
        assertThat(game.getScore()).isEqualTo("Advantage Alice");
        game.wonPoint("Bob");
        assertThat(game.getScore()).isEqualTo("Deuce");
        
        // Cycle 2: Bob gets advantage, Alice brings it back
        game.wonPoint("Bob");
        assertThat(game.getScore()).isEqualTo("Advantage Bob");
        game.wonPoint("Alice");
        assertThat(game.getScore()).isEqualTo("Deuce");
        
        // Cycle 3: Alice gets advantage and wins
        game.wonPoint("Alice");
        assertThat(game.getScore()).isEqualTo("Advantage Alice");
        game.wonPoint("Alice");
        assertThat(game.getScore()).isEqualTo("Win for Alice");
    }
    
    @Test
    @DisplayName("Cannot score after game is won")
    void cannotScoreAfterGameWon() {
        TennisGame game = new TennisGame("Alice", "Bob");
        
        // Alice wins quickly
        for (int i = 0; i < 4; i++) {
            game.wonPoint("Alice");
        }
        
        assertThat(game.isGameOver()).isTrue();
        
        assertThatThrownBy(() -> game.wonPoint("Bob"))
            .isInstanceOf(IllegalStateException.class)
            .hasMessageContaining("Game is already won");
    }
    
    @Test
    @DisplayName("Unknown player name throws exception")
    void unknownPlayerThrowsException() {
        TennisGame game = new TennisGame("Alice", "Bob");
        
        assertThatThrownBy(() -> game.wonPoint("Charlie"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Unknown player")
            .hasMessageContaining("Charlie");
    }
    
    @Test
    @DisplayName("Player names are case-sensitive")
    void playerNamesAreCaseSensitive() {
        TennisGame game = new TennisGame("Alice", "Bob");
        
        assertThatThrownBy(() -> game.wonPoint("alice"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Unknown player");
    }
}
