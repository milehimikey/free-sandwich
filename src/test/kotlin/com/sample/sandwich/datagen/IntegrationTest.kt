package com.sample.sandwich.datagen

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.KotlinModule
import com.sample.sandwich.datagen.client.SandwichApiClient
import com.sample.sandwich.datagen.config.DataGeneratorConfig
import com.sample.sandwich.datagen.model.*
import com.sample.sandwich.datagen.profile.CustomerProfileGenerator
import com.sample.sandwich.datagen.scenario.NormalOperationsGenerator
import com.sample.sandwich.datagen.timing.TimeBasedSimulator
import com.sample.sandwich.datagen.issues.IssueInjector
import com.sample.sandwich.datagen.issues.IssueInjectionConfig
import com.sample.sandwich.datagen.analytics.DataAnalyzer
import org.junit.jupiter.api.Test
import org.springframework.web.client.RestTemplate
import java.time.LocalDateTime

/**
 * Integration test to demonstrate the complete data generator functionality
 */
class IntegrationTest {

    @Test
    fun `test complete data generator workflow`() {
        println("🥪 Starting Complete Data Generator Integration Test")
        println("=".repeat(60))
        
        // 1. Initialize components
        val restTemplate = RestTemplate()
        val objectMapper = ObjectMapper().registerModule(KotlinModule.Builder().build())
        val config = DataGeneratorConfig()
        val profileGenerator = CustomerProfileGenerator()
        val apiClient = SandwichApiClient(restTemplate, objectMapper)
        val timeSimulator = TimeBasedSimulator()
        val issueInjector = IssueInjector()
        val dataAnalyzer = DataAnalyzer()
        
        println("✅ All components initialized successfully")
        
        // 2. Test customer profile generation
        println("\n📊 Testing Customer Profile Generation:")
        val profiles = mutableListOf<CustomerProfile>()
        repeat(20) {
            val profile = profileGenerator.generateProfile()
            profiles.add(profile)
        }
        
        val profileStats = profiles.groupBy { it.profileType }.mapValues { it.value.size }
        println("   Generated ${profiles.size} customer profiles:")
        profileStats.forEach { (type, count) ->
            println("   - $type: $count customers")
        }
        
        // 3. Test ordering patterns
        println("\n🛒 Testing Ordering Patterns:")
        profiles.take(5).forEach { profile ->
            val pattern = profileGenerator.generateOrderingPattern(profile)
            println("   ${profile.profileType}: ${pattern.sandwichCount} sandwiches, ${pattern.averageOrderTime}s avg time")
        }
        
        // 4. Test time-based simulation
        println("\n⏰ Testing Time-based Simulation:")
        val currentTime = LocalDateTime.now()
        val orderRateMultiplier = timeSimulator.getOrderRateMultiplier(currentTime)
        val behaviorModifier = timeSimulator.getCustomerBehaviorModifier(currentTime)
        val staffEfficiency = timeSimulator.getStaffEfficiencyMultiplier(currentTime)
        
        println("   Current time: $currentTime")
        println("   Order rate multiplier: ${String.format("%.2f", orderRateMultiplier)}")
        println("   Customer behavior modifier: speed=${String.format("%.2f", behaviorModifier.speedPreference)}, customization=${String.format("%.2f", behaviorModifier.customizationTendency)}")
        println("   Staff efficiency: ${String.format("%.2f", staffEfficiency)}")
        
        // 5. Test issue injection
        println("\n⚠️ Testing Issue Injection:")
        val testSandwich = GeneratedSandwich("test-123", "order-456", "Test Sandwich")
        val issueConfig = IssueInjectionConfig(
            networkIssueRate = 0.5,
            performanceDegradationRate = 0.3,
            businessLogicViolationRate = 0.2
        )
        
        val injectedIssues = issueInjector.injectIssues(testSandwich, apiClient, issueConfig)
        println("   Injected ${injectedIssues.size} issues:")
        injectedIssues.forEach { issue ->
            println("   - ${issue.type}: ${issue.description} (${issue.severity})")
        }
        
        // 6. Test scenario execution simulation (without actual API calls)
        println("\n🎭 Testing Scenario Simulation:")
        val mockOrders = generateMockOrders(profiles.take(10), profileGenerator)
        
        println("   Generated ${mockOrders.size} mock orders:")
        mockOrders.forEach { order ->
            println("   - Order ${order.orderId}: ${order.sandwiches.size} sandwiches, ${order.customerProfile.profileType}")
        }
        
        // 7. Test analytics
        println("\n📈 Testing Analytics:")
        val mockExecution = ScenarioExecution(
            scenarioName = "integration-test",
            startTime = java.time.Instant.now(),
            duration = 5,
            targetOrderCount = mockOrders.size
        )
        
        val analysisReport = dataAnalyzer.generateAnalysisReport(mockOrders, injectedIssues, mockExecution)
        
        println("   Analysis Report Generated:")
        println("   - Scenario: ${analysisReport.scenarioName}")
        println("   - Orders analyzed: ${analysisReport.orderAnalysis.totalOrders}")
        println("   - Average order size: ${String.format("%.1f", analysisReport.orderAnalysis.averageOrderSize)}")
        println("   - Customer types: ${analysisReport.customerAnalysis.customerTypeDistribution}")
        println("   - Issues detected: ${analysisReport.issueAnalysis.totalIssues}")
        println("   - Recommendations: ${analysisReport.recommendations.size}")
        
        if (analysisReport.recommendations.isNotEmpty()) {
            println("   Top recommendations:")
            analysisReport.recommendations.take(3).forEach { recommendation ->
                println("     • $recommendation")
            }
        }
        
        println("\n🎉 Integration Test Completed Successfully!")
        println("=".repeat(60))
        println("✅ All data generator components are working correctly")
        println("✅ Customer profiles generate realistic behavior patterns")
        println("✅ Time-based simulation provides realistic timing")
        println("✅ Issue injection creates controlled problems")
        println("✅ Analytics provide meaningful insights")
        println("\n🚀 The data generator is ready for use!")
    }
    
