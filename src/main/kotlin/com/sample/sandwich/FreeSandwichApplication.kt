package com.sample.sandwich

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.ComponentScan
import org.springframework.context.annotation.FilterType

@SpringBootApplication
@ComponentScan(
    basePackages = ["com.sample.sandwich"],
    excludeFilters = [
        ComponentScan.Filter(
            type = FilterType.REGEX,
            pattern = ["com\\.sample\\.sandwich\\.datagen\\..*"]
        )
    ]
)
class FreeSandwichApplication

fun main(args: Array<String>) {
    runApplication<FreeSandwichApplication>(*args)
}
