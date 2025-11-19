package com.sample.sandwich.datagen.generator

import com.sample.sandwich.datagen.client.SandwichApiClient
import com.sample.sandwich.datagen.config.DataGeneratorConfig
import com.sample.sandwich.datagen.model.*
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.time.Instant
import java.util.concurrent.ThreadLocalRandom
import kotlin.random.Random

/**
 * Base class for all data generators providing common functionality
 */
@Component
abstract class BaseDataGenerator(
    protected val apiClient: SandwichApiClient,
    protected val config: DataGeneratorConfig
) {
    protected val logger = LoggerFactory.getLogger(this::class.java)
    protected val random = ThreadLocalRandom.current()

    /**
     * Generate data for the specified scenario
     */
    abstract fun generateData(scenarioName: String, duration: Long): ScenarioExecution

    /**
     * Create a realistic customer profile
     */
    protected fun createCustomerProfile(): CustomerProfile {
        val profileType = when (random.nextDouble()) {
            in 0.0..0.25 -> CustomerType.HEALTH_CONSCIOUS
            in 0.25..0.50 -> CustomerType.MEAT_LOVER
            in 0.50..0.65 -> CustomerType.VEGETARIAN
            in 0.65..0.80 -> CustomerType.QUICK_LUNCH
            in 0.80..0.90 -> CustomerType.CUSTOMIZER
            else -> CustomerType.TRADITIONAL
        }

        val dietaryRestrictions = mutableSetOf<DietaryRestriction>()
        when (profileType) {
            CustomerType.HEALTH_CONSCIOUS -> {
                if (random.nextDouble() < 0.3) dietaryRestrictions.add(DietaryRestriction.LOW_SODIUM)
                if (random.nextDouble() < 0.2) dietaryRestrictions.add(DietaryRestriction.GLUTEN_FREE)
            }
            CustomerType.VEGETARIAN -> {
                dietaryRestrictions.add(DietaryRestriction.VEGETARIAN)
                if (random.nextDouble() < 0.3) dietaryRestrictions.add(DietaryRestriction.VEGAN)
            }
            else -> {
                if (random.nextDouble() < 0.1) dietaryRestrictions.add(DietaryRestriction.GLUTEN_FREE)
                if (random.nextDouble() < 0.05) dietaryRestrictions.add(DietaryRestriction.DAIRY_FREE)
            }
        }

        return CustomerProfile(
            profileType = profileType,
            dietaryRestrictions = dietaryRestrictions,
            customizationTendency = when (profileType) {
                CustomerType.CUSTOMIZER -> random.nextDouble(0.7, 1.0)
                CustomerType.QUICK_LUNCH -> random.nextDouble(0.0, 0.3)
                else -> random.nextDouble(0.3, 0.7)
            },
            speedPreference = when (profileType) {
                CustomerType.QUICK_LUNCH -> if (random.nextBoolean()) SpeedPreference.VERY_FAST else SpeedPreference.FAST
                CustomerType.CUSTOMIZER -> if (random.nextBoolean()) SpeedPreference.SLOW else SpeedPreference.VERY_SLOW
                else -> SpeedPreference.NORMAL
            },
            loyaltyLevel = when (random.nextDouble()) {
                in 0.0..0.1 -> LoyaltyLevel.NEW
                in 0.1..0.3 -> LoyaltyLevel.OCCASIONAL
                in 0.3..0.6 -> LoyaltyLevel.REGULAR
                in 0.6..0.9 -> LoyaltyLevel.FREQUENT
                else -> LoyaltyLevel.VIP
            }
        )
    }

    /**
     * Build a sandwich based on customer profile and preferences
     */
    protected fun buildSandwich(sandwich: GeneratedSandwich, customerProfile: CustomerProfile): Boolean {
        val startTime = System.currentTimeMillis()
        
        try {
            // Add bread (required)
            if (!addBreadToSandwich(sandwich, customerProfile)) {
                return false
            }

            // Add main protein based on customer type
            if (!addProteinToSandwich(sandwich, customerProfile)) {
                return false
            }

            // Add cheese if not vegan
            if (!customerProfile.dietaryRestrictions.contains(DietaryRestriction.VEGAN) &&
                !customerProfile.dietaryRestrictions.contains(DietaryRestriction.DAIRY_FREE)) {
                addCheeseToSandwich(sandwich, customerProfile)
            }

            // Add vegetables
            addVegetablesToSandwich(sandwich, customerProfile)

            // Add condiments
            addCondimentsToSandwich(sandwich, customerProfile)

            // Complete the sandwich
            val specialInstructions = generateSpecialInstructions(customerProfile)
            val success = apiClient.completeSandwich(sandwich.sandwichId, specialInstructions)
            
            if (success) {
                sandwich.status = SandwichStatus.COMPLETED
                sandwich.completedAt = Instant.now()
                sandwich.specialInstructions = specialInstructions
            }

            val duration = System.currentTimeMillis() - startTime
            sandwich.operationLog.add(
                SandwichOperation(
                    operation = "BUILD_SANDWICH",
                    success = success,
                    duration = duration
                )
            )

            return success
        } catch (e: Exception) {
            logger.error("Failed to build sandwich ${sandwich.sandwichId}: ${e.message}")
            val duration = System.currentTimeMillis() - startTime
            sandwich.operationLog.add(
                SandwichOperation(
                    operation = "BUILD_SANDWICH",
                    success = false,
                    duration = duration,
                    errorMessage = e.message
                )
            )
            return false
        }
    }

    private fun addBreadToSandwich(sandwich: GeneratedSandwich, customerProfile: CustomerProfile): Boolean {
        val breadType = if (customerProfile.dietaryRestrictions.contains(DietaryRestriction.GLUTEN_FREE)) {
            "gluten-free" // Note: This might not be in the actual API, but simulates the attempt
        } else {
            IngredientCatalog.BREAD_TYPES.random()
        }

        val success = apiClient.addBread(sandwich.sandwichId, breadType)
        if (success) {
            sandwich.ingredients.add(SandwichIngredient("bread", breadType))
        }
        return success
    }

    private fun addProteinToSandwich(sandwich: GeneratedSandwich, customerProfile: CustomerProfile): Boolean {
        if (customerProfile.dietaryRestrictions.contains(DietaryRestriction.VEGETARIAN)) {
            return true // Skip meat for vegetarians
        }

        val meatType = when (customerProfile.profileType) {
            CustomerType.MEAT_LOVER -> {
                // Meat lovers might add multiple types
                val meats = IngredientCatalog.MEAT_TYPES.keys.shuffled().take(random.nextInt(1, 3))
                meats.forEach { meat ->
                    val slices = IngredientCatalog.MEAT_TYPES[meat]?.random() ?: 3
                    when (meat) {
                        "turkey" -> apiClient.addTurkey(sandwich.sandwichId, slices)
                        "ham" -> apiClient.addHam(sandwich.sandwichId, slices)
                        "roast-beef" -> apiClient.addRoastBeef(sandwich.sandwichId, slices)
                    }
                    sandwich.ingredients.add(SandwichIngredient("meat", meat, slices))
                }
                return true
            }
            else -> IngredientCatalog.MEAT_TYPES.keys.random()
        }

        val slices = IngredientCatalog.MEAT_TYPES[meatType]?.random() ?: 3
        val success = when (meatType) {
            "turkey" -> apiClient.addTurkey(sandwich.sandwichId, slices)
            "ham" -> apiClient.addHam(sandwich.sandwichId, slices)
            "roast-beef" -> apiClient.addRoastBeef(sandwich.sandwichId, slices)
            else -> false
        }

        if (success) {
            sandwich.ingredients.add(SandwichIngredient("meat", meatType, slices))
        }
        return success
    }

    private fun addCheeseToSandwich(sandwich: GeneratedSandwich, customerProfile: CustomerProfile) {
        if (random.nextDouble() < 0.8) { // 80% chance of adding cheese
            val cheeseType = IngredientCatalog.CHEESE_TYPES.random()
            val slices = random.nextInt(1, 4)
            
            if (apiClient.addCheese(sandwich.sandwichId, cheeseType, slices)) {
                sandwich.ingredients.add(SandwichIngredient("cheese", cheeseType, slices))
            }
        }
    }

    private fun addVegetablesToSandwich(sandwich: GeneratedSandwich, customerProfile: CustomerProfile) {
        val vegetableCount = when (customerProfile.profileType) {
            CustomerType.HEALTH_CONSCIOUS -> random.nextInt(3, 5)
            CustomerType.VEGETARIAN -> random.nextInt(2, 4)
            CustomerType.QUICK_LUNCH -> random.nextInt(0, 2)
            else -> random.nextInt(1, 3)
        }

        IngredientCatalog.VEGETABLES.shuffled().take(vegetableCount).forEach { vegetable ->
            val amount = IngredientCatalog.AMOUNTS.random()
            if (apiClient.addVegetable(sandwich.sandwichId, vegetable, amount)) {
                sandwich.ingredients.add(SandwichIngredient("vegetable", vegetable, amount))
            }
        }
    }

    private fun addCondimentsToSandwich(sandwich: GeneratedSandwich, customerProfile: CustomerProfile) {
        IngredientCatalog.CONDIMENTS.forEach { (condiment, types) ->
            if (random.nextDouble() < 0.6) { // 60% chance for each condiment type
                val condimentType = types.random()
                val amount = IngredientCatalog.AMOUNTS.random()
                
                val condimentData = when (condiment) {
                    "mustard" -> mapOf("mustardType" to condimentType, "amount" to amount)
                    "hot-sauce" -> mapOf("sauceType" to condimentType, "amount" to amount)
                    else -> mapOf("amount" to amount)
                }

                if (apiClient.addCondiment(sandwich.sandwichId, condiment, condimentData)) {
                    sandwich.ingredients.add(SandwichIngredient("condiment", condiment, "$amount $condimentType"))
                }
            }
        }
    }

    private fun generateSpecialInstructions(customerProfile: CustomerProfile): String? {
        return when (customerProfile.profileType) {
            CustomerType.HEALTH_CONSCIOUS -> if (random.nextDouble() < 0.4) "Light on condiments, extra vegetables" else null
            CustomerType.QUICK_LUNCH -> if (random.nextDouble() < 0.2) "Please rush" else null
            CustomerType.CUSTOMIZER -> if (random.nextDouble() < 0.6) "Cut diagonally, extra napkins" else null
            else -> if (random.nextDouble() < 0.1) "Thank you!" else null
        }
    }

    /**
     * Simulate realistic delays based on operation type and customer profile
     */
    protected fun simulateDelay(operation: String, customerProfile: CustomerProfile) {
        val baseDelay = when (operation) {
            "CREATE_SANDWICH" -> 500L
            "ADD_INGREDIENT" -> 200L
            "COMPLETE_SANDWICH" -> 300L
            else -> 100L
        }

        val speedMultiplier = when (customerProfile.speedPreference) {
            SpeedPreference.VERY_FAST -> 0.5
            SpeedPreference.FAST -> 0.7
            SpeedPreference.NORMAL -> 1.0
            SpeedPreference.SLOW -> 1.5
            SpeedPreference.VERY_SLOW -> 2.0
        }

        val delay = (baseDelay * speedMultiplier * (0.5 + random.nextDouble())).toLong()
        Thread.sleep(delay)
    }
}
