package com.sample.sandwich

import com.sample.sandwich.aggregate.SandwichAggregate
import com.sample.sandwich.command.*
import com.sample.sandwich.event.*
import org.axonframework.test.aggregate.AggregateTestFixture
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.Instant

class SandwichAggregateTest {

    private lateinit var fixture: AggregateTestFixture<SandwichAggregate>

    @BeforeEach
    fun setUp() {
        fixture = AggregateTestFixture(SandwichAggregate::class.java)
    }

    @Test
    fun `should create sandwich when CreateSandwich command is sent`() {
        val sandwichId = "sandwich-123"
        val orderId = "order-456"

        fixture.givenNoPriorActivity()
            .`when`(CreateSandwich(sandwichId, orderId, "Turkey Club"))
            .expectSuccessfulHandlerExecution()
    }

    @Test
    fun `should add turkey when AddTurkey command is sent`() {
        val sandwichId = "sandwich-123"
        val orderId = "order-456"
        val timestamp = Instant.now()

        fixture.given(SandwichCreated(sandwichId, orderId, "Turkey Club", timestamp))
            .`when`(AddTurkey(sandwichId, 4))
            .expectSuccessfulHandlerExecution()
    }

    @Test
    fun `should complete sandwich when CompleteSandwich command is sent`() {
        val sandwichId = "sandwich-123"
        val orderId = "order-456"
        val timestamp = Instant.now()

        fixture.given(SandwichCreated(sandwichId, orderId, "Turkey Club", timestamp))
            .`when`(CompleteSandwich(sandwichId, "Extra crispy"))
            .expectSuccessfulHandlerExecution()
    }

    @Test
    fun `should not allow adding ingredients to completed sandwich`() {
        val sandwichId = "sandwich-123"
        val orderId = "order-456"
        val timestamp = Instant.now()

        fixture.given(
            SandwichCreated(sandwichId, orderId, "Turkey Club", timestamp),
            SandwichCompleted(sandwichId, null, timestamp)
        )
            .`when`(AddTurkey(sandwichId, 3))
            .expectException(IllegalStateException::class.java)
    }
}