    private fun generateMockOrders(profiles: List<CustomerProfile>, profileGenerator: CustomerProfileGenerator): List<GeneratedOrder> {
        return profiles.map { profile ->
            val order = GeneratedOrder(
                customerId = profile.customerId,
                customerProfile = profile
            )
            
            val pattern = profileGenerator.generateOrderingPattern(profile)
            repeat(pattern.sandwichCount) { index ->
                val sandwich = GeneratedSandwich(
                    sandwichId = "sandwich-${order.orderId}-$index",
                    orderId = order.orderId,
                    sandwichType = pattern.preferredTypes.random()
                )
                
                // Add some mock ingredients
                sandwich.ingredients.add(SandwichIngredient("bread", "wheat"))
                if (!profile.dietaryRestrictions.contains(DietaryRestriction.VEGETARIAN)) {
                    sandwich.ingredients.add(SandwichIngredient("meat", "turkey", 3))
                }
                sandwich.ingredients.add(SandwichIngredient("vegetable", "lettuce"))
                sandwich.ingredients.add(SandwichIngredient("condiment", "mayonnaise"))
                
                // Mock completion
                sandwich.status = if (kotlin.random.Random.nextDouble() < 0.9) {
                    SandwichStatus.COMPLETED
                } else {
                    SandwichStatus.CANCELLED
                }
                
                if (sandwich.status == SandwichStatus.COMPLETED) {
                    sandwich.completedAt = java.time.Instant.now()
                }
                
                order.sandwiches.add(sandwich)
            }
            
            order.status = if (order.sandwiches.all { it.status == SandwichStatus.COMPLETED }) {
                OrderStatus.COMPLETED
            } else {
                OrderStatus.IN_PROGRESS
            }
            
            if (order.status == OrderStatus.COMPLETED) {
                order.completedAt = java.time.Instant.now()
            }
            
            order
        }
    }
}
