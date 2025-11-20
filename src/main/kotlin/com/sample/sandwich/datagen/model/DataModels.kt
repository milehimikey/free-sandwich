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
    var createdAt: Instant = Instant.now(),
    var completedAt: Instant? = null,
    var status: OrderStatus = OrderStatus.CREATED
)

data class GeneratedSandwich(
    val sandwichId: String,
    val orderId: String,
    val sandwichType: String,
    val ingredients: MutableList<SandwichIngredient> = mutableListOf(),
    var createdAt: Instant = Instant.now(),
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
    var addedAt: Instant = Instant.now()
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

/**
 * Time window for data generation - determines how far back in time to spread events
 */
enum class TimeWindow(
    val durationDays: Int,
    val targetOrderCount: Int,
    val description: String
) {
    DAILY(1, 75, "Single day - see hourly patterns and lunch rush"),
    WEEKLY(7, 500, "One week - see day-of-week patterns and weekend vs weekday"),
    MONTHLY(30, 2000, "One month - see weekly trends and monthly patterns");

    fun getStartTime(): java.time.Instant {
        return java.time.Instant.now().minus(durationDays.toLong(), java.time.temporal.ChronoUnit.DAYS)
    }

    fun getEndTime(): java.time.Instant {
        return java.time.Instant.now()
    }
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
        "roast-beef" to 2..4,
        "bacon" to 3..6
    )
    val CHEESE_TYPES = listOf("american", "swiss", "cheddar", "provolone", "pepper jack")
    val VEGETABLES = listOf("lettuce", "tomato", "onion", "pickles", "cucumber", "bell-pepper", "spinach")
    val CONDIMENTS = mapOf(
        "mustard" to listOf("yellow", "dijon", "honey"),
        "mayonnaise" to listOf("regular", "light"),
        "ketchup" to listOf("regular"),
        "hot-sauce" to listOf("mild", "medium", "hot", "extra-hot")
    )
    val AMOUNTS = listOf("light", "regular", "extra")
}

/**
 * Recipe ingredient specification
 */
data class RecipeIngredient(
    val type: String,           // "bread", "meat", "cheese", "vegetable", "condiment"
    val name: String,           // specific ingredient name
    val quantity: Any,          // quantity (Int for slices, String for amounts)
    val probability: Double = 1.0,  // 0.0-1.0, probability this ingredient is included
    val required: Boolean = true    // if true, must be included (overrides probability)
)

/**
 * Sandwich recipe defining realistic ingredient combinations
 */
data class SandwichRecipe(
    val name: String,
    val description: String,
    val ingredients: List<RecipeIngredient>,
    val allowedVariations: List<RecipeIngredient> = emptyList(),  // Optional additions
    val compatibleWith: Set<DietaryRestriction> = emptySet()
)

/**
 * Recipe catalog with realistic sandwich definitions
 */
object RecipeCatalog {

    val TURKEY_CLUB = SandwichRecipe(
        name = "Turkey Club",
        description = "Classic turkey club with bacon, lettuce, and tomato",
        ingredients = listOf(
            RecipeIngredient("bread", "wheat", 1, required = true),
            RecipeIngredient("meat", "turkey", 4, required = true),
            RecipeIngredient("meat", "bacon", 3, required = true),
            RecipeIngredient("cheese", "swiss", 2, probability = 0.9),
            RecipeIngredient("vegetable", "lettuce", "regular", required = true),
            RecipeIngredient("vegetable", "tomato", 3, required = true),
            RecipeIngredient("condiment", "mayonnaise", "regular", probability = 0.85)
        ),
        allowedVariations = listOf(
            RecipeIngredient("vegetable", "onion", "light", probability = 0.3),
            RecipeIngredient("condiment", "mustard", "light", probability = 0.4)
        )
    )

    val BLT = SandwichRecipe(
        name = "BLT",
        description = "Bacon, lettuce, and tomato classic",
        ingredients = listOf(
            RecipeIngredient("bread", "white", 1, required = true),
            RecipeIngredient("meat", "bacon", 5, required = true),
            RecipeIngredient("vegetable", "lettuce", "regular", required = true),
            RecipeIngredient("vegetable", "tomato", 4, required = true),
            RecipeIngredient("condiment", "mayonnaise", "regular", probability = 0.95)
        ),
        allowedVariations = listOf(
            RecipeIngredient("cheese", "cheddar", 1, probability = 0.3),
            RecipeIngredient("vegetable", "onion", "light", probability = 0.2)
        )
    )

    val HAM_AND_CHEESE = SandwichRecipe(
        name = "Ham & Cheese",
        description = "Traditional ham and cheese sandwich",
        ingredients = listOf(
            RecipeIngredient("bread", "white", 1, required = true),
            RecipeIngredient("meat", "ham", 4, required = true),
            RecipeIngredient("cheese", "american", 2, required = true),
            RecipeIngredient("vegetable", "lettuce", "regular", probability = 0.8),
            RecipeIngredient("vegetable", "tomato", 2, probability = 0.7),
            RecipeIngredient("condiment", "mustard", "regular", probability = 0.75)
        ),
        allowedVariations = listOf(
            RecipeIngredient("vegetable", "pickles", "regular", probability = 0.4),
            RecipeIngredient("vegetable", "onion", "light", probability = 0.3),
            RecipeIngredient("condiment", "mayonnaise", "light", probability = 0.5)
        )
    )

