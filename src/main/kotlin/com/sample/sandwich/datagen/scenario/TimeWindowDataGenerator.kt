package com.sample.sandwich.datagen.scenario

import com.sample.sandwich.datagen.client.SandwichApiClient
import com.sample.sandwich.datagen.config.DataGeneratorConfig
import com.sample.sandwich.datagen.generator.BaseDataGenerator
import com.sample.sandwich.datagen.profile.CustomerProfileGenerator
import com.sample.sandwich.datagen.profile.OrderingPattern
import com.sample.sandwich.datagen.model.*
import com.sample.sandwich.datagen.timing.TimeWindowManager
import org.springframework.stereotype.Component
import java.time.Instant
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * Generates sandwich orders distributed across a time window with realistic temporal patterns
 */
@Component
class TimeWindowDataGenerator(
    apiClient: SandwichApiClient,
    config: DataGeneratorConfig,
    private val profileGenerator: CustomerProfileGenerator,
    private val timeWindowManager: TimeWindowManager
) : BaseDataGenerator(apiClient, config) {

    override fun generateData(scenarioName: String, duration: Long): ScenarioExecution {
        // Parse time window from config
        val timeWindow = try {
            TimeWindow.valueOf(config.timeWindow.uppercase())
        } catch (e: Exception) {
            logger.warn("Invalid time window '${config.timeWindow}', defaulting to WEEKLY")
            TimeWindow.WEEKLY
        }
        
        logger.info("Starting time-windowed data generation: ${timeWindow.description}")
        logger.info("Target: ${timeWindow.targetOrderCount} orders over ${timeWindow.durationDays} days")
        
        val execution = ScenarioExecution(
            scenarioName = scenarioName,
            startTime = Instant.now(),
            duration = duration,
            targetOrderCount = timeWindow.targetOrderCount
        )
        
        val executor = Executors.newFixedThreadPool(config.concurrency)
        val futures = mutableListOf<CompletableFuture<GeneratedOrder>>()
        val orders = mutableListOf<GeneratedOrder>()
        
        try {
            // Generate timestamps for all orders
            val orderTimestamps = timeWindowManager.generateTimestamps(timeWindow, timeWindow.targetOrderCount)
            logger.info("Generated ${orderTimestamps.size} timestamps from ${orderTimestamps.first()} to ${orderTimestamps.last()}")
            
            // Create orders with distributed timestamps
            orderTimestamps.forEach { timestamp ->
                val customerProfile = profileGenerator.generateProfile()
                val orderingPattern = profileGenerator.generateOrderingPattern(customerProfile)
                
                val future = CompletableFuture.supplyAsync({
                    generateOrderAtTime(customerProfile, orderingPattern, timestamp, timeWindow)
                }, executor)
                
                futures.add(future)
            }
            
            // Wait for all orders to complete
            logger.info("Waiting for ${futures.size} orders to complete...")
            futures.forEachIndexed { index, future ->
                try {
                    val order = future.get(60, TimeUnit.SECONDS)
                    orders.add(order)
                    
                    if (order.status == OrderStatus.COMPLETED) {
                        execution.metrics["successfulOrders"] = 
                            (execution.metrics["successfulOrders"] as? Int ?: 0) + 1
                    } else {
                        execution.metrics["failedOrders"] = 
                            (execution.metrics["failedOrders"] as? Int ?: 0) + 1
                    }
                    
                    if ((index + 1) % 100 == 0) {
                        logger.info("Progress: ${index + 1}/${futures.size} orders completed")
                    }
                } catch (e: Exception) {
                    logger.error("Order generation failed: ${e.message}")
                    execution.metrics["failedOrders"] = 
                        (execution.metrics["failedOrders"] as? Int ?: 0) + 1
                }
            }
            
        } finally {
            executor.shutdown()
        }
        
        // Calculate final metrics
        execution.metrics.apply {
            put("actualOrderCount", orders.size)
            put("totalSandwiches", orders.sumOf { it.sandwiches.size })
            put("averageOrderSize", if (orders.isNotEmpty()) orders.map { it.sandwiches.size }.average() else 0.0)
            put("completionRate", if (orders.isNotEmpty()) orders.count { it.status == OrderStatus.COMPLETED }.toDouble() / orders.size else 0.0)
            put("timeWindow", timeWindow.name)
            put("timeWindowDays", timeWindow.durationDays)
            put("startTime", timeWindow.getStartTime().toString())
            put("endTime", timeWindow.getEndTime().toString())
        }
        
        logger.info("Time-windowed data generation completed:")
        logger.info("  - Generated ${orders.size} orders with ${orders.sumOf { it.sandwiches.size }} sandwiches")
        logger.info("  - Time range: ${timeWindow.getStartTime()} to ${timeWindow.getEndTime()}")
        logger.info("  - Completion rate: ${execution.metrics["completionRate"]}")
        
        return execution
    }
    
    /**
     * Generate an order at a specific timestamp
     */
    private fun generateOrderAtTime(
        customerProfile: CustomerProfile,
        orderingPattern: OrderingPattern,
        orderTimestamp: Instant,
        timeWindow: TimeWindow
    ): GeneratedOrder {
        val order = GeneratedOrder(
            customerId = customerProfile.customerId,
            customerProfile = customerProfile
        )
        
        // Set the order creation time to the specified timestamp
        order.createdAt = orderTimestamp
        
        try {
            order.status = OrderStatus.IN_PROGRESS
            
            // Generate sandwiches for this order
            var currentTime = orderTimestamp
            repeat(orderingPattern.sandwichCount) { index ->
                val sandwichType = orderingPattern.preferredTypes.random()
                val sandwichId = apiClient.createSandwich(order.orderId, sandwichType)
                
                if (sandwichId != null) {
                    // Add small delay between sandwiches (30-90 seconds)
                    if (index > 0) {
                        currentTime = currentTime.plusSeconds(random.nextLong(30, 90))
                    }
                    
                    val sandwich = GeneratedSandwich(
                        sandwichId = sandwichId,
                        orderId = order.orderId,
                        sandwichType = sandwichType
                    )
                    
                    // Set sandwich creation time
                    sandwich.createdAt = currentTime
                    
                    order.sandwiches.add(sandwich)
                    
                    // Build the sandwich
                    val success = buildSandwich(sandwich, customerProfile)
                    if (success) {
                        // Calculate realistic completion time based on ingredients
                        sandwich.completedAt = timeWindowManager.calculateSandwichCompletionTime(
                            sandwich.createdAt,
                            sandwich.ingredients.size
                        )
                        
                        // Update ingredient timestamps to be between creation and completion
                        updateIngredientTimestamps(sandwich)
                    } else {
                        logger.warn("Failed to build sandwich ${sandwich.sandwichId}")
                    }
                }
            }
            
            // Determine order completion
            val completedSandwiches = order.sandwiches.count { it.status == SandwichStatus.COMPLETED }
            
            // Check if order should be cancelled based on time patterns
            val shouldCancel = timeWindowManager.shouldCancelOrder(
                orderTimestamp,
                config.scenarios.operationalProblems.cancellationRate
            )
            
            if (shouldCancel && random.nextDouble() < 0.5) {
                order.status = OrderStatus.CANCELLED
                order.sandwiches.forEach { sandwich ->
                    if (sandwich.status != SandwichStatus.COMPLETED) {
                        sandwich.status = SandwichStatus.CANCELLED
                        sandwich.cancelledAt = sandwich.createdAt.plusSeconds(random.nextLong(60, 300))
                        sandwich.cancellationReason = listOf(
                            "Customer changed mind",
                            "Wait time too long",
                            "Ingredient unavailable",
                            "Payment issue"
                        ).random()
                    }
                }
            } else if (completedSandwiches == order.sandwiches.size && order.sandwiches.isNotEmpty()) {
                order.status = OrderStatus.COMPLETED
                order.completedAt = timeWindowManager.calculateCompletionTime(
                    orderTimestamp,
                    order.sandwiches.size
                )
            } else if (completedSandwiches > 0) {
                order.status = OrderStatus.IN_PROGRESS
            } else {
                order.status = OrderStatus.CANCELLED
            }
            
        } catch (e: Exception) {
            logger.error("Failed to generate order at ${orderTimestamp}: ${e.message}")
            order.status = OrderStatus.CANCELLED
        }
        
        return order
    }
    
    /**
     * Update ingredient timestamps to be distributed between sandwich creation and completion
     */
    private fun updateIngredientTimestamps(sandwich: GeneratedSandwich) {
        if (sandwich.ingredients.isEmpty() || sandwich.completedAt == null) {
            return
        }
        
        val creationEpoch = sandwich.createdAt.toEpochMilli()
        val completionEpoch = sandwich.completedAt!!.toEpochMilli()
        val totalDuration = completionEpoch - creationEpoch
        
        sandwich.ingredients.forEachIndexed { index, ingredient ->
            // Distribute ingredients evenly across the build time
            val progress = (index + 1).toDouble() / sandwich.ingredients.size
            val ingredientEpoch = creationEpoch + (totalDuration * progress).toLong()
            ingredient.addedAt = Instant.ofEpochMilli(ingredientEpoch)
        }
    }
}

