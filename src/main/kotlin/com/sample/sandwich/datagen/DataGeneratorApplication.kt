package com.sample.sandwich.datagen

import com.sample.sandwich.datagen.cli.DataGeneratorCLI
import org.springframework.boot.CommandLineRunner
import org.springframework.boot.SpringApplication
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.actuate.autoconfigure.ssl.SslHealthContributorAutoConfiguration
import org.springframework.context.annotation.ComponentScan
import kotlin.system.exitProcess

/**
 * Data Generator Application for Free Sandwich Service
 * 
 * This application generates realistic sandwich ordering data for testing,
 * analysis, and troubleshooting scenarios. It simulates various real-world
 * situations including normal operations, performance issues, and edge cases.
 */
@SpringBootApplication(exclude = [SslHealthContributorAutoConfiguration::class])
@ComponentScan(basePackages = ["com.sample.sandwich.datagen"])
class DataGeneratorApplication(
    private val cli: DataGeneratorCLI
) : CommandLineRunner {

    override fun run(vararg args: String?) {
        println("🥪 Free Sandwich Data Generator")
        println("==============================")

        if (args.isEmpty()) {
            showHelp()
            exitProcess(1)
        }

        val command = args[0] ?: ""
        val commandArgs = args.drop(1).filterNotNull()

        when (command.lowercase()) {
            "help", "--help", "-h" -> showHelp()
            "scenarios" -> showScenarios()
            "generate" -> {
                val result = cli.executeCommand("generate", commandArgs)
                println(result)
            }
            else -> {
                println("Command '$command' not yet implemented.")
                println("This is a basic test version. Full CLI coming soon!")
                showHelp()
            }
        }
    }

    private fun showHelp() {
        println("""
        🥪 Free Sandwich Data Generator - Help

        Available Commands:

        help                           Show this help message
        scenarios                      List available simulation scenarios
        generate <scenario> <duration> Generate data for a specific scenario
                                       Duration is in minutes (default: 10)

        Examples:

        ./gradlew runDataGenerator --args="generate normal-operations 1"
        ./gradlew runDataGenerator --args="generate performance-issues 5"
        ./gradlew runDataGenerator --args="scenarios"
        """.trimIndent())
    }

    private fun showScenarios() {
        println("""
        📋 Available Scenarios:

        🥪 normal-operations
           Simulate typical sandwich ordering patterns with realistic customer behavior

        ⚠️ performance-issues
           Generate slow operations, timeouts, and system stress scenarios

        🚫 business-logic-errors
           Trigger validation failures and business rule violations

        🏃 rush-hour
           High-volume ordering during peak times with realistic timing patterns

        🎭 mixed-scenario
           Combination of multiple scenarios for comprehensive testing
        """.trimIndent())
    }


}

fun main(args: Array<String>) {
    val app = SpringApplication(DataGeneratorApplication::class.java)
    app.setAdditionalProfiles("datagen")
    app.run(*args)
}
