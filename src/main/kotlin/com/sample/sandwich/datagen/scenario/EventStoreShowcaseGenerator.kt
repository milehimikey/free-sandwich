package com.sample.sandwich.datagen.scenario

import com.sample.sandwich.datagen.client.SandwichApiClient
import com.sample.sandwich.datagen.config.DataGeneratorConfig
import com.sample.sandwich.datagen.correction.OrderCorrectionPatterns
import com.sample.sandwich.datagen.generator.BaseDataGenerator
import com.sample.sandwich.datagen.journey.CustomerJourneyManager
import com.sample.sandwich.datagen.journey.OrderRecord
import com.sample.sandwich.datagen.model.*
import com.sample.sandwich.datagen.profile.CustomerProfileGenerator
import com.sample.sandwich.datagen.timing.TimeWindowManager
import org.springframework.stereotype.Component
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * Comprehensive scenario that demonstrates event store capabilities:
 * - Customer journeys and loyalty evolution
 * - Order corrections and cancellations
 * - Business insights and patterns
 * - Temporal queries and state reconstruction
 */
@Component
class EventStoreShowcaseGenerator(
    apiClient: SandwichApiClient,
    config: DataGeneratorConfig,
    private val profileGenerator: CustomerProfileGenerator,
    private val timeWindowManager: TimeWindowManager,
    private val customerJourneyManager: CustomerJourneyManager
) : BaseDataGenerator(apiClient, config) {

    override fun generateData(scenarioName: String, duration: Long): ScenarioExecution {
        // Parse time window from config
        val timeWindow = try {
            TimeWindow.valueOf(config.timeWindow.uppercase())
        } catch (e: Exception) {
            logger.warn("Invalid time window '${config.timeWindow}', defaulting to WEEKLY")
            TimeWindow.WEEKLY
        }
        
        logger.info("Starting Event Store Showcase scenario: ${timeWindow.description}")
        logger.info("This scenario demonstrates:")
        logger.info("  • Customer journeys and loyalty evolution")
        logger.info("  • Order corrections and cancellations with reasons")
        logger.info("  • Business insights and temporal patterns")
        
        val execution = ScenarioExecution(
            scenarioName = scenarioName,
            startTime = Instant.now(),
            duration = duration,
            targetOrderCount = timeWindow.targetOrderCount
        )
        
        val executor = Executors.newFixedThreadPool(config.concurrency)
        val futures = mutableListOf<CompletableFuture<GeneratedOrder>>()
        val orders = mutableListOf<GeneratedOrder>()
        
        // Clear previous customer data
        customerJourneyManager.clear()
        
        try {
            // Generate timestamps for all orders
            val orderTimestamps = timeWindowManager.generateTimestamps(timeWindow, timeWindow.targetOrderCount)
            logger.info("Generated ${orderTimestamps.size} timestamps from ${orderTimestamps.first()} to ${orderTimestamps.last()}")
            
            // Create orders with customer journeys
            orderTimestamps.forEach { timestamp ->
                val future = CompletableFuture.supplyAsync({
                    generateShowcaseOrder(timestamp, timeWindow)
                }, executor)
                
                futures.add(future)
            }
            
            // Wait for all orders to complete
            logger.info("Waiting for ${futures.size} orders to complete...")
            futures.forEachIndexed { index, future ->
                try {
                    val order = future.get(60, TimeUnit.SECONDS)
                    orders.add(order)
                    
                    // Record order in customer journey
                    val orderRecord = OrderRecord(
                        orderId = order.orderId,
                        orderTime = order.createdAt,
                        items = order.sandwiches.map { it.sandwichType },
                        totalPrice = order.sandwiches.size * 8.99,
                        status = order.status,
                        cancellationReason = if (order.status == OrderStatus.CANCELLED) "See order details" else null
                    )
                    customerJourneyManager.recordOrder(order.customerId, orderRecord)
                    
                    if (order.status == OrderStatus.COMPLETED) {
                        execution.metrics["successfulOrders"] = 
                            (execution.metrics["successfulOrders"] as? Int ?: 0) + 1
                    } else if (order.status == OrderStatus.CANCELLED) {
                        execution.metrics["cancelledOrders"] = 
                            (execution.metrics["cancelledOrders"] as? Int ?: 0) + 1
                    }
                    
                    if ((index + 1) % 50 == 0) {
                        logger.info("Progress: ${index + 1}/${futures.size} orders processed")
                    }
                } catch (e: Exception) {
                    logger.error("Error processing order: ${e.message}", e)
                    execution.metrics["failedOrders"] = 
                        (execution.metrics["failedOrders"] as? Int ?: 0) + 1
                }
            }
            
        } finally {
            executor.shutdown()
            executor.awaitTermination(30, TimeUnit.SECONDS)
        }

        // Add customer journey statistics
        val stats = customerJourneyManager.getStatistics()
        execution.metrics.apply {
            put("totalCustomers", stats.totalCustomers)
            put("newCustomers", stats.newCustomers)
            put("occasionalCustomers", stats.occasionalCustomers)
            put("regularCustomers", stats.regularCustomers)
            put("frequentCustomers", stats.frequentCustomers)
            put("vipCustomers", stats.vipCustomers)
            put("avgOrdersPerCustomer", stats.averageOrdersPerCustomer)
            put("avgSpendPerCustomer", stats.averageSpendPerCustomer)
            put("repeatCustomerRate", if (stats.totalCustomers > 0) 
                (stats.totalCustomers - stats.newCustomers).toDouble() / stats.totalCustomers else 0.0)
        }
        
        logger.info("Event Store Showcase completed!")
        logger.info("Customer Statistics:")
        logger.info("  Total Customers: ${stats.totalCustomers}")
        logger.info("  New: ${stats.newCustomers}, Occasional: ${stats.occasionalCustomers}, Regular: ${stats.regularCustomers}")
        logger.info("  Frequent: ${stats.frequentCustomers}, VIP: ${stats.vipCustomers}")
        logger.info("  Avg Orders/Customer: ${String.format("%.2f", stats.averageOrdersPerCustomer)}")
        logger.info("  Avg Spend/Customer: $${String.format("%.2f", stats.averageSpendPerCustomer)}")
        
        return execution
    }
    
    private fun generateShowcaseOrder(timestamp: Instant, timeWindow: TimeWindow): GeneratedOrder {
        // Get or create customer (handles repeat customers)
        val customerJourney = customerJourneyManager.getCustomerForOrder(
            timestamp, 
            config.customerProfiles.repeatCustomerRate
        )
        
        val customerProfile = customerJourney.profile
        val orderingPattern = profileGenerator.generateOrderingPattern(customerProfile)
        
        val order = GeneratedOrder(
            customerId = customerProfile.customerId,
            customerProfile = customerProfile
        )
        
        // Set the order creation time
        order.createdAt = timestamp
        
        // Determine if this is rush hour
        val hour = timestamp.atZone(java.time.ZoneId.systemDefault()).hour
        val rushHour = hour in 11..14 || hour in 18..20
        
        // Build sandwiches
        val sandwichCount = orderingPattern.sandwichCount
        for (i in 0 until sandwichCount) {
            val sandwichType = orderingPattern.preferredTypes.random()

            // Create sandwich in event store first
            val sandwichId = apiClient.createSandwich(order.orderId, sandwichType)

            if (sandwichId != null) {
                val sandwich = GeneratedSandwich(
                    sandwichId = sandwichId,
                    orderId = order.orderId,
                    sandwichType = sandwichType
                )

                // Set sandwich creation time slightly after order
                sandwich.createdAt = timestamp.plus(i * 10L, ChronoUnit.SECONDS)

                // Build sandwich with recipe
                if (buildSandwich(sandwich, customerProfile)) {
                // Check for modifications (demonstrates compensating events)
                val modification = OrderCorrectionPatterns.shouldModifySandwich(sandwich, customerProfile)
                if (modification != null) {
                    logger.debug("Order ${order.orderId}: ${modification.description}")
                    // In a real scenario, this would trigger a modification event
                }
                
                // Calculate completion time
                val ingredientCount = sandwich.ingredients.size
                val completionTime = timeWindowManager.calculateSandwichCompletionTime(
                    sandwich.createdAt,
                    ingredientCount
                )
                
                    sandwich.completedAt = completionTime
                    sandwich.status = SandwichStatus.COMPLETED
                    order.sandwiches.add(sandwich)
                }
            }
        }
        
        // Check for order cancellation (demonstrates state transitions)
        if (order.sandwiches.isNotEmpty()) {
            val completionTimes = order.sandwiches.mapNotNull { it.completedAt }
            val avgCompletionTime = completionTimes.maxOrNull() ?: timestamp
            val cancellation = OrderCorrectionPatterns.shouldCancelOrder(
                order,
                avgCompletionTime,
                rushHour
            )

            if (cancellation != null) {
                order.status = OrderStatus.CANCELLED
                order.completedAt = avgCompletionTime
                logger.debug("Order ${order.orderId} cancelled: ${cancellation.reason.description} (refund: $${String.format("%.2f", cancellation.refundAmount)})")
            } else {
                order.status = OrderStatus.COMPLETED
                order.completedAt = avgCompletionTime
            }
        } else {
            order.status = OrderStatus.CANCELLED
        }
        
        return order
    }
}

