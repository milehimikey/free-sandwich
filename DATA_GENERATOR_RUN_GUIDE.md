# Data Generator Execution Guide

## 📋 Complete Step-by-Step Instructions

This document provides the exact steps used to run the Event Store Showcase data generator with a MONTHLY time window configuration.

---

## ✅ Prerequisites

1. **Docker Compose services running** (PostgreSQL, MongoDB)
2. **Main application running** on port 9090
3. **Configuration file** set to desired time window

---

## 🔧 Step 1: Configure Time Window

**File**: `src/main/resources/application-datagen.yml`

**Configuration**:
```yaml
datagen:
  time-window: MONTHLY  # Options: DAILY, WEEKLY, MONTHLY
  concurrency: 5
  customer-profiles:
    repeat-customer-rate: 0.40  # 40% repeat customers
```

**Time Window Options**:
- `DAILY`: 1 day, ~75 orders - Shows hourly patterns and lunch rush
- `WEEKLY`: 7 days, ~500 orders - Shows day-of-week patterns
- `MONTHLY`: 30 days, ~2000 orders - Shows weekly trends and monthly patterns

---

## 🚀 Step 2: Start the Main Application

The data generator needs the main application running to accept API calls.

```bash
# Terminal 1: Start the main application
./gradlew bootRun
```

**Expected Output**:
```
Started FreeSandwichApplicationKt in X.XXX seconds
Tomcat started on port 9090 (http)
```

**Verification**:
```bash
# Check if port 9090 is listening
lsof -i:9090
```

---

## 📊 Step 3: Run the Data Generator

In a **separate terminal**, run the data generator:

```bash
# Terminal 2: Run the data generator
./gradlew runDataGenerator --args="generate event-store-showcase 1"
```

### Command Breakdown:

- `./gradlew runDataGenerator` - Gradle task that runs the DataGeneratorApplication
- `--args="..."` - Arguments passed to the application
- `generate` - Command to generate data
- `event-store-showcase` - Scenario name (aliases: `showcase`, `demo`)
- `1` - Duration in minutes (optional, defaults to 10)

### Alternative Commands:

```bash
# Using alias "showcase"
./gradlew runDataGenerator --args="generate showcase 1"

# Using alias "demo"
./gradlew runDataGenerator --args="generate demo 1"

# Longer duration (5 minutes)
./gradlew runDataGenerator --args="generate event-store-showcase 5"

# List all available scenarios
./gradlew runDataGenerator --args="scenarios"
```

---

## 📈 Step 4: Monitor Execution

### Expected Output:

```
🥪 Free Sandwich Data Generator
==============================
🎯 Starting Event Store Showcase
Time Window: MONTHLY
This demonstrates event sourcing capabilities:
  • Customer journeys and loyalty evolution
  • Order corrections and cancellations
  • Business insights and patterns
============================================================

Generated 2007 timestamps from 2025-10-21T... to 2025-11-18T...
Waiting for 2007 orders to complete...

Progress: 50/2007 orders processed
Progress: 100/2007 orders processed
...
Progress: 2000/2007 orders processed

Event Store Showcase completed!
Customer Statistics:
  Total Customers: 1179
  New: 669, Occasional: 239, Regular: 168
  Frequent: 74, VIP: 29
  Avg Orders/Customer: 1.70
  Avg Spend/Customer: $14.73

📊 Scenario Execution Results
Scenario: event-store-showcase
Duration: 1 minutes
Target Orders: 2000
Actual Orders: 2007
Success Rate: 100%

📈 Metrics:
  totalCustomers: 1179
  newCustomers: 669
  occasionalCustomers: 239
  regularCustomers: 168
  frequentCustomers: 74
  vipCustomers: 29
  avgOrdersPerCustomer: 1.70
  avgSpendPerCustomer: $14.73
  repeatCustomerRate: 43.3%
```

---

## 🔍 Step 5: Verify Data Generation

### Check PostgreSQL Event Store:

```bash
# Connect to PostgreSQL
docker exec -it free-sandwich-postgres-1 psql -U sandwich -d sandwich

# Query event counts
SELECT COUNT(*) FROM domain_event_entry;

# Query events by type
SELECT payload_type, COUNT(*) 
FROM domain_event_entry 
GROUP BY payload_type 
ORDER BY COUNT(*) DESC;

# Query recent events
SELECT aggregate_identifier, payload_type, time_stamp 
FROM domain_event_entry 
ORDER BY time_stamp DESC 
LIMIT 10;
```

### Check MongoDB Read Models:

```bash
# Connect to MongoDB
docker exec -it free-sandwich-mongodb-1 mongosh -u sandwich -p sandwich --authenticationDatabase admin

# Switch to database
use sandwich

# Count sandwiches
db.sandwichView.countDocuments()

# View sample sandwiches
db.sandwichView.find().limit(5).pretty()

# Aggregate by status
db.sandwichView.aggregate([
  { $group: { _id: "$status", count: { $sum: 1 } } }
])
```

