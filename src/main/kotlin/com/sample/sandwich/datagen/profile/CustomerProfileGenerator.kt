package com.sample.sandwich.datagen.profile

import com.sample.sandwich.datagen.config.CustomerProfileConfig
import com.sample.sandwich.datagen.model.*
import org.springframework.stereotype.Component
import java.util.concurrent.ThreadLocalRandom
import kotlin.random.Random

/**
 * Generates realistic customer profiles with varied behaviors and preferences
 */
@Component
class CustomerProfileGenerator(
    private val config: CustomerProfileConfig = CustomerProfileConfig()
) {
    private val random = ThreadLocalRandom.current()

    /**
     * Generate a customer profile based on statistical distributions
     */
    fun generateProfile(): CustomerProfile {
        val profileType = selectProfileType()
        val dietaryRestrictions = generateDietaryRestrictions(profileType)
        val preferences = generatePreferences(profileType, dietaryRestrictions)
        
        return CustomerProfile(
            profileType = profileType,
            dietaryRestrictions = dietaryRestrictions,
            preferredIngredients = preferences.preferred,
            avoidedIngredients = preferences.avoided,
            customizationTendency = generateCustomizationTendency(profileType),
            speedPreference = generateSpeedPreference(profileType),
            loyaltyLevel = generateLoyaltyLevel()
        )
    }

    /**
     * Generate a profile for a repeat customer (maintains some consistency)
     */
    fun generateRepeatCustomerProfile(baseProfile: CustomerProfile): CustomerProfile {
        return baseProfile.copy(
            customerId = baseProfile.customerId, // Keep same ID
            loyaltyLevel = when (baseProfile.loyaltyLevel) {
                LoyaltyLevel.NEW -> LoyaltyLevel.OCCASIONAL
                LoyaltyLevel.OCCASIONAL -> if (random.nextDouble() < 0.3) LoyaltyLevel.REGULAR else LoyaltyLevel.OCCASIONAL
                LoyaltyLevel.REGULAR -> if (random.nextDouble() < 0.2) LoyaltyLevel.FREQUENT else LoyaltyLevel.REGULAR
                LoyaltyLevel.FREQUENT -> if (random.nextDouble() < 0.1) LoyaltyLevel.VIP else LoyaltyLevel.FREQUENT
                LoyaltyLevel.VIP -> LoyaltyLevel.VIP
            },
            // Slight variations in behavior for repeat customers
            customizationTendency = baseProfile.customizationTendency + random.nextGaussian() * 0.1
        )
    }

    private fun selectProfileType(): CustomerType {
        val rand = random.nextDouble()
        return when {
            rand < config.healthConsciousRate -> CustomerType.HEALTH_CONSCIOUS
            rand < config.healthConsciousRate + config.meatLoverRate -> CustomerType.MEAT_LOVER
            rand < config.healthConsciousRate + config.meatLoverRate + config.vegetarianRate -> CustomerType.VEGETARIAN
            rand < 0.8 -> CustomerType.QUICK_LUNCH
            rand < 0.9 -> CustomerType.CUSTOMIZER
            else -> CustomerType.TRADITIONAL
        }
    }

    private fun generateDietaryRestrictions(profileType: CustomerType): Set<DietaryRestriction> {
        val restrictions = mutableSetOf<DietaryRestriction>()
        
        when (profileType) {
            CustomerType.VEGETARIAN -> {
                restrictions.add(DietaryRestriction.VEGETARIAN)
                if (random.nextDouble() < 0.3) restrictions.add(DietaryRestriction.VEGAN)
                if (random.nextDouble() < 0.2) restrictions.add(DietaryRestriction.DAIRY_FREE)
            }
            CustomerType.HEALTH_CONSCIOUS -> {
                if (random.nextDouble() < 0.3) restrictions.add(DietaryRestriction.LOW_SODIUM)
                if (random.nextDouble() < config.glutenFreeRate) restrictions.add(DietaryRestriction.GLUTEN_FREE)
                if (random.nextDouble() < 0.15) restrictions.add(DietaryRestriction.KETO)
            }
            else -> {
                if (random.nextDouble() < config.glutenFreeRate) restrictions.add(DietaryRestriction.GLUTEN_FREE)
                if (random.nextDouble() < 0.05) restrictions.add(DietaryRestriction.DAIRY_FREE)
                if (random.nextDouble() < 0.03) restrictions.add(DietaryRestriction.LOW_SODIUM)
            }
        }
        
        return restrictions
    }

    private fun generatePreferences(profileType: CustomerType, restrictions: Set<DietaryRestriction>): IngredientPreferences {
        val preferred = mutableSetOf<String>()
        val avoided = mutableSetOf<String>()

        // Base preferences by profile type
        when (profileType) {
            CustomerType.HEALTH_CONSCIOUS -> {
                preferred.addAll(listOf("lettuce", "tomato", "wheat", "turkey"))
                avoided.addAll(listOf("mayonnaise", "ketchup"))
            }
            CustomerType.MEAT_LOVER -> {
                preferred.addAll(listOf("turkey", "ham", "roast-beef", "cheese"))
                avoided.addAll(listOf("lettuce", "tomato"))
            }
            CustomerType.VEGETARIAN -> {
                preferred.addAll(listOf("lettuce", "tomato", "onion", "cheese", "mustard"))
                avoided.addAll(listOf("turkey", "ham", "roast-beef"))
            }
            CustomerType.QUICK_LUNCH -> {
                preferred.addAll(listOf("turkey", "cheese", "mayonnaise"))
                avoided.addAll(listOf("onion", "pickles"))
            }
            CustomerType.CUSTOMIZER -> {
                // Customizers have varied preferences
                preferred.addAll(IngredientCatalog.VEGETABLES.shuffled().take(random.nextInt(2, 4)))
                preferred.addAll(IngredientCatalog.CONDIMENTS.keys.shuffled().take(random.nextInt(1, 3)))
            }
            CustomerType.TRADITIONAL -> {
                preferred.addAll(listOf("ham", "cheese", "lettuce", "mayonnaise"))
            }
        }

        // Modify based on dietary restrictions
        if (restrictions.contains(DietaryRestriction.VEGETARIAN)) {
            avoided.addAll(listOf("turkey", "ham", "roast-beef"))
        }
        if (restrictions.contains(DietaryRestriction.VEGAN)) {
            avoided.addAll(listOf("cheese", "mayonnaise"))
        }
        if (restrictions.contains(DietaryRestriction.DAIRY_FREE)) {
            avoided.add("cheese")
        }
        if (restrictions.contains(DietaryRestriction.GLUTEN_FREE)) {
            avoided.addAll(listOf("white", "wheat", "rye", "sourdough"))
            preferred.add("gluten-free")
        }
        if (restrictions.contains(DietaryRestriction.LOW_SODIUM)) {
            avoided.addAll(listOf("pickles", "ham", "hot-sauce"))
        }

        return IngredientPreferences(preferred, avoided)
    }

    private fun generateCustomizationTendency(profileType: CustomerType): Double {
        val base = when (profileType) {
            CustomerType.CUSTOMIZER -> 0.8
            CustomerType.HEALTH_CONSCIOUS -> 0.6
            CustomerType.VEGETARIAN -> 0.5
            CustomerType.MEAT_LOVER -> 0.4
            CustomerType.QUICK_LUNCH -> 0.2
            CustomerType.TRADITIONAL -> 0.3
        }
        
        // Add some randomness
        return (base + random.nextGaussian() * 0.15).coerceIn(0.0, 1.0)
    }

    private fun generateSpeedPreference(profileType: CustomerType): SpeedPreference {
        return when (profileType) {
            CustomerType.QUICK_LUNCH -> {
                when (random.nextDouble()) {
                    in 0.0..0.4 -> SpeedPreference.VERY_FAST
                    in 0.4..0.8 -> SpeedPreference.FAST
                    else -> SpeedPreference.NORMAL
                }
            }
            CustomerType.CUSTOMIZER -> {
                when (random.nextDouble()) {
                    in 0.0..0.3 -> SpeedPreference.SLOW
                    in 0.3..0.6 -> SpeedPreference.VERY_SLOW
                    else -> SpeedPreference.NORMAL
                }
            }
            else -> {
                when (random.nextDouble()) {
                    in 0.0..0.1 -> SpeedPreference.VERY_FAST
                    in 0.1..0.3 -> SpeedPreference.FAST
                    in 0.3..0.7 -> SpeedPreference.NORMAL
                    in 0.7..0.9 -> SpeedPreference.SLOW
                    else -> SpeedPreference.VERY_SLOW
                }
            }
        }
    }

    private fun generateLoyaltyLevel(): LoyaltyLevel {
        return when (random.nextDouble()) {
            in 0.0..0.15 -> LoyaltyLevel.NEW
            in 0.15..0.35 -> LoyaltyLevel.OCCASIONAL
            in 0.35..0.65 -> LoyaltyLevel.REGULAR
            in 0.65..0.85 -> LoyaltyLevel.FREQUENT
            else -> LoyaltyLevel.VIP
        }
    }

    /**
     * Generate ordering patterns based on customer profile
     */
    fun generateOrderingPattern(profile: CustomerProfile): OrderingPattern {
        val sandwichCount = when (profile.profileType) {
            CustomerType.MEAT_LOVER -> random.nextInt(1, 4) // Might order multiple sandwiches
            CustomerType.QUICK_LUNCH -> 1 // Usually just one
            CustomerType.HEALTH_CONSCIOUS -> random.nextInt(1, 3)
            else -> if (random.nextDouble() < 0.7) 1 else random.nextInt(2, 3)
        }

        val preferredSandwichTypes = when (profile.profileType) {
            CustomerType.MEAT_LOVER -> listOf("Turkey Club", "Ham & Cheese", "Roast Beef")
            CustomerType.VEGETARIAN -> listOf("Veggie", "Custom")
            CustomerType.HEALTH_CONSCIOUS -> listOf("Turkey Club", "Veggie", "Custom")
            CustomerType.QUICK_LUNCH -> listOf("Turkey Club", "Ham & Cheese", "BLT")
            CustomerType.TRADITIONAL -> listOf("BLT", "Ham & Cheese")
            CustomerType.CUSTOMIZER -> listOf("Custom")
        }

        return OrderingPattern(
            sandwichCount = sandwichCount,
            preferredTypes = preferredSandwichTypes,
            averageOrderTime = when (profile.speedPreference) {
                SpeedPreference.VERY_FAST -> random.nextInt(30, 60) // seconds
                SpeedPreference.FAST -> random.nextInt(45, 90)
                SpeedPreference.NORMAL -> random.nextInt(60, 120)
                SpeedPreference.SLOW -> random.nextInt(90, 180)
                SpeedPreference.VERY_SLOW -> random.nextInt(120, 300)
            }
        )
    }
}

data class IngredientPreferences(
    val preferred: Set<String>,
    val avoided: Set<String>
)

data class OrderingPattern(
    val sandwichCount: Int,
    val preferredTypes: List<String>,
    val averageOrderTime: Int // seconds
)
