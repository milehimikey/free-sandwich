package com.sample.sandwich.query

import com.sample.sandwich.event.*
import org.axonframework.eventhandling.EventHandler
import org.springframework.stereotype.Component

@Component
class SandwichEventHandler(
    private val sandwichViewRepository: SandwichViewRepository
) {

    @EventHandler
    fun on(event: SandwichCreated) {
        val sandwichView = SandwichView(
            sandwichId = event.sandwichId,
            orderId = event.orderId,
            sandwichType = event.sandwichType,
            status = "CREATED",
            createdAt = event.timestamp
        )
        sandwichViewRepository.save(sandwichView)
    }

    @EventHandler
    fun on(event: BreadAdded) {
        updateSandwichView(event.sandwichId) { view ->
            view.addIngredient(
                IngredientView(
                    type = "bread",
                    name = event.breadType,
                    description = event.breadType,
                    addedAt = event.timestamp
                )
            )
        }
    }

    @EventHandler
    fun on(event: MeatAdded) {
        updateSandwichView(event.sandwichId) { view ->
            view.addIngredient(
                IngredientView(
                    type = "meat",
                    name = event.meatType,
                    description = "${event.quantity} ${event.meatType}",
                    addedAt = event.timestamp
                )
            )
        }
    }

    @EventHandler
    fun on(event: TurkeyAdded) {
        updateSandwichView(event.sandwichId) { view ->
            view.addIngredient(
                IngredientView(
                    type = "meat",
                    name = "turkey",
                    description = "${event.slices} slices turkey",
                    addedAt = event.timestamp
                )
            )
        }
    }

    @EventHandler
    fun on(event: HamAdded) {
        updateSandwichView(event.sandwichId) { view ->
            view.addIngredient(
                IngredientView(
                    type = "meat",
                    name = "ham",
                    description = "${event.slices} slices ham",
                    addedAt = event.timestamp
                )
            )
        }
    }

    @EventHandler
    fun on(event: RoastBeefAdded) {
        updateSandwichView(event.sandwichId) { view ->
            view.addIngredient(
                IngredientView(
                    type = "meat",
                    name = "roast beef",
                    description = "${event.slices} slices roast beef",
                    addedAt = event.timestamp
                )
            )
        }
    }

    @EventHandler
    fun on(event: CheeseAdded) {
        updateSandwichView(event.sandwichId) { view ->
            view.addIngredient(
                IngredientView(
                    type = "cheese",
                    name = event.cheeseType,
                    description = "${event.slices} slices ${event.cheeseType}",
                    addedAt = event.timestamp
                )
            )
        }
    }

    @EventHandler
    fun on(event: VegetableAdded) {
        updateSandwichView(event.sandwichId) { view ->
            view.addIngredient(
                IngredientView(
                    type = "vegetable",
                    name = event.vegetableType,
                    description = "${event.quantity} ${event.vegetableType}",
                    addedAt = event.timestamp
                )
            )
        }
    }

    @EventHandler
    fun on(event: LettuceAdded) {
        updateSandwichView(event.sandwichId) { view ->
            view.addIngredient(
                IngredientView(
                    type = "vegetable",
                    name = "lettuce",
                    description = "${event.amount} lettuce",
                    addedAt = event.timestamp
                )
            )
        }
    }

    @EventHandler
    fun on(event: TomatoAdded) {
        updateSandwichView(event.sandwichId) { view ->
            view.addIngredient(
                IngredientView(
                    type = "vegetable",
                    name = "tomato",
                    description = "${event.slices} slices tomato",
                    addedAt = event.timestamp
                )
            )
        }
    }

    @EventHandler
    fun on(event: OnionAdded) {
        updateSandwichView(event.sandwichId) { view ->
            view.addIngredient(
                IngredientView(
                    type = "vegetable",
                    name = "onion",
                    description = "${event.amount} onion",
                    addedAt = event.timestamp
                )
            )
        }
    }

    @EventHandler
    fun on(event: PicklesAdded) {
        updateSandwichView(event.sandwichId) { view ->
            view.addIngredient(
                IngredientView(
                    type = "vegetable",
                    name = "pickles",
                    description = "${event.amount} pickles",
                    addedAt = event.timestamp
                )
            )
        }
    }

    @EventHandler
    fun on(event: CondimentAdded) {
        updateSandwichView(event.sandwichId) { view ->
            view.addIngredient(
                IngredientView(
                    type = "condiment",
                    name = event.condimentType,
                    description = "${event.amount} ${event.condimentType}",
                    addedAt = event.timestamp
                )
            )
        }
    }

    @EventHandler
    fun on(event: MustardAdded) {
        updateSandwichView(event.sandwichId) { view ->
            view.addIngredient(
                IngredientView(
                    type = "condiment",
                    name = "mustard",
                    description = "${event.amount} ${event.mustardType} mustard",
                    addedAt = event.timestamp
                )
            )
        }
    }

    @EventHandler
    fun on(event: MayonnaiseAdded) {
        updateSandwichView(event.sandwichId) { view ->
            view.addIngredient(
                IngredientView(
                    type = "condiment",
                    name = "mayonnaise",
                    description = "${event.amount} mayonnaise",
                    addedAt = event.timestamp
                )
            )
        }
    }

    @EventHandler
    fun on(event: KetchupAdded) {
        updateSandwichView(event.sandwichId) { view ->
            view.addIngredient(
                IngredientView(
                    type = "condiment",
                    name = "ketchup",
                    description = "${event.amount} ketchup",
                    addedAt = event.timestamp
                )
            )
        }
    }

    @EventHandler
    fun on(event: HotSauceAdded) {
        updateSandwichView(event.sandwichId) { view ->
            view.addIngredient(
                IngredientView(
                    type = "condiment",
                    name = "hot sauce",
                    description = "${event.amount} ${event.sauceType} hot sauce",
                    addedAt = event.timestamp
                )
            )
        }
    }

    @EventHandler
    fun on(event: SandwichCompleted) {
        updateSandwichViewWithReturn(event.sandwichId) { view ->
            view.copy(
                status = "COMPLETED",
                specialInstructions = event.specialInstructions,
                completedAt = event.timestamp
            )
        }
    }

    @EventHandler
    fun on(event: SandwichCancelled) {
        updateSandwichViewWithReturn(event.sandwichId) { view ->
            view.copy(
                status = "CANCELLED",
                cancelledAt = event.timestamp,
                cancellationReason = event.reason
            )
        }
    }

    @EventHandler
    fun on(event: IngredientRemoved) {
        updateSandwichView(event.sandwichId) { view ->
            view.removeIngredient(event.ingredientType, event.ingredientName)
        }
    }

    private fun updateSandwichViewWithReturn(sandwichId: String, updateFunction: (SandwichView) -> SandwichView) {
        val existingView = sandwichViewRepository.findById(sandwichId)
            .orElseThrow { IllegalStateException("Sandwich view not found for ID: $sandwichId") }

        val updatedView = updateFunction(existingView)
        sandwichViewRepository.save(updatedView)
    }

    private fun updateSandwichView(sandwichId: String, updateFunction: (SandwichView) -> Unit) {
        val existingView = sandwichViewRepository.findById(sandwichId)
            .orElseThrow { IllegalStateException("Sandwich view not found for ID: $sandwichId") }

        updateFunction(existingView)
        sandwichViewRepository.save(existingView)
    }
}
