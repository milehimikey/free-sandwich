package com.sample.sandwich.command

import org.axonframework.modelling.command.TargetAggregateIdentifier
import java.util.*

// Base command interface for sandwich operations
interface SandwichCommand {
    @get:TargetAggregateIdentifier
    val sandwichId: String
}

// Command to create a new sandwich
data class CreateSandwich(
    override val sandwichId: String = UUID.randomUUID().toString(),
    val orderId: String,
    val sandwichType: String = "Custom"
) : SandwichCommand

// Commands for adding ingredients
data class AddBread(
    override val sandwichId: String,
    val breadType: String
) : SandwichCommand

data class AddMeat(
    override val sandwichId: String,
    val meatType: String,
    val quantity: Int = 1
) : SandwichCommand

data class AddTurkey(
    override val sandwichId: String,
    val slices: Int = 3
) : SandwichCommand

data class AddHam(
    override val sandwichId: String,
    val slices: Int = 3
) : SandwichCommand

data class AddRoastBeef(
    override val sandwichId: String,
    val slices: Int = 3
) : SandwichCommand

data class AddCheese(
    override val sandwichId: String,
    val cheeseType: String,
    val slices: Int = 2
) : SandwichCommand

data class AddVegetable(
    override val sandwichId: String,
    val vegetableType: String,
    val quantity: String = "regular"
) : SandwichCommand

data class AddLettuce(
    override val sandwichId: String,
    val amount: String = "regular"
) : SandwichCommand

data class AddTomato(
    override val sandwichId: String,
    val slices: Int = 3
) : SandwichCommand

data class AddOnion(
    override val sandwichId: String,
    val amount: String = "regular"
) : SandwichCommand

data class AddPickles(
    override val sandwichId: String,
    val amount: String = "regular"
) : SandwichCommand

// Commands for adding condiments
data class AddCondiment(
    override val sandwichId: String,
    val condimentType: String,
    val amount: String = "regular"
) : SandwichCommand

data class AddMustard(
    override val sandwichId: String,
    val mustardType: String = "yellow",
    val amount: String = "regular"
) : SandwichCommand

data class AddMayonnaise(
    override val sandwichId: String,
    val amount: String = "regular"
) : SandwichCommand

data class AddKetchup(
    override val sandwichId: String,
    val amount: String = "regular"
) : SandwichCommand

data class AddHotSauce(
    override val sandwichId: String,
    val sauceType: String = "mild",
    val amount: String = "light"
) : SandwichCommand

// Commands for sandwich completion
data class CompleteSandwich(
    override val sandwichId: String,
    val specialInstructions: String? = null
) : SandwichCommand

data class CancelSandwich(
    override val sandwichId: String,
    val reason: String
) : SandwichCommand

// Command for removing ingredients (if needed)
data class RemoveIngredient(
    override val sandwichId: String,
    val ingredientType: String,
    val ingredientName: String
) : SandwichCommand
