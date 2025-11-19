# Example Usage

This document shows how to use the Free Sandwich API to create and customize sandwiches.

## Prerequisites

1. Start the infrastructure:
```bash
docker-compose up -d
```

2. Start the application:
```bash
./gradlew bootRun
```

## Creating and Building a Sandwich

### 1. Create a Sandwich
```bash
curl -X POST http://localhost:8080/api/sandwiches \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": "order-12345",
    "sandwichType": "Turkey Club"
  }'
```

Response:
```json
{
  "sandwichId": "550e8400-e29b-41d4-a716-446655440000",
  "message": "Sandwich created successfully"
}
```

### 2. Add Bread
```bash
curl -X POST http://localhost:8080/api/sandwiches/550e8400-e29b-41d4-a716-446655440000/bread \
  -H "Content-Type: application/json" \
  -d '{
    "breadType": "sourdough"
  }'
```

### 3. Add Turkey
```bash
curl -X POST http://localhost:8080/api/sandwiches/550e8400-e29b-41d4-a716-446655440000/turkey \
  -H "Content-Type: application/json" \
  -d '{
    "slices": 4
  }'
```

### 4. Add Cheese
```bash
curl -X POST http://localhost:8080/api/sandwiches/550e8400-e29b-41d4-a716-446655440000/cheese \
  -H "Content-Type: application/json" \
  -d '{
    "cheeseType": "swiss",
    "slices": 2
  }'
```

### 5. Add Vegetables
```bash
# Add lettuce
curl -X POST http://localhost:8080/api/sandwiches/550e8400-e29b-41d4-a716-446655440000/lettuce \
  -H "Content-Type: application/json" \
  -d '{
    "amount": "extra"
  }'

# Add tomato
curl -X POST http://localhost:8080/api/sandwiches/550e8400-e29b-41d4-a716-446655440000/tomato \
  -H "Content-Type: application/json" \
  -d '{
    "slices": 3
  }'
```

### 6. Add Condiments
```bash
# Add mustard
curl -X POST http://localhost:8080/api/sandwiches/550e8400-e29b-41d4-a716-446655440000/mustard \
  -H "Content-Type: application/json" \
  -d '{
    "mustardType": "dijon",
    "amount": "light"
  }'

# Add mayonnaise
curl -X POST http://localhost:8080/api/sandwiches/550e8400-e29b-41d4-a716-446655440000/mayonnaise \
  -H "Content-Type: application/json" \
  -d '{
    "amount": "regular"
  }'
```

### 7. Complete the Sandwich
```bash
curl -X POST http://localhost:8080/api/sandwiches/550e8400-e29b-41d4-a716-446655440000/complete \
  -H "Content-Type: application/json" \
  -d '{
    "specialInstructions": "Cut diagonally and serve with pickles"
  }'
```

## Querying Sandwiches

### Get Sandwich Details
```bash
curl http://localhost:8080/api/sandwiches/550e8400-e29b-41d4-a716-446655440000
```

### Get Sandwich Summary
```bash
curl http://localhost:8080/api/sandwiches/550e8400-e29b-41d4-a716-446655440000/summary
```

### Get Sandwich Ingredients
```bash
curl http://localhost:8080/api/sandwiches/550e8400-e29b-41d4-a716-446655440000/ingredients
```

### Get All Sandwiches for an Order
```bash
curl http://localhost:8080/api/sandwiches/order/order-12345
```

### Get Active Sandwiches
```bash
curl http://localhost:8080/api/sandwiches/active
```

## Building Different Types of Sandwiches

### Classic BLT
```bash
# Create sandwich
curl -X POST http://localhost:8080/api/sandwiches \
  -H "Content-Type: application/json" \
  -d '{"orderId": "order-67890", "sandwichType": "BLT"}'

# Add ingredients (use returned sandwichId)
curl -X POST http://localhost:8080/api/sandwiches/{sandwichId}/bread \
  -H "Content-Type: application/json" \
  -d '{"breadType": "white"}'

curl -X POST http://localhost:8080/api/sandwiches/{sandwichId}/ham \
  -H "Content-Type: application/json" \
  -d '{"slices": 3}'

curl -X POST http://localhost:8080/api/sandwiches/{sandwichId}/lettuce \
  -H "Content-Type: application/json" \
  -d '{"amount": "regular"}'

curl -X POST http://localhost:8080/api/sandwiches/{sandwichId}/tomato \
  -H "Content-Type: application/json" \
  -d '{"slices": 4}'

curl -X POST http://localhost:8080/api/sandwiches/{sandwichId}/mayonnaise \
  -H "Content-Type: application/json" \
  -d '{"amount": "light"}'

curl -X POST http://localhost:8080/api/sandwiches/{sandwichId}/complete \
  -H "Content-Type: application/json" \
  -d '{"specialInstructions": "Crispy bacon please"}'
```

## Error Handling

### Trying to Modify Completed Sandwich
```bash
# This will return an error
curl -X POST http://localhost:8080/api/sandwiches/550e8400-e29b-41d4-a716-446655440000/turkey \
  -H "Content-Type: application/json" \
  -d '{"slices": 2}'
```

Response:
```
Command failed: Cannot modify a completed sandwich
```
