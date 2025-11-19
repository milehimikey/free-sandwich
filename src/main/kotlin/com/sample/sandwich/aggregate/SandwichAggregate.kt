package com.sample.sandwich.aggregate

import com.sample.sandwich.command.*
import com.sample.sandwich.event.*
import org.axonframework.commandhandling.CommandHandler
import org.axonframework.eventsourcing.EventSourcingHandler
import org.axonframework.modelling.command.AggregateIdentifier
import org.axonframework.modelling.command.AggregateLifecycle
import org.axonframework.spring.stereotype.Aggregate

@Aggregate
class SandwichAggregate {

    @AggregateIdentifier
    private lateinit var sandwichId: String
    private lateinit var orderId: String
    private lateinit var sandwichType: String
    private var status: SandwichStatus = SandwichStatus.CREATED
    private val ingredients: MutableList<Ingredient> = mutableListOf()

    // No-arg constructor for Axon
    constructor()

    // Command handlers
    @CommandHandler
    constructor(command: CreateSandwich) {
        AggregateLifecycle.apply(
            SandwichCreated(
                sandwichId = command.sandwichId,
                orderId = command.orderId,
                sandwichType = command.sandwichType
            )
        )
    }

    @CommandHandler
    fun handle(command: AddBread) {
        validateSandwichNotCompleted()
        AggregateLifecycle.apply(
            BreadAdded(
                sandwichId = command.sandwichId,
                breadType = command.breadType
            )
        )
    }

    @CommandHandler
    fun handle(command: AddMeat) {
        validateSandwichNotCompleted()
        AggregateLifecycle.apply(
            MeatAdded(
                sandwichId = command.sandwichId,
                meatType = command.meatType,
                quantity = command.quantity
            )
        )
    }

    @CommandHandler
    fun handle(command: AddTurkey) {
        validateSandwichNotCompleted()
        AggregateLifecycle.apply(
            TurkeyAdded(
                sandwichId = command.sandwichId,
                slices = command.slices
            )
        )
    }

    @CommandHandler
    fun handle(command: AddHam) {
        validateSandwichNotCompleted()
        AggregateLifecycle.apply(
            HamAdded(
                sandwichId = command.sandwichId,
                slices = command.slices
            )
        )
    }

    @CommandHandler
    fun handle(command: AddRoastBeef) {
        validateSandwichNotCompleted()
        AggregateLifecycle.apply(
            RoastBeefAdded(
                sandwichId = command.sandwichId,
                slices = command.slices
            )
        )
    }

    @CommandHandler
    fun handle(command: AddCheese) {
        validateSandwichNotCompleted()
        AggregateLifecycle.apply(
            CheeseAdded(
                sandwichId = command.sandwichId,
                cheeseType = command.cheeseType,
                slices = command.slices
            )
        )
    }

    @CommandHandler
    fun handle(command: AddVegetable) {
        validateSandwichNotCompleted()
        AggregateLifecycle.apply(
            VegetableAdded(
                sandwichId = command.sandwichId,
                vegetableType = command.vegetableType,
                quantity = command.quantity
            )
        )
    }

    @CommandHandler
    fun handle(command: AddLettuce) {
        validateSandwichNotCompleted()
        AggregateLifecycle.apply(
            LettuceAdded(
                sandwichId = command.sandwichId,
                amount = command.amount
            )
        )
    }

    @CommandHandler
    fun handle(command: AddTomato) {
        validateSandwichNotCompleted()
        AggregateLifecycle.apply(
            TomatoAdded(
                sandwichId = command.sandwichId,
                slices = command.slices
            )
        )
    }

    @CommandHandler
    fun handle(command: AddOnion) {
        validateSandwichNotCompleted()
        AggregateLifecycle.apply(
            OnionAdded(
                sandwichId = command.sandwichId,
                amount = command.amount
            )
        )
    }

    @CommandHandler
    fun handle(command: AddPickles) {
        validateSandwichNotCompleted()
        AggregateLifecycle.apply(
            PicklesAdded(
                sandwichId = command.sandwichId,
                amount = command.amount
            )
        )
    }

    @CommandHandler
    fun handle(command: AddCondiment) {
        validateSandwichNotCompleted()
        AggregateLifecycle.apply(
            CondimentAdded(
                sandwichId = command.sandwichId,
                condimentType = command.condimentType,
                amount = command.amount
            )
        )
    }

    @CommandHandler
    fun handle(command: AddMustard) {
        validateSandwichNotCompleted()
        AggregateLifecycle.apply(
            MustardAdded(
                sandwichId = command.sandwichId,
                mustardType = command.mustardType,
                amount = command.amount
            )
        )
    }

    @CommandHandler
    fun handle(command: AddMayonnaise) {
        validateSandwichNotCompleted()
        AggregateLifecycle.apply(
            MayonnaiseAdded(
                sandwichId = command.sandwichId,
                amount = command.amount
            )
        )
    }

    @CommandHandler
    fun handle(command: AddKetchup) {
        validateSandwichNotCompleted()
        AggregateLifecycle.apply(
            KetchupAdded(
                sandwichId = command.sandwichId,
                amount = command.amount
            )
        )
    }

    @CommandHandler
    fun handle(command: AddHotSauce) {
        validateSandwichNotCompleted()
        AggregateLifecycle.apply(
            HotSauceAdded(
                sandwichId = command.sandwichId,
                sauceType = command.sauceType,
                amount = command.amount
            )
        )
    }

