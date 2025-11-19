package com.sample.sandwich.datagen.analytics

import com.sample.sandwich.datagen.model.*
import com.sample.sandwich.datagen.issues.InjectedIssue
import com.sample.sandwich.datagen.issues.IssueType
import com.sample.sandwich.datagen.issues.IssueSeverity
import org.springframework.stereotype.Component
import java.time.Duration
import java.time.Instant
import kotlin.math.roundToInt

/**
 * Analyzes generated data to provide insights and metrics for troubleshooting practice
 */
@Component
class DataAnalyzer {

    /**
     * Generate comprehensive analysis report
     */
    fun generateAnalysisReport(
        orders: List<GeneratedOrder>,
        injectedIssues: List<InjectedIssue> = emptyList(),
        scenarioExecution: ScenarioExecution
    ): AnalysisReport {
        return AnalysisReport(
            scenarioName = scenarioExecution.scenarioName,
            executionSummary = generateExecutionSummary(orders, scenarioExecution),
            orderAnalysis = analyzeOrders(orders),
            sandwichAnalysis = analyzeSandwiches(orders),
            performanceAnalysis = analyzePerformance(orders),
            customerAnalysis = analyzeCustomerBehavior(orders),
            issueAnalysis = analyzeIssues(orders, injectedIssues),
            recommendations = generateRecommendations(orders, injectedIssues)
        )
    }

    private fun generateExecutionSummary(orders: List<GeneratedOrder>, execution: ScenarioExecution): ExecutionSummary {
        val totalSandwiches = orders.sumOf { it.sandwiches.size }
        val completedOrders = orders.count { it.status == OrderStatus.COMPLETED }
        val completedSandwiches = orders.flatMap { it.sandwiches }.count { it.status == SandwichStatus.COMPLETED }

        return ExecutionSummary(
            duration = execution.duration,
            targetOrderCount = execution.targetOrderCount,
            actualOrderCount = orders.size,
            totalSandwiches = totalSandwiches,
            completedOrders = completedOrders,
            completedSandwiches = completedSandwiches,
            orderCompletionRate = if (orders.isNotEmpty()) completedOrders.toDouble() / orders.size else 0.0,
            sandwichCompletionRate = if (totalSandwiches > 0) completedSandwiches.toDouble() / totalSandwiches else 0.0,
            averageOrdersPerMinute = orders.size.toDouble() / execution.duration,
            averageSandwichesPerMinute = totalSandwiches.toDouble() / execution.duration
        )
    }

    private fun analyzeOrders(orders: List<GeneratedOrder>): OrderAnalysis {
        val orderSizes = orders.map { it.sandwiches.size }
        val orderDurations = orders.mapNotNull { order ->
            order.completedAt?.let { completed ->
                Duration.between(order.createdAt, completed).toMillis()
            }
        }

        return OrderAnalysis(
            totalOrders = orders.size,
            averageOrderSize = orderSizes.average(),
            medianOrderSize = orderSizes.sorted().let { sorted ->
                if (sorted.isEmpty()) 0.0 else {
                    val middle = sorted.size / 2
                    if (sorted.size % 2 == 0) {
                        (sorted[middle - 1] + sorted[middle]) / 2.0
                    } else {
                        sorted[middle].toDouble()
                    }
                }
            },
            maxOrderSize = orderSizes.maxOrNull() ?: 0,
            averageOrderDuration = orderDurations.average(),
            orderStatusDistribution = orders.groupBy { it.status }.mapValues { it.value.size },
            customerTypeDistribution = orders.groupBy { it.customerProfile.profileType }.mapValues { it.value.size }
        )
    }

    private fun analyzeSandwiches(orders: List<GeneratedOrder>): SandwichAnalysis {
        val sandwiches = orders.flatMap { it.sandwiches }
        val ingredientCounts = sandwiches.map { it.ingredients.size }
        val sandwichTypes = sandwiches.groupBy { it.sandwichType }.mapValues { it.value.size }
        val buildTimes = sandwiches.mapNotNull { sandwich ->
            sandwich.completedAt?.let { completed ->
                Duration.between(sandwich.createdAt, completed).toMillis()
            }
        }

        return SandwichAnalysis(
            totalSandwiches = sandwiches.size,
            averageIngredientsPerSandwich = ingredientCounts.average(),
            sandwichTypeDistribution = sandwichTypes,
            averageBuildTime = buildTimes.average(),
            sandwichStatusDistribution = sandwiches.groupBy { it.status }.mapValues { it.value.size },
            mostPopularIngredients = findMostPopularIngredients(sandwiches),
            ingredientCombinationAnalysis = analyzeIngredientCombinations(sandwiches)
        )
    }

