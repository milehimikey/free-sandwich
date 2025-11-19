package com.sample.sandwich.config

import com.mongodb.client.MongoClient
import org.axonframework.eventhandling.tokenstore.TokenStore
import org.axonframework.eventsourcing.eventstore.EmbeddedEventStore
import org.axonframework.eventsourcing.eventstore.EventStorageEngine
import org.axonframework.eventsourcing.eventstore.EventStore
import org.axonframework.eventsourcing.eventstore.jpa.JpaEventStorageEngine
import org.axonframework.extensions.mongo.DefaultMongoTemplate
import org.axonframework.extensions.mongo.MongoTemplate
import org.axonframework.extensions.mongo.eventsourcing.tokenstore.MongoTokenStore
import org.axonframework.serialization.Serializer
import org.axonframework.serialization.json.JacksonSerializer
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import javax.sql.DataSource

@Configuration
class AxonConfig {

    @Bean
    @Primary
    fun eventStorageEngine(dataSource: DataSource): EventStorageEngine {
        return JpaEventStorageEngine.builder()
            .dataSource(dataSource)
            .build()
    }

    @Bean
    fun eventStore(storageEngine: EventStorageEngine): EventStore {
        return EmbeddedEventStore.builder()
            .storageEngine(storageEngine)
            .build()
    }

    @Bean
    @Primary
    fun eventSerializer(): Serializer {
        return JacksonSerializer.defaultSerializer()
    }

    @Bean
    @Qualifier("messageSerializer")
    fun messageSerializer(): Serializer {
        return JacksonSerializer.defaultSerializer()
    }

    @Bean
    fun axonMongoTemplate(mongoClient: MongoClient): MongoTemplate {
        return DefaultMongoTemplate.builder()
            .mongoDatabase(mongoClient.getDatabase("sandwich"))
            .build()
    }

    @Bean
    fun tokenStore(mongoTemplate: MongoTemplate): TokenStore {
        return MongoTokenStore.builder()
            .mongoTemplate(mongoTemplate)
            .build()
    }
}
