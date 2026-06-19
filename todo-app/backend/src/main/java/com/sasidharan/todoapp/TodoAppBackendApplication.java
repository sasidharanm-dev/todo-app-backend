package com.sasidharan.todoapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * Entry point for the To-Do App backend.
 *
 * @EnableCaching turns on Spring's caching abstraction, which we back
 * with Redis (see config/RedisConfig.java). This lets us annotate
 * service methods with @Cacheable / @CacheEvict instead of writing
 * manual Redis get/set calls everywhere.
 */
@SpringBootApplication
@EnableCaching
public class TodoAppBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(TodoAppBackendApplication.class, args);
    }
}
