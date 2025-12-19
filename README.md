# Payment Service - GraphQL Implementation

A demo transaction processing service built with Spring Boot and GraphQL, demonstrating how to model and implement a payment gateway using modern API design patterns.

## 📖 Background

This project was created one day after a technical interview (Dec 17, 2025) with a startup company. During the interview, I was asked to model a transaction processing service and I designed it using REST APIs. When asked if I could implement the same system using GraphQL, I explained that GraphQL requires careful schema definition upfront, which isn't ideal for time-constrained interview settings. However, it sparked my interest in creating a complete implementation to demonstrate how the payment service in question could be done with GraphQL.

**Key Insight**: While REST is quicker to prototype in interviews, GraphQL offers superior type safety, self-documentation, and precise data fetching—making it excellent for production systems once the schema is well-defined.

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    Client Applications                      │
│           (Web, Mobile, Internal Services)                  │
└────────────────────┬────────────────────────────────────────┘
                     │ GraphQL Queries/Mutations
                     ▼
┌─────────────────────────────────────────────────────────────┐
│              GraphQL API Layer (Spring Boot)                │
│  ┌──────────────────┐         ┌──────────────────┐          │
│  │  QueryResolver   │         │ MutationResolver │          │
│  │                  │         │                  │          │
│  │ -getMerchant     │         │ - processPayment │          │
│  │ -getTransaction  │         │                  │          │
│  │ -listTransactions│         │                  │          │
│  └────────┬─────────┘         └────────┬─────────┘          │
│           │                            │                    │
│           └──────────┬─────────────────┘                    │
│                      ▼                                      │
│           ┌──────────────────────┐                          │
│           │   PaymentService     │                          │
│           │                      │                          │
│           │ - Business Logic     │                          │
│           │ - Validation         │                          │
│           │ - Simulated Gateway  │                          │
│           └──────────┬───────────┘                          │
└──────────────────────┼──────────────────────────────────────┘
                       │ JPA/Hibernate
                       ▼
            ┌──────────────────────┐
            │   PostgreSQL DB      │
            │                      │
            │ - merchants table    │
            │ - transactions table │
            └──────────────────────┘
```

## 🚀 Features

- **GraphQL API** with type-safe schema definition
- **Payment Processing** with simulated gateway 
- **Merchant Management** with API key authentication
- **Transaction Tracking** with full audit trail
- **Multi-Currency Support** (USD, EUR, GBP)
- **Status Management** (PENDING, SUCCESS, FAILED, REFUNDED)
- **Built-in GraphiQL UI** for interactive API exploration
- **PostgreSQL Database** with custom enums and triggers
- **Docker Support** for containerized deployment

## 🛠️ Tech Stack

- **Java 17**
- **Spring Boot 3.3.0**
  - Spring Web
  - Spring Data JPA
  - Spring GraphQL
- **GraphQL Java**
- **PostgreSQL 18**
- **Lombok** for reducing boilerplate
- **Maven** for dependency management

## 📋 Prerequisites

- Java 17 or higher
- PostgreSQL 18 or higher
- Maven 3.6+
- Docker (optional, for containerized deployment)

## 🔧 Database Setup

### 1. Create Database

```bash
# Create database as root user 'mac'
createdb-18 payments_db

# Connect to database
psql -d payments_db -U mac

# Grant privileges to application user
GRANT ALL PRIVILEGES ON DATABASE payments_db TO myuser;
ALTER DATABASE payments_db OWNER TO myuser;
```

### 2. Create Schema and Tables

```sql
-- Connect as application user
psql -d payments_db -U myuser

-- Create schema
CREATE SCHEMA payments AUTHORIZATION myuser;

-- Set search path
SET search_path TO payments, public;
ALTER DATABASE payments_db SET search_path TO payments;

-- Create custom enum types
CREATE TYPE transaction_status AS ENUM ('PENDING', 'SUCCESS', 'FAILED', 'REFUNDED');
CREATE TYPE currency_type AS ENUM ('USD', 'EUR', 'GBP');

