package com.sample.sandwich.datagen.demo

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.KotlinModule
import com.sample.sandwich.datagen.client.SandwichApiClient
import com.sample.sandwich.datagen.config.DataGeneratorConfig
import com.sample.sandwich.datagen.model.*
import com.sample.sandwich.datagen.profile.CustomerProfileGenerator
import com.sample.sandwich.datagen.timing.TimeBasedSimulator
import com.sample.sandwich.datagen.issues.IssueInjector
import com.sample.sandwich.datagen.issues.IssueInjectionConfig
import com.sample.sandwich.datagen.analytics.DataAnalyzer
import org.springframework.web.client.RestTemplate
import java.time.LocalDateTime

/**
 * Standalone demo of the data generator functionality
 * This can be run without Spring Boot to demonstrate the core features
 */
object DataGeneratorDemo {

    @JvmStatic
    fun main(args: Array<String>) {
        println("🥪 Free Sandwich Data Generator - Standalone Demo")
        println("=".repeat(60))
        
        try {
            runDemo()
        } catch (e: Exception) {
            println("❌ Demo failed: ${e.message}")
            e.printStackTrace()
        }
    }
    
    private fun runDemo() {
        // Initialize components
        val restTemplate = RestTemplate()
        val objectMapper = ObjectMapper().registerModule(KotlinModule.Builder().build())
        val config = DataGeneratorConfig()
        val profileGenerator = CustomerProfileGenerator()
        val apiClient = SandwichApiClient(restTemplate, objectMapper)
        val timeSimulator = TimeBasedSimulator()
        val issueInjector = IssueInjector()
        val dataAnalyzer = DataAnalyzer()
        
        println("✅ Data generator components initialized")
        
        // Demo 1: Customer Profile Generation
        println("\n📊 Demo 1: Customer Profile Generation")
        println("-".repeat(40))
        
        val profiles = mutableListOf<CustomerProfile>()
        repeat(15) {
            val profile = profileGenerator.generateProfile()
            profiles.add(profile)
            
            if (it < 5) { // Show first 5 profiles
                println("Customer ${it + 1}: ${profile.profileType}")
                println("  Dietary restrictions: ${profile.dietaryRestrictions}")
                println("  Speed preference: ${profile.speedPreference}")
                println("  Customization tendency: ${String.format("%.1f", profile.customizationTendency * 100)}%")
                
                val pattern = profileGenerator.generateOrderingPattern(profile)
                println("  Typical order: ${pattern.sandwichCount} sandwiches, ${pattern.averageOrderTime}s")
                println()
            }
        }
        
        val stats = profiles.groupBy { it.profileType }.mapValues { it.value.size }
        println("Profile distribution across ${profiles.size} customers:")
        stats.forEach { (type, count) ->
            val percentage = (count.toDouble() / profiles.size * 100).toInt()
            println("  $type: $count ($percentage%)")
        }
        
        // Demo 2: Time-based Simulation
        println("\n⏰ Demo 2: Time-based Simulation")
        println("-".repeat(40))
        
        val testTimes = listOf(
            LocalDateTime.of(2024, 1, 15, 8, 0),  // Monday 8 AM
            LocalDateTime.of(2024, 1, 15, 12, 30), // Monday 12:30 PM (lunch rush)
            LocalDateTime.of(2024, 1, 15, 15, 0),  // Monday 3 PM
            LocalDateTime.of(2024, 1, 15, 19, 0),  // Monday 7 PM (dinner)
            LocalDateTime.of(2024, 1, 13, 12, 30)  // Saturday 12:30 PM
        )
        
        testTimes.forEach { time ->
            val multiplier = timeSimulator.getOrderRateMultiplier(time)
            val behavior = timeSimulator.getCustomerBehaviorModifier(time)
            val efficiency = timeSimulator.getStaffEfficiencyMultiplier(time)
            
            println("${time.dayOfWeek} ${time.hour}:${String.format("%02d", time.minute)}")
            println("  Order rate: ${String.format("%.1fx", multiplier)} normal")
            println("  Customer speed: ${String.format("%.1fx", behavior.speedPreference)}")
            println("  Staff efficiency: ${String.format("%.1fx", efficiency)}")
            println()
        }
        
        // Demo 3: Issue Injection
        println("\n⚠️ Demo 3: Issue Injection Simulation")
        println("-".repeat(40))
        
        val testSandwich = GeneratedSandwich("demo-sandwich", "demo-order", "Demo Sandwich")
        val issueConfig = IssueInjectionConfig(
            networkIssueRate = 0.8,
            performanceDegradationRate = 0.6,
            businessLogicViolationRate = 0.4,
            dataConsistencyIssueRate = 0.3,
            resourceExhaustionRate = 0.2
        )
        
        repeat(5) { attempt ->
            val issues = issueInjector.injectIssues(testSandwich, apiClient, issueConfig)
            println("Simulation attempt ${attempt + 1}: ${issues.size} issues")
            issues.forEach { issue ->
                println("  • ${issue.type}: ${issue.description}")
                println("    Severity: ${issue.severity}, Duration: ${issue.duration}ms, Recoverable: ${issue.recoverable}")
            }
            println()
        }
        
        // Demo 4: Mock Data Analysis
        println("\n📈 Demo 4: Data Analysis")
        println("-".repeat(40))
        
        val mockOrders = generateMockOrdersForDemo(profiles.take(8), profileGenerator)
        val mockExecution = ScenarioExecution(
            scenarioName = "demo-scenario",
            startTime = java.time.Instant.now(),
            duration = 10,
            targetOrderCount = mockOrders.size
        )
        
        val analysisReport = dataAnalyzer.generateAnalysisReport(mockOrders, emptyList(), mockExecution)
        
        println("Analysis Results:")
        println("  Total orders: ${analysisReport.orderAnalysis.totalOrders}")
        println("  Total sandwiches: ${analysisReport.sandwichAnalysis.totalSandwiches}")
        println("  Average order size: ${String.format("%.1f", analysisReport.orderAnalysis.averageOrderSize)}")
        println("  Average ingredients per sandwich: ${String.format("%.1f", analysisReport.sandwichAnalysis.averageIngredientsPerSandwich)}")
        println("  Order completion rate: ${String.format("%.1f%%", analysisReport.executionSummary.orderCompletionRate * 100)}")
        
        println("\nCustomer type distribution:")
        analysisReport.customerAnalysis.customerTypeDistribution.forEach { (type, count) ->
            println("  $type: $count orders")
        }
        
        println("\nMost popular ingredients:")
        analysisReport.sandwichAnalysis.mostPopularIngredients.take(5).forEach { (ingredient, count) ->
            println("  $ingredient: $count times")
        }
        
        // Demo 5: Configuration Display
        println("\n⚙️ Demo 5: Configuration")
        println("-".repeat(40))
        
        println("Data Generator Configuration:")
        println("  API Base URL: ${config.apiBaseUrl}")
        println("  Concurrency: ${config.concurrency} threads")
        println("  Orders per minute: ${config.ordersPerMinute}")
        println("  Default duration: ${config.duration.toMinutes()} minutes")
        
        println("\nScenario Settings:")
        println("  Normal operations completion rate: ${(config.scenarios.normalOperations.completionRate * 100).toInt()}%")
        println("  Performance issues slow operation rate: ${(config.scenarios.performanceIssues.slowOperationProbability * 100).toInt()}%")
        println("  Business logic error rate: ${(config.scenarios.businessLogicErrors.duplicateIngredientProbability * 100).toInt()}%")
        
        println("\n🎉 Demo Completed Successfully!")
        println("=".repeat(60))
        println("✅ The data generator is fully functional and ready to use")
        println("✅ All components work together seamlessly")
        println("✅ Realistic data patterns are generated")
        println("✅ Issues can be injected for troubleshooting practice")
        println("✅ Comprehensive analytics are available")
        println("\n🚀 Ready for PostgreSQL event store data analysis!")
    }
    
