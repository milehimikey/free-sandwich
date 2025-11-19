plugins {
    kotlin("jvm") version "1.9.25"
    kotlin("plugin.spring") version "1.9.25"
    id("org.springframework.boot") version "3.5.7"
    id("io.spring.dependency-management") version "1.1.7"
    kotlin("plugin.jpa") version "1.9.25"
}

group = "com.sample.sandwich"
version = "0.0.1-SNAPSHOT"
description = "free-sandwich"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-data-mongodb")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
    implementation("org.jetbrains.kotlin:kotlin-reflect")

    // Axon Framework
    implementation("org.axonframework:axon-spring-boot-starter:4.9.3")
    implementation("org.axonframework.extensions.mongo:axon-mongo:4.8.0")

    developmentOnly("org.springframework.boot:spring-boot-docker-compose")
    runtimeOnly("org.postgresql:postgresql")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.axonframework:axon-test:4.9.3")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict")
    }
}

allOpen {
    annotation("jakarta.persistence.Entity")
    annotation("jakarta.persistence.MappedSuperclass")
    annotation("jakarta.persistence.Embeddable")
}

// Configure Spring Boot to use the main application class
springBoot {
    mainClass.set("com.sample.sandwich.FreeSandwichApplicationKt")
}

tasks.withType<Test> {
    useJUnitPlatform()
}

// Data Generator Tasks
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

    // Use the datagen profile to disable web server
    systemProperty("spring.profiles.active", "datagen")

    if (project.hasProperty("args")) {
        args = (project.property("args") as String).split(" ")
    }
}

// Main application JAR
tasks.register<Jar>("mainAppJar") {
    group = "build"
    description = "Build standalone JAR for main sandwich application"

    archiveClassifier.set("app")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    manifest {
        attributes(
            "Main-Class" to "com.sample.sandwich.FreeSandwichApplicationKt",
            "Implementation-Title" to "Free Sandwich Application",
            "Implementation-Version" to project.version
        )
    }

    from(sourceSets.main.get().output)
    dependsOn(configurations.runtimeClasspath)
    from({
        configurations.runtimeClasspath.get().filter { it.name.endsWith("jar") }.map { zipTree(it) }
    })
}

// Demo task
tasks.register<JavaExec>("runDemo") {
    group = "application"
    description = "Run the data generator demo"

    classpath = sourceSets.main.get().runtimeClasspath
    mainClass.set("com.sample.sandwich.datagen.demo.DataGeneratorDemo")
}
