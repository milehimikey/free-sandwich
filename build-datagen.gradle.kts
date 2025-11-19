// Additional build configuration for the data generator

tasks.register<Jar>("dataGeneratorJar") {
    group = "build"
    description = "Build standalone JAR for data generator"
    
    archiveClassifier.set("datagen")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    
    manifest {
        attributes(
            "Main-Class" to "com.sample.sandwich.datagen.DataGeneratorApplicationKt",
            "Implementation-Title" to "Sandwich Data Generator",
            "Implementation-Version" to project.version
        )
    }
    
    from(sourceSets.main.get().output)
    dependsOn(configurations.runtimeClasspath)
    from({
        configurations.runtimeClasspath.get().filter { it.name.endsWith("jar") }.map { zipTree(it) }
    })
}

tasks.register<JavaExec>("runDataGenerator") {
    group = "application"
    description = "Run the data generator with arguments"
    
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass.set("com.sample.sandwich.datagen.DataGeneratorApplicationKt")
    
    // Allow passing arguments: ./gradlew runDataGenerator --args="generate normal-operations 10"
    if (project.hasProperty("args")) {
        args = (project.property("args") as String).split(" ")
    }
}

tasks.register("dataGenHelp") {
    group = "help"
    description = "Show data generator usage examples"
    
    doLast {
        println("""
        🥪 Sandwich Data Generator - Build Tasks
        
        Available Tasks:
        
        ./gradlew dataGeneratorJar
          Build standalone JAR for the data generator
          
        ./gradlew runDataGenerator --args="<command> [options]"
          Run data generator directly with Gradle
          
        Examples:
          ./gradlew runDataGenerator --args="scenarios"
          ./gradlew runDataGenerator --args="generate normal-operations 10"
          ./gradlew runDataGenerator --args="generate performance-issues 5 json"
          
        After building JAR:
          java -jar build/libs/free-sandwich-*-datagen.jar scenarios
          java -jar build/libs/free-sandwich-*-datagen.jar generate rush-hour 15
        """.trimIndent())
    }
}
