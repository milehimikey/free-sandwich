package com.sample.sandwich.datagen.scenario

import com.sample.sandwich.datagen.client.SandwichApiClient
import com.sample.sandwich.datagen.config.DataGeneratorConfig
import com.sample.sandwich.datagen.generator.BaseDataGenerator
import com.sample.sandwich.datagen.model.*
import com.sample.sandwich.datagen.profile.CustomerProfileGenerator
import org.springframework.stereotype.Component
import java.time.Instant

/**
 * Generates scenarios that trigger business logic errors and validation failures
 */
@Component
class BusinessLogicErrorsGenerator(
    apiClient: SandwichApiClient,
    config: DataGeneratorConfig,
    private val profileGenerator: CustomerProfileGenerator
) : BaseDataGenerator(apiClient, config) {

    override fun generateData(scenarioName: String, duration: Long): ScenarioExecution {
        logger.info("Starting business logic errors scenario for $duration minutes")
        
        val execution = ScenarioExecution(
            scenarioName = scenarioName,
            startTime = Instant.now(),
            duration = duration,
            targetOrderCount = (duration * config.ordersPerMinute * 0.8).toInt()
        )

        val orders = mutableListOf<GeneratedOrder>()
        val endTime = System.currentTimeMillis() + (duration * 60 * 1000)
        var orderCount = 0

        while (System.currentTimeMillis() < endTime && orderCount < execution.targetOrderCount) {
            val customerProfile = profileGenerator.generateProfile()
            val order = generateBusinessLogicErrorOrder(customerProfile)
            orders.add(order)
            orderCount++

            // Normal spacing between orders
            val delayMs = (60000.0 / config.ordersPerMinute).toLong()
            Thread.sleep(delayMs)
        }

        // Calculate metrics
        execution.metrics.apply {
            put("actualOrderCount", orders.size)
            put("validationErrors", calculateValidationErrors(orders))
            put("businessRuleViolations", calculateBusinessRuleViolations(orders))
            put("duplicateIngredientAttempts", calculateDuplicateIngredientAttempts(orders))
            put("modifyCompletedAttempts", calculateModifyCompletedAttempts(orders))
            put("missingBreadErrors", calculateMissingBreadErrors(orders))
        }

        logger.info("Business logic errors scenario completed with ${orders.size} orders")
        return execution
    }

    private fun generateBusinessLogicErrorOrder(customerProfile: CustomerProfile): GeneratedOrder {
        val order = GeneratedOrder(
            customerId = customerProfile.customerId,
            customerProfile = customerProfile
        )

        try {
            order.status = OrderStatus.IN_PROGRESS
            val sandwichType = config.scenarios.normalOperations.sandwichTypes.random()
            val sandwichId = apiClient.createSandwich(order.orderId, sandwichType)
            
            if (sandwichId != null) {
                val sandwich = GeneratedSandwich(
                    sandwichId = sandwichId,
                    orderId = order.orderId,
                    sandwichType = sandwichType
                )
                order.sandwiches.add(sandwich)

                // Intentionally trigger various business logic errors
                buildSandwichWithBusinessLogicErrors(sandwich, customerProfile)
                
                // Determine final status
                if (sandwich.status == SandwichStatus.COMPLETED) {
                    order.status = OrderStatus.COMPLETED
                    order.completedAt = Instant.now()
                } else {
                    order.status = OrderStatus.CANCELLED
                }
            }

        } catch (e: Exception) {
            logger.error("Failed to generate business logic error order: ${e.message}")
            order.status = OrderStatus.CANCELLED
        }

        return order
    }

    private fun buildSandwichWithBusinessLogicErrors(sandwich: GeneratedSandwich, customerProfile: CustomerProfile): Boolean {
        val startTime = System.currentTimeMillis()
        var hasErrors = false

        try {
            // Error 1: Sometimes skip bread (missing required ingredient)
            if (random.nextDouble() < config.scenarios.businessLogicErrors.missingBreadProbability) {
                logger.debug("Intentionally skipping bread for sandwich ${sandwich.sandwichId}")
                sandwich.operationLog.add(
                    SandwichOperation(
                        operation = "SKIP_BREAD",
                        success = false,
                        duration = 100,
                        errorMessage = "Missing required bread ingredient"
                    )
                )
                hasErrors = true
            } else {
                apiClient.addBread(sandwich.sandwichId, IngredientCatalog.BREAD_TYPES.random())
                sandwich.ingredients.add(SandwichIngredient("bread", "white"))
            }

            // Error 2: Add duplicate ingredients
            if (random.nextDouble() < config.scenarios.businessLogicErrors.duplicateIngredientProbability) {
                logger.debug("Adding duplicate ingredients to sandwich ${sandwich.sandwichId}")
                val breadType = IngredientCatalog.BREAD_TYPES.random()
                apiClient.addBread(sandwich.sandwichId, breadType) // This should fail
                sandwich.operationLog.add(
                    SandwichOperation(
                        operation = "ADD_DUPLICATE_BREAD",
                        success = false,
                        duration = 200,
                        errorMessage = "Duplicate bread ingredient"
                    )
                )
                hasErrors = true
            }

            // Add some normal ingredients
            if (!customerProfile.dietaryRestrictions.contains(DietaryRestriction.VEGETARIAN)) {
                val meatType = IngredientCatalog.MEAT_TYPES.keys.random()
                val slices = IngredientCatalog.MEAT_TYPES[meatType]?.random() ?: 3
                
                when (meatType) {
                    "turkey" -> apiClient.addTurkey(sandwich.sandwichId, slices)
                    "ham" -> apiClient.addHam(sandwich.sandwichId, slices)
                    "roast-beef" -> apiClient.addRoastBeef(sandwich.sandwichId, slices)
                }
                sandwich.ingredients.add(SandwichIngredient("meat", meatType, slices))
            }

            // Error 3: Add excessive ingredients
            if (random.nextDouble() < config.scenarios.businessLogicErrors.excessiveIngredientsProbability) {
                logger.debug("Adding excessive ingredients to sandwich ${sandwich.sandwichId}")
                repeat(10) { // Add way too many vegetables
                    val vegetable = IngredientCatalog.VEGETABLES.random()
                    apiClient.addVegetable(sandwich.sandwichId, vegetable, "extra")
                }
                sandwich.operationLog.add(
                    SandwichOperation(
                        operation = "ADD_EXCESSIVE_INGREDIENTS",
                        success = false,
                        duration = 500,
                        errorMessage = "Too many ingredients added"
                    )
                )
                hasErrors = true
            }

            // Complete the sandwich first
            val completionSuccess = apiClient.completeSandwich(sandwich.sandwichId, "Test sandwich")
            if (completionSuccess) {
                sandwich.status = SandwichStatus.COMPLETED
                sandwich.completedAt = Instant.now()
            }

            // Error 4: Try to modify completed sandwich
            if (completionSuccess && random.nextDouble() < config.scenarios.businessLogicErrors.modifyCompletedSandwichProbability) {
                logger.debug("Attempting to modify completed sandwich ${sandwich.sandwichId}")
                val modifySuccess = apiClient.addCheese(sandwich.sandwichId, "cheddar", 2)
                sandwich.operationLog.add(
                    SandwichOperation(
                        operation = "MODIFY_COMPLETED_SANDWICH",
                        success = modifySuccess,
                        duration = 300,
                        errorMessage = if (!modifySuccess) "Cannot modify completed sandwich" else null
                    )
                )
                if (!modifySuccess) hasErrors = true
            }

            val duration = System.currentTimeMillis() - startTime
            sandwich.operationLog.add(
                SandwichOperation(
                    operation = "BUILD_SANDWICH_WITH_ERRORS",
                    success = !hasErrors,
                    duration = duration,
                    errorMessage = if (hasErrors) "Multiple business logic errors encountered" else null
                )
            )

            return !hasErrors
        } catch (e: Exception) {
            logger.error("Exception during business logic error generation: ${e.message}")
            val duration = System.currentTimeMillis() - startTime
            sandwich.operationLog.add(
                SandwichOperation(
                    operation = "BUILD_SANDWICH_WITH_ERRORS",
                    success = false,
                    duration = duration,
                    errorMessage = e.message
                )
            )
            return false
        }
    }

    private fun calculateValidationErrors(orders: List<GeneratedOrder>): Int {
        return orders.flatMap { it.sandwiches }
            .flatMap { it.operationLog }
            .count { !it.success && it.errorMessage?.contains("validation", ignoreCase = true) == true }
    }

    private fun calculateBusinessRuleViolations(orders: List<GeneratedOrder>): Int {
        return orders.flatMap { it.sandwiches }
            .flatMap { it.operationLog }
            .count { !it.success && it.operation.contains("ERROR") }
    }

    private fun calculateDuplicateIngredientAttempts(orders: List<GeneratedOrder>): Int {
        return orders.flatMap { it.sandwiches }
            .flatMap { it.operationLog }
            .count { it.operation == "ADD_DUPLICATE_BREAD" }
    }

    private fun calculateModifyCompletedAttempts(orders: List<GeneratedOrder>): Int {
        return orders.flatMap { it.sandwiches }
            .flatMap { it.operationLog }
            .count { it.operation == "MODIFY_COMPLETED_SANDWICH" }
    }

    private fun calculateMissingBreadErrors(orders: List<GeneratedOrder>): Int {
        return orders.flatMap { it.sandwiches }
            .flatMap { it.operationLog }
            .count { it.operation == "SKIP_BREAD" }
    }
}
