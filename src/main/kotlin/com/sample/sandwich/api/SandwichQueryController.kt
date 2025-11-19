package com.sample.sandwich.api

import com.sample.sandwich.query.SandwichView
import com.sample.sandwich.query.SandwichViewRepository
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.time.Instant

@RestController
@RequestMapping("/api/sandwiches")
@CrossOrigin(origins = ["*"])
class SandwichQueryController(
    private val sandwichViewRepository: SandwichViewRepository
) {

    @GetMapping("/{sandwichId}")
    fun getSandwich(@PathVariable sandwichId: String): ResponseEntity<SandwichView> {
        return sandwichViewRepository.findById(sandwichId)
            .map { ResponseEntity.ok(it) }
            .orElse(ResponseEntity.notFound().build())
    }

    @GetMapping
    fun getAllSandwiches(): ResponseEntity<List<SandwichView>> {
        return ResponseEntity.ok(sandwichViewRepository.findAll())
    }

    @GetMapping("/order/{orderId}")
    fun getSandwichesByOrder(@PathVariable orderId: String): ResponseEntity<List<SandwichView>> {
        return ResponseEntity.ok(sandwichViewRepository.findByOrderId(orderId))
    }

    @GetMapping("/status/{status}")
    fun getSandwichesByStatus(@PathVariable status: String): ResponseEntity<List<SandwichView>> {
        return ResponseEntity.ok(sandwichViewRepository.findByStatus(status.uppercase()))
    }

    @GetMapping("/active")
    fun getActiveSandwiches(): ResponseEntity<List<SandwichView>> {
        return ResponseEntity.ok(sandwichViewRepository.findActiveSandwiches())
    }

    @GetMapping("/ingredient/type/{ingredientType}")
    fun getSandwichesByIngredientType(@PathVariable ingredientType: String): ResponseEntity<List<SandwichView>> {
        return ResponseEntity.ok(sandwichViewRepository.findByIngredientType(ingredientType))
    }

    @GetMapping("/ingredient/name/{ingredientName}")
    fun getSandwichesByIngredientName(@PathVariable ingredientName: String): ResponseEntity<List<SandwichView>> {
        return ResponseEntity.ok(sandwichViewRepository.findByIngredientName(ingredientName))
    }

    @GetMapping("/order/{orderId}/status/{status}")
    fun getSandwichesByOrderAndStatus(
        @PathVariable orderId: String,
        @PathVariable status: String
    ): ResponseEntity<List<SandwichView>> {
        return ResponseEntity.ok(sandwichViewRepository.findByOrderIdAndStatus(orderId, status.uppercase()))
    }

    @GetMapping("/created-between")
    fun getSandwichesCreatedBetween(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) startDate: Instant,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) endDate: Instant
    ): ResponseEntity<List<SandwichView>> {
        return ResponseEntity.ok(sandwichViewRepository.findByCreatedAtBetween(startDate, endDate))
    }

    @GetMapping("/{sandwichId}/summary")
    fun getSandwichSummary(@PathVariable sandwichId: String): ResponseEntity<SandwichSummary> {
        return sandwichViewRepository.findById(sandwichId)
            .map { sandwich ->
                val summary = SandwichSummary(
                    sandwichId = sandwich.sandwichId,
                    orderId = sandwich.orderId,
                    sandwichType = sandwich.sandwichType,
                    status = sandwich.status,
                    totalIngredients = sandwich.getTotalIngredientCount(),
                    breadTypes = sandwich.getBreadTypes(),
                    meatCount = sandwich.getMeats().size,
                    cheeseCount = sandwich.getCheeses().size,
                    vegetableCount = sandwich.getVegetables().size,
                    condimentCount = sandwich.getCondiments().size,
                    createdAt = sandwich.createdAt,
                    completedAt = sandwich.completedAt,
                    specialInstructions = sandwich.specialInstructions
                )
                ResponseEntity.ok(summary)
            }
            .orElse(ResponseEntity.notFound().build())
    }

    @GetMapping("/{sandwichId}/ingredients")
    fun getSandwichIngredients(@PathVariable sandwichId: String): ResponseEntity<SandwichIngredientsResponse> {
        return sandwichViewRepository.findById(sandwichId)
            .map { sandwich ->
                val response = SandwichIngredientsResponse(
                    sandwichId = sandwich.sandwichId,
                    bread = sandwich.getBreadTypes(),
                    meats = sandwich.getMeats().map { "${it.description}" },
                    cheeses = sandwich.getCheeses().map { "${it.description}" },
                    vegetables = sandwich.getVegetables().map { "${it.description}" },
                    condiments = sandwich.getCondiments().map { "${it.description}" }
                )
                ResponseEntity.ok(response)
            }
            .orElse(ResponseEntity.notFound().build())
    }
}

// Response DTOs
data class SandwichSummary(
    val sandwichId: String,
    val orderId: String,
    val sandwichType: String,
    val status: String,
    val totalIngredients: Int,
    val breadTypes: List<String>,
    val meatCount: Int,
    val cheeseCount: Int,
    val vegetableCount: Int,
    val condimentCount: Int,
    val createdAt: Instant,
    val completedAt: Instant?,
    val specialInstructions: String?
)

data class SandwichIngredientsResponse(
    val sandwichId: String,
    val bread: List<String>,
    val meats: List<String>,
    val cheeses: List<String>,
    val vegetables: List<String>,
    val condiments: List<String>
)
