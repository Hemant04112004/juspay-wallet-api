# Quick Start Guide

Get the Juspay Wallet API running in 5 minutes!

## Option 1: Docker (Easiest - Recommended)

### Prerequisites
- Docker & Docker Compose installed
- 5 minutes of your time

### Steps
```bash
# 1. Navigate to project directory
cd juspay_project

# 2. Start all services
docker-compose up -d

# 3. Wait for startup (30-60 seconds)
docker-compose logs -f wallet-api | grep "Started WalletApiApplication"

# 4. Open in browser
# Swagger UI: http://localhost:8080/api/swagger-ui.html

# 5. Test the API
curl http://localhost:8080/api/auth/register \
  -X POST \
  -H "Content-Type: application/json" \
  -d '{
    "email": "testuser@example.com",
    "fullName": "Test User",
    "password": "SecurePassword123",
    "phoneNumber": "+1234567890"
  }'
```

### Quick API Test Sequence

**1. Register a user**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user1@example.com",
    "fullName": "User One",
    "password": "Password123",
    "phoneNumber": "+1111111111"
  }'
```

**2. Login and get JWT token**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user1@example.com",
    "password": "Password123"
  }'

# Save the accessToken from response
# Use it in next requests as: Authorization: Bearer <token>
```

**3. Check balance**
```bash
curl http://localhost:8080/api/wallet/balance \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**4. Topup wallet**
```bash
curl -X POST http://localhost:8080/api/wallet/topup \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 1000.00,
    "idempotencyKey": "topup-001"
  }'
```

**5. Check updated balance**
```bash
curl http://localhost:8080/api/wallet/balance \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### Stop the services
```bash
docker-compose down
```

---

## Option 2: Local Development

### Prerequisites
- Java 21 JDK
- Maven 3.8.1+
- PostgreSQL 14+

### steps

**1. Setup PostgreSQL**
```bash
# Create database
psql -U postgres -c "CREATE DATABASE wallet_db;"
```

**2. Build and run**
```bash
cd juspay_project

# Build
mvn clean package

# Run
mvn spring-boot:run
```

**3. Access API**
```bash
# Swagger UI
http://localhost:8080/api/swagger-ui.html

# Or use curl (same as Docker option above)
```

---

## Using Postman

### 1. Import Collection
- Import `Juspay_Wallet_API.postman_collection.json`
- Set `base_url` variable to `http://localhost:8080/api`

### 2. Test Workflow
1. **Auth > Register User** - Create account
2. **Auth > Login User** - Get JWT token (auto-saved)
3. **Wallet Operations > Get Balance** - View balance
4. **Wallet Operations > Topup Wallet** - Add money
5. **Wallet Operations > Get Balance** - Verify topup
6. **Transaction History > Get All Transactions** - View history

---

## API Endpoints Cheat Sheet

### Authentication
```
POST /auth/register      - Register new user
POST /auth/login         - Login and get JWT
```

### Wallet
```
GET /wallet/balance      - Get balance
POST /wallet/topup       - Add money
POST /wallet/withdraw    - Remove money
POST /wallet/transfer    - Send to user
```

### Transactions
```
GET /wallet/transactions                  - All transactions (page=0, size=10)
GET /wallet/transactions/type/{type}      - Filter by type (TOPUP, TRANSFER, etc)
GET /wallet/transactions/date-range       - Filter by date (startDate, endDate)
```

---

## Example Workflow

### Scenario: Two users transferring money

**User 1 Registration & Topup**
```bash
# Step 1: Register User 1
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "alice@example.com",
    "fullName": "Alice",
    "password": "Password123"
  }'

# Step 2: Login User 1
USER1_TOKEN=$(curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "alice@example.com",
    "password": "Password123"
  }' | jq -r '.accessToken')

# Step 3: Topup User 1
curl -X POST http://localhost:8080/api/wallet/topup \
  -H "Authorization: Bearer $USER1_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 5000.00,
    "idempotencyKey": "topup-alice-001"
  }'
```

**User 2 Registration**
```bash
# Register User 2
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "bob@example.com",
    "fullName": "Bob",
    "password": "Password123"
  }'

# Login User 2
USER2_TOKEN=$(curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "bob@example.com",
    "password": "Password123"
  }' | jq -r '.accessToken')
```

**Transfer from User 1 to User 2**
```bash
curl -X POST http://localhost:8080/api/wallet/transfer \
  -H "Authorization: Bearer $USER1_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "recipientEmail": "bob@example.com",
    "amount": 1000.00,
    "description": "Payment for services",
    "idempotencyKey": "transfer-alice-to-bob-001"
  }'
```

**Check both balances**
```bash
# Alice's balance (should be 4000)
curl http://localhost:8080/api/wallet/balance \
  -H "Authorization: Bearer $USER1_TOKEN"

# Bob's balance (should be 1000)
curl http://localhost:8080/api/wallet/balance \
  -H "Authorization: Bearer $USER2_TOKEN"
```

**View transaction history**
```bash
# Alice's transactions
curl http://localhost:8080/api/wallet/transactions \
  -H "Authorization: Bearer $USER1_TOKEN"

# Bob's transactions
curl http://localhost:8080/api/wallet/transactions \
  -H "Authorization: Bearer $USER2_TOKEN"
```

---

## Troubleshooting

### Docker won't start
```bash
# Check for errors
docker-compose logs

# Try rebuilding
docker-compose down -v
docker-compose up --build
```

### Port 8080 already in use
```bash
# Find process using port 8080
lsof -i :8080

# Kill it
kill -9 <PID>

# Or use different port
docker-compose down
# Edit docker-compose.yml ports section
docker-compose up -d
```

### Database connection error
```bash
# Ensure PostgreSQL is running
docker-compose ps

# Check logs
docker-compose logs postgres

# Reset everything
docker-compose down -v
docker-compose up -d
```

### Authorization errors
- Ensure you're using the correct JWT token
- Token expires after 24 hours
- Check `Authorization: Bearer <token>` header format

---

## Performance Testing

Quick load test:
```bash
# Simple loop to generate transactions
for i in {1..10}; do
  curl -X POST http://localhost:8080/api/wallet/topup \
    -H "Authorization: Bearer $USER1_TOKEN" \
    -H "Content-Type: application/json" \
    -d "{
      \"amount\": 100.00,
      \"idempotencyKey\": \"topup-${i}\"
    }"
done
```

---

## Next Steps

1. **Review Documentation**
   - Read [README.md](README.md) for full details
   - Check [API documentation](#) via Swagger UI

2. **Explore the Code**
   - Review [PROJECT_STRUCTURE.md](PROJECT_STRUCTURE.md)
   - Check source code in `src/main/java`

3. **Run Tests**
   ```bash
   mvn test
   ```

4. **Deploy**
   - See [DEPLOYMENT.md](DEPLOYMENT.md) for AWS/Kubernetes

5. **Contribute**
   - See [CONTRIBUTING.md](CONTRIBUTING.md)

---

## Support

- 📖 Full README: [README.md](README.md)
- 🚀 Deployment Guide: [DEPLOYMENT.md](DEPLOYMENT.md)
- 📝 Contributing: [CONTRIBUTING.md](CONTRIBUTING.md)
- 🔄 Changelog: [CHANGELOG.md](CHANGELOG.md)
- 📊 Architecture: [PROJECT_STRUCTURE.md](PROJECT_STRUCTURE.md)

---

**Ready to go!** 🎉 Your Juspay Wallet API is now running.
