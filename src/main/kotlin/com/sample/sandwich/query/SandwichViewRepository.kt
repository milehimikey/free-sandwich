package com.sample.sandwich.query

import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.data.mongodb.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface SandwichViewRepository : MongoRepository<SandwichView, String> {
    
    fun findByOrderId(orderId: String): List<SandwichView>
    
    fun findByStatus(status: String): List<SandwichView>
    
    @Query("{ 'ingredients.type': ?0 }")
    fun findByIngredientType(ingredientType: String): List<SandwichView>
    
    @Query("{ 'ingredients.name': ?0 }")
    fun findByIngredientName(ingredientName: String): List<SandwichView>
    
    @Query("{ 'orderId': ?0, 'status': ?1 }")
    fun findByOrderIdAndStatus(orderId: String, status: String): List<SandwichView>
    
    @Query("{ 'status': { \$in: ['CREATED', 'IN_PROGRESS'] } }")
    fun findActiveSandwiches(): List<SandwichView>
    
    @Query("{ 'createdAt': { \$gte: ?0, \$lte: ?1 } }")
    fun findByCreatedAtBetween(startDate: java.time.Instant, endDate: java.time.Instant): List<SandwichView>
}