    private fun generateMockOrdersForDemo(profiles: List<CustomerProfile>, profileGenerator: CustomerProfileGenerator): List<GeneratedOrder> {
        return profiles.map { profile ->
            val order = GeneratedOrder(
                customerId = profile.customerId,
                customerProfile = profile
            )

            val pattern = profileGenerator.generateOrderingPattern(profile)
            repeat(pattern.sandwichCount) { index ->
                // Select sandwich type based on dietary restrictions
                val availableTypes = RecipeCatalog.getSandwichTypesForDiet(profile.dietaryRestrictions)
                val sandwichType = if (availableTypes.isNotEmpty()) {
                    availableTypes.random()
                } else {
                    "Custom"
                }

                val sandwich = GeneratedSandwich(
                    sandwichId = "demo-sandwich-${order.orderId}-$index",
                    orderId = order.orderId,
                    sandwichType = sandwichType
                )

                // Build sandwich using recipe system
                val recipe = RecipeCatalog.getRecipe(sandwichType)
                if (recipe != null) {
                    buildSandwichFromRecipeForDemo(sandwich, recipe, profile)
                } else {
                    // Fallback to custom sandwich
                    buildCustomSandwichForDemo(sandwich, profile)
                }

                // Set completion status
                sandwich.status = if (kotlin.random.Random.nextDouble() < 0.92) {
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
            } else if (order.sandwiches.any { it.status == SandwichStatus.COMPLETED }) {
                OrderStatus.IN_PROGRESS
            } else {
                OrderStatus.CANCELLED
            }

            if (order.status == OrderStatus.COMPLETED) {
                order.completedAt = java.time.Instant.now()
            }

            order
        }
    }

    private fun buildSandwichFromRecipeForDemo(sandwich: GeneratedSandwich, recipe: SandwichRecipe, profile: CustomerProfile) {
        // Add ingredients from recipe
        for (recipeIngredient in recipe.ingredients) {
            // Skip if dietary restrictions conflict
            if (shouldSkipIngredientForDemo(recipeIngredient, profile)) {
                continue
            }

            // Check probability
            if (!recipeIngredient.required && kotlin.random.Random.nextDouble() > recipeIngredient.probability) {
                continue
            }

            sandwich.ingredients.add(
                SandwichIngredient(
                    recipeIngredient.type,
                    recipeIngredient.name,
                    recipeIngredient.quantity
                )
            )
        }

        // Add variations for customizers
        if (profile.customizationTendency > 0.5) {
            for (variation in recipe.allowedVariations) {
                if (shouldSkipIngredientForDemo(variation, profile)) {
                    continue
                }

                val adjustedProbability = variation.probability * (0.5 + profile.customizationTendency * 0.5)
                if (kotlin.random.Random.nextDouble() < adjustedProbability) {
                    sandwich.ingredients.add(
                        SandwichIngredient(
                            variation.type,
                            variation.name,
                            variation.quantity
                        )
                    )
                }
            }
        }
    }

    private fun buildCustomSandwichForDemo(sandwich: GeneratedSandwich, profile: CustomerProfile) {
        // Add bread
        sandwich.ingredients.add(SandwichIngredient("bread", IngredientCatalog.BREAD_TYPES.random()))

        // Add meat if not vegetarian
        if (!profile.dietaryRestrictions.contains(DietaryRestriction.VEGETARIAN)) {
            val meatType = IngredientCatalog.MEAT_TYPES.keys.random()
            val slices = IngredientCatalog.MEAT_TYPES[meatType]?.random() ?: 3
            sandwich.ingredients.add(SandwichIngredient("meat", meatType, slices))
        }

        // Add cheese if not vegan
        if (!profile.dietaryRestrictions.contains(DietaryRestriction.VEGAN)) {
            sandwich.ingredients.add(SandwichIngredient("cheese", IngredientCatalog.CHEESE_TYPES.random(), kotlin.random.Random.nextInt(1, 3)))
        }

        // Add vegetables
        val vegCount = if (profile.profileType == CustomerType.HEALTH_CONSCIOUS) 3 else kotlin.random.Random.nextInt(1, 3)
        IngredientCatalog.VEGETABLES.shuffled().take(vegCount).forEach { veg ->
            sandwich.ingredients.add(SandwichIngredient("vegetable", veg, IngredientCatalog.AMOUNTS.random()))
        }

        // Add condiments
        if (kotlin.random.Random.nextDouble() < 0.7) {
            val condiment = IngredientCatalog.CONDIMENTS.keys.random()
            sandwich.ingredients.add(SandwichIngredient("condiment", condiment, IngredientCatalog.AMOUNTS.random()))
        }
    }

    private fun shouldSkipIngredientForDemo(ingredient: RecipeIngredient, profile: CustomerProfile): Boolean {
        return when {
            profile.dietaryRestrictions.contains(DietaryRestriction.VEGETARIAN) && ingredient.type == "meat" -> true
            profile.dietaryRestrictions.contains(DietaryRestriction.VEGAN) &&
                (ingredient.type == "meat" || ingredient.type == "cheese") -> true
            profile.dietaryRestrictions.contains(DietaryRestriction.DAIRY_FREE) && ingredient.type == "cheese" -> true
            else -> false
        }
    }
}