    private fun analyzePerformance(orders: List<GeneratedOrder>): PerformanceAnalysis {
        val allOperations = orders.flatMap { order ->
            order.sandwiches.flatMap { it.operationLog }
        }

        val operationTimes = allOperations.groupBy { it.operation }
            .mapValues { (_, operations) ->
                OperationMetrics(
                    count = operations.size,
                    averageDuration = operations.map { it.duration }.average(),
                    maxDuration = operations.maxOfOrNull { it.duration } ?: 0,
                    minDuration = operations.minOfOrNull { it.duration } ?: 0,
                    successRate = operations.count { it.success }.toDouble() / operations.size
                )
            }

        val slowOperations = allOperations.filter { it.duration > 5000 } // > 5 seconds
        val failedOperations = allOperations.filter { !it.success }

        return PerformanceAnalysis(
            totalOperations = allOperations.size,
            averageOperationTime = allOperations.map { it.duration }.average(),
            slowOperationCount = slowOperations.size,
            failedOperationCount = failedOperations.size,
            operationMetrics = operationTimes,
            performanceBottlenecks = identifyPerformanceBottlenecks(operationTimes)
        )
    }

    private fun analyzeCustomerBehavior(orders: List<GeneratedOrder>): CustomerBehaviorAnalysis {
        val profiles = orders.map { it.customerProfile }
        
        return CustomerBehaviorAnalysis(
            customerTypeDistribution = profiles.groupBy { it.profileType }.mapValues { it.value.size },
            dietaryRestrictionDistribution = profiles.flatMap { it.dietaryRestrictions }
                .groupBy { it }.mapValues { it.value.size },
            averageCustomizationTendency = profiles.map { it.customizationTendency }.average(),
            speedPreferenceDistribution = profiles.groupBy { it.speedPreference }.mapValues { it.value.size },
            loyaltyLevelDistribution = profiles.groupBy { it.loyaltyLevel }.mapValues { it.value.size }
        )
    }

    private fun analyzeIssues(orders: List<GeneratedOrder>, injectedIssues: List<InjectedIssue>): IssueAnalysis {
        val operationErrors = orders.flatMap { order ->
            order.sandwiches.flatMap { it.operationLog }
        }.filter { !it.success }

        return IssueAnalysis(
            totalIssues = injectedIssues.size + operationErrors.size,
            injectedIssueCount = injectedIssues.size,
            naturalErrorCount = operationErrors.size,
            issueTypeDistribution = injectedIssues.groupBy { it.type }.mapValues { it.value.size },
            issueSeverityDistribution = injectedIssues.groupBy { it.severity }.mapValues { it.value.size },
            averageIssueResolutionTime = injectedIssues.map { it.duration }.average(),
            recoverableIssueRate = injectedIssues.count { it.recoverable }.toDouble() / injectedIssues.size.coerceAtLeast(1),
            mostCommonErrors = operationErrors.groupBy { it.errorMessage ?: "Unknown" }
                .mapValues { it.value.size }
                .toList()
                .sortedByDescending { it.second }
                .take(5)
        )
    }

    private fun generateRecommendations(orders: List<GeneratedOrder>, injectedIssues: List<InjectedIssue>): List<String> {
        val recommendations = mutableListOf<String>()
        
        // Performance recommendations
        val avgOrderTime = orders.mapNotNull { order ->
            order.completedAt?.let { Duration.between(order.createdAt, it).toMillis() }
        }.average()
        
        if (avgOrderTime > 120000) { // > 2 minutes
            recommendations.add("Order completion time is high (${(avgOrderTime/1000).roundToInt()}s avg). Consider optimizing sandwich building process.")
        }

        // Error rate recommendations
        val errorRate = orders.flatMap { it.sandwiches.flatMap { s -> s.operationLog } }
            .count { !it.success }.toDouble() / orders.flatMap { it.sandwiches.flatMap { s -> s.operationLog } }.size
        
        if (errorRate > 0.1) {
            recommendations.add("High error rate detected (${(errorRate * 100).roundToInt()}%). Review error handling and validation logic.")
        }

        // Issue-specific recommendations
        val criticalIssues = injectedIssues.count { it.severity == IssueSeverity.CRITICAL }
        if (criticalIssues > 0) {
            recommendations.add("$criticalIssues critical issues detected. Implement circuit breakers and fallback mechanisms.")
        }

        val networkIssues = injectedIssues.count { it.type in listOf(IssueType.NETWORK_TIMEOUT, IssueType.CONNECTION_REFUSED) }
        if (networkIssues > 0) {
            recommendations.add("Network connectivity issues detected. Consider implementing retry policies and connection pooling.")
        }

        return recommendations
    }

