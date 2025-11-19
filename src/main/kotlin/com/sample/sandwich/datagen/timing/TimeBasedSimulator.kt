package com.sample.sandwich.datagen.timing

import com.sample.sandwich.datagen.config.TimePatternConfig
import org.springframework.stereotype.Component
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.ThreadLocalRandom
import kotlin.math.sin
import kotlin.math.PI

/**
 * Simulates realistic timing patterns for sandwich orders throughout the day
 */
@Component
class TimeBasedSimulator(
    private val config: TimePatternConfig = TimePatternConfig()
) {
    private val random = ThreadLocalRandom.current()

    /**
     * Calculate the order rate multiplier based on current time
     */
    fun getOrderRateMultiplier(dateTime: LocalDateTime = LocalDateTime.now()): Double {
        val baseMultiplier = getHourlyMultiplier(dateTime.hour)
        val dayMultiplier = getDayOfWeekMultiplier(dateTime.dayOfWeek)
        val seasonalMultiplier = getSeasonalMultiplier(dateTime)
        
        return baseMultiplier * dayMultiplier * seasonalMultiplier
    }

    /**
     * Get the multiplier based on hour of day (rush hour patterns)
     */
    private fun getHourlyMultiplier(hour: Int): Double {
        return when (hour) {
            in 6..8 -> 1.5 // Breakfast rush
            in config.rushHourStart..config.rushHourEnd -> config.rushHourMultiplier // Lunch rush
            in 17..19 -> 2.0 // Dinner rush
            in 20..22 -> 1.2 // Evening orders
            in 23..5 -> config.slowPeriodMultiplier // Late night/early morning
            else -> 1.0 // Normal hours
        }
    }

    /**
     * Get the multiplier based on day of week
     */
    private fun getDayOfWeekMultiplier(dayOfWeek: DayOfWeek): Double {
        return when (dayOfWeek) {
            DayOfWeek.SATURDAY, DayOfWeek.SUNDAY -> config.weekendMultiplier
            DayOfWeek.MONDAY -> 0.8 // Slower Monday
            DayOfWeek.FRIDAY -> 1.3 // Busy Friday
            else -> 1.0 // Normal weekdays
        }
    }

    /**
     * Get seasonal multiplier (simulated based on month)
     */
    private fun getSeasonalMultiplier(dateTime: LocalDateTime): Double {
        val month = dateTime.monthValue
        return when (month) {
            12, 1, 2 -> 0.9 // Winter - slightly slower
            6, 7, 8 -> 1.1 // Summer - busier
            else -> 1.0 // Spring/Fall - normal
        }
    }

    /**
     * Calculate realistic delay between orders based on current conditions
     */
    fun calculateOrderDelay(baseOrdersPerMinute: Int, dateTime: LocalDateTime = LocalDateTime.now()): Long {
        val multiplier = getOrderRateMultiplier(dateTime)
        val adjustedRate = baseOrdersPerMinute * multiplier
        
        // Convert to milliseconds between orders with some randomness
        val baseDelay = 60000.0 / adjustedRate
        val randomFactor = 0.5 + random.nextDouble() // 0.5 to 1.5 multiplier
        
        return (baseDelay * randomFactor).toLong()
    }

    /**
     * Simulate realistic customer arrival patterns using Poisson distribution approximation
     */
    fun generateCustomerArrivalTimes(durationMinutes: Long, baseRate: Int, startTime: LocalDateTime = LocalDateTime.now()): List<LocalDateTime> {
        val arrivalTimes = mutableListOf<LocalDateTime>()
        var currentTime = startTime
        val endTime = startTime.plusMinutes(durationMinutes)

        while (currentTime.isBefore(endTime)) {
            val delay = calculateOrderDelay(baseRate, currentTime)
            currentTime = currentTime.plusNanos(delay * 1_000_000) // Convert ms to nanoseconds
            
            if (currentTime.isBefore(endTime)) {
                arrivalTimes.add(currentTime)
            }
        }

        return arrivalTimes
    }

    /**
     * Generate rush hour scenario with burst patterns
     */
    fun generateRushHourPattern(durationMinutes: Long, peakRate: Int): List<Long> {
        val delays = mutableListOf<Long>()
        val totalDelays = (durationMinutes * peakRate * 1.5).toInt() // Estimate number of orders
        
        for (i in 0 until totalDelays) {
            val progressRatio = i.toDouble() / totalDelays
            
            // Create a wave pattern for rush hour intensity
            val intensity = sin(progressRatio * PI) * 0.5 + 0.5 // 0 to 1
            val currentRate = (peakRate * (0.5 + intensity * 1.5)).toInt()
            
            val baseDelay = 60000.0 / currentRate
            val burstFactor = if (random.nextDouble() < 0.2) {
                // 20% chance of burst (multiple orders close together)
                0.1 + random.nextDouble() * 0.3
            } else {
                0.5 + random.nextDouble()
            }
            
            delays.add((baseDelay * burstFactor).toLong())
        }
        
        return delays
    }

    /**
     * Simulate slow period with irregular, sparse orders
     */
    fun generateSlowPeriodPattern(durationMinutes: Long, baseRate: Int): List<Long> {
        val delays = mutableListOf<Long>()
        val adjustedRate = (baseRate * config.slowPeriodMultiplier).toInt().coerceAtLeast(1)
        val totalOrders = (durationMinutes * adjustedRate / 60.0).toInt()
        
        repeat(totalOrders) {
            val baseDelay = 60000.0 / adjustedRate
            val irregularityFactor = 0.2 + random.nextDouble() * 2.0 // Very irregular
            delays.add((baseDelay * irregularityFactor).toLong())
        }
        
        return delays
    }

    /**
     * Get customer behavior modifier based on time of day
     */
    fun getCustomerBehaviorModifier(dateTime: LocalDateTime): CustomerBehaviorModifier {
        val hour = dateTime.hour
        
        return when (hour) {
            in 6..9 -> CustomerBehaviorModifier(
                speedPreference = 0.8, // Faster in morning
                customizationTendency = 0.6, // Less customization
                orderSize = 1.0 // Normal size
            )
            in 11..14 -> CustomerBehaviorModifier(
                speedPreference = 0.7, // Want quick lunch
                customizationTendency = 0.8, // More picky during lunch
                orderSize = 1.2 // Slightly larger orders
            )
            in 17..20 -> CustomerBehaviorModifier(
                speedPreference = 1.0, // Normal speed
                customizationTendency = 1.2, // More customization for dinner
                orderSize = 1.5 // Larger dinner orders
            )
            else -> CustomerBehaviorModifier(
                speedPreference = 1.0,
                customizationTendency = 1.0,
                orderSize = 1.0
            )
        }
    }

    /**
     * Simulate realistic staff efficiency variations throughout the day
     */
    fun getStaffEfficiencyMultiplier(dateTime: LocalDateTime): Double {
        val hour = dateTime.hour
        val baseEfficiency = when (hour) {
            in 6..8 -> 0.9 // Morning startup
            in 9..11 -> 1.0 // Peak efficiency
            in 11..14 -> 0.8 // Rush hour stress
            in 14..16 -> 1.1 // Post-lunch recovery
            in 16..18 -> 0.9 // Afternoon fatigue
            in 18..20 -> 0.7 // Dinner rush stress
            else -> 0.8 // Off-peak hours
        }
        
        // Add random variation for individual staff differences
        val variation = 0.8 + random.nextDouble() * 0.4 // 0.8 to 1.2
        return baseEfficiency * variation
    }
}

/**
 * Modifier for customer behavior based on time of day
 */
data class CustomerBehaviorModifier(
    val speedPreference: Double, // Multiplier for how fast customers want service
    val customizationTendency: Double, // Multiplier for how much they customize
    val orderSize: Double // Multiplier for order size
)
