# ✅ Slice 3 Complete: Event Store Showcase Scenarios

## 🎯 Overview

Slice 3 adds comprehensive event sourcing demonstration capabilities to the data generator, showcasing the full power of event stores for learning and development.

## 📦 What Was Implemented

### 1. Customer Journey Manager (`journey/CustomerJourneyManager.kt`)

**Purpose**: Tracks customer behavior over time, demonstrating event sourcing's ability to reconstruct state from events.

**Key Features**:
- **Repeat Customer Tracking**: 40% of orders come from existing customers (configurable)
- **Loyalty Evolution**: Customers progress through loyalty levels based on order history
  - NEW → OCCASIONAL → REGULAR → FREQUENT → VIP
- **Weighted Selection**: Repeat customers selected based on loyalty level and recency
- **Order History**: Complete history of all customer orders
- **Favorite Items**: Tracks most-ordered items per customer
- **Statistics**: Comprehensive customer analytics

**Loyalty Evolution Logic**:
```kotlin
NEW (1 order) → OCCASIONAL (2+ orders)
OCCASIONAL (5+ orders, 0.2+ frequency) → REGULAR
REGULAR (10+ orders, 0.3+ frequency) → FREQUENT
FREQUENT (20+ orders, 0.5+ frequency) → VIP
```

**Recency Weighting**:
- Same day: 0.5x (less likely to order again immediately)
- 1-3 days: 2.0x (very likely to return)
- 3-7 days: 1.5x (likely to return)
- 7-14 days: 1.0x (normal likelihood)
- 14-30 days: 0.7x (less likely)
- 30+ days: 0.3x (much less likely)

### 2. Order Correction Patterns (`correction/OrderCorrectionPatterns.kt`)

**Purpose**: Demonstrates compensating events and state transitions in event sourcing.

**Cancellation Reasons** (with probabilities):
- Changed Mind (25%)
- Took Too Long (20%)
- Wrong Order (15%)
- Duplicate Order (10%)
- Price Concern (10%)
- Dietary Issue (8%)
- Payment Issue (7%)
- Store Closing (5%)

**Cancellation Probability Factors**:
- Base rate: 5%
- +15% if order taking >10 minutes
- +10% during rush hour
- +5% for large orders (>3 sandwiches)
- Reduced for loyal customers:
  - VIP: 0.3x (70% reduction)
  - FREQUENT: 0.5x (50% reduction)
  - REGULAR: 0.7x (30% reduction)
  - NEW: 1.2x (20% increase)

**Modification Types**:
- Add Ingredient (health-conscious customers add vegetables)
- Remove Ingredient (any non-bread ingredient)
- Change Quantity (increase/decrease ingredient amounts)
- Change Bread (switch bread type)
- Add Special Instructions (cut in half, extra napkins, etc.)

**Modification Probability by Customer Type**:
- CUSTOMIZER: 20%
- HEALTH_CONSCIOUS: 12%
- QUICK_LUNCH: 3%
- Others: 8%

### 3. Event Store Showcase Generator (`scenario/EventStoreShowcaseGenerator.kt`)

**Purpose**: Comprehensive scenario that ties everything together to demonstrate event store capabilities.

**What It Demonstrates**:
1. **Customer Journeys**: Repeat customers with evolving loyalty
2. **Temporal Patterns**: Events distributed across time windows
3. **State Transitions**: Orders move through lifecycle states
4. **Compensating Events**: Modifications and cancellations
5. **Business Insights**: Rich analytics from event data

**Generated Metrics**:
- Total customers (unique)
- Customer distribution by loyalty level
- Average orders per customer
- Average spend per customer
- Repeat customer rate
- Successful vs cancelled orders
- Order completion times

**Integration**:
- Uses TimeWindowManager for realistic timestamps
- Uses CustomerJourneyManager for repeat customers
- Uses OrderCorrectionPatterns for cancellations/modifications
- Uses recipe system from Slice 1 for realistic sandwiches

