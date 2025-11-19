#!/bin/bash

# Sandwich Data Generator - Example Usage Script
# This script demonstrates various ways to use the data generator

echo "🥪 Sandwich Data Generator - Example Usage"
echo "=========================================="

# Check if the main service is running
echo "Checking if sandwich service is running..."
if ! curl -s http://localhost:8080/api/sandwiches > /dev/null; then
    echo "❌ Sandwich service is not running!"
    echo "Please start it first:"
    echo "  docker-compose up -d"
    echo "  ./gradlew bootRun"
    exit 1
fi

echo "✅ Sandwich service is running"
echo ""

# Build the data generator if needed
if [ ! -f "build/libs/free-sandwich-*-datagen.jar" ]; then
    echo "Building data generator..."
    ./gradlew dataGeneratorJar
fi

# Find the JAR file
DATAGEN_JAR=$(find build/libs -name "*-datagen.jar" | head -1)

if [ -z "$DATAGEN_JAR" ]; then
    echo "❌ Data generator JAR not found. Building..."
    ./gradlew dataGeneratorJar
    DATAGEN_JAR=$(find build/libs -name "*-datagen.jar" | head -1)
fi

echo "Using JAR: $DATAGEN_JAR"
echo ""

# Function to run a scenario
run_scenario() {
    local scenario=$1
    local duration=${2:-5}
    local description=$3
    
    echo "🎯 Running: $description"
    echo "Scenario: $scenario, Duration: ${duration} minutes"
    echo "----------------------------------------"
    
    java -jar "$DATAGEN_JAR" generate "$scenario" "$duration"
    
    echo ""
    echo "✅ Completed: $description"
    echo ""
    sleep 2
}

# Show available scenarios first
echo "📋 Available Scenarios:"
java -jar "$DATAGEN_JAR" scenarios
echo ""

# Ask user what they want to run
echo "What would you like to run?"
echo "1) Quick demo (normal operations, 2 minutes)"
echo "2) Performance testing (performance issues, 3 minutes)"
echo "3) Error simulation (business logic errors, 3 minutes)"
echo "4) Rush hour simulation (5 minutes)"
echo "5) Full mixed scenario (10 minutes)"
echo "6) Custom scenario"
echo "7) Show configuration"
echo "8) Exit"

read -p "Enter your choice (1-8): " choice

case $choice in
    1)
        run_scenario "normal-operations" 2 "Quick Demo - Normal Operations"
        ;;
    2)
        run_scenario "performance-issues" 3 "Performance Testing with Delays and Timeouts"
        ;;
    3)
        run_scenario "business-logic-errors" 3 "Error Simulation - Business Logic Violations"
        ;;
    4)
        run_scenario "rush-hour" 5 "Rush Hour - High Volume Simulation"
        ;;
    5)
        run_scenario "mixed-scenario" 10 "Full Mixed Scenario - Comprehensive Testing"
        ;;
    6)
        echo "Available scenarios: normal-operations, performance-issues, business-logic-errors, rush-hour, mixed-scenario"
        read -p "Enter scenario name: " custom_scenario
        read -p "Enter duration in minutes: " custom_duration
        run_scenario "$custom_scenario" "$custom_duration" "Custom Scenario: $custom_scenario"
        ;;
    7)
        echo "📊 Current Configuration:"
        java -jar "$DATAGEN_JAR" config
        ;;
    8)
        echo "👋 Goodbye!"
        exit 0
        ;;
    *)
        echo "❌ Invalid choice. Please run the script again."
        exit 1
        ;;
esac

echo "🎉 Example completed!"
echo ""
echo "💡 Tips for analysis:"
echo "- Check the PostgreSQL event store for generated events"
echo "- Use the MongoDB read models to query sandwich data"
echo "- Monitor application logs for performance insights"
echo "- Try different scenarios to see various patterns"
echo ""
echo "📊 Useful PostgreSQL queries:"
echo "SELECT event_type, COUNT(*) FROM domain_event_entry GROUP BY event_type;"
echo "SELECT * FROM domain_event_entry WHERE timestamp > NOW() - INTERVAL '10 minutes';"
echo ""
echo "🔍 MongoDB queries:"
echo "db.sandwich_views.find().count()"
echo "db.sandwich_views.aggregate([{\$group: {_id: '\$status', count: {\$sum: 1}}}])"
