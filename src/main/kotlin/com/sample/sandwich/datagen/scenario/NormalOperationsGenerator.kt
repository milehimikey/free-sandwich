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
 * Generates normal sandwich ordering operations with realistic patterns
 */
@Component
class NormalOperationsGenerator(
    apiClient: SandwichApiClient,
    config: DataGeneratorConfig,
    private val profileGenerator: CustomerProfileGenerator
) : BaseDataGenerator(apiClient, config) {

    override fun generateData(scenarioName: String, duration: Long): ScenarioExecution {
        logger.info("Starting normal operations scenario for $duration minutes")
        
        val execution = ScenarioExecution(
            scenarioName = scenarioName,
            startTime = Instant.now(),
            duration = duration,
            targetOrderCount = (duration * config.ordersPerMinute).toInt()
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
                    generateNormalOrder(customerProfile, orderingPattern)
                }, executor)
                
                futures.add(future)
                orderCount++

                // Realistic spacing between orders
                val delayMs = (60000.0 / config.ordersPerMinute * (0.5 + random.nextDouble())).toLong()
                Thread.sleep(delayMs)
            }

            // Wait for all orders to complete
            futures.forEach { future ->
                try {
                    val order = future.get(30, TimeUnit.SECONDS)
                    orders.add(order)
                    if (order.status == OrderStatus.COMPLETED) {
                        execution.metrics["successfulOrders"] = 
                            (execution.metrics["successfulOrders"] as? Int ?: 0) + 1
                    } else {
                        execution.metrics["failedOrders"] = 
                            (execution.metrics["failedOrders"] as? Int ?: 0) + 1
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
            put("averageOrderSize", orders.map { it.sandwiches.size }.average())
            put("completionRate", orders.count { it.status == OrderStatus.COMPLETED }.toDouble() / orders.size)
            put("averageOrderDuration", calculateAverageOrderDuration(orders))
            put("customerTypeDistribution", calculateCustomerTypeDistribution(orders))
        }

        logger.info("Normal operations scenario completed. Generated ${orders.size} orders with ${orders.sumOf { it.sandwiches.size }} sandwiches")
        return execution
    }

    private fun generateNormalOrder(customerProfile: CustomerProfile, orderingPattern: OrderingPattern): GeneratedOrder {
        val order = GeneratedOrder(
            customerId = customerProfile.customerId,
            customerProfile = customerProfile
        )

        try {
            order.status = OrderStatus.IN_PROGRESS

            // Generate sandwiches for this order
            repeat(orderingPattern.sandwichCount) { index ->
                val sandwichType = orderingPattern.preferredTypes.random()
                val sandwichId = apiClient.createSandwich(order.orderId, sandwichType)
                
                if (sandwichId != null) {
                    val sandwich = GeneratedSandwich(
                        sandwichId = sandwichId,
                        orderId = order.orderId,
                        sandwichType = sandwichType
                    )
                    
                    order.sandwiches.add(sandwich)
                    
                    // Simulate realistic timing between sandwich creation and building
                    simulateDelay("CREATE_SANDWICH", customerProfile)
                    
                    // Build the sandwich
                    val success = buildSandwich(sandwich, customerProfile)
                    if (!success) {
                        logger.warn("Failed to build sandwich ${sandwich.sandwichId}")
                    }
                    
                    // Small delay between sandwiches in the same order
                    if (index < orderingPattern.sandwichCount - 1) {
                        Thread.sleep(random.nextLong(1000, 3000))
                    }
                }
            }

            // Determine order completion
            val completedSandwiches = order.sandwiches.count { it.status == SandwichStatus.COMPLETED }
            if (completedSandwiches == order.sandwiches.size && order.sandwiches.isNotEmpty()) {
                order.status = OrderStatus.COMPLETED
                order.completedAt = Instant.now()
            } else if (completedSandwiches > 0) {
                order.status = OrderStatus.IN_PROGRESS
            } else {
                order.status = OrderStatus.CANCELLED
            }

        } catch (e: Exception) {
            logger.error("Failed to generate normal order: ${e.message}")
            order.status = OrderStatus.CANCELLED
        }

        return order
    }

    private fun calculateAverageOrderDuration(orders: List<GeneratedOrder>): Double {
        val completedOrders = orders.filter { it.completedAt != null }
        if (completedOrders.isEmpty()) return 0.0
        
        return completedOrders.map { order ->
            java.time.Duration.between(order.createdAt, order.completedAt).toMillis()
        }.average()
    }

    private fun calculateCustomerTypeDistribution(orders: List<GeneratedOrder>): Map<String, Int> {
        return orders.groupBy { it.customerProfile.profileType.name }
            .mapValues { it.value.size }
    }
}