## 🎨 Event Sourcing Concepts Demonstrated

### 1. Event Replay
- Complete order history stored as events
- Can reconstruct customer state at any point in time
- Customer loyalty calculated from event history

### 2. Temporal Queries
- "Show all orders from last week"
- "What were peak hours yesterday?"
- "How has customer X's behavior changed over time?"

### 3. State Reconstruction
- Customer loyalty level derived from order count and frequency
- Favorite items calculated from order history
- Total spend aggregated from all orders

### 4. Compensating Events
- Order modifications (add/remove ingredients)
- Order cancellations with reasons
- Refund calculations based on cancellation reason

### 5. Business Insights
- Customer segmentation by loyalty
- Repeat customer identification
- Order patterns and trends
- Cancellation analysis

## 📊 Usage

### Run the Showcase Scenario

```bash
# Using CLI
./gradlew bootRun --args="generate event-store-showcase 1"

# Or use aliases
./gradlew bootRun --args="generate showcase 1"
./gradlew bootRun --args="generate demo 1"
```

### Configure Time Window

In `application-datagen.yml`:
```yaml
datagen:
  time-window: WEEKLY  # DAILY, WEEKLY, or MONTHLY
  customer-profiles:
    repeat-customer-rate: 0.40  # 40% repeat customers
```

### View Available Scenarios

```bash
./gradlew bootRun --args="scenarios"
```

## 📈 Sample Output

```
🎯 Starting Event Store Showcase
Time Window: WEEKLY
This demonstrates event sourcing capabilities:
  • Customer journeys and loyalty evolution
  • Order corrections and cancellations
  • Business insights and patterns
============================================================

Generated 513 timestamps from 2025-11-13T... to 2025-11-20T...
Progress: 50/513 orders processed
Progress: 100/513 orders processed
...
Progress: 500/513 orders processed

Event Store Showcase completed!
Customer Statistics:
  Total Customers: 312
  New: 187, Occasional: 78, Regular: 32
  Frequent: 12, VIP: 3
  Avg Orders/Customer: 1.64
  Avg Spend/Customer: $14.73
```

## 🔍 Event Store Learning Opportunities

### Query Examples

**Find repeat customers**:
```sql
SELECT customer_id, COUNT(*) as order_count
FROM orders
GROUP BY customer_id
HAVING COUNT(*) > 1
ORDER BY order_count DESC;
```

**Analyze cancellation reasons**:
```sql
SELECT cancellation_reason, COUNT(*) as count
FROM orders
WHERE status = 'CANCELLED'
GROUP BY cancellation_reason
ORDER BY count DESC;
```

**Track loyalty evolution**:
```sql
SELECT customer_id, 
       MIN(created_at) as first_order,
       MAX(created_at) as last_order,
       COUNT(*) as total_orders,
       loyalty_level
FROM orders
GROUP BY customer_id, loyalty_level
ORDER BY total_orders DESC;
```

**Peak hours analysis**:
```sql
SELECT EXTRACT(HOUR FROM created_at) as hour,
       COUNT(*) as order_count
FROM orders
GROUP BY hour
ORDER BY hour;
```

## 🎓 Key Takeaways

1. **Event Sourcing Power**: Complete audit trail of all customer interactions
2. **Temporal Queries**: Analyze behavior over time, not just current state
3. **State Reconstruction**: Derive current state from event history
4. **Business Insights**: Rich analytics from event data
5. **Compensating Events**: Handle corrections and cancellations properly

## 🚀 Next Steps

The data generator now provides:
- ✅ Realistic sandwich recipes (Slice 1)
- ✅ Time-based event distribution (Slice 2)
- ✅ Event store showcase scenarios (Slice 3)

**Ready for production use!**

Use this data to:
- Learn event sourcing concepts
- Practice event store queries
- Demonstrate CQRS patterns
- Analyze business metrics
- Test event replay capabilities

