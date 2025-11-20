package com.sample.sandwich.datagen.client

import com.fasterxml.jackson.databind.ObjectMapper
import com.sample.sandwich.datagen.config.DataGeneratorConfig
import org.slf4j.LoggerFactory
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.client.RestTemplate
import java.util.*

/**
 * Client for interacting with the Sandwich API
 */
@Component
class SandwichApiClient(
    private val restTemplate: RestTemplate,
    private val objectMapper: ObjectMapper
) {
    private val logger = LoggerFactory.getLogger(SandwichApiClient::class.java)
    private val baseUrl = "http://localhost:9090/api" // Default URL

    fun createSandwich(orderId: String, sandwichType: String): String? {
        return try {
            val request = mapOf(
                "orderId" to orderId,
                "sandwichType" to sandwichType
            )
            
            val response = postRequest("/sandwiches", request)
            val sandwichId = extractSandwichId(response)
            logger.debug("Created sandwich: $sandwichId for order: $orderId")
            sandwichId
        } catch (e: Exception) {
            logger.error("Failed to create sandwich for order $orderId: ${e.message}")
            null
        }
    }

    fun addBread(sandwichId: String, breadType: String): Boolean {
        return try {
            val request = mapOf("breadType" to breadType)
            postRequest("/sandwiches/$sandwichId/bread", request)
            logger.debug("Added bread $breadType to sandwich $sandwichId")
            true
        } catch (e: Exception) {
            logger.error("Failed to add bread to sandwich $sandwichId: ${e.message}")
            false
        }
    }

    fun addTurkey(sandwichId: String, slices: Int): Boolean {
        return addMeatIngredient(sandwichId, "turkey", mapOf("slices" to slices))
    }

    fun addHam(sandwichId: String, slices: Int): Boolean {
        return addMeatIngredient(sandwichId, "ham", mapOf("slices" to slices))
    }

    fun addRoastBeef(sandwichId: String, slices: Int): Boolean {
        return addMeatIngredient(sandwichId, "roast-beef", mapOf("slices" to slices))
    }

    fun addMeat(sandwichId: String, meatType: String, quantity: Int): Boolean {
        return addMeatIngredient(sandwichId, "meat", mapOf("meatType" to meatType, "quantity" to quantity))
    }

    fun addCheese(sandwichId: String, cheeseType: String, slices: Int): Boolean {
        return try {
            val request = mapOf("cheeseType" to cheeseType, "slices" to slices)
            postRequest("/sandwiches/$sandwichId/cheese", request)
            logger.debug("Added cheese $cheeseType to sandwich $sandwichId")
            true
        } catch (e: Exception) {
            logger.error("Failed to add cheese to sandwich $sandwichId: ${e.message}")
            false
        }
    }

    fun addVegetable(sandwichId: String, vegetableType: String, amount: String): Boolean {
        return try {
            val request = mapOf("amount" to amount)
            postRequest("/sandwiches/$sandwichId/$vegetableType", request)
            logger.debug("Added $vegetableType to sandwich $sandwichId")
            true
        } catch (e: Exception) {
            logger.error("Failed to add $vegetableType to sandwich $sandwichId: ${e.message}")
            false
        }
    }

    fun addCondiment(sandwichId: String, condimentType: String, condimentData: Map<String, Any>): Boolean {
        return try {
            postRequest("/sandwiches/$sandwichId/$condimentType", condimentData)
            logger.debug("Added $condimentType to sandwich $sandwichId")
            true
        } catch (e: Exception) {
            logger.error("Failed to add $condimentType to sandwich $sandwichId: ${e.message}")
            false
        }
    }

    fun completeSandwich(sandwichId: String, specialInstructions: String? = null): Boolean {
        return try {
            val request = mapOf("specialInstructions" to (specialInstructions ?: ""))
            postRequest("/sandwiches/$sandwichId/complete", request)
            logger.debug("Completed sandwich $sandwichId")
            true
        } catch (e: Exception) {
            logger.error("Failed to complete sandwich $sandwichId: ${e.message}")
            false
        }
    }

    fun cancelSandwich(sandwichId: String, reason: String): Boolean {
        return try {
            val request = mapOf("reason" to reason)
            postRequest("/sandwiches/$sandwichId/cancel", request)
            logger.debug("Cancelled sandwich $sandwichId with reason: $reason")
            true
        } catch (e: Exception) {
            logger.error("Failed to cancel sandwich $sandwichId: ${e.message}")
            false
        }
    }

    fun removeIngredient(sandwichId: String, ingredientType: String, ingredientName: String): Boolean {
        return try {
            val request = mapOf("ingredientType" to ingredientType, "ingredientName" to ingredientName)
            val headers = HttpHeaders().apply { contentType = MediaType.APPLICATION_JSON }
            val entity = HttpEntity(objectMapper.writeValueAsString(request), headers)
            
            restTemplate.exchange(
                "$baseUrl/sandwiches/$sandwichId/ingredients",
                HttpMethod.DELETE,
                entity,
                String::class.java
            )
            logger.debug("Removed ingredient $ingredientName from sandwich $sandwichId")
            true
        } catch (e: Exception) {
            logger.error("Failed to remove ingredient from sandwich $sandwichId: ${e.message}")
            false
        }
    }

    private fun addMeatIngredient(sandwichId: String, meatType: String, request: Map<String, Any>): Boolean {
        return try {
            postRequest("/sandwiches/$sandwichId/$meatType", request)
            logger.debug("Added $meatType to sandwich $sandwichId")
            true
        } catch (e: Exception) {
            logger.error("Failed to add $meatType to sandwich $sandwichId: ${e.message}")
            false
        }
    }

    private fun postRequest(endpoint: String, request: Map<String, Any>): String {
        val headers = HttpHeaders().apply { contentType = MediaType.APPLICATION_JSON }
        val entity = HttpEntity(objectMapper.writeValueAsString(request), headers)
        
        val response = restTemplate.postForEntity(
            "$baseUrl$endpoint",
            entity,
            String::class.java
        )
        
        return response.body ?: ""
    }

    private fun extractSandwichId(response: String): String? {
        return try {
            val responseMap = objectMapper.readValue(response, Map::class.java)
            responseMap["sandwichId"] as? String
        } catch (e: Exception) {
            logger.error("Failed to extract sandwich ID from response: $response")
            null
        }
    }
}
