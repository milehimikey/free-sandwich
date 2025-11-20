package com.sample.sandwich.datagen.cli

import com.sample.sandwich.datagen.analytics.DataAnalyzer
import com.sample.sandwich.datagen.config.DataGeneratorConfig
import com.sample.sandwich.datagen.scenario.*
import com.sample.sandwich.datagen.timing.TimeBasedSimulator
import org.springframework.stereotype.Component
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Command-line interface for the data generator
 */
@Component
class DataGeneratorCLI(
    private val config: DataGeneratorConfig,
    private val normalOpsGenerator: NormalOperationsGenerator,
    private val performanceIssuesGenerator: PerformanceIssuesGenerator,
    private val businessLogicErrorsGenerator: BusinessLogicErrorsGenerator,
    private val timeWindowDataGenerator: TimeWindowDataGenerator,
    private val eventStoreShowcaseGenerator: EventStoreShowcaseGenerator,
    private val timeBasedSimulator: TimeBasedSimulator,
    private val dataAnalyzer: DataAnalyzer
) {

    fun executeCommand(command: String, args: List<String>): String {
        return when (command.lowercase()) {
            "generate" -> handleGenerateCommand(args)
            "scenarios" -> listAvailableScenarios()
            "config" -> showConfiguration()
            "analyze" -> handleAnalyzeCommand(args)
            "help" -> showHelp()
            else -> "Unknown command: $command. Use 'help' for available commands."
        }
    }

    private fun handleGenerateCommand(args: List<String>): String {
        if (args.isEmpty()) {
            return "Error: No scenario specified. Use 'scenarios' to see available options."
        }

        val scenario = args[0]
        val duration = args.getOrNull(1)?.toLongOrNull() ?: 10L // Default 10 minutes
        val outputFormat = args.getOrNull(2) ?: "console" // console, json, csv

        return when (scenario.lowercase()) {
            "normal-operations", "normal" -> {
                println("🥪 Starting Normal Operations Scenario")
                println("Duration: $duration minutes")
                println("Configuration: ${config.ordersPerMinute} orders/minute, ${config.concurrency} concurrent threads")
                println("=".repeat(60))
                
                val execution = normalOpsGenerator.generateData(scenario, duration)
                formatExecutionResult(execution, outputFormat)
            }
            "performance-issues", "performance" -> {
                println("⚠️ Starting Performance Issues Scenario")
                println("Duration: $duration minutes")
                println("This scenario will simulate slow operations, timeouts, and system stress")
                println("=".repeat(60))
                
                val execution = performanceIssuesGenerator.generateData(scenario, duration)
                formatExecutionResult(execution, outputFormat)
            }
            "business-logic-errors", "errors" -> {
                println("🚫 Starting Business Logic Errors Scenario")
                println("Duration: $duration minutes")
                println("This scenario will trigger validation failures and business rule violations")
                println("=".repeat(60))
                
                val execution = businessLogicErrorsGenerator.generateData(scenario, duration)
                formatExecutionResult(execution, outputFormat)
            }
            "rush-hour" -> {
                println("🏃 Starting Rush Hour Scenario")
                println("Duration: $duration minutes")
                println("Simulating high-volume ordering with realistic timing patterns")
                println("=".repeat(60))
                
                generateRushHourScenario(duration, outputFormat)
            }
            "mixed-scenario", "mixed" -> {
                println("🎭 Starting Mixed Scenario")
                println("Duration: $duration minutes")
                println("Combining multiple scenario types for comprehensive testing")
                println("=".repeat(60))

                generateMixedScenario(duration, outputFormat)
            }
            "time-window", "timewindow", "historical" -> {
                println("📅 Starting Time-Windowed Data Generation")
                println("Time Window: ${config.timeWindow}")
                println("This will generate data distributed across the configured time period")
                println("=".repeat(60))

                val execution = timeWindowDataGenerator.generateData(scenario, duration)
                formatExecutionResult(execution, outputFormat)
            }
            "event-store-showcase", "showcase", "demo" -> {
                println("🎯 Starting Event Store Showcase")
                println("Time Window: ${config.timeWindow}")
                println("This demonstrates event sourcing capabilities:")
                println("  • Customer journeys and loyalty evolution")
                println("  • Order corrections and cancellations")
                println("  • Business insights and patterns")
                println("=".repeat(60))

                val execution = eventStoreShowcaseGenerator.generateData(scenario, duration)
                formatExecutionResult(execution, outputFormat)
            }
            else -> "Unknown scenario: $scenario. Use 'scenarios' to see available options."
        }
    }

    private fun generateRushHourScenario(duration: Long, outputFormat: String): String {
        // Simulate rush hour with increased order rate and time-based patterns
        val originalRate = config.ordersPerMinute
        val rushHourRate = (originalRate * 3).coerceAtMost(50) // Cap at 50 orders/minute
        
        // Use the existing generator with modified rate simulation
        // For now, just run normal operations with a note about rush hour

        val execution = normalOpsGenerator.generateData("rush-hour", duration)
        return formatExecutionResult(execution, outputFormat)
    }

    private fun generateMixedScenario(duration: Long, outputFormat: String): String {
        val results = mutableListOf<String>()
        val segmentDuration = duration / 3
        
        // Run each scenario for 1/3 of the total duration
        results.add("Phase 1: Normal Operations (${segmentDuration}m)")
        val normalExecution = normalOpsGenerator.generateData("mixed-normal", segmentDuration)
        results.add(formatExecutionResult(normalExecution, "summary"))
        
        results.add("\nPhase 2: Performance Issues (${segmentDuration}m)")
        val performanceExecution = performanceIssuesGenerator.generateData("mixed-performance", segmentDuration)
        results.add(formatExecutionResult(performanceExecution, "summary"))
        
        results.add("\nPhase 3: Business Logic Errors (${segmentDuration}m)")
        val errorsExecution = businessLogicErrorsGenerator.generateData("mixed-errors", segmentDuration)
        results.add(formatExecutionResult(errorsExecution, "summary"))
        
        return results.joinToString("\n")
    }

    private fun formatExecutionResult(execution: com.sample.sandwich.datagen.model.ScenarioExecution, format: String): String {
        return when (format.lowercase()) {
            "json" -> formatAsJson(execution)
            "csv" -> formatAsCsv(execution)
            "summary" -> formatAsSummary(execution)
            else -> formatAsConsole(execution)
        }
    }

    private fun formatAsConsole(execution: com.sample.sandwich.datagen.model.ScenarioExecution): String {
        val sb = StringBuilder()
        sb.appendLine("📊 Scenario Execution Results")
        sb.appendLine("Scenario: ${execution.scenarioName}")
        sb.appendLine("Duration: ${execution.duration} minutes")
        sb.appendLine("Target Orders: ${execution.targetOrderCount}")
        sb.appendLine("Actual Orders: ${execution.actualOrderCount}")
        sb.appendLine("Success Rate: ${((execution.metrics["successfulOrders"] as? Int ?: 0).toDouble() / execution.actualOrderCount * 100).toInt()}%")
        sb.appendLine()
        sb.appendLine("📈 Metrics:")
        execution.metrics.forEach { (key, value) ->
            sb.appendLine("  $key: $value")
        }
        sb.appendLine()
        sb.appendLine("✅ Scenario completed at ${LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))}")
        return sb.toString()
    }

    private fun formatAsSummary(execution: com.sample.sandwich.datagen.model.ScenarioExecution): String {
        val successRate = ((execution.metrics["successfulOrders"] as? Int ?: 0).toDouble() / execution.actualOrderCount * 100).toInt()
        return "${execution.scenarioName}: ${execution.actualOrderCount} orders, ${successRate}% success"
    }

    private fun formatAsJson(execution: com.sample.sandwich.datagen.model.ScenarioExecution): String {
        // Simple JSON formatting - in a real implementation, use Jackson
        return """
        {
          "scenarioName": "${execution.scenarioName}",
          "duration": ${execution.duration},
          "targetOrderCount": ${execution.targetOrderCount},
          "actualOrderCount": ${execution.actualOrderCount},
          "startTime": "${execution.startTime}",
          "metrics": ${execution.metrics}
        }
        """.trimIndent()
    }

    private fun formatAsCsv(execution: com.sample.sandwich.datagen.model.ScenarioExecution): String {
        val sb = StringBuilder()
        sb.appendLine("Scenario,Duration,TargetOrders,ActualOrders,StartTime")
        sb.appendLine("${execution.scenarioName},${execution.duration},${execution.targetOrderCount},${execution.actualOrderCount},${execution.startTime}")
        sb.appendLine()
        sb.appendLine("Metric,Value")
        execution.metrics.forEach { (key, value) ->
            sb.appendLine("$key,$value")
        }
        return sb.toString()
    }

    private fun listAvailableScenarios(): String {
        return """
        📋 Available Scenarios:

        🥪 normal-operations (normal)
           Simulate typical sandwich ordering patterns with realistic customer behavior

        ⚠️ performance-issues (performance)
           Generate slow operations, timeouts, and system stress scenarios

        🚫 business-logic-errors (errors)
           Trigger validation failures and business rule violations

        🏃 rush-hour
           High-volume ordering during peak times with realistic timing patterns

        🎭 mixed-scenario (mixed)
           Combination of multiple scenarios for comprehensive testing

        📅 time-window (timewindow, historical)
           Generate data distributed across a time period (daily/weekly/monthly)
           Configured via datagen.time-window setting (current: ${config.timeWindow})

        🎯 event-store-showcase (showcase, demo) ⭐ RECOMMENDED
           Comprehensive demonstration of event sourcing capabilities:
           • Customer journeys with loyalty evolution
           • Order corrections and cancellations with reasons
           • Business insights and temporal patterns
           • Best for learning event store concepts

        Usage: generate <scenario> [duration_minutes] [output_format]
        Example: generate normal-operations 15 json
        Example: generate event-store-showcase 1 json
        """.trimIndent()
    }

    private fun showConfiguration(): String {
        return """
        ⚙️ Current Configuration:
        
        API Base URL: ${config.apiBaseUrl}
        Concurrency: ${config.concurrency} threads
        Orders per Minute: ${config.ordersPerMinute}
        Default Duration: ${config.duration.toMinutes()} minutes
        
        Scenario Settings:
        - Normal Operations: ${config.scenarios.normalOperations.completionRate * 100}% completion rate
        - Performance Issues: ${config.scenarios.performanceIssues.slowOperationProbability * 100}% slow operation probability
        - Business Logic Errors: ${config.scenarios.businessLogicErrors.duplicateIngredientProbability * 100}% duplicate ingredient probability
        """.trimIndent()
    }

    private fun handleAnalyzeCommand(args: List<String>): String {
        return """
        📊 Analysis Commands:
        
        analyze recent - Analyze the most recent scenario execution
        analyze scenario <name> - Analyze specific scenario results
        analyze compare <scenario1> <scenario2> - Compare two scenarios
        
        Note: Analysis functionality requires stored execution results.
        This is a placeholder for future implementation.
        """.trimIndent()
    }

    private fun showHelp(): String {
        return """
        🥪 Free Sandwich Data Generator - Help
        
        Available Commands:
        
        generate <scenario> [duration] [format]
          Generate data for specified scenario
          
        scenarios
          List all available simulation scenarios
          
        config  
          Show current configuration settings
          
        analyze [options]
          Analyze generated data (future feature)
          
        help
          Show this help message
          
        Examples:
          generate normal-operations 10
          generate performance-issues 5 json
          generate rush-hour 15
          scenarios
        """.trimIndent()
    }
}
