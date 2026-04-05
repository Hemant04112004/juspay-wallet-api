# Contributing to Juspay Wallet API

We appreciate your interest in contributing! This document provides guidelines for contributing to the project.

## Code of Conduct

- Be respectful and professional
- Report security vulnerabilities privately
- Help others learn and grow

## How to Contribute

### 1. Fork and Clone
```bash
git clone https://github.com/yourusername/juspay-wallet-api.git
cd juspay-wallet-api
git remote add upstream https://github.com/original/juspay-wallet-api.git
```

### 2. Create Feature Branch
```bash
git checkout -b feature/your-feature-name
# or for bug fixes
git checkout -b fix/your-bug-description
```

### 3. Development Setup
```bash
# Build project
mvn clean package

# Run tests
mvn test

# Start application
mvn spring-boot:run
```

## Code Standards

### Java Code Style
- Follow Google Java Style Guide
- Use meaningful variable names
- Maximum line length: 100 characters
- Always add Javadoc for public methods

### Example:
```java
/**
 * Transfers money from sender to recipient.
 *
 * @param senderId the ID of the sender
 * @param request the transfer request containing recipient and amount
 * @return transaction response with details
 * @throws InsufficientBalanceException if sender has insufficient balance
 */
public TransactionResponse transfer(Long senderId, TransferRequest request) {
    // Implementation
}
```

### Testing Requirements
- All new features must have tests
- Minimum 80% code coverage for new code
- Write integration tests for API endpoints
- Include edge case tests

```java
@Test
void testFeature_HappyPath() { }

@Test
void testFeature_EdgeCase() { }

@Test
void testFeature_ErrorHandling() { }
```

### Commit Messages
Use semantic commit messages:

```
feat: Add new wallet transfer feature
fix: Correct balance calculation for concurrent transfers
docs: Update API documentation
style: Format code according to style guide
refactor: Simplify transaction processing logic
test: Add tests for idempotency
chore: Update dependencies
```

## Pull Request Process

1. **Update from upstream**
   ```bash
   git fetch upstream
   git rebase upstream/develop
   ```

2. **Make your changes** and write tests

3. **Run all checks**
   ```bash
   mvn clean verify
   mvn test
   ```

4. **Commit and push**
   ```bash
   git add .
   git commit -m "feat: Your feature description"
   git push origin feature/your-feature-name
   ```

5. **Create Pull Request**
   - Clear title and description
   - Reference related issues
   - Include test coverage info
   - Link to relevant documentation

6. **PR Template**
   ```markdown
   ## Description
   Brief description of changes

   ## Motivation and Context
   Why is this change needed?

   ## Types of Changes
   - [ ] Bug fix
   - [ ] New feature
   - [ ] Breaking change
   - [ ] Documentation update

   ## Testing
   - [ ] Unit tests added
   - [ ] Integration tests added
   - [ ] Manual testing completed

   ## Screenshots (if applicable)
   Add screenshots of API changes or UI

   ## Checklist
   - [ ] Code follows style guidelines
   - [ ] Tests pass locally
   - [ ] Documentation updated
   - [ ] No breaking changes
   ```

## Areas for Contribution

### High Priority
- [ ] Add caching layer (Redis)
- [ ] Rate limiting implementation
- [ ] Email notifications
- [ ] Transaction notifications (SMS/Email)
- [ ] Admin dashboard API
- [ ] Enhanced audit logging
- [ ] API versioning strategy

### Medium Priority
- [ ] WebSocket for real-time updates
- [ ] GraphQL API alternative
- [ ] Performance optimizations
- [ ] Database query optimization
- [ ] Monitoring enhancements
- [ ] Client SDKs (Python, Node.js, Go)

### Nice to Have
- [ ] Mobile app example
- [ ] Web UI (React/Vue)
- [ ] New payment integrations
- [ ] Advanced analytics
- [ ] Machine learning for fraud detection

## Reporting Issues

### Bug Reports
Include:
- OS and Java version
- Steps to reproduce
- Expected vs actual behavior
- Logs and error messages
- Screenshots if applicable

### Feature Requests
Include:
- Use case and motivation
- Proposed API changes
- Implementation approach
- Potential impacts

## Documentation

### Types of Documentation
1. **API Docs**: Update Swagger annotations
2. **README**: Document new features
3. **DEPLOYMENT.md**: Document deployment changes
4. **Code Comments**: Explain complex logic
5. **CHANGELOG.md**: Document all changes

### Documentation Standards
```markdown
# Feature Name

## Overview
Clear, concise explanation

## Usage
Example with code snippets

## Configuration
Required settings and defaults

## Security Considerations
Any security implications

## Performance Impact
Any performance impacts
```

## Code Review Process

Maintainers will review:
- Code quality and style
- Test coverage
- Documentation clarity
- Security implications
- Performance impact
- Breaking changes

### Common Feedback
- "Please add tests for edge cases"
- "Optimize this database query"
- "Update documentation"
- "Add error handling"
- "Consider security implications"

## Development Tools

### Recommended IDE Plugins
- SonarLint (code quality)
- CheckStyle (style compliance)
- SpotBugs (bug detection)
- Lombok (reduce boilerplate)

### Build Commands
```bash
# Full test suite
mvn clean verify

# Run only unit tests
mvn test

# Build without tests
mvn clean package -DskipTests

# Check code style
mvn checkstyle:check

# Generate test coverage report
mvn clean test jacoco:report

# Run specific test
mvn test -Dtest=WalletServiceTest
```

## Git Workflow

### Getting Latest Code
```bash
git fetch upstream
git rebase upstream/develop
git push origin feature/name
```

### Resolving Conflicts
```bash
git status  # See conflicts
# Fix conflicts in your editor
git add .
git rebase --continue
git push -f origin feature/name
```

## Release Process

Version Format: `MAJOR.MINOR.PATCH`

1. Update version in `pom.xml`
2. Update `CHANGELOG.md`
3. Create annotated tag
4. Push to main branch
5. GitHub release with release notes

## License

By contributing, you agree that your contributions will be licensed under the MIT License.

## Questions?

- Open an issue for questions
- Check existing documentation
- Review previous PRs for similar topics
- Contact maintainers

---

## Maintainers

- Response time: 48-72 hours for PRs and issues
- Stale PRs will be closed after 30 days
- Active discussion is encouraged

Thank you for contributing! 🎉
