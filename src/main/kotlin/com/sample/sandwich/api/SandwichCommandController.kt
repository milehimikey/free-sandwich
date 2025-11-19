package com.sample.sandwich.api

import com.sample.sandwich.command.*
import org.axonframework.commandhandling.gateway.CommandGateway
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.*
import java.util.concurrent.CompletableFuture

@RestController
@RequestMapping("/api/sandwiches")
@CrossOrigin(origins = ["*"])
class SandwichCommandController(
    private val commandGateway: CommandGateway
) {

    @PostMapping
    fun createSandwich(@RequestBody request: CreateSandwichRequest): ResponseEntity<CreateSandwichResponse> {
        val sandwichId = UUID.randomUUID().toString()
        val command = CreateSandwich(
            sandwichId = sandwichId,
            orderId = request.orderId,
            sandwichType = request.sandwichType ?: "Custom"
        )
        
        return try {
            commandGateway.sendAndWait<Any>(command)
            ResponseEntity.ok(CreateSandwichResponse(sandwichId, "Sandwich created successfully"))
        } catch (e: Exception) {
            ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(CreateSandwichResponse(sandwichId, "Failed to create sandwich: ${e.message}"))
        }
    }

    @PostMapping("/{sandwichId}/bread")
    fun addBread(@PathVariable sandwichId: String, @RequestBody request: AddBreadRequest): ResponseEntity<String> {
        return sendCommand(AddBread(sandwichId, request.breadType))
    }

    @PostMapping("/{sandwichId}/meat")
    fun addMeat(@PathVariable sandwichId: String, @RequestBody request: AddMeatRequest): ResponseEntity<String> {
        return sendCommand(AddMeat(sandwichId, request.meatType, request.quantity ?: 1))
    }

    @PostMapping("/{sandwichId}/turkey")
    fun addTurkey(@PathVariable sandwichId: String, @RequestBody request: AddTurkeyRequest): ResponseEntity<String> {
        return sendCommand(AddTurkey(sandwichId, request.slices ?: 3))
    }

    @PostMapping("/{sandwichId}/ham")
    fun addHam(@PathVariable sandwichId: String, @RequestBody request: AddHamRequest): ResponseEntity<String> {
        return sendCommand(AddHam(sandwichId, request.slices ?: 3))
    }

    @PostMapping("/{sandwichId}/roast-beef")
    fun addRoastBeef(@PathVariable sandwichId: String, @RequestBody request: AddRoastBeefRequest): ResponseEntity<String> {
        return sendCommand(AddRoastBeef(sandwichId, request.slices ?: 3))
    }

    @PostMapping("/{sandwichId}/cheese")
    fun addCheese(@PathVariable sandwichId: String, @RequestBody request: AddCheeseRequest): ResponseEntity<String> {
        return sendCommand(AddCheese(sandwichId, request.cheeseType, request.slices ?: 2))
    }

    @PostMapping("/{sandwichId}/vegetable")
    fun addVegetable(@PathVariable sandwichId: String, @RequestBody request: AddVegetableRequest): ResponseEntity<String> {
        return sendCommand(AddVegetable(sandwichId, request.vegetableType, request.quantity ?: "regular"))
    }

    @PostMapping("/{sandwichId}/lettuce")
    fun addLettuce(@PathVariable sandwichId: String, @RequestBody request: AddLettuceRequest): ResponseEntity<String> {
        return sendCommand(AddLettuce(sandwichId, request.amount ?: "regular"))
    }

    @PostMapping("/{sandwichId}/tomato")
    fun addTomato(@PathVariable sandwichId: String, @RequestBody request: AddTomatoRequest): ResponseEntity<String> {
        return sendCommand(AddTomato(sandwichId, request.slices ?: 3))
    }

    @PostMapping("/{sandwichId}/onion")
    fun addOnion(@PathVariable sandwichId: String, @RequestBody request: AddOnionRequest): ResponseEntity<String> {
        return sendCommand(AddOnion(sandwichId, request.amount ?: "regular"))
    }

    @PostMapping("/{sandwichId}/pickles")
    fun addPickles(@PathVariable sandwichId: String, @RequestBody request: AddPicklesRequest): ResponseEntity<String> {
        return sendCommand(AddPickles(sandwichId, request.amount ?: "regular"))
    }

    @PostMapping("/{sandwichId}/condiment")
    fun addCondiment(@PathVariable sandwichId: String, @RequestBody request: AddCondimentRequest): ResponseEntity<String> {
        return sendCommand(AddCondiment(sandwichId, request.condimentType, request.amount ?: "regular"))
    }

    @PostMapping("/{sandwichId}/mustard")
    fun addMustard(@PathVariable sandwichId: String, @RequestBody request: AddMustardRequest): ResponseEntity<String> {
        return sendCommand(AddMustard(sandwichId, request.mustardType ?: "yellow", request.amount ?: "regular"))
    }

    @PostMapping("/{sandwichId}/mayonnaise")
    fun addMayonnaise(@PathVariable sandwichId: String, @RequestBody request: AddMayonnaiseRequest): ResponseEntity<String> {
        return sendCommand(AddMayonnaise(sandwichId, request.amount ?: "regular"))
    }

    @PostMapping("/{sandwichId}/ketchup")
    fun addKetchup(@PathVariable sandwichId: String, @RequestBody request: AddKetchupRequest): ResponseEntity<String> {
        return sendCommand(AddKetchup(sandwichId, request.amount ?: "regular"))
    }

    @PostMapping("/{sandwichId}/hot-sauce")
    fun addHotSauce(@PathVariable sandwichId: String, @RequestBody request: AddHotSauceRequest): ResponseEntity<String> {
        return sendCommand(AddHotSauce(sandwichId, request.sauceType ?: "mild", request.amount ?: "light"))
    }

    @PostMapping("/{sandwichId}/complete")
    fun completeSandwich(@PathVariable sandwichId: String, @RequestBody request: CompleteSandwichRequest): ResponseEntity<String> {
        return sendCommand(CompleteSandwich(sandwichId, request.specialInstructions))
    }

    @PostMapping("/{sandwichId}/cancel")
    fun cancelSandwich(@PathVariable sandwichId: String, @RequestBody request: CancelSandwichRequest): ResponseEntity<String> {
        return sendCommand(CancelSandwich(sandwichId, request.reason))
    }

    @DeleteMapping("/{sandwichId}/ingredients")
    fun removeIngredient(@PathVariable sandwichId: String, @RequestBody request: RemoveIngredientRequest): ResponseEntity<String> {
        return sendCommand(RemoveIngredient(sandwichId, request.ingredientType, request.ingredientName))
    }

    private fun sendCommand(command: Any): ResponseEntity<String> {
        return try {
            commandGateway.sendAndWait<Any>(command)
            ResponseEntity.ok("Command executed successfully")
        } catch (e: Exception) {
            ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Command failed: ${e.message}")
        }
    }
}