---

## 📊 Actual Execution Results (MONTHLY Window)

### Configuration Used:
- **Time Window**: MONTHLY (30 days)
- **Duration**: 1 minute
- **Concurrency**: 5 threads
- **Repeat Customer Rate**: 40%

### Results:
- **Total Orders Generated**: 2,007
- **Time Range**: 2025-10-21 to 2025-11-18 (28 days)
- **Total Customers**: 1,179
  - New: 669 (56.7%)
  - Occasional: 239 (20.3%)
  - Regular: 168 (14.2%)
  - Frequent: 74 (6.3%)
  - VIP: 29 (2.5%)
- **Avg Orders/Customer**: 1.70
- **Repeat Customer Rate**: 43.3%

### Customer Loyalty Distribution:
```
NEW (1 order):        669 customers (56.7%)
OCCASIONAL (2-4):     239 customers (20.3%)
REGULAR (5-9):        168 customers (14.2%)
FREQUENT (10-19):      74 customers (6.3%)
VIP (20+):             29 customers (2.5%)
```

---

## 🎯 What Was Demonstrated

### 1. **Time-Based Event Distribution**
- Events spread across 30-day window
- Realistic hourly patterns (business hours 6 AM - 10 PM)
- Lunch rush (11 AM - 2 PM) with 2-3x volume
- Dinner rush (6 PM - 8 PM)
- Weekend vs weekday patterns (70% volume on weekends)

### 2. **Customer Journey Evolution**
- 1,179 unique customers created
- 43.3% repeat customer rate (target: 40%)
- Loyalty progression: NEW → OCCASIONAL → REGULAR → FREQUENT → VIP
- Weighted selection based on recency and loyalty

### 3. **Order Patterns**
- Average 1.70 orders per customer
- Realistic sandwich recipes (Turkey Club, BLT, etc.)
- Proper ingredient combinations
- Time-distributed order placement

### 4. **Event Sourcing Capabilities**
- Complete audit trail of all events
- Temporal queries possible
- State reconstruction from events
- Customer behavior analysis

---

## 🛠️ Troubleshooting

### Issue: "Port 9090 already in use"

**Solution**:
```bash
# Kill process on port 9090
lsof -ti:9090 | xargs kill -9

# Wait a moment
sleep 2

# Restart main application
./gradlew bootRun
```

### Issue: "Connection refused" errors

**Cause**: Main application not running

**Solution**: Ensure main application is running in Terminal 1 before running data generator in Terminal 2

### Issue: All orders cancelled

**Cause**: API client couldn't connect to main application

**Solution**: 
1. Verify main app is running: `lsof -i:9090`
2. Check main app logs for errors
3. Ensure Docker services are running: `docker-compose ps`

---

## 📝 Available Scenarios

```bash
# List all scenarios
./gradlew runDataGenerator --args="scenarios"
```

**Available Scenarios**:
1. `normal-operations` (alias: `normal`) - Typical ordering patterns
2. `performance-issues` - Slow operations and timeouts
3. `business-logic-errors` - Validation failures
4. `time-window` - Time-distributed events (DAILY/WEEKLY/MONTHLY)
5. `event-store-showcase` (aliases: `showcase`, `demo`) - **RECOMMENDED**
   - Combines all features
   - Customer journeys
   - Order corrections
   - Business insights

---

## 🎓 Learning Opportunities

### Query Examples:

**Find repeat customers**:
```sql
SELECT customer_id, COUNT(*) as order_count
FROM orders
GROUP BY customer_id
HAVING COUNT(*) > 1
ORDER BY order_count DESC;
```

**Analyze peak hours**:
```sql
SELECT EXTRACT(HOUR FROM created_at) as hour,
       COUNT(*) as order_count
FROM orders
GROUP BY hour
ORDER BY hour;
```

**Track loyalty evolution**:
```sql
SELECT loyalty_level, COUNT(*) as customer_count
FROM customers
GROUP BY loyalty_level
ORDER BY 
  CASE loyalty_level
    WHEN 'VIP' THEN 1
    WHEN 'FREQUENT' THEN 2
    WHEN 'REGULAR' THEN 3
    WHEN 'OCCASIONAL' THEN 4
    WHEN 'NEW' THEN 5
  END;
```

---

## ✅ Summary

**Complete execution steps**:

1. ✅ Configure time window in `application-datagen.yml`
2. ✅ Start main application: `./gradlew bootRun`
3. ✅ Run data generator: `./gradlew runDataGenerator --args="generate event-store-showcase 1"`
4. ✅ Monitor progress and results
5. ✅ Verify data in PostgreSQL and MongoDB

**Result**: Successfully generated 2,007 orders across 30-day window with realistic customer journeys, loyalty evolution, and temporal patterns!

