package com.sample.sandwich

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class FreeSandwichApplication

fun main(args: Array<String>) {
    runApplication<FreeSandwichApplication>(*args)
}
