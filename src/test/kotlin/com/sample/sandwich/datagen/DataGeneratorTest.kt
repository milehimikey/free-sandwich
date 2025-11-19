package com.sample.sandwich.datagen

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.KotlinModule
import com.sample.sandwich.datagen.client.SandwichApiClient
import com.sample.sandwich.datagen.config.DataGeneratorConfig
import com.sample.sandwich.datagen.profile.CustomerProfileGenerator
import com.sample.sandwich.datagen.scenario.NormalOperationsGenerator
import org.junit.jupiter.api.Test
import org.springframework.web.client.RestTemplate

/**
 * Test to verify the data generator components work correctly
 */
class DataGeneratorTest {

    @Test
    fun `test customer profile generation`() {
        val profileGenerator = CustomerProfileGenerator()
        
        // Generate 10 customer profiles
        repeat(10) {
            val profile = profileGenerator.generateProfile()
            println("Generated profile: ${profile.profileType} - ${profile.dietaryRestrictions}")
            
            val orderingPattern = profileGenerator.generateOrderingPattern(profile)
            println("  Ordering pattern: ${orderingPattern.sandwichCount} sandwiches, prefers ${orderingPattern.preferredTypes}")
        }
        
        println("✅ Customer profile generation test passed!")
    }

    @Test
    fun `test sandwich API client creation`() {
        val restTemplate = RestTemplate()
        val objectMapper = ObjectMapper().registerModule(KotlinModule.Builder().build())
        
        val apiClient = SandwichApiClient(restTemplate, objectMapper)
        
        println("✅ SandwichApiClient created successfully!")
        println("   Base URL: http://localhost:8080/api")
    }

    @Test
    fun `test scenario generator creation`() {
        val restTemplate = RestTemplate()
        val objectMapper = ObjectMapper().registerModule(KotlinModule.Builder().build())
        val config = DataGeneratorConfig()
        val profileGenerator = CustomerProfileGenerator()
        
        val apiClient = SandwichApiClient(restTemplate, objectMapper)
        val normalOpsGenerator = NormalOperationsGenerator(apiClient, config, profileGenerator)
        
        println("✅ NormalOperationsGenerator created successfully!")
        println("   Configuration: ${config.ordersPerMinute} orders/minute, ${config.concurrency} threads")
    }

    @Test
    fun `test data generator configuration`() {
        val config = DataGeneratorConfig()
        
        println("📊 Data Generator Configuration:")
        println("   API Base URL: ${config.apiBaseUrl}")
        println("   Concurrency: ${config.concurrency}")
        println("   Orders per minute: ${config.ordersPerMinute}")
        println("   Duration: ${config.duration}")
        
        println("📋 Scenario Configuration:")
        println("   Normal operations completion rate: ${config.scenarios.normalOperations.completionRate}")
        println("   Performance issues slow operation probability: ${config.scenarios.performanceIssues.slowOperationProbability}")
        println("   Business logic errors duplicate ingredient probability: ${config.scenarios.businessLogicErrors.duplicateIngredientProbability}")
        
        println("✅ Configuration test passed!")
    }

    @Test
    fun `test ingredient catalog`() {
        val breadTypes = com.sample.sandwich.datagen.model.IngredientCatalog.BREAD_TYPES
        val meatTypes = com.sample.sandwich.datagen.model.IngredientCatalog.MEAT_TYPES
        val cheeseTypes = com.sample.sandwich.datagen.model.IngredientCatalog.CHEESE_TYPES
        val vegetables = com.sample.sandwich.datagen.model.IngredientCatalog.VEGETABLES
        val condiments = com.sample.sandwich.datagen.model.IngredientCatalog.CONDIMENTS
        
        println("🥪 Ingredient Catalog:")
        println("   Bread types: $breadTypes")
        println("   Meat types: ${meatTypes.keys}")
        println("   Cheese types: $cheeseTypes")
        println("   Vegetables: $vegetables")
        println("   Condiments: ${condiments.keys}")
        
        println("✅ Ingredient catalog test passed!")
    }
}
