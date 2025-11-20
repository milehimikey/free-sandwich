package com.sample.sandwich.datagen.correction

import com.sample.sandwich.datagen.model.*
import java.time.Instant
import java.util.concurrent.ThreadLocalRandom

/**
 * Patterns for order corrections, modifications, and cancellations
 * Demonstrates event sourcing concepts like state transitions and compensating events
 */
object OrderCorrectionPatterns {
    
    private val random = ThreadLocalRandom.current()
    
    /**
     * Cancellation reasons with probabilities
     */
    enum class CancellationReason(val description: String, val probability: Double) {
        CHANGED_MIND("Customer changed their mind", 0.25),
        TOOK_TOO_LONG("Order taking too long", 0.20),
        WRONG_ORDER("Ordered wrong item", 0.15),
        DUPLICATE_ORDER("Accidentally ordered twice", 0.10),
        PRICE_CONCERN("Price higher than expected", 0.10),
        DIETARY_ISSUE("Realized dietary restriction conflict", 0.08),
        PAYMENT_ISSUE("Payment method declined", 0.07),
        STORE_CLOSING("Store closing soon", 0.05);
        
        companion object {
            fun selectRandom(): CancellationReason {
                val rand = ThreadLocalRandom.current().nextDouble()
                var cumulative = 0.0
                
                for (reason in values()) {
                    cumulative += reason.probability
                    if (rand <= cumulative) {
                        return reason
                    }
                }
                
                return CHANGED_MIND
            }
        }
    }
    
    /**
     * Modification types
     */
    enum class ModificationType {
        ADD_INGREDIENT,
        REMOVE_INGREDIENT,
        CHANGE_QUANTITY,
        CHANGE_BREAD,
        ADD_SPECIAL_INSTRUCTIONS
    }
    
    /**
     * Determine if an order should be cancelled based on various factors
     */
    fun shouldCancelOrder(
        order: GeneratedOrder,
        currentTime: Instant,
        rushHour: Boolean = false
    ): CancellationReasonResult? {
        val timeSinceOrder = java.time.Duration.between(order.createdAt, currentTime).toMinutes()
        
        // Base cancellation probability
        var cancellationProbability = 0.05 // 5% base rate
        
        // Increase probability if order is taking long
        if (timeSinceOrder > 10) {
            cancellationProbability += 0.15
        }
        
        // Increase during rush hour (customers are impatient)
        if (rushHour) {
            cancellationProbability += 0.10
        }
        
        // Increase for large orders (more chance of mistakes)
        if (order.sandwiches.size > 3) {
            cancellationProbability += 0.05
        }
        
        // Decrease for loyal customers
        when (order.customerProfile.loyaltyLevel) {
            LoyaltyLevel.VIP -> cancellationProbability *= 0.3
            LoyaltyLevel.FREQUENT -> cancellationProbability *= 0.5
            LoyaltyLevel.REGULAR -> cancellationProbability *= 0.7
            LoyaltyLevel.OCCASIONAL -> cancellationProbability *= 0.9
            LoyaltyLevel.NEW -> cancellationProbability *= 1.2
        }
        
        if (random.nextDouble() < cancellationProbability) {
            val reason = if (timeSinceOrder > 10) {
                CancellationReason.TOOK_TOO_LONG
            } else {
                CancellationReason.selectRandom()
            }
            
            return CancellationReasonResult(
                reason = reason,
                timeToCancel = timeSinceOrder,
                refundAmount = calculateRefundAmount(order, reason)
            )
        }
        
        return null
    }
    
