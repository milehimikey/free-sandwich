package com.sample.sandwich.datagen.scenario

import com.sample.sandwich.datagen.client.SandwichApiClient
import com.sample.sandwich.datagen.config.DataGeneratorConfig
import com.sample.sandwich.datagen.generator.BaseDataGenerator
import com.sample.sandwich.datagen.model.*
import com.sample.sandwich.datagen.profile.CustomerProfileGenerator
import com.sample.sandwich.datagen.profile.OrderingPattern
import org.springframework.stereotype.Component
import java.time.Instant
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * Generates scenarios with performance issues like slow operations, timeouts, and delays
 */
@Component
class PerformanceIssuesGenerator(
    apiClient: SandwichApiClient,
    config: DataGeneratorConfig,
    private val profileGenerator: CustomerProfileGenerator
) : BaseDataGenerator(apiClient, config) {

    override fun generateData(scenarioName: String, duration: Long): ScenarioExecution {
        logger.info("Starting performance issues scenario for $duration minutes")
        
        val execution = ScenarioExecution(
            scenarioName = scenarioName,
            startTime = Instant.now(),
            duration = duration,
            targetOrderCount = (duration * config.ordersPerMinute * 0.7).toInt() // Reduced due to performance issues
        )

        val executor = Executors.newFixedThreadPool(config.concurrency)
        val futures = mutableListOf<CompletableFuture<GeneratedOrder>>()
        val orders = mutableListOf<GeneratedOrder>()

        try {
            val endTime = System.currentTimeMillis() + (duration * 60 * 1000)
            var orderCount = 0

            while (System.currentTimeMillis() < endTime && orderCount < execution.targetOrderCount) {
                val customerProfile = profileGenerator.generateProfile()
                val orderingPattern = profileGenerator.generateOrderingPattern(customerProfile)
                
                val future = CompletableFuture.supplyAsync({
                    generatePerformanceIssueOrder(customerProfile, orderingPattern)
                }, executor)
                
                futures.add(future)
                orderCount++

                // Irregular spacing to simulate system stress
                val delayMs = if (random.nextDouble() < 0.3) {
                    // Occasional bursts of orders
                    random.nextLong(100, 500)
                } else {
                    // Normal spacing but with more variation
                    (60000.0 / config.ordersPerMinute * (0.2 + random.nextDouble() * 1.5)).toLong()
                }
                Thread.sleep(delayMs)
            }

            // Wait for orders with longer timeout due to performance issues
            futures.forEach { future ->
                try {
                    val order = future.get(60, TimeUnit.SECONDS) // Longer timeout
                    orders.add(order)
                    updateExecutionMetrics(execution, order)
                } catch (e: Exception) {
                    logger.error("Order generation failed due to performance issues: ${e.message}")
                    execution.metrics["timeoutErrors"] = 
                        (execution.metrics["timeoutErrors"] as? Int ?: 0) + 1
                }
            }

        } finally {
            executor.shutdown()
        }

        // Calculate performance-specific metrics
        execution.metrics.apply {
            put("actualOrderCount", orders.size)
            put("abandonmentRate", calculateAbandonmentRate(orders))
            put("averageResponseTime", calculateAverageResponseTime(orders))
            put("slowOperationCount", calculateSlowOperationCount(orders))
            put("timeoutRate", (get("timeoutErrors") as? Int ?: 0).toDouble() / execution.targetOrderCount)
        }

        logger.info("Performance issues scenario completed. Generated ${orders.size} orders with performance problems")
        return execution
    }

    private fun generatePerformanceIssueOrder(customerProfile: CustomerProfile, orderingPattern: OrderingPattern): GeneratedOrder {
        val order = GeneratedOrder(
            customerId = customerProfile.customerId,
            customerProfile = customerProfile
        )

        try {
            order.status = OrderStatus.IN_PROGRESS

            // Simulate system slowdown
            if (random.nextDouble() < config.scenarios.performanceIssues.slowOperationProbability) {
                val delay = random.nextLong(
                    config.scenarios.performanceIssues.minDelaySeconds * 1000L,
                    config.scenarios.performanceIssues.maxDelaySeconds * 1000L
                )
                logger.debug("Simulating slow operation with ${delay}ms delay")
                Thread.sleep(delay)
            }

            repeat(orderingPattern.sandwichCount) { index ->
                // Check for abandonment due to slow service
                if (random.nextDouble() < config.scenarios.performanceIssues.abandonmentRate) {
                    logger.debug("Customer abandoned order due to slow service")
                    order.status = OrderStatus.CANCELLED
                    return order
                }

                val sandwichType = orderingPattern.preferredTypes.random()
                val sandwichId = apiClient.createSandwich(order.orderId, sandwichType)
                
                if (sandwichId != null) {
                    val sandwich = GeneratedSandwich(
                        sandwichId = sandwichId,
                        orderId = order.orderId,
                        sandwichType = sandwichType
                    )
                    
                    order.sandwiches.add(sandwich)
                    
                    // Extended delays between operations
                    simulatePerformanceDelay("CREATE_SANDWICH", customerProfile)
                    
                    // Build sandwich with potential performance issues
                    val success = buildSandwichWithPerformanceIssues(sandwich, customerProfile)
                    if (!success) {
                        logger.warn("Failed to build sandwich ${sandwich.sandwichId} due to performance issues")
                        
                        // Simulate timeout scenario
                        if (random.nextDouble() < config.scenarios.performanceIssues.timeoutProbability) {
                            sandwich.status = SandwichStatus.CANCELLED
                            sandwich.cancelledAt = Instant.now()
                            sandwich.cancellationReason = "Operation timeout"
                        }
                    }
                    
                    // Longer delays between sandwiches due to system stress
                    if (index < orderingPattern.sandwichCount - 1) {
                        Thread.sleep(random.nextLong(2000, 8000))
                    }
                }
            }

            // Determine final order status
            val completedSandwiches = order.sandwiches.count { it.status == SandwichStatus.COMPLETED }
            val cancelledSandwiches = order.sandwiches.count { it.status == SandwichStatus.CANCELLED }
            
            when {
                completedSandwiches == order.sandwiches.size && order.sandwiches.isNotEmpty() -> {
                    order.status = OrderStatus.COMPLETED
                    order.completedAt = Instant.now()
                }
                cancelledSandwiches == order.sandwiches.size -> {
                    order.status = OrderStatus.CANCELLED
                }
                else -> {
                    order.status = OrderStatus.IN_PROGRESS
                }
            }

        } catch (e: Exception) {
            logger.error("Failed to generate performance issue order: ${e.message}")
            order.status = OrderStatus.CANCELLED
        }

        return order
    }

    private fun buildSandwichWithPerformanceIssues(sandwich: GeneratedSandwich, customerProfile: CustomerProfile): Boolean {
        val startTime = System.currentTimeMillis()
        
        try {
            // Simulate slow bread addition
            simulatePerformanceDelay("ADD_BREAD", customerProfile)
            if (!apiClient.addBread(sandwich.sandwichId, IngredientCatalog.BREAD_TYPES.random())) {
                return false
            }

            // Add protein with potential delays
            if (!customerProfile.dietaryRestrictions.contains(DietaryRestriction.VEGETARIAN)) {
                simulatePerformanceDelay("ADD_PROTEIN", customerProfile)
                val meatType = IngredientCatalog.MEAT_TYPES.keys.random()
                val slices = IngredientCatalog.MEAT_TYPES[meatType]?.random() ?: 3
                
                val success = when (meatType) {
                    "turkey" -> apiClient.addTurkey(sandwich.sandwichId, slices)
                    "ham" -> apiClient.addHam(sandwich.sandwichId, slices)
                    "roast-beef" -> apiClient.addRoastBeef(sandwich.sandwichId, slices)
                    else -> false
                }
                
                if (!success) return false
                sandwich.ingredients.add(SandwichIngredient("meat", meatType, slices))
            }

            // Add other ingredients with performance delays
            if (random.nextDouble() < 0.8) {
                simulatePerformanceDelay("ADD_CHEESE", customerProfile)
                val cheeseType = IngredientCatalog.CHEESE_TYPES.random()
                apiClient.addCheese(sandwich.sandwichId, cheeseType, random.nextInt(1, 4))
            }

            // Simulate very slow completion process
            simulatePerformanceDelay("COMPLETE_SANDWICH", customerProfile)
            val success = apiClient.completeSandwich(sandwich.sandwichId, "Slow service apology")
            
            if (success) {
                sandwich.status = SandwichStatus.COMPLETED
                sandwich.completedAt = Instant.now()
            }

            val duration = System.currentTimeMillis() - startTime
            sandwich.operationLog.add(
                SandwichOperation(
                    operation = "BUILD_SANDWICH_SLOW",
                    success = success,
                    duration = duration
                )
            )

            return success
        } catch (e: Exception) {
            logger.error("Performance issue during sandwich building: ${e.message}")
            val duration = System.currentTimeMillis() - startTime
            sandwich.operationLog.add(
                SandwichOperation(
                    operation = "BUILD_SANDWICH_SLOW",
                    success = false,
                    duration = duration,
                    errorMessage = e.message
                )
            )
            return false
        }
    }

    private fun simulatePerformanceDelay(operation: String, customerProfile: CustomerProfile) {
        val baseDelay = when (operation) {
            "CREATE_SANDWICH" -> 2000L
            "ADD_BREAD" -> 1500L
            "ADD_PROTEIN" -> 2500L
            "ADD_CHEESE" -> 1000L
            "COMPLETE_SANDWICH" -> 3000L
            else -> 1000L
        }

        // Add significant random variation to simulate system instability
        val delay = (baseDelay * (0.5 + random.nextDouble() * 2.0)).toLong()
        Thread.sleep(delay)
    }

    private fun updateExecutionMetrics(execution: ScenarioExecution, order: GeneratedOrder) {
        when (order.status) {
            OrderStatus.COMPLETED -> execution.metrics["successfulOrders"] = 
                (execution.metrics["successfulOrders"] as? Int ?: 0) + 1
            OrderStatus.CANCELLED -> execution.metrics["failedOrders"] = 
                (execution.metrics["failedOrders"] as? Int ?: 0) + 1
            else -> execution.metrics["incompleteOrders"] = 
                (execution.metrics["incompleteOrders"] as? Int ?: 0) + 1
        }
    }

    private fun calculateAbandonmentRate(orders: List<GeneratedOrder>): Double {
        if (orders.isEmpty()) return 0.0
        return orders.count { it.status == OrderStatus.CANCELLED }.toDouble() / orders.size
    }

    private fun calculateAverageResponseTime(orders: List<GeneratedOrder>): Double {
        val allOperations = orders.flatMap { order ->
            order.sandwiches.flatMap { it.operationLog }
        }
        
        if (allOperations.isEmpty()) return 0.0
        return allOperations.map { it.duration }.average()
    }

    private fun calculateSlowOperationCount(orders: List<GeneratedOrder>): Int {
        return orders.flatMap { order ->
            order.sandwiches.flatMap { it.operationLog }
        }.count { it.duration > 5000 } // Operations taking more than 5 seconds
    }
}
