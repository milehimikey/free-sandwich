package com.sample.sandwich.datagen.issues

import com.sample.sandwich.datagen.client.SandwichApiClient
import com.sample.sandwich.datagen.model.*
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.time.Instant
import java.util.concurrent.ThreadLocalRandom

/**
 * Injects controlled issues into the sandwich ordering process for troubleshooting practice
 */
@Component
class IssueInjector {
    private val logger = LoggerFactory.getLogger(IssueInjector::class.java)
    private val random = ThreadLocalRandom.current()

    /**
     * Inject various types of issues based on configuration
     */
    fun injectIssues(
        sandwich: GeneratedSandwich,
        apiClient: SandwichApiClient,
        issueConfig: IssueInjectionConfig
    ): List<InjectedIssue> {
        val injectedIssues = mutableListOf<InjectedIssue>()

        // Network/Connectivity Issues
        if (random.nextDouble() < issueConfig.networkIssueRate) {
            injectedIssues.add(injectNetworkIssue(sandwich, apiClient))
        }

        // Data Consistency Issues
        if (random.nextDouble() < issueConfig.dataConsistencyIssueRate) {
            injectedIssues.add(injectDataConsistencyIssue(sandwich, apiClient))
        }

        // Performance Degradation
        if (random.nextDouble() < issueConfig.performanceDegradationRate) {
            injectedIssues.add(injectPerformanceDegradation(sandwich))
        }

        // Business Logic Violations
        if (random.nextDouble() < issueConfig.businessLogicViolationRate) {
            injectedIssues.add(injectBusinessLogicViolation(sandwich, apiClient))
        }

        // Resource Exhaustion
        if (random.nextDouble() < issueConfig.resourceExhaustionRate) {
            injectedIssues.add(injectResourceExhaustion(sandwich))
        }

        return injectedIssues
    }

    private fun injectNetworkIssue(sandwich: GeneratedSandwich, apiClient: SandwichApiClient): InjectedIssue {
        val issueType = listOf("TIMEOUT", "CONNECTION_REFUSED", "INTERMITTENT_FAILURE").random()
        val startTime = System.currentTimeMillis()

        return when (issueType) {
            "TIMEOUT" -> {
                logger.debug("Injecting timeout issue for sandwich ${sandwich.sandwichId}")
                Thread.sleep(random.nextLong(10000, 30000)) // Simulate long timeout
                InjectedIssue(
                    type = IssueType.NETWORK_TIMEOUT,
                    description = "API request timed out after 30 seconds",
                    severity = IssueSeverity.HIGH,
                    duration = System.currentTimeMillis() - startTime,
                    affectedOperation = "API_CALL",
                    recoverable = true
                )
            }
            "CONNECTION_REFUSED" -> {
                logger.debug("Injecting connection refused issue for sandwich ${sandwich.sandwichId}")
                InjectedIssue(
                    type = IssueType.CONNECTION_REFUSED,
                    description = "Connection to sandwich service refused",
                    severity = IssueSeverity.CRITICAL,
                    duration = System.currentTimeMillis() - startTime,
                    affectedOperation = "SERVICE_CONNECTION",
                    recoverable = false
                )
            }
            else -> {
                logger.debug("Injecting intermittent failure for sandwich ${sandwich.sandwichId}")
                // Simulate intermittent failures - sometimes works, sometimes doesn't
                repeat(random.nextInt(3, 7)) {
                    Thread.sleep(random.nextLong(1000, 3000))
                    // Simulate retry attempts
                }
                InjectedIssue(
                    type = IssueType.INTERMITTENT_FAILURE,
                    description = "Service intermittently unavailable, required ${random.nextInt(3, 7)} retries",
                    severity = IssueSeverity.MEDIUM,
                    duration = System.currentTimeMillis() - startTime,
                    affectedOperation = "API_RETRY",
                    recoverable = true
                )
            }
        }
    }

