package com.sample.sandwich.event

import java.time.Instant

// Base event interface for sandwich events
interface SandwichEvent {
    val sandwichId: String
    val timestamp: Instant
}

// Event when a sandwich is created
data class SandwichCreated(
    override val sandwichId: String,
    val orderId: String,
    val sandwichType: String,
    override val timestamp: Instant = Instant.now()
) : SandwichEvent

// Events for adding ingredients
data class BreadAdded(
    override val sandwichId: String,
    val breadType: String,
    override val timestamp: Instant = Instant.now()
) : SandwichEvent

data class MeatAdded(
    override val sandwichId: String,
    val meatType: String,
    val quantity: Int,
    override val timestamp: Instant = Instant.now()
) : SandwichEvent

data class TurkeyAdded(
    override val sandwichId: String,
    val slices: Int,
    override val timestamp: Instant = Instant.now()
) : SandwichEvent

data class HamAdded(
    override val sandwichId: String,
    val slices: Int,
    override val timestamp: Instant = Instant.now()
) : SandwichEvent

data class RoastBeefAdded(
    override val sandwichId: String,
    val slices: Int,
    override val timestamp: Instant = Instant.now()
) : SandwichEvent

data class CheeseAdded(
    override val sandwichId: String,
    val cheeseType: String,
    val slices: Int,
    override val timestamp: Instant = Instant.now()
) : SandwichEvent

data class VegetableAdded(
    override val sandwichId: String,
    val vegetableType: String,
    val quantity: String,
    override val timestamp: Instant = Instant.now()
) : SandwichEvent

data class LettuceAdded(
    override val sandwichId: String,
    val amount: String,
    override val timestamp: Instant = Instant.now()
) : SandwichEvent

data class TomatoAdded(
    override val sandwichId: String,
    val slices: Int,
    override val timestamp: Instant = Instant.now()
) : SandwichEvent

data class OnionAdded(
    override val sandwichId: String,
    val amount: String,
    override val timestamp: Instant = Instant.now()
) : SandwichEvent

data class PicklesAdded(
    override val sandwichId: String,
    val amount: String,
    override val timestamp: Instant = Instant.now()
) : SandwichEvent

// Events for adding condiments
data class CondimentAdded(
    override val sandwichId: String,
    val condimentType: String,
    val amount: String,
    override val timestamp: Instant = Instant.now()
) : SandwichEvent

data class MustardAdded(
    override val sandwichId: String,
    val mustardType: String,
    val amount: String,
    override val timestamp: Instant = Instant.now()
) : SandwichEvent

data class MayonnaiseAdded(
    override val sandwichId: String,
    val amount: String,
    override val timestamp: Instant = Instant.now()
) : SandwichEvent

data class KetchupAdded(
    override val sandwichId: String,
    val amount: String,
    override val timestamp: Instant = Instant.now()
) : SandwichEvent

data class HotSauceAdded(
    override val sandwichId: String,
    val sauceType: String,
    val amount: String,
    override val timestamp: Instant = Instant.now()
) : SandwichEvent

// Events for sandwich completion
data class SandwichCompleted(
    override val sandwichId: String,
    val specialInstructions: String?,
    override val timestamp: Instant = Instant.now()
) : SandwichEvent

data class SandwichCancelled(
    override val sandwichId: String,
    val reason: String,
    override val timestamp: Instant = Instant.now()
) : SandwichEvent

// Event for removing ingredients
data class IngredientRemoved(
    override val sandwichId: String,
    val ingredientType: String,
    val ingredientName: String,
    override val timestamp: Instant = Instant.now()
) : SandwichEvent