-- Create merchants table
CREATE TABLE merchants (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    api_key VARCHAR(255) UNIQUE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Create transactions table
CREATE TABLE transactions (
    id SERIAL PRIMARY KEY,
    merchant_id INTEGER NOT NULL REFERENCES merchants(id) ON DELETE CASCADE,
    amount DECIMAL(10, 2) NOT NULL,
    currency currency_type NOT NULL DEFAULT 'USD',
    card_last4 VARCHAR(4),
    status transaction_status NOT NULL DEFAULT 'PENDING',
    response_message TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for performance
CREATE INDEX idx_transactions_merchant_id ON transactions(merchant_id);
CREATE INDEX idx_transactions_status ON transactions(status);

-- Create trigger for auto-updating updated_at
CREATE OR REPLACE FUNCTION update_updated_at()
RETURNS TRIGGER AS $$
BEGIN
   NEW.updated_at = CURRENT_TIMESTAMP;
   RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trigger_update_transactions
BEFORE UPDATE ON transactions
FOR EACH ROW
EXECUTE FUNCTION update_updated_at();

-- Insert test merchant
INSERT INTO merchants (name, email, api_key) 
VALUES ('Test Merchant', 'test@merchant.com', 'api-key-12345');
```

See [SETUP.txt](SETUP.txt) for complete database setup instructions.

## 🏃 Running the Application

### Using Maven

```bash
# Clone the repository
git clone https://github.com/nyang64/payment-service
cd payment-service

# Build the project
mvn clean package

# Run the application
mvn spring-boot:run
```

### Using Docker

```bash
# Build Docker image
docker build -t payment-service:latest .

# Run container
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/payments_db \
  -e SPRING_DATASOURCE_USERNAME=myuser \
  -e SPRING_DATASOURCE_PASSWORD=mypassword \
  payment-service:latest
```

The application will start on **http://localhost:8080**

## 📊 GraphQL Schema

### Types

```graphql
type Merchant {
    id: ID!
    name: String!
    email: String!
    apiKey: String!
    createdAt: String!
}

type Transaction {
    id: ID!
    merchantId: Int!
    amount: Float!
    currency: Currency!
    cardLast4: String
    status: TransactionStatus!
    responseMessage: String
    createdAt: String!
    updatedAt: String!
}

type ProcessPaymentResponse {
    transactionId: ID!
    status: TransactionStatus!
    message: String
}
```

### Enums

```graphql
enum TransactionStatus {
    PENDING
    SUCCESS
    FAILED
    REFUNDED
}

enum Currency {
    USD
    EUR
    GBP
}
```

### Input Types

```graphql
input PaymentInput {
    merchantApiKey: String!
    amount: Float!
    currency: Currency = USD
    cardNumber: String!
    cardExpiry: String!
    cvv: String!
}
```

## 🔍 API Examples

### Access GraphiQL UI

Open your browser and navigate to:
```
http://localhost:8080/graphiql.html
```

The GraphiQL interface provides an interactive playground for testing queries and mutations with auto-completion, schema documentation, query history, and real-time validation.

### Query Examples

#### Get Merchant by ID

```graphql
query GetMerchant {
  getMerchant(id: "1") {
    id
    name
    email
    apiKey
    createdAt
  }
}
```

#### Get Transaction by ID

```graphql
query GetTransaction {
  getTransaction(id: "2") {
    id
    merchantId
    amount
    currency
    cardLast4
    status
    responseMessage
    createdAt
    updatedAt
  }
}
```

#### List Merchant Transactions

```graphql
query ListMerchantTransactions {
  listTransactionsForMerchant(merchantApiKey: "api-key-12345") {
    id
    merchantId
    amount
    currency
    cardLast4
    status
    responseMessage
    createdAt
    updatedAt
  }
}
```

### Mutation Examples

#### Process Payment

```graphql
mutation ProcessPayment {
  processPayment(input: {
    merchantApiKey: "api-key-12345"
    amount: 99.99
    currency: USD
    cardNumber: "4532015112830366"
    cardExpiry: "12/25"
    cvv: "123"
  }) {
    transactionId
    status
    message
  }
}
```

**Success Response:**
```json
{
  "data": {
    "processPayment": {
      "transactionId": "3",
      "status": "SUCCESS",
      "message": "Payment successful"
    }
  }
}
```

**Failure Response (simulated):**
```json
{
  "data": {
    "processPayment": {
      "transactionId": "4",
      "status": "FAILED",
      "message": "Payment failed: Insufficient funds"
    }
  }
}
```

## 📸 Screenshots

Example queries and mutations can be found in the `src/main/resources/static/img` directory with screenshots showing:
- Query merchant information
- Process payment transactions
- List transaction history
- View transaction details
- data in database tables merchants and transactions

## 🔐 Security Notes

**⚠️ IMPORTANT: This is a demo application. Do NOT use in production without addressing these security concerns:**

1. **API Keys**: Currently exposed in queries for demo purposes. In production:
   - Use secure authentication (OAuth2, JWT)
   - Never expose API keys in GraphQL responses
   - Implement proper key rotation

2. **Card Data**: Full card numbers are accepted for simulation. In production:
   - **NEVER** store full card numbers
   - Use PCI-DSS compliant payment processors (Stripe, Braintree)
   - Implement tokenization
   - Only store last 4 digits for reference

3. **Database**: 
   - Change default credentials
   - Use environment variables for sensitive config
   - Enable SSL for database connections

4. **Payment Gateway**:
   - The current implementation simulates payment processing
   - Integrate with real payment gateways (Stripe, PayPal, Square)
   - Implement proper error handling and retry logic


## 📁 Project Structure

```
payment-service/
├── src/
│   ├── main/
│   │   ├── java/org/example/
│   │   │   ├── PaymentServiceApplication.java
│   │   │   ├── GraphiQlController.java
│   │   │   ├── entity/
│   │   │   │   ├── Currency.java
│   │   │   │   ├── Merchant.java
│   │   │   │   ├── Transaction.java
│   │   │   │   └── TransactionStatus.java
│   │   │   ├── graphql/
│   │   │   │   ├── QueryResolver.java
│   │   │   │   └── MutationResolver.java
│   │   │   ├── input/
│   │   │   │   └── PaymentInput.java
│   │   │   ├── repository/
│   │   │   │   ├── MerchantRepository.java
│   │   │   │   └── TransactionRepository.java
│   │   │   └── service/
│   │   │       ├── PaymentService.java
│   │   │       └── ProcessPaymentResponse.java
│   │   └── resources/
│   │       ├── application.yaml
│   │       ├── graphql/
│   │       │   └── schema.graphqls
│   │       └── static/
│   │           ├── graphiql.html
│   │           └── img/
│   │               └── [screenshots]
│   └── test/
│       └── java/
├── Dockerfile
├── pom.xml
├── SETUP.txt
└── README.md
```

## 🎯 Key Implementation Details

### GraphiQL Integration

This project uses a modern, zero-build GraphiQL implementation:

```
Browser → esm.sh CDN → Import Map → GraphiQL Component → Fetcher → Spring Boot/graphql → Database
```

**Benefits:**
- ✅ No build step (no webpack, npm install, or bundling)
- ✅ Single HTML file with everything included
- ✅ CDN-powered for fast, cached downloads
- ✅ Modern ES modules (ESM) support
- ✅ Perfect for embedded GraphQL playgrounds

See [graphiql.html](src/main/resources/static/graphiql.html) for implementation details.

### Payment Processing Flow

1. **Authentication**: Validate merchant API key
2. **Validation**: Check card number format (16 digits), CVV (3 digits)
3. **Processing**: Simulate payment gateway call (80% success rate)
4. **Recording**: Save transaction with status and message
5. **Response**: Return transaction ID, status, and message

The simulated gateway demonstrates:
- Success path 
- Failure path 
- Proper error handling and status transitions

## 🔄 GraphQL vs REST: Interview Insights

### Why GraphQL Wasn't Ideal for the Interview

During the interview, I chose REST over GraphQL because:

1. **Time Constraints**: REST endpoints can be quickly sketched out
2. **Schema-Free Start**: Can iterate on data structures without upfront schema
3. **Familiar Patterns**: Most interviewers are familiar with REST conventions
4. **Quick Validation**: Easy to demonstrate with curl or Postman

### Why GraphQL Shines in Production

However, for a production system, GraphQL offers significant advantages:

1. **Type Safety**: Compile-time validation prevents runtime errors
2. **Self-Documentation**: Schema serves as living API documentation
3. **Precise Data Fetching**: Clients request exactly what they need (no over/under-fetching)
4. **Single Endpoint**: Simplified API surface area
5. **Versioning**: Schema evolution without breaking existing clients
6. **Developer Experience**: Interactive GraphiQL interface for exploration

### The Best of Both Worlds

**For interviews:**
- Start with REST to demonstrate quick thinking
- Explain how you'd evolve to GraphQL for production
- Discuss trade-offs and decision criteria

**For production:**
- Invest time in thoughtful schema design
- Leverage GraphQL's type system and tooling

## 🙏 Acknowledgments

- Inspired by a real-world technical interview experience

## 📞 Contact

For questions or discussions about this implementation:
- Reach out to nyang63@gmail.com for technical discussions about GraphQL vs REST
