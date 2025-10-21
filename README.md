# Tennis Kata - Domain-Driven Implementation 🎾

An advanced refactoring of the classic Tennis Kata demonstrating **domain-driven design**, **type-driven development**, and **making illegal states unrepresentable**.

## What Makes This Different?

Most Tennis Kata solutions focus on reducing cyclomatic complexity and extracting methods. This implementation goes deeper, showing how to:

- ✅ **Model the domain accurately** - States mirror how tennis experts think
- ✅ **Use types to prevent bugs** - Illegal states become impossible, not just unlikely
- ✅ **Make state machines explicit** - The Deuce↔Advantage pattern is clearly visible
- ✅ **Eliminate boolean blindness** - Rich types replace primitive comparisons
- ✅ **Encode business rules in types** - The compiler enforces tennis scoring rules

## Architecture Principles

### 1. Design-Reflective Code

Tennis games exist in exactly **4 conceptual states**:

- **RegularPlay** - Love, Fifteen, Thirty, Forty scoring
- **Deuce** - Tied at 40-40
- **Advantage** - One player is one point from winning
- **GameWon** - Terminal state

```java
sealed interface GameState
    permits RegularPlay, Deuce, Advantage, GameWon
```

### 2. MIRO - Make Illegal States Unrepresentable

```java
record Advantage(Player leadingPlayer)  // MUST have a leading player
record Deuce()                          // No invalid data possible
```

Can't compile `new Advantage(null)` or construct impossible game states.

### 3. PlayerPair Over Collections

Singles tennis has **exactly 2 players**—not N. A `PlayerPair` encodes this constraint:

```java
record PlayerPair(String player1, String player2)
```

Easily extensible to doubles: `record DoublesPair(PlayerPair team1, PlayerPair team2)`

### 4. Points Are Not Numbers

Tennis scores (Love, Fifteen, Thirty, Forty) aren't arithmetic:

```java
enum PointScore {
    LOVE, FIFTEEN, THIRTY, FORTY;

    public PointScore next() { ... }  // Not score++
}
```

## Project Structure

```
tennis-kata/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── stackshala/
│   │               └── tenniskata/
│   │                   └── TennisGame.java
│   └── test/
│       └── java/
│           └── com/
│               └── stackshala/
│                   └── tenniskata/
│                       └── TennisGameTest.java
├── docs/
│   └── blog-post.md
├── pom.xml
└── README.md
```

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6+

### Build & Run Tests

```bash
# Clone the repository
git clone https://github.com/stackshala/tennis-kata.git
cd tennis-kata

# Build the project
mvn clean install

# Run tests
mvn test

# Generate test coverage report
mvn clean test jacoco:report
# Report available at: target/site/jacoco/index.html
```

### Run Example

```java
TennisGame game = new TennisGame("Alice", "Bob");

game.wonPoint("Alice");  // Fifteen-Love
game.wonPoint("Alice");  // Thirty-Love
game.wonPoint("Bob");    // Thirty-Fifteen
game.wonPoint("Bob");    // Thirty-All
game.wonPoint("Alice");  // Forty-Thirty
game.wonPoint("Bob");    // Deuce
game.wonPoint("Alice");  // Advantage Alice
game.wonPoint("Bob");    // Deuce (back and forth!)
game.wonPoint("Bob");    // Advantage Bob
game.wonPoint("Bob");    // Win for Bob

System.out.println(game.getScore());  // "Win for Bob"
```

## Learning Resources

### Blog Post

Read the complete analysis: [Beyond Extract Method: What Elite Developers See in the Tennis Kata](https://blog.stackshala.com/beyond-extract-method-what-elite-developers-see-in-the-tennis-kata/)

### Key Concepts Demonstrated

1. **Boolean Blindness** - When true/false hides semantic meaning
2. **Stringly-Typed Code** - Why strings for identity are dangerous
3. **Method-Call Protocols** - Making invalid call sequences impossible
4. **State Machines** - Explicit modeling of Deuce↔Advantage transitions
5. **Converging Branches** - Eliminating conditionals through polymorphism
6. **Representational Independence** - Hiding implementation details
7. **Causal Dependencies** - Clear dependency flow

## Comparison with Other Solutions

| Approach          | Types   | Lines    | Domain Clarity | Extensibility | Type Safety |
| ----------------- | ------- | -------- | -------------- | ------------- | ----------- |
| 20 Classes        | 20+     | ~400     | Low            | Hard          | Medium      |
| Table-Driven      | 1       | ~67      | Medium         | Hard          | High        |
| Extract Method    | 1-2     | ~150     | Low            | Medium        | Low         |
| **This Solution** | **4+2** | **~150** | **High**       | **Easy**      | **Highest** |

## Extensibility Examples

### Adding Tiebreak Rules

```java
sealed interface GameState
    permits RegularPlay, Deuce, Advantage, GameWon, Tiebreak {

record Tiebreak(int player1Points, int player2Points)
    implements GameState { ... }
```

### Doubles Tennis

```java
record DoublesPair(PlayerPair team1, PlayerPair team2) {
    // Game state logic remains unchanged
}
```

## Test Coverage

Current test coverage: **100%** (lines), **100%** (branches)

Tests demonstrate:

- All state transitions
- Edge cases (deuce loop, immediate wins)
- Invalid player names
- Game-over protection

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines.

We welcome:

- Bug reports
- Documentation improvements
- Additional test cases
- Example scenarios
- Translations

## Further Reading

- [Original Tennis Kata](https://codingdojo.org/kata/Tennis/) by Emily Bache
- [Types + Properties = Software](https://blog.ploeh.dk/2016/02/10/types-properties-software/) by Mark Seemann
- [Making Illegal States Unrepresentable](https://fsharpforfunandprofit.com/posts/designing-with-types-making-illegal-states-unrepresentable/) by Scott Wlaschin
- [Domain Modeling Made Functional](https://pragprog.com/titles/swdddf/domain-modeling-made-functional/) by Scott Wlaschin

## Learning Path

This implementation is part of **Stackshala's Software Craftsmanship Course**:

- Module: ADAPT
- Topics: Advanced Complexity Management Techniques

[Learn more →](https://stackshala.com/)

## 📄 License

MIT License - see [LICENSE](LICENSE) file for details

## 👥 Authors

- **Stackshala Team** - [stackshala.com](https://stackshala.com/about-us)

## 🙏 Acknowledgments

- Emily Bache for the original Tennis Refactoring Kata
- Mark Seemann for insights on state machines and table-driven approaches
- The F# and functional programming communities for MIRO patterns
- All contributors to refactoring katas and coding dojos

---

**⭐ If you found this helpful, please star the repository!**
