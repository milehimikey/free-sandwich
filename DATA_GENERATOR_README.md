# Sandwich Service Data Generator

A comprehensive data generator for the Free Sandwich service that simulates real-world scenarios for testing, analysis, and troubleshooting practice. This tool generates realistic sandwich ordering patterns and injects controlled issues to help with data analysis and system monitoring.

## 🎯 Purpose

This data generator is designed to:
- **Simulate realistic customer behavior** with varied ordering patterns
- **Generate performance issues** for troubleshooting practice
- **Create business logic errors** for validation testing
- **Provide analytics** for understanding system behavior
- **Support data analysis training** with PostgreSQL event store

## 🏗️ Architecture

### Core Components

1. **Scenario Generators** - Different simulation types
2. **Customer Profiles** - Realistic behavior patterns
3. **Time-based Simulation** - Rush hours and slow periods
4. **Issue Injection** - Controlled problem introduction
5. **Analytics Engine** - Data analysis and reporting
6. **CLI Interface** - Easy command-line operation

### Data Flow

```
Customer Profiles → Scenario Generator → API Calls → Event Store → Analytics
                                    ↓
                              Issue Injection
```

## 🚀 Quick Start

### Prerequisites

1. **Start the main sandwich service:**
   ```bash
   docker-compose up -d
   ./gradlew bootRun
   ```

2. **Build the data generator:**
   ```bash
   ./gradlew build
   ```

### Basic Usage

```bash
# Show available scenarios
java -jar build/libs/data-generator.jar scenarios

# Generate normal operations data for 10 minutes
java -jar build/libs/data-generator.jar generate normal-operations 10

# Generate performance issues scenario
java -jar build/libs/data-generator.jar generate performance-issues 5

# Show current configuration
java -jar build/libs/data-generator.jar config
```

## 📊 Available Scenarios

### 1. Normal Operations (`normal-operations`)
Simulates typical sandwich ordering with realistic customer behavior:
- **Customer Types**: Health-conscious, meat lovers, vegetarians, quick lunch, customizers
- **Ordering Patterns**: Varied sandwich types and ingredient combinations
- **Timing**: Natural delays between operations
- **Success Rate**: ~95% completion rate

**Use Case**: Baseline performance measurement, normal load testing

### 2. Performance Issues (`performance-issues`)
Introduces system performance problems:
- **Slow Operations**: 30% chance of 5-30 second delays
- **Timeouts**: 5% chance of operation timeouts
- **Abandonment**: 15% customer abandonment due to slow service
- **System Stress**: Irregular order bursts

**Use Case**: Performance monitoring, alerting system testing, capacity planning

### 3. Business Logic Errors (`business-logic-errors`)
Triggers validation failures and business rule violations:
- **Missing Ingredients**: 8% chance of missing required bread
- **Duplicate Ingredients**: 10% chance of duplicate additions
- **Invalid State Changes**: Attempts to modify completed sandwiches
- **Constraint Violations**: Excessive ingredient additions

**Use Case**: Error handling testing, validation logic verification

### 4. Rush Hour (`rush-hour`)
High-volume ordering with realistic timing patterns:
- **Peak Traffic**: 3x normal order rate
- **Burst Patterns**: Irregular order clustering
- **Customer Behavior**: Faster ordering, less customization
- **System Load**: Stress testing conditions

**Use Case**: Load testing, scalability analysis, peak hour preparation

### 5. Mixed Scenario (`mixed-scenario`)
Combines multiple scenario types for comprehensive testing:
- **Phase 1**: Normal operations (1/3 duration)
- **Phase 2**: Performance issues (1/3 duration)  
- **Phase 3**: Business logic errors (1/3 duration)

**Use Case**: End-to-end testing, comprehensive system validation

## 🎭 Customer Profiles

The generator creates realistic customer profiles with different behaviors:

### Profile Types
- **Health Conscious** (25%): Prefers vegetables, avoids heavy condiments
- **Meat Lover** (35%): Multiple meats, less vegetables
- **Vegetarian** (15%): No meat, extra vegetables and cheese
- **Quick Lunch** (15%): Minimal customization, fast service
- **Customizer** (10%): Extensive modifications, slow decisions

### Behavioral Attributes
- **Dietary Restrictions**: Vegetarian, vegan, gluten-free, dairy-free
- **Speed Preference**: Very fast to very slow ordering
- **Customization Tendency**: 0-100% likelihood of modifications
- **Loyalty Level**: New, occasional, regular, frequent, VIP