    private fun injectDataConsistencyIssue(sandwich: GeneratedSandwich, apiClient: SandwichApiClient): InjectedIssue {
        val issueType = listOf("STALE_DATA", "CONCURRENT_MODIFICATION", "DATA_CORRUPTION").random()
        
        return when (issueType) {
            "STALE_DATA" -> {
                logger.debug("Injecting stale data issue for sandwich ${sandwich.sandwichId}")
                // Simulate reading old data
                sandwich.operationLog.add(
                    SandwichOperation(
                        operation = "READ_STALE_DATA",
                        success = false,
                        duration = 500,
                        errorMessage = "Data read was from 5 minutes ago, ingredient already added"
                    )
                )
                InjectedIssue(
                    type = IssueType.STALE_DATA,
                    description = "Read stale data causing duplicate ingredient attempt",
                    severity = IssueSeverity.MEDIUM,
                    duration = 500,
                    affectedOperation = "DATA_READ",
                    recoverable = true
                )
            }
            "CONCURRENT_MODIFICATION" -> {
                logger.debug("Injecting concurrent modification issue for sandwich ${sandwich.sandwichId}")
                InjectedIssue(
                    type = IssueType.CONCURRENT_MODIFICATION,
                    description = "Sandwich modified by another process during update",
                    severity = IssueSeverity.HIGH,
                    duration = 200,
                    affectedOperation = "DATA_UPDATE",
                    recoverable = true
                )
            }
            else -> {
                logger.debug("Injecting data corruption issue for sandwich ${sandwich.sandwichId}")
                InjectedIssue(
                    type = IssueType.DATA_CORRUPTION,
                    description = "Sandwich data corrupted, ingredient list inconsistent",
                    severity = IssueSeverity.CRITICAL,
                    duration = 100,
                    affectedOperation = "DATA_INTEGRITY",
                    recoverable = false
                )
            }
        }
    }

    private fun injectPerformanceDegradation(sandwich: GeneratedSandwich): InjectedIssue {
        val degradationType = listOf("SLOW_QUERY", "MEMORY_PRESSURE", "CPU_SPIKE").random()
        val startTime = System.currentTimeMillis()

        return when (degradationType) {
            "SLOW_QUERY" -> {
                logger.debug("Injecting slow query issue for sandwich ${sandwich.sandwichId}")
                Thread.sleep(random.nextLong(5000, 15000)) // Simulate slow database query
                InjectedIssue(
                    type = IssueType.SLOW_QUERY,
                    description = "Database query took ${System.currentTimeMillis() - startTime}ms to complete",
                    severity = IssueSeverity.MEDIUM,
                    duration = System.currentTimeMillis() - startTime,
                    affectedOperation = "DATABASE_QUERY",
                    recoverable = true
                )
            }
            "MEMORY_PRESSURE" -> {
                logger.debug("Injecting memory pressure issue for sandwich ${sandwich.sandwichId}")
                // Simulate memory pressure causing GC pauses
                Thread.sleep(random.nextLong(2000, 8000))
                InjectedIssue(
                    type = IssueType.MEMORY_PRESSURE,
                    description = "High memory usage causing GC pauses",
                    severity = IssueSeverity.HIGH,
                    duration = System.currentTimeMillis() - startTime,
                    affectedOperation = "MEMORY_MANAGEMENT",
                    recoverable = true
                )
            }
            else -> {
                logger.debug("Injecting CPU spike issue for sandwich ${sandwich.sandwichId}")
                // Simulate CPU intensive operation
                val iterations = random.nextInt(1000000, 5000000)
                var dummy = 0
                repeat(iterations) { dummy += it }
                InjectedIssue(
                    type = IssueType.CPU_SPIKE,
                    description = "CPU spike during processing, performed $iterations operations",
                    severity = IssueSeverity.MEDIUM,
                    duration = System.currentTimeMillis() - startTime,
                    affectedOperation = "CPU_PROCESSING",
                    recoverable = true
                )
            }
        }
    }

