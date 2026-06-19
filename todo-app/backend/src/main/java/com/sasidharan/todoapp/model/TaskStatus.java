package com.sasidharan.todoapp.model;

/**
 * Status values a task can hold. Kept as an enum (rather than a free-text
 * string) so the database and API only ever accept these exact values.
 */
public enum TaskStatus {
    PENDING,
    IN_PROGRESS,
    COMPLETED
}
