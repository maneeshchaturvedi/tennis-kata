# Contributing to Tennis Kata - Domain-Driven Implementation

First off, thank you for considering contributing to this project! 🎉

This project aims to demonstrate advanced software design principles through a practical refactoring example. Your contributions help make these concepts accessible to more developers.

## 🎯 Project Goals

1. **Educational Excellence** - Code should teach as much as it works
2. **Domain Fidelity** - Implementation must accurately reflect tennis scoring rules
3. **Type Safety** - Leverage the type system to prevent bugs
4. **Clarity Over Cleverness** - Readable, maintainable code wins
5. **Extensibility** - Easy to add tiebreaks, doubles, etc.

## 🤝 How Can I Contribute?

### Reporting Bugs

If you find a bug, please open an issue with:

- **Clear title** - "Deuce transition fails when..." not just "Bug"
- **Expected behavior** - What should happen according to tennis rules
- **Actual behavior** - What actually happens
- **Steps to reproduce** - Minimal code example
- **Environment** - Java version, OS, etc.

**Example:**

```
Title: Game allows scoring after match is won

Expected: wonPoint() should throw IllegalStateException when game is over
Actual: Game continues accepting points after GameWon state
To Reproduce:
  game.wonPoint("Alice") x4  // Alice wins
  game.wonPoint("Alice")     // Should throw, but doesn't
Environment: Java 17, macOS 14
```

### Suggesting Enhancements

We welcome ideas for:

- **Additional examples** - Tiebreak rules, doubles, deuce variations
- **Documentation improvements** - Clearer explanations, diagrams
- **Test cases** - Edge cases, property-based tests
- **Performance optimizations** - While maintaining clarity
- **Alternative implementations** - Different language versions

Open an issue with:

- **Use case** - Why is this enhancement valuable?
- **Proposed solution** - How would you implement it?
- **Alternatives considered** - What other options exist?

### Code Contributions

#### Getting Started

1. **Fork the repository**
2. **Clone your fork**

   ```bash
   git clone https://github.com/YOUR-USERNAME/tennis-kata-domain-driven.git
   cd tennis-kata-domain-driven
   ```

3. **Create a branch**

   ```bash
   git checkout -b feature/your-feature-name
   # or
   git checkout -b fix/bug-description
   ```

4. **Build and test**
   ```bash
   mvn clean install
   mvn test
   ```

#### Development Guidelines

##### Code Style

- **Java 17 features** - Use records, sealed interfaces, pattern matching
- **Naming** - Clear, domain-specific names (PointScore not Score)
- **No magic numbers** - Use enums or named constants
- **Immutability** - Prefer immutable data structures
- **Pure functions** - Avoid side effects where possible

**Good:**

```java
record Advantage(Player leadingPlayer) implements GameState {
    @Override
    public GameState pointWonBy(Player player) {
        if (player == leadingPlayer) {
            return new GameWon(player);
        }
        return new Deuce();
    }
}
```

**Avoid:**

```java
class Advantage {
    private Player leader;  // Mutable state

    public void setLeader(Player p) { ... }  // Setters
    public GameState next(int p) { ... }     // Magic numbers
}
```

##### Testing Requirements

All code contributions must include tests:

- **Unit tests** - Test each state's behavior
- **Integration tests** - Test full game scenarios
- **Edge cases** - Deuce loops, immediate wins
- **Property-based tests** - (Optional) Invariants that always hold

**Coverage expectations:**

- Line coverage: 100%
- Branch coverage: 100%

Run coverage report:

```bash
mvn clean test jacoco:report
open target/site/jacoco/index.html
```

##### Commit Messages

