package com.sample.sandwich.datagen.timing

import com.sample.sandwich.datagen.model.TimeWindow
import org.springframework.stereotype.Component
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.concurrent.ThreadLocalRandom
import kotlin.math.abs

/**
 * Manages time distribution for events across a configured time window
 */
@Component
class TimeWindowManager {
    private val random = ThreadLocalRandom.current()
    private val zoneId = ZoneId.systemDefault()
    
    /**
     * Generate realistic timestamps distributed across the time window
     */
    fun generateTimestamps(timeWindow: TimeWindow, count: Int): List<Instant> {
        val startTime = timeWindow.getStartTime()
        val endTime = timeWindow.getEndTime()
        
        return when (timeWindow) {
            TimeWindow.DAILY -> generateDailyPattern(startTime, endTime, count)
            TimeWindow.WEEKLY -> generateWeeklyPattern(startTime, endTime, count)
            TimeWindow.MONTHLY -> generateMonthlyPattern(startTime, endTime, count)
        }
    }
    
    /**
     * Generate timestamps for a single day with realistic hourly patterns
     */
    private fun generateDailyPattern(startTime: Instant, endTime: Instant, count: Int): List<Instant> {
        val timestamps = mutableListOf<Instant>()
        val startDateTime = LocalDateTime.ofInstant(startTime, zoneId)
        
        // Distribute orders across business hours (6 AM - 10 PM)
        val businessHours = listOf(
            6 to 0.05,   // 6-7 AM: 5% of orders
            7 to 0.08,   // 7-8 AM: 8% of orders
            8 to 0.10,   // 8-9 AM: 10% of orders
            9 to 0.06,   // 9-10 AM: 6% of orders
            10 to 0.05,  // 10-11 AM: 5% of orders
            11 to 0.12,  // 11 AM-12 PM: 12% of orders (lunch rush starts)
            12 to 0.15,  // 12-1 PM: 15% of orders (peak lunch)
            13 to 0.10,  // 1-2 PM: 10% of orders (lunch rush ends)
            14 to 0.05,  // 2-3 PM: 5% of orders
            15 to 0.04,  // 3-4 PM: 4% of orders
            16 to 0.04,  // 4-5 PM: 4% of orders
            17 to 0.06,  // 5-6 PM: 6% of orders (dinner starts)
            18 to 0.08,  // 6-7 PM: 8% of orders (dinner rush)
            19 to 0.06,  // 7-8 PM: 6% of orders
            20 to 0.04,  // 8-9 PM: 4% of orders
            21 to 0.02   // 9-10 PM: 2% of orders
        )
        
        businessHours.forEach { (hour, percentage) ->
            val ordersInHour = (count * percentage).toInt()
            repeat(ordersInHour) {
                val minute = random.nextInt(0, 60)
                val second = random.nextInt(0, 60)
                val timestamp = startDateTime
                    .withHour(hour)
                    .withMinute(minute)
                    .withSecond(second)
                    .atZone(zoneId)
                    .toInstant()
                timestamps.add(timestamp)
            }
        }
        
        return timestamps.sorted()
    }
    
    /**
     * Generate timestamps for a week with day-of-week patterns
     */
    private fun generateWeeklyPattern(startTime: Instant, endTime: Instant, count: Int): List<Instant> {
        val timestamps = mutableListOf<Instant>()
        val startDateTime = LocalDateTime.ofInstant(startTime, zoneId)
        
        // Day of week distribution (Monday = 1, Sunday = 7)
        val dayDistribution = listOf(
            1 to 0.12,  // Monday: 12% (slower start)
            2 to 0.15,  // Tuesday: 15%
            3 to 0.16,  // Wednesday: 16% (mid-week peak)
            4 to 0.15,  // Thursday: 15%
            5 to 0.18,  // Friday: 18% (busy end of week)
            6 to 0.14,  // Saturday: 14% (weekend)
            7 to 0.10   // Sunday: 10% (quieter weekend day)
        )
        
        dayDistribution.forEachIndexed { dayOffset, (_, percentage) ->
            val ordersOnDay = (count * percentage).toInt()
            val dayStart = startDateTime.plusDays(dayOffset.toLong())
            
            // Use daily pattern for each day
            val dayTimestamps = generateDailyPattern(
                dayStart.atZone(zoneId).toInstant(),
                dayStart.plusDays(1).atZone(zoneId).toInstant(),
                ordersOnDay
            )
            timestamps.addAll(dayTimestamps)
        }
        
        return timestamps.sorted()
    }
    