## ⏰ Time-based Simulation

Realistic timing patterns throughout the day:

### Rush Hour Patterns
- **Morning Rush**: 6-8 AM (1.5x multiplier)
- **Lunch Rush**: 11 AM-2 PM (3x multiplier)
- **Dinner Rush**: 5-7 PM (2x multiplier)
- **Slow Periods**: Late night/early morning (0.3x multiplier)

### Day of Week Variations
- **Monday**: Slower start (0.8x)
- **Friday**: Busy end of week (1.3x)
- **Weekends**: Reduced volume (0.7x)

## 🔧 Configuration

### Environment Variables
```bash
DATAGEN_API_BASE_URL=http://localhost:8080/api
DATAGEN_CONCURRENCY=5
DATAGEN_ORDERS_PER_MINUTE=10
DATAGEN_DURATION=PT10M
```

### Configuration File
See `src/main/resources/application-datagen.yml` for detailed configuration options.

## 📈 Analytics and Reporting

### Built-in Metrics
- **Order Statistics**: Completion rates, average order size, duration
- **Performance Metrics**: Operation times, bottlenecks, error rates
- **Customer Analysis**: Behavior patterns, preferences, loyalty
- **Issue Analysis**: Error types, severity distribution, resolution times

### Output Formats
- **Console**: Human-readable summary
- **JSON**: Machine-readable data
- **CSV**: Spreadsheet-compatible format

### Example Analysis
```bash
# Generate data with JSON output
java -jar data-generator.jar generate normal-operations 15 json > results.json

# Analyze the results (future feature)
java -jar data-generator.jar analyze results.json
```

## 🔍 Troubleshooting Scenarios

### Common Issues to Practice

1. **High Response Times**
   - Run performance-issues scenario
   - Monitor operation durations
   - Identify bottlenecks in sandwich building process

2. **Business Logic Violations**
   - Run business-logic-errors scenario
   - Check validation error patterns
   - Verify error handling mechanisms

3. **Peak Load Problems**
   - Run rush-hour scenario
   - Monitor system resource usage
   - Test auto-scaling capabilities

4. **Data Consistency Issues**
   - Enable issue injection
   - Look for concurrent modification errors
   - Practice data reconciliation

## 📊 PostgreSQL Event Store Analysis

### Useful Queries for Generated Data

```sql
-- Order completion rates by hour
SELECT 
    EXTRACT(hour FROM timestamp) as hour,
    COUNT(*) as total_events,
    COUNT(*) FILTER (WHERE event_type = 'SandwichCompleted') as completed
FROM domain_event_entry 
WHERE timestamp > NOW() - INTERVAL '1 day'
GROUP BY hour
ORDER BY hour;

-- Most common ingredient combinations
SELECT 
    payload->>'sandwichId' as sandwich_id,
    COUNT(*) as ingredient_count
FROM domain_event_entry 
WHERE event_type LIKE '%Added'
GROUP BY sandwich_id
ORDER BY ingredient_count DESC
LIMIT 10;

-- Error patterns analysis
SELECT 
    event_type,
    COUNT(*) as error_count,
    AVG(EXTRACT(epoch FROM (timestamp - LAG(timestamp) OVER (ORDER BY timestamp)))) as avg_time_between
FROM domain_event_entry 
WHERE payload->>'errorMessage' IS NOT NULL
GROUP BY event_type
ORDER BY error_count DESC;
```

## 🎯 Best Practices

### For Testing
1. **Start Small**: Begin with short durations (5-10 minutes)
2. **Monitor Resources**: Watch CPU, memory, and database connections
3. **Baseline First**: Run normal-operations before other scenarios
4. **Clean Between Runs**: Clear data between different scenario tests

### For Analysis
1. **Use Consistent Timeframes**: Compare similar duration runs
2. **Document Scenarios**: Keep notes on what each run tested
3. **Correlate Metrics**: Look at relationships between different measurements
4. **Practice Queries**: Use the generated data to practice SQL analysis

## 🔮 Future Enhancements

- **Real-time Dashboard**: Live monitoring of generation progress
- **Custom Scenarios**: User-defined scenario configurations
- **Data Export**: Direct export to analysis tools
- **Machine Learning**: Predictive customer behavior modeling
- **Integration Testing**: Automated test case generation

## 🤝 Contributing

This data generator is designed to be extensible. Key areas for contribution:
- New scenario types
- Additional customer profiles
- Enhanced analytics
- Integration with monitoring tools

---

**Happy Testing!** 🥪📊