Follow [Conventional Commits](https://www.conventionalcommits.org/):

```
<type>(<scope>): <subject>

<body>

<footer>
```

**Types:**

- `feat:` New feature
- `fix:` Bug fix
- `docs:` Documentation only
- `style:` Formatting, no code change
- `refactor:` Code change that neither fixes bug nor adds feature
- `test:` Adding or updating tests
- `chore:` Maintenance tasks

**Examples:**

```
feat(state): Add tiebreak scoring rules

Implements tiebreak state with first-to-seven scoring.
Tiebreak triggers when games reach 6-6.

Closes #42

---

fix(deuce): Prevent infinite loop in deuce transitions

The Advantage state was incorrectly transitioning back to itself
instead of Deuce when opponent scored.

Fixes #38

---

docs(readme): Add extensibility examples for doubles

Shows how PlayerPair can extend to DoublesPair without
changing game state logic.
```

##### Documentation

- **JavaDoc** - All public APIs must have JavaDoc
- **Inline comments** - Explain "why", not "what"
- **README updates** - Update if behavior changes
- **Examples** - Add usage examples for new features

**Example:**

```java
/**
 * Represents the deuce state in tennis scoring.
 *
 * <p>Deuce occurs when both players reach 40 points. From deuce,
 * winning a point gives a player advantage. This creates the
 * characteristic Deuce ↔ Advantage state machine in tennis.</p>
 *
 * <p>State transitions:</p>
 * <ul>
 *   <li>Either player scores → {@link Advantage} for that player</li>
 * </ul>
 *
 * @see Advantage
 * @see GameState
 */
record Deuce() implements GameState {
    // Implementation
}
```

#### Pull Request Process

1. **Ensure tests pass**

   ```bash
   mvn clean test
   ```

2. **Update documentation**

   - README.md if behavior changes
   - JavaDoc for new public APIs
   - CHANGELOG.md (if exists)

3. **Create Pull Request**

   - Clear title describing the change
   - Reference related issues
   - Explain design decisions
   - Add screenshots/examples if relevant

4. **PR Description Template:**

   ```markdown
   ## What does this PR do?

   Brief description of changes

   ## Why is this needed?

   Context and motivation

   ## How was this tested?

   Test approach and coverage

   ## Related Issues

   Closes #XX

   ## Checklist

   - [ ] Tests added/updated
   - [ ] Documentation updated
   - [ ] All tests pass
   - [ ] Code follows style guidelines
   ```

5. **Review process**
   - At least one maintainer approval required
   - Address review comments
   - Keep PR focused (one feature/fix per PR)
   - Squash commits before merge (if requested)

#### What We Look For in PRs

✅ **Clear intent** - We understand what and why  
✅ **Domain accuracy** - Follows tennis rules correctly  
✅ **Type safety** - Leverages Java's type system  
✅ **Test coverage** - Comprehensive tests included  
✅ **Documentation** - Updated README/JavaDoc  
✅ **Focused scope** - One logical change per PR

❌ **Avoid:**

- Mixing refactoring with new features
- Breaking existing tests without justification
- Reducing type safety for "convenience"
- Adding dependencies without discussion

## 🎓 Learning Resources

New to domain-driven design or type-driven development?

- Read the [blog post](docs/blog-post.md) for context
- Study existing state implementations
- Review test cases for expected behavior
- Ask questions in issues/discussions

## 🐛 Found a Security Issue?

Please do **not** open a public issue. Email support@stackshala.com with:

- Description of the vulnerability
- Steps to reproduce
- Potential impact

We'll respond within 48 hours.

## 📋 Development Setup Tips

### IDE Setup

**IntelliJ IDEA:**

- Enable Java 17 preview features
- Configure Checkstyle/SpotBugs (if used)
- Install Lombok plugin (if added)

**VS Code:**

- Install Java Extension Pack
- Configure Java 17 in settings
- Install Test Runner for Java

### Useful Commands

```bash
# Clean build
mvn clean install

# Run tests with coverage
mvn clean test jacoco:report

# Run specific test
mvn test -Dtest=TennisGameTest#testDeuceTransition

# Skip tests (use sparingly!)
mvn clean install -DskipTests

# Format code (if formatter configured)
mvn spotless:apply
```

## 🙋 Questions?

- **General questions** - Open a discussion
- **Bug reports** - Open an issue
- **Feature ideas** - Open an issue with "enhancement" label
- **Security concerns** - Email contact@stackshala.com
- **Everything else** - Reach out on [Twitter](https://twitter.com/stackshala)

## 📜 Code of Conduct

### Our Pledge

We are committed to providing a welcoming and inclusive experience for everyone.

### Expected Behavior

- Be respectful and professional
- Accept constructive criticism gracefully
- Focus on what's best for the project
- Show empathy toward others

### Unacceptable Behavior

- Harassment, discrimination, or trolling
- Insulting/derogatory comments
- Personal or political attacks
- Publishing others' private information

### Enforcement

Report violations to contact@stackshala.com. All complaints will be reviewed and investigated promptly.

## 🎉 Recognition

Contributors will be recognized in:

- README.md contributors section
- Release notes (for significant contributions)
- Project documentation

Thank you for helping make this project better! 🚀

---

**Questions about contributing?** Open an issue with the "question" label or start a discussion.