    private fun findMostPopularIngredients(sandwiches: List<GeneratedSandwich>): List<Pair<String, Int>> {
        return sandwiches.flatMap { it.ingredients }
            .groupBy { it.name }
            .mapValues { it.value.size }
            .toList()
            .sortedByDescending { it.second }
            .take(10)
    }

    private fun analyzeIngredientCombinations(sandwiches: List<GeneratedSandwich>): Map<String, Int> {
        return sandwiches.map { sandwich ->
            sandwich.ingredients.map { it.name }.sorted().joinToString(", ")
        }.groupBy { it }
            .mapValues { it.value.size }
            .filter { it.value > 1 } // Only show combinations that appear more than once
    }

    private fun identifyPerformanceBottlenecks(operationMetrics: Map<String, OperationMetrics>): List<String> {
        return operationMetrics.filter { (_, metrics) ->
            metrics.averageDuration > 3000 || metrics.successRate < 0.9
        }.map { (operation, metrics) ->
            "$operation: avg ${metrics.averageDuration.roundToInt()}ms, ${(metrics.successRate * 100).roundToInt()}% success"
        }
    }
}

// Data classes for analysis results
data class AnalysisReport(
    val scenarioName: String,
    val executionSummary: ExecutionSummary,
    val orderAnalysis: OrderAnalysis,
    val sandwichAnalysis: SandwichAnalysis,
    val performanceAnalysis: PerformanceAnalysis,
    val customerAnalysis: CustomerBehaviorAnalysis,
    val issueAnalysis: IssueAnalysis,
    val recommendations: List<String>
)

data class ExecutionSummary(
    val duration: Long,
    val targetOrderCount: Int,
    val actualOrderCount: Int,
    val totalSandwiches: Int,
    val completedOrders: Int,
    val completedSandwiches: Int,
    val orderCompletionRate: Double,
    val sandwichCompletionRate: Double,
    val averageOrdersPerMinute: Double,
    val averageSandwichesPerMinute: Double
)

data class OrderAnalysis(
    val totalOrders: Int,
    val averageOrderSize: Double,
    val medianOrderSize: Double,
    val maxOrderSize: Int,
    val averageOrderDuration: Double,
    val orderStatusDistribution: Map<OrderStatus, Int>,
    val customerTypeDistribution: Map<CustomerType, Int>
)

data class SandwichAnalysis(
    val totalSandwiches: Int,
    val averageIngredientsPerSandwich: Double,
    val sandwichTypeDistribution: Map<String, Int>,
    val averageBuildTime: Double,
    val sandwichStatusDistribution: Map<SandwichStatus, Int>,
    val mostPopularIngredients: List<Pair<String, Int>>,
    val ingredientCombinationAnalysis: Map<String, Int>
)

data class PerformanceAnalysis(
    val totalOperations: Int,
    val averageOperationTime: Double,
    val slowOperationCount: Int,
    val failedOperationCount: Int,
    val operationMetrics: Map<String, OperationMetrics>,
    val performanceBottlenecks: List<String>
)

data class OperationMetrics(
    val count: Int,
    val averageDuration: Double,
    val maxDuration: Long,
    val minDuration: Long,
    val successRate: Double
)

data class CustomerBehaviorAnalysis(
    val customerTypeDistribution: Map<CustomerType, Int>,
    val dietaryRestrictionDistribution: Map<DietaryRestriction, Int>,
    val averageCustomizationTendency: Double,
    val speedPreferenceDistribution: Map<SpeedPreference, Int>,
    val loyaltyLevelDistribution: Map<LoyaltyLevel, Int>
)

data class IssueAnalysis(
    val totalIssues: Int,
    val injectedIssueCount: Int,
    val naturalErrorCount: Int,
    val issueTypeDistribution: Map<IssueType, Int>,
    val issueSeverityDistribution: Map<IssueSeverity, Int>,
    val averageIssueResolutionTime: Double,
    val recoverableIssueRate: Double,
    val mostCommonErrors: List<Pair<String, Int>>
)
