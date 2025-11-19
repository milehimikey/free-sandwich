package com.sample.sandwich.datagen.model

import java.time.Instant
import java.util.*

/**
 * Data models for the data generator
 */

data class GeneratedOrder(
    val orderId: String = "order-${UUID.randomUUID()}",
    val customerId: String,
    val customerProfile: CustomerProfile,
    val sandwiches: MutableList<GeneratedSandwich> = mutableListOf(),
    val createdAt: Instant = Instant.now(),
    var completedAt: Instant? = null,
    var status: OrderStatus = OrderStatus.CREATED
)

data class GeneratedSandwich(
    val sandwichId: String,
    val orderId: String,
    val sandwichType: String,
    val ingredients: MutableList<SandwichIngredient> = mutableListOf(),
    val createdAt: Instant = Instant.now(),
    var completedAt: Instant? = null,
    var cancelledAt: Instant? = null,
    var status: SandwichStatus = SandwichStatus.CREATED,
    var specialInstructions: String? = null,
    var cancellationReason: String? = null,
    val operationLog: MutableList<SandwichOperation> = mutableListOf()
)

data class SandwichIngredient(
    val type: String,
    val name: String,
    val quantity: Any? = null,
    val addedAt: Instant = Instant.now()
)

data class SandwichOperation(
    val operation: String,
    val timestamp: Instant = Instant.now(),
    val success: Boolean,
    val duration: Long, // milliseconds
    val errorMessage: String? = null
)

enum class OrderStatus {
    CREATED, IN_PROGRESS, COMPLETED, CANCELLED
}

enum class SandwichStatus {
    CREATED, IN_PROGRESS, COMPLETED, CANCELLED
}

/**
 * Customer profiles for realistic behavior simulation
 */
data class CustomerProfile(
    val customerId: String = "customer-${UUID.randomUUID()}",
    val profileType: CustomerType,
    val dietaryRestrictions: Set<DietaryRestriction> = emptySet(),
    val preferredIngredients: Set<String> = emptySet(),
    val avoidedIngredients: Set<String> = emptySet(),
    val customizationTendency: Double = 0.5, // 0.0 = never customizes, 1.0 = always customizes
    val speedPreference: SpeedPreference = SpeedPreference.NORMAL,
    val loyaltyLevel: LoyaltyLevel = LoyaltyLevel.REGULAR
)

enum class CustomerType {
    HEALTH_CONSCIOUS, MEAT_LOVER, VEGETARIAN, QUICK_LUNCH, CUSTOMIZER, TRADITIONAL
}

enum class DietaryRestriction {
    VEGETARIAN, VEGAN, GLUTEN_FREE, DAIRY_FREE, LOW_SODIUM, KETO
}

enum class SpeedPreference {
    VERY_FAST,    // Wants minimal ingredients, quick service
    FAST,         // Some customization but not excessive
    NORMAL,       // Average customization and patience
    SLOW,         // Lots of customization, takes time deciding
    VERY_SLOW     // Extensive customization, changes mind frequently
}

enum class LoyaltyLevel {
    NEW,          // First time customer
    OCCASIONAL,   // Visits sometimes
    REGULAR,      // Regular customer
    FREQUENT,     // Very frequent customer
    VIP           // Premium customer
}

/**
 * Scenario configuration for different simulation types
 */
data class ScenarioExecution(
    val scenarioName: String,
    val startTime: Instant,
    val duration: Long, // minutes
    val targetOrderCount: Int,
    val actualOrderCount: Int = 0,
    val successfulOrders: Int = 0,
    val failedOrders: Int = 0,
    val metrics: MutableMap<String, Any> = mutableMapOf()
)

/**
 * Ingredient definitions for realistic sandwich building
 */
object IngredientCatalog {
    val BREAD_TYPES = listOf("white", "wheat", "sourdough", "rye", "italian", "ciabatta")
    val MEAT_TYPES = mapOf(
        "turkey" to 2..6,
        "ham" to 2..5,
        "roast-beef" to 2..4
    )
    val CHEESE_TYPES = listOf("american", "swiss", "cheddar", "provolone", "pepper jack")
    val VEGETABLES = listOf("lettuce", "tomato", "onion", "pickles")
    val CONDIMENTS = mapOf(
        "mustard" to listOf("yellow", "dijon", "honey"),
        "mayonnaise" to listOf("regular", "light"),
        "ketchup" to listOf("regular"),
        "hot-sauce" to listOf("mild", "medium", "hot", "extra-hot")
    )
    val AMOUNTS = listOf("light", "regular", "extra")
}