    /**
     * Determine if a sandwich should be modified after creation
     */
    fun shouldModifySandwich(
        sandwich: GeneratedSandwich,
        customerProfile: CustomerProfile
    ): ModificationResult? {
        // Customizers are more likely to modify
        val modificationProbability = when (customerProfile.profileType) {
            CustomerType.CUSTOMIZER -> 0.20
            CustomerType.HEALTH_CONSCIOUS -> 0.12
            CustomerType.QUICK_LUNCH -> 0.03
            else -> 0.08
        }
        
        if (random.nextDouble() < modificationProbability) {
            val modificationType = ModificationType.values().random()
            
            return when (modificationType) {
                ModificationType.ADD_INGREDIENT -> {
                    val ingredient = selectIngredientToAdd(sandwich, customerProfile)
                    if (ingredient != null) {
                        ModificationResult(
                            type = modificationType,
                            description = "Add $ingredient",
                            ingredient = ingredient
                        )
                    } else null
                }
                ModificationType.REMOVE_INGREDIENT -> {
                    val ingredient = selectIngredientToRemove(sandwich)
                    if (ingredient != null) {
                        ModificationResult(
                            type = modificationType,
                            description = "Remove $ingredient",
                            ingredient = ingredient
                        )
                    } else null
                }
                ModificationType.CHANGE_QUANTITY -> {
                    val ingredient = sandwich.ingredients.filter {
                        val qty = it.quantity
                        qty is Int && qty > 1
                    }.randomOrNull()
                    if (ingredient != null) {
                        val currentQty = ingredient.quantity as? Int ?: 1
                        val newQuantity = if (random.nextBoolean()) currentQty + 1 else maxOf(1, currentQty - 1)
                        ModificationResult(
                            type = modificationType,
                            description = "Change ${ingredient.name} quantity from $currentQty to $newQuantity",
                            ingredient = ingredient.name,
                            newQuantity = newQuantity
                        )
                    } else null
                }
                ModificationType.CHANGE_BREAD -> {
                    val currentBread = sandwich.ingredients.find { it.type == "bread" }
                    val newBread = listOf("white", "wheat", "rye", "sourdough", "gluten-free").random()
                    if (currentBread != null && currentBread.name != newBread) {
                        ModificationResult(
                            type = modificationType,
                            description = "Change bread from ${currentBread.name} to $newBread",
                            ingredient = newBread
                        )
                    } else null
                }
                ModificationType.ADD_SPECIAL_INSTRUCTIONS -> {
                    val instructions = listOf(
                        "Cut in half",
                        "Extra napkins please",
                        "Light on condiments",
                        "Extra vegetables",
                        "Toast the bread",
                        "No onions"
                    ).random()
                    ModificationResult(
                        type = modificationType,
                        description = "Add instructions: $instructions",
                        specialInstructions = instructions
                    )
                }
            }
        }
        
        return null
    }
    
    private fun selectIngredientToAdd(sandwich: GeneratedSandwich, customerProfile: CustomerProfile): String? {
        val possibleAdditions = when (customerProfile.profileType) {
            CustomerType.HEALTH_CONSCIOUS -> listOf("lettuce", "tomato", "onion", "pickles")
            CustomerType.MEAT_LOVER -> listOf("bacon", "ham", "turkey")
            CustomerType.VEGETARIAN -> listOf("lettuce", "tomato", "onion", "cheese")
            else -> listOf("lettuce", "tomato", "cheese", "pickles", "onion")
        }
        
        // Don't add if already present
        val currentIngredients = sandwich.ingredients.map { it.name }.toSet()
        val available = possibleAdditions.filter { it !in currentIngredients }
        
        return available.randomOrNull()
    }
    
    private fun selectIngredientToRemove(sandwich: GeneratedSandwich): String? {
        // Don't remove bread
        val removable = sandwich.ingredients.filter { it.type != "bread" }
        return removable.randomOrNull()?.name
    }
    
    private fun calculateRefundAmount(order: GeneratedOrder, reason: CancellationReason): Double {
        // Base price per sandwich
        val basePrice = 8.99
        val totalPrice = order.sandwiches.size * basePrice
        
        // Full refund for most reasons
        return when (reason) {
            CancellationReason.TOOK_TOO_LONG -> totalPrice // Full refund
            CancellationReason.WRONG_ORDER -> totalPrice // Full refund
            CancellationReason.DIETARY_ISSUE -> totalPrice // Full refund
            CancellationReason.PAYMENT_ISSUE -> 0.0 // No refund (payment failed)
            CancellationReason.STORE_CLOSING -> totalPrice // Full refund
            else -> totalPrice * 0.9 // 10% cancellation fee for other reasons
        }
    }
}

/**
 * Result of cancellation decision
 */
data class CancellationReasonResult(
    val reason: OrderCorrectionPatterns.CancellationReason,
    val timeToCancel: Long, // minutes
    val refundAmount: Double
)

/**
 * Result of modification decision
 */
data class ModificationResult(
    val type: OrderCorrectionPatterns.ModificationType,
    val description: String,
    val ingredient: String? = null,
    val newQuantity: Int? = null,
    val specialInstructions: String? = null
)