    val ROAST_BEEF = SandwichRecipe(
        name = "Roast Beef",
        description = "Hearty roast beef sandwich",
        ingredients = listOf(
            RecipeIngredient("bread", "sourdough", 1, required = true),
            RecipeIngredient("meat", "roast-beef", 4, required = true),
            RecipeIngredient("cheese", "provolone", 2, probability = 0.85),
            RecipeIngredient("vegetable", "lettuce", "regular", probability = 0.8),
            RecipeIngredient("vegetable", "tomato", 2, probability = 0.7),
            RecipeIngredient("vegetable", "onion", "regular", probability = 0.6),
            RecipeIngredient("condiment", "mayonnaise", "regular", probability = 0.7)
        ),
        allowedVariations = listOf(
            RecipeIngredient("condiment", "mustard", "light", probability = 0.5),
            RecipeIngredient("condiment", "hot-sauce", "light", probability = 0.3)
        )
    )

    val VEGGIE = SandwichRecipe(
        name = "Veggie",
        description = "Fresh vegetable sandwich",
        ingredients = listOf(
            RecipeIngredient("bread", "wheat", 1, required = true),
            RecipeIngredient("cheese", "swiss", 2, probability = 0.8),
            RecipeIngredient("vegetable", "lettuce", "regular", required = true),
            RecipeIngredient("vegetable", "tomato", 3, required = true),
            RecipeIngredient("vegetable", "cucumber", "regular", probability = 0.9),
            RecipeIngredient("vegetable", "onion", "regular", probability = 0.7),
            RecipeIngredient("vegetable", "bell-pepper", "regular", probability = 0.6),
            RecipeIngredient("condiment", "mayonnaise", "light", probability = 0.7)
        ),
        allowedVariations = listOf(
            RecipeIngredient("vegetable", "spinach", "regular", probability = 0.5),
            RecipeIngredient("vegetable", "pickles", "light", probability = 0.4),
            RecipeIngredient("condiment", "mustard", "light", probability = 0.4)
        ),
        compatibleWith = setOf(DietaryRestriction.VEGETARIAN)
    )

    val ITALIAN = SandwichRecipe(
        name = "Italian",
        description = "Italian sub with multiple meats",
        ingredients = listOf(
            RecipeIngredient("bread", "italian", 1, required = true),
            RecipeIngredient("meat", "ham", 3, required = true),
            RecipeIngredient("meat", "turkey", 2, probability = 0.9),
            RecipeIngredient("cheese", "provolone", 2, required = true),
            RecipeIngredient("vegetable", "lettuce", "regular", required = true),
            RecipeIngredient("vegetable", "tomato", 3, probability = 0.9),
            RecipeIngredient("vegetable", "onion", "regular", probability = 0.8),
            RecipeIngredient("vegetable", "pickles", "regular", probability = 0.7),
            RecipeIngredient("condiment", "mayonnaise", "light", probability = 0.6)
        ),
        allowedVariations = listOf(
            RecipeIngredient("vegetable", "bell-pepper", "light", probability = 0.5),
            RecipeIngredient("condiment", "hot-sauce", "light", probability = 0.4)
        )
    )

    // Map of sandwich types to recipes
    val RECIPES = mapOf(
        "Turkey Club" to TURKEY_CLUB,
        "BLT" to BLT,
        "Ham & Cheese" to HAM_AND_CHEESE,
        "Roast Beef" to ROAST_BEEF,
        "Veggie" to VEGGIE,
        "Italian" to ITALIAN
    )

    /**
     * Get a recipe by name, or null if not found
     */
    fun getRecipe(sandwichType: String): SandwichRecipe? {
        return RECIPES[sandwichType]
    }

    /**
     * Get all available sandwich types
     */
    fun getAllSandwichTypes(): List<String> {
        return RECIPES.keys.toList()
    }

    /**
     * Get sandwich types compatible with dietary restrictions
     */
    fun getSandwichTypesForDiet(restrictions: Set<DietaryRestriction>): List<String> {
        return RECIPES.filter { (_, recipe) ->
            // Check if recipe is compatible or can be made compatible
            when {
                restrictions.contains(DietaryRestriction.VEGETARIAN) -> {
                    recipe.compatibleWith.contains(DietaryRestriction.VEGETARIAN) ||
                    recipe.ingredients.none { it.type == "meat" && it.required }
                }
                restrictions.contains(DietaryRestriction.VEGAN) -> {
                    recipe.compatibleWith.contains(DietaryRestriction.VEGETARIAN) &&
                    recipe.ingredients.none { it.type == "cheese" && it.required }
                }
                else -> true
            }
        }.keys.toList()
    }
}