    private fun injectBusinessLogicViolation(sandwich: GeneratedSandwich, apiClient: SandwichApiClient): InjectedIssue {
        val violationType = listOf("INVALID_STATE", "CONSTRAINT_VIOLATION", "WORKFLOW_ERROR").random()
        
        return when (violationType) {
            "INVALID_STATE" -> {
                logger.debug("Injecting invalid state issue for sandwich ${sandwich.sandwichId}")
                // Try to complete sandwich without required ingredients
                sandwich.operationLog.add(
                    SandwichOperation(
                        operation = "COMPLETE_INVALID_SANDWICH",
                        success = false,
                        duration = 300,
                        errorMessage = "Cannot complete sandwich without bread"
                    )
                )
                InjectedIssue(
                    type = IssueType.INVALID_STATE,
                    description = "Attempted to complete sandwich in invalid state",
                    severity = IssueSeverity.HIGH,
                    duration = 300,
                    affectedOperation = "STATE_VALIDATION",
                    recoverable = true
                )
            }
            "CONSTRAINT_VIOLATION" -> {
                logger.debug("Injecting constraint violation for sandwich ${sandwich.sandwichId}")
                InjectedIssue(
                    type = IssueType.CONSTRAINT_VIOLATION,
                    description = "Business rule violated: maximum 10 ingredients per sandwich",
                    severity = IssueSeverity.MEDIUM,
                    duration = 100,
                    affectedOperation = "CONSTRAINT_CHECK",
                    recoverable = true
                )
            }
            else -> {
                logger.debug("Injecting workflow error for sandwich ${sandwich.sandwichId}")
                InjectedIssue(
                    type = IssueType.WORKFLOW_ERROR,
                    description = "Workflow step executed out of order",
                    severity = IssueSeverity.HIGH,
                    duration = 200,
                    affectedOperation = "WORKFLOW_EXECUTION",
                    recoverable = true
                )
            }
        }
    }

    private fun injectResourceExhaustion(sandwich: GeneratedSandwich): InjectedIssue {
        val resourceType = listOf("CONNECTION_POOL", "THREAD_POOL", "DISK_SPACE").random()
        
        return when (resourceType) {
            "CONNECTION_POOL" -> {
                logger.debug("Injecting connection pool exhaustion for sandwich ${sandwich.sandwichId}")
                Thread.sleep(random.nextLong(3000, 10000)) // Wait for connection
                InjectedIssue(
                    type = IssueType.CONNECTION_POOL_EXHAUSTED,
                    description = "All database connections in use, waited ${random.nextLong(3000, 10000)}ms",
                    severity = IssueSeverity.HIGH,
                    duration = random.nextLong(3000, 10000),
                    affectedOperation = "CONNECTION_ACQUISITION",
                    recoverable = true
                )
            }
            "THREAD_POOL" -> {
                logger.debug("Injecting thread pool exhaustion for sandwich ${sandwich.sandwichId}")
                InjectedIssue(
                    type = IssueType.THREAD_POOL_EXHAUSTED,
                    description = "No available threads for processing request",
                    severity = IssueSeverity.CRITICAL,
                    duration = random.nextLong(5000, 20000),
                    affectedOperation = "THREAD_ALLOCATION",
                    recoverable = true
                )
            }
            else -> {
                logger.debug("Injecting disk space issue for sandwich ${sandwich.sandwichId}")
                InjectedIssue(
                    type = IssueType.DISK_SPACE_LOW,
                    description = "Insufficient disk space for logging operation",
                    severity = IssueSeverity.MEDIUM,
                    duration = 100,
                    affectedOperation = "DISK_WRITE",
                    recoverable = false
                )
            }
        }
    }
}

data class IssueInjectionConfig(
    val networkIssueRate: Double = 0.05,
    val dataConsistencyIssueRate: Double = 0.03,
    val performanceDegradationRate: Double = 0.08,
    val businessLogicViolationRate: Double = 0.06,
    val resourceExhaustionRate: Double = 0.02
)

data class InjectedIssue(
    val type: IssueType,
    val description: String,
    val severity: IssueSeverity,
    val duration: Long,
    val affectedOperation: String,
    val recoverable: Boolean,
    val timestamp: Instant = Instant.now()
)

enum class IssueType {
    NETWORK_TIMEOUT,
    CONNECTION_REFUSED,
    INTERMITTENT_FAILURE,
    STALE_DATA,
    CONCURRENT_MODIFICATION,
    DATA_CORRUPTION,
    SLOW_QUERY,
    MEMORY_PRESSURE,
    CPU_SPIKE,
    INVALID_STATE,
    CONSTRAINT_VIOLATION,
    WORKFLOW_ERROR,
    CONNECTION_POOL_EXHAUSTED,
    THREAD_POOL_EXHAUSTED,
    DISK_SPACE_LOW
}

enum class IssueSeverity {
    LOW, MEDIUM, HIGH, CRITICAL
}
