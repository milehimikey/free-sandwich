package com.sample.sandwich.query

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant

@Document(collection = "sandwich_views")
data class SandwichView(
    @Id
    val sandwichId: String,
    val orderId: String,
    val sandwichType: String,
    val status: String,
    val ingredients: MutableList<IngredientView> = mutableListOf(),
    val specialInstructions: String? = null,
    val createdAt: Instant,
    val completedAt: Instant? = null,
    val cancelledAt: Instant? = null,
    val cancellationReason: String? = null
) {
    fun addIngredient(ingredient: IngredientView) {
        ingredients.add(ingredient)
    }

    fun removeIngredient(type: String, name: String) {
        ingredients.removeIf { it.type == type && it.name == name }
    }

    fun getBreadTypes(): List<String> {
        return ingredients.filter { it.type == "bread" }.map { it.name }
    }

    fun getMeats(): List<IngredientView> {
        return ingredients.filter { it.type == "meat" }
    }

    fun getCheeses(): List<IngredientView> {
        return ingredients.filter { it.type == "cheese" }
    }

    fun getVegetables(): List<IngredientView> {
        return ingredients.filter { it.type == "vegetable" }
    }

    fun getCondiments(): List<IngredientView> {
        return ingredients.filter { it.type == "condiment" }
    }

    fun getTotalIngredientCount(): Int {
        return ingredients.size
    }
}

data class IngredientView(
    val type: String,
    val name: String,
    val description: String,
    val addedAt: Instant = Instant.now()
)
