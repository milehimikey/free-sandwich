package com.sample.sandwich.datagen.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.stereotype.Component
import java.time.Duration

/**
 * Configuration properties for the data generator
 */
@Component
@ConfigurationProperties(prefix = "datagen")
data class DataGeneratorConfig(
    var apiBaseUrl: String = "http://localhost:9090/api",
    var concurrency: Int = 5,
    var duration: Duration = Duration.ofMinutes(10),
    var ordersPerMinute: Int = 10,
    var timeWindow: String = "WEEKLY", // DAILY, WEEKLY, or MONTHLY
    var scenarios: ScenarioConfig = ScenarioConfig(),
    var timePatterns: TimePatternConfig = TimePatternConfig(),
    var customerProfiles: CustomerProfileConfig = CustomerProfileConfig()
)

data class ScenarioConfig(
    var normalOperations: NormalOperationsConfig = NormalOperationsConfig(),
    var performanceIssues: PerformanceIssuesConfig = PerformanceIssuesConfig(),
    var businessLogicErrors: BusinessLogicErrorsConfig = BusinessLogicErrorsConfig(),
    var operationalProblems: OperationalProblemsConfig = OperationalProblemsConfig()
)

data class NormalOperationsConfig(
    var sandwichTypes: List<String> = listOf("Turkey Club", "BLT", "Ham & Cheese", "Veggie", "Custom"),
    var averageIngredientsPerSandwich: Int = 6,
    var completionRate: Double = 0.95,
    var averageOrderSize: Int = 2
)

data class PerformanceIssuesConfig(
    var slowOperationProbability: Double = 0.3,
    var minDelaySeconds: Int = 5,
    var maxDelaySeconds: Int = 30,
    var abandonmentRate: Double = 0.15,
    var timeoutProbability: Double = 0.05
)

data class BusinessLogicErrorsConfig(
    var duplicateIngredientProbability: Double = 0.1,
    var modifyCompletedSandwichProbability: Double = 0.05,
    var missingBreadProbability: Double = 0.08,
    var excessiveIngredientsProbability: Double = 0.12
)

data class OperationalProblemsConfig(
    var ingredientRemovalProbability: Double = 0.2,
    var cancellationRate: Double = 0.1,
    var equipmentDowntimeProbability: Double = 0.02,
    var staffEfficiencyVariation: Double = 0.3
)

/**
 * Time-based configuration for realistic simulation patterns
 */
data class TimePatternConfig(
    var rushHourStart: Int = 11, // 11 AM
    var rushHourEnd: Int = 14,   // 2 PM
    var rushHourMultiplier: Double = 3.0,
    var slowPeriodMultiplier: Double = 0.3,
    var weekendMultiplier: Double = 0.7
)

/**
 * Customer profile configurations
 */
data class CustomerProfileConfig(
    var healthConsciousRate: Double = 0.25,
    var meatLoverRate: Double = 0.35,
    var vegetarianRate: Double = 0.15,
    var glutenFreeRate: Double = 0.10,
    var customizationRate: Double = 0.60,
    var repeatCustomerRate: Double = 0.40
)
