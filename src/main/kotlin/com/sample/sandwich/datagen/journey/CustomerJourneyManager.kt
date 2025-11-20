package com.sample.sandwich.datagen.journey

import com.sample.sandwich.datagen.model.*
import com.sample.sandwich.datagen.profile.CustomerProfileGenerator
import org.springframework.stereotype.Component
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ThreadLocalRandom
import kotlin.random.Random

/**
 * Manages customer journeys including repeat customers, loyalty evolution, and order history
 */
@Component
class CustomerJourneyManager(
    private val profileGenerator: CustomerProfileGenerator
) {
    private val random = ThreadLocalRandom.current()
    private val customerDatabase = ConcurrentHashMap<String, CustomerJourney>()
    
    /**
     * Get or create a customer for an order at a specific time
     * Returns existing customer based on repeat customer probability
     */
    fun getCustomerForOrder(timestamp: Instant, repeatCustomerRate: Double = 0.40): CustomerJourney {
        // Decide if this should be a repeat customer
        if (random.nextDouble() < repeatCustomerRate && customerDatabase.isNotEmpty()) {
            // Select an existing customer
            val existingCustomer = selectRepeatCustomer(timestamp)
            if (existingCustomer != null) {
                return existingCustomer.evolve(timestamp)
            }
        }
        
        // Create new customer
        val profile = profileGenerator.generateProfile()
        val journey = CustomerJourney(
            profile = profile,
            firstOrderTime = timestamp,
            lastOrderTime = timestamp,
            orderCount = 0,
            totalSpent = 0.0,
            favoriteItems = mutableListOf(),
            orderHistory = mutableListOf()
        )
        
        customerDatabase[profile.customerId] = journey
        return journey
    }
    
    /**
     * Select a repeat customer based on loyalty and recency
     */
    private fun selectRepeatCustomer(currentTime: Instant): CustomerJourney? {
        val candidates = customerDatabase.values.toList()
        if (candidates.isEmpty()) return null
        
        // Weight customers by loyalty level and recency
        val weights = candidates.map { customer ->
            val loyaltyWeight = when (customer.profile.loyaltyLevel) {
                LoyaltyLevel.VIP -> 10.0
                LoyaltyLevel.FREQUENT -> 5.0
                LoyaltyLevel.REGULAR -> 3.0
                LoyaltyLevel.OCCASIONAL -> 1.5
                LoyaltyLevel.NEW -> 0.5
            }
            
            // Recency weight - customers who ordered recently are more likely to order again
            val daysSinceLastOrder = java.time.Duration.between(customer.lastOrderTime, currentTime).toDays()
            val recencyWeight = when {
                daysSinceLastOrder < 1 -> 0.5  // Less likely to order same day
                daysSinceLastOrder < 3 -> 2.0  // Very likely to order within 3 days
                daysSinceLastOrder < 7 -> 1.5  // Likely to order within a week
                daysSinceLastOrder < 14 -> 1.0 // Normal likelihood
                daysSinceLastOrder < 30 -> 0.7 // Less likely after 2 weeks
                else -> 0.3 // Much less likely after a month
            }
            
            loyaltyWeight * recencyWeight
        }
        
        // Weighted random selection
        val totalWeight = weights.sum()
        var randomValue = random.nextDouble() * totalWeight
        
        for (i in candidates.indices) {
            randomValue -= weights[i]
            if (randomValue <= 0) {
                return candidates[i]
            }
        }
        
        return candidates.lastOrNull()
    }
    
    /**
     * Record an order for a customer
     */
    fun recordOrder(customerId: String, order: OrderRecord) {
        customerDatabase[customerId]?.let { journey ->
            journey.orderHistory.add(order)
            journey.orderCount++
            journey.totalSpent += order.totalPrice
            journey.lastOrderTime = order.orderTime
            
            // Track favorite items
            order.items.forEach { item ->
                val existing = journey.favoriteItems.find { it.name == item }
                if (existing != null) {
                    existing.count++
                } else {
                    journey.favoriteItems.add(FavoriteItem(item, 1))
                }
            }
            
            // Sort favorites by count
            journey.favoriteItems.sortByDescending { it.count }
        }
    }
    
    /**
     * Get all customers
     */
    fun getAllCustomers(): List<CustomerJourney> = customerDatabase.values.toList()
    
    /**
     * Get customer statistics
     */
    fun getStatistics(): CustomerStatistics {
        val customers = customerDatabase.values.toList()
        return CustomerStatistics(
            totalCustomers = customers.size,
            newCustomers = customers.count { it.profile.loyaltyLevel == LoyaltyLevel.NEW },
            occasionalCustomers = customers.count { it.profile.loyaltyLevel == LoyaltyLevel.OCCASIONAL },
            regularCustomers = customers.count { it.profile.loyaltyLevel == LoyaltyLevel.REGULAR },
            frequentCustomers = customers.count { it.profile.loyaltyLevel == LoyaltyLevel.FREQUENT },
            vipCustomers = customers.count { it.profile.loyaltyLevel == LoyaltyLevel.VIP },
            averageOrdersPerCustomer = if (customers.isNotEmpty()) customers.map { it.orderCount }.average() else 0.0,
            averageSpendPerCustomer = if (customers.isNotEmpty()) customers.map { it.totalSpent }.average() else 0.0
        )
    }
    
    /**
     * Clear all customer data (for testing)
     */
    fun clear() {
        customerDatabase.clear()
    }
}

/**
 * Represents a customer's journey through the system
 */
data class CustomerJourney(
    var profile: CustomerProfile,
    val firstOrderTime: Instant,
    var lastOrderTime: Instant,
    var orderCount: Int,
    var totalSpent: Double,
    val favoriteItems: MutableList<FavoriteItem>,
    val orderHistory: MutableList<OrderRecord>
) {
    /**
     * Evolve the customer's profile based on their history
     */
    fun evolve(currentTime: Instant): CustomerJourney {
        // Update loyalty level based on order count and frequency
        val daysSinceFirst = java.time.Duration.between(firstOrderTime, currentTime).toDays()
        val orderFrequency = if (daysSinceFirst > 0) orderCount.toDouble() / daysSinceFirst else 0.0
        
        val newLoyaltyLevel = when {
            orderCount >= 20 && orderFrequency > 0.5 -> LoyaltyLevel.VIP
            orderCount >= 10 && orderFrequency > 0.3 -> LoyaltyLevel.FREQUENT
            orderCount >= 5 && orderFrequency > 0.2 -> LoyaltyLevel.REGULAR
            orderCount >= 2 -> LoyaltyLevel.OCCASIONAL
            else -> LoyaltyLevel.NEW
        }
        
        // Update profile with evolved loyalty
        if (newLoyaltyLevel != profile.loyaltyLevel) {
            profile = profile.copy(loyaltyLevel = newLoyaltyLevel)
        }
        
        return this
    }
}

/**
 * Record of a single order
 */
data class OrderRecord(
    val orderId: String,
    val orderTime: Instant,
    val items: List<String>,
    val totalPrice: Double,
    val status: OrderStatus,
    val cancellationReason: String? = null
)

/**
 * Favorite item tracking
 */
data class FavoriteItem(
    val name: String,
    var count: Int
)

/**
 * Customer statistics
 */
data class CustomerStatistics(
    val totalCustomers: Int,
    val newCustomers: Int,
    val occasionalCustomers: Int,
    val regularCustomers: Int,
    val frequentCustomers: Int,
    val vipCustomers: Int,
    val averageOrdersPerCustomer: Double,
    val averageSpendPerCustomer: Double
)

