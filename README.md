# Free Sandwich - Axon Framework Application

A Spring Boot application using Axon Framework for managing sandwich creation and customization. This application demonstrates CQRS and Event Sourcing patterns with PostgreSQL as the event store and MongoDB as the read model store.

## Architecture

- **Command Side**: Axon Framework aggregates with PostgreSQL event store
- **Query Side**: MongoDB-based read models for fast queries
- **Event Sourcing**: All state changes are captured as events
- **CQRS**: Separate command and query models

## Domain Model

### Aggregate: Sandwich
The `SandwichAggregate` manages the lifecycle of a sandwich and handles commands to build it.

### Commands
- `CreateSandwich` - Create a new sandwich for an order
- `AddBread` - Add bread type to sandwich
- `AddTurkey`, `AddHam`, `AddRoastBeef` - Add meat ingredients
- `AddCheese` - Add cheese with type and quantity
- `AddLettuce`, `AddTomato`, `AddOnion`, `AddPickles` - Add vegetables
- `AddMustard`, `AddMayonnaise`, `AddKetchup`, `AddHotSauce` - Add condiments
- `CompleteSandwich` - Mark sandwich as complete
- `CancelSandwich` - Cancel sandwich with reason
- `RemoveIngredient` - Remove specific ingredient

### Events
Corresponding events are emitted for each command, capturing the state changes.

## API Endpoints

### Command Endpoints (POST)
- `POST /api/sandwiches` - Create sandwich
- `POST /api/sandwiches/{id}/bread` - Add bread
- `POST /api/sandwiches/{id}/turkey` - Add turkey
- `POST /api/sandwiches/{id}/ham` - Add ham
- `POST /api/sandwiches/{id}/roast-beef` - Add roast beef
- `POST /api/sandwiches/{id}/cheese` - Add cheese
- `POST /api/sandwiches/{id}/lettuce` - Add lettuce
- `POST /api/sandwiches/{id}/tomato` - Add tomato
- `POST /api/sandwiches/{id}/onion` - Add onion
- `POST /api/sandwiches/{id}/pickles` - Add pickles
- `POST /api/sandwiches/{id}/mustard` - Add mustard
- `POST /api/sandwiches/{id}/mayonnaise` - Add mayonnaise
- `POST /api/sandwiches/{id}/ketchup` - Add ketchup
- `POST /api/sandwiches/{id}/hot-sauce` - Add hot sauce
- `POST /api/sandwiches/{id}/complete` - Complete sandwich
- `POST /api/sandwiches/{id}/cancel` - Cancel sandwich
- `DELETE /api/sandwiches/{id}/ingredients` - Remove ingredient

### Query Endpoints (GET)
- `GET /api/sandwiches/{id}` - Get sandwich details
- `GET /api/sandwiches` - Get all sandwiches
- `GET /api/sandwiches/order/{orderId}` - Get sandwiches by order
- `GET /api/sandwiches/status/{status}` - Get sandwiches by status
- `GET /api/sandwiches/active` - Get active sandwiches
- `GET /api/sandwiches/{id}/summary` - Get sandwich summary
- `GET /api/sandwiches/{id}/ingredients` - Get sandwich ingredients

## Running the Application

### Prerequisites
- Java 21
- Docker and Docker Compose

### Start Infrastructure
```bash
docker-compose up -d
```

This starts:
- PostgreSQL (event store) on port 5432
- MongoDB (read models) on port 27017

### Run Application
```bash
./gradlew bootRun
```

### Run Tests
```bash
./gradlew test
```

## Example Usage

### 1. Create a Sandwich
```bash
curl -X POST http://localhost:8080/api/sandwiches \
  -H "Content-Type: application/json" \
  -d '{"orderId": "order-123", "sandwichType": "Turkey Club"}'
```

### 2. Add Ingredients
```bash
# Add bread
curl -X POST http://localhost:8080/api/sandwiches/{sandwichId}/bread \
  -H "Content-Type: application/json" \
  -d '{"breadType": "sourdough"}'

# Add turkey
curl -X POST http://localhost:8080/api/sandwiches/{sandwichId}/turkey \
  -H "Content-Type: application/json" \
  -d '{"slices": 4}'

# Add mustard
curl -X POST http://localhost:8080/api/sandwiches/{sandwichId}/mustard \
  -H "Content-Type: application/json" \
  -d '{"mustardType": "dijon", "amount": "light"}'
```

### 3. Complete Sandwich
```bash
curl -X POST http://localhost:8080/api/sandwiches/{sandwichId}/complete \
  -H "Content-Type: application/json" \
  -d '{"specialInstructions": "Extra crispy"}'
```

### 4. Query Sandwich
```bash
curl http://localhost:8080/api/sandwiches/{sandwichId}
```

## Configuration

The application uses PostgreSQL with a custom dialect to enforce BYTEA columns for Axon's binary data storage, ensuring optimal performance for event sourcing.

MongoDB is configured for read model storage with tracking event processors for eventual consistency.
