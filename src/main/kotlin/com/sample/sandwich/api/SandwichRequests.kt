package com.sample.sandwich.api

// Request DTOs
data class CreateSandwichRequest(
    val orderId: String,
    val sandwichType: String? = null
)

data class CreateSandwichResponse(
    val sandwichId: String,
    val message: String
)

data class AddBreadRequest(
    val breadType: String
)

data class AddMeatRequest(
    val meatType: String,
    val quantity: Int? = null
)

data class AddTurkeyRequest(
    val slices: Int? = null
)

data class AddHamRequest(
    val slices: Int? = null
)

data class AddRoastBeefRequest(
    val slices: Int? = null
)

data class AddCheeseRequest(
    val cheeseType: String,
    val slices: Int? = null
)

data class AddVegetableRequest(
    val vegetableType: String,
    val quantity: String? = null
)

data class AddLettuceRequest(
    val amount: String? = null
)

data class AddTomatoRequest(
    val slices: Int? = null
)

data class AddOnionRequest(
    val amount: String? = null
)

data class AddPicklesRequest(
    val amount: String? = null
)

data class AddCondimentRequest(
    val condimentType: String,
    val amount: String? = null
)

data class AddMustardRequest(
    val mustardType: String? = null,
    val amount: String? = null
)

data class AddMayonnaiseRequest(
    val amount: String? = null
)

data class AddKetchupRequest(
    val amount: String? = null
)

data class AddHotSauceRequest(
    val sauceType: String? = null,
    val amount: String? = null
)

data class CompleteSandwichRequest(
    val specialInstructions: String? = null
)

data class CancelSandwichRequest(
    val reason: String
)

data class RemoveIngredientRequest(
    val ingredientType: String,
    val ingredientName: String
)
