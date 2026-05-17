package com.alf.foodmanagement.entity;

public enum OrderStatus {
    PENDING,       // Order placed
    CONFIRMED,     // Restaurant accepted
    PREPARING,     // Food being cooked
    OUT_FOR_DELIVERY,
    DELIVERED,
    CANCELLED
}