    @CommandHandler
    fun handle(command: CompleteSandwich) {
        validateSandwichNotCompleted()
        AggregateLifecycle.apply(
            SandwichCompleted(
                sandwichId = command.sandwichId,
                specialInstructions = command.specialInstructions
            )
        )
    }

    @CommandHandler
    fun handle(command: CancelSandwich) {
        if (status == SandwichStatus.CANCELLED) {
            throw IllegalStateException("Sandwich is already cancelled")
        }
        AggregateLifecycle.apply(
            SandwichCancelled(
                sandwichId = command.sandwichId,
                reason = command.reason
            )
        )
    }

    @CommandHandler
    fun handle(command: RemoveIngredient) {
        validateSandwichNotCompleted()
        val ingredientExists = ingredients.any {
            it.type == command.ingredientType && it.name == command.ingredientName
        }
        if (!ingredientExists) {
            throw IllegalArgumentException("Ingredient ${command.ingredientName} of type ${command.ingredientType} not found")
        }
        AggregateLifecycle.apply(
            IngredientRemoved(
                sandwichId = command.sandwichId,
                ingredientType = command.ingredientType,
                ingredientName = command.ingredientName
            )
        )
    }

    // Event sourcing handlers
    @EventSourcingHandler
    fun on(event: SandwichCreated) {
        this.sandwichId = event.sandwichId
        this.orderId = event.orderId
        this.sandwichType = event.sandwichType
        this.status = SandwichStatus.CREATED
    }

    @EventSourcingHandler
    fun on(event: BreadAdded) {
        ingredients.add(Ingredient("bread", event.breadType, event.breadType))
    }

    @EventSourcingHandler
    fun on(event: MeatAdded) {
        ingredients.add(Ingredient("meat", event.meatType, "${event.quantity} ${event.meatType}"))
    }

    @EventSourcingHandler
    fun on(event: TurkeyAdded) {
        ingredients.add(Ingredient("meat", "turkey", "${event.slices} slices turkey"))
    }

    @EventSourcingHandler
    fun on(event: HamAdded) {
        ingredients.add(Ingredient("meat", "ham", "${event.slices} slices ham"))
    }

    @EventSourcingHandler
    fun on(event: RoastBeefAdded) {
        ingredients.add(Ingredient("meat", "roast beef", "${event.slices} slices roast beef"))
    }

    @EventSourcingHandler
    fun on(event: CheeseAdded) {
        ingredients.add(Ingredient("cheese", event.cheeseType, "${event.slices} slices ${event.cheeseType}"))
    }

    @EventSourcingHandler
    fun on(event: VegetableAdded) {
        ingredients.add(Ingredient("vegetable", event.vegetableType, "${event.quantity} ${event.vegetableType}"))
    }

    @EventSourcingHandler
    fun on(event: LettuceAdded) {
        ingredients.add(Ingredient("vegetable", "lettuce", "${event.amount} lettuce"))
    }

    @EventSourcingHandler
    fun on(event: TomatoAdded) {
        ingredients.add(Ingredient("vegetable", "tomato", "${event.slices} slices tomato"))
    }

    @EventSourcingHandler
    fun on(event: OnionAdded) {
        ingredients.add(Ingredient("vegetable", "onion", "${event.amount} onion"))
    }

    @EventSourcingHandler
    fun on(event: PicklesAdded) {
        ingredients.add(Ingredient("vegetable", "pickles", "${event.amount} pickles"))
    }

    @EventSourcingHandler
    fun on(event: CondimentAdded) {
        ingredients.add(Ingredient("condiment", event.condimentType, "${event.amount} ${event.condimentType}"))
    }

    @EventSourcingHandler
    fun on(event: MustardAdded) {
        ingredients.add(Ingredient("condiment", "mustard", "${event.amount} ${event.mustardType} mustard"))
    }

    @EventSourcingHandler
    fun on(event: MayonnaiseAdded) {
        ingredients.add(Ingredient("condiment", "mayonnaise", "${event.amount} mayonnaise"))
    }

    @EventSourcingHandler
    fun on(event: KetchupAdded) {
        ingredients.add(Ingredient("condiment", "ketchup", "${event.amount} ketchup"))
    }

    @EventSourcingHandler
    fun on(event: HotSauceAdded) {
        ingredients.add(Ingredient("condiment", "hot sauce", "${event.amount} ${event.sauceType} hot sauce"))
    }

    @EventSourcingHandler
    fun on(event: SandwichCompleted) {
        this.status = SandwichStatus.COMPLETED
    }

    @EventSourcingHandler
    fun on(event: SandwichCancelled) {
        this.status = SandwichStatus.CANCELLED
    }

    @EventSourcingHandler
    fun on(event: IngredientRemoved) {
        ingredients.removeIf { it.type == event.ingredientType && it.name == event.ingredientName }
    }

    // Helper methods
    private fun validateSandwichNotCompleted() {
        if (status == SandwichStatus.COMPLETED) {
            throw IllegalStateException("Cannot modify a completed sandwich")
        }
        if (status == SandwichStatus.CANCELLED) {
            throw IllegalStateException("Cannot modify a cancelled sandwich")
        }
    }
}

// Supporting classes
enum class SandwichStatus {
    CREATED, COMPLETED, CANCELLED
}

data class Ingredient(
    val type: String,
    val name: String,
    val description: String
)