    /**
     * Generate timestamps for a month with weekly and daily patterns
     */
    private fun generateMonthlyPattern(startTime: Instant, endTime: Instant, count: Int): List<Instant> {
        val timestamps = mutableListOf<Instant>()
        val startDateTime = LocalDateTime.ofInstant(startTime, zoneId)
        
        // Distribute across 4 weeks with slight variation
        val weekDistribution = listOf(
            0.24,  // Week 1: 24%
            0.26,  // Week 2: 26% (slightly busier)
            0.25,  // Week 3: 25%
            0.25   // Week 4: 25%
        )
        
        weekDistribution.forEachIndexed { weekIndex, percentage ->
            val ordersInWeek = (count * percentage).toInt()
            val weekStart = startDateTime.plusWeeks(weekIndex.toLong())
            
            // Use weekly pattern for each week
            val weekTimestamps = generateWeeklyPattern(
                weekStart.atZone(zoneId).toInstant(),
                weekStart.plusWeeks(1).atZone(zoneId).toInstant(),
                ordersInWeek
            )
            timestamps.addAll(weekTimestamps)
        }
        
        // Handle remaining days (if month is not exactly 4 weeks)
        val remainingDays = 30 - 28
        if (remainingDays > 0) {
            val remainingOrders = count - timestamps.size
            val lastWeekEnd = startDateTime.plusWeeks(4)
            
            repeat(remainingOrders) {
                val dayOffset = random.nextInt(0, remainingDays)
                val hour = random.nextInt(6, 22) // Business hours
                val minute = random.nextInt(0, 60)
                val second = random.nextInt(0, 60)
                
                val timestamp = lastWeekEnd
                    .plusDays(dayOffset.toLong())
                    .withHour(hour)
                    .withMinute(minute)
                    .withSecond(second)
                    .atZone(zoneId)
                    .toInstant()
                timestamps.add(timestamp)
            }
        }
        
        return timestamps.sorted()
    }
    
    /**
     * Generate a single random timestamp within the time window
     */
    fun generateRandomTimestamp(timeWindow: TimeWindow): Instant {
        val startTime = timeWindow.getStartTime()
        val endTime = timeWindow.getEndTime()
        
        val startEpoch = startTime.toEpochMilli()
        val endEpoch = endTime.toEpochMilli()
        val randomEpoch = startEpoch + abs(random.nextLong()) % (endEpoch - startEpoch)
        
        return Instant.ofEpochMilli(randomEpoch)
    }
    
    /**
     * Get a timestamp offset from a base time, respecting realistic patterns
     */
    fun getTimestampWithOffset(baseTime: Instant, offsetSeconds: Long): Instant {
        return baseTime.plusSeconds(offsetSeconds)
    }
    
    /**
     * Calculate realistic time between order creation and completion
     */
    fun calculateCompletionTime(orderCreatedAt: Instant, sandwichCount: Int): Instant {
        // Base time: 2-5 minutes per sandwich
        val baseMinutesPerSandwich = 2 + random.nextInt(4)
        val totalMinutes = baseMinutesPerSandwich * sandwichCount
        
        // Add some random variation (±30%)
        val variation = (totalMinutes * 0.3 * (random.nextDouble() - 0.5)).toLong()
        val finalMinutes = totalMinutes + variation
        
        return orderCreatedAt.plusSeconds(finalMinutes * 60)
    }
    
    /**
     * Calculate realistic time between sandwich creation and completion
     */
    fun calculateSandwichCompletionTime(sandwichCreatedAt: Instant, ingredientCount: Int): Instant {
        // Base time: 30 seconds + 10 seconds per ingredient
        val baseSeconds = 30L
        val perIngredientSeconds = 10L
        val totalSeconds = baseSeconds + (ingredientCount * perIngredientSeconds)
        
        // Add random variation (±20%)
        val variation = (totalSeconds * 0.2 * (random.nextDouble() - 0.5)).toLong()
        val finalSeconds = totalSeconds + variation
        
        return sandwichCreatedAt.plusSeconds(finalSeconds)
    }
    
    /**
     * Determine if an order should be cancelled based on time patterns
     * (Higher cancellation rate during rush hours due to long wait times)
     */
    fun shouldCancelOrder(orderCreatedAt: Instant, baseCancellationRate: Double): Boolean {
        val dateTime = LocalDateTime.ofInstant(orderCreatedAt, zoneId)
        val hour = dateTime.hour
        
        // Increase cancellation rate during rush hours
        val adjustedRate = when (hour) {
            in 11..14 -> baseCancellationRate * 1.5  // Lunch rush
            in 18..20 -> baseCancellationRate * 1.3  // Dinner rush
            else -> baseCancellationRate
        }
        
        return random.nextDouble() < adjustedRate
    }
    
    /**
     * Get a human-readable description of when an event occurred
     */
    fun getTimeDescription(timestamp: Instant): String {
        val dateTime = LocalDateTime.ofInstant(timestamp, zoneId)
        val dayOfWeek = dateTime.dayOfWeek
        val hour = dateTime.hour
        
        val timeOfDay = when (hour) {
            in 6..9 -> "morning"
            in 10..11 -> "late morning"
            in 12..14 -> "lunch time"
            in 15..17 -> "afternoon"
            in 18..20 -> "dinner time"
            in 21..23 -> "evening"
            else -> "night"
        }
        
        return "$dayOfWeek $timeOfDay"
    }
}

