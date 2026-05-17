package com.alf.foodmanagement.controller;

import com.alf.foodmanagement.dto.ResponseStructure;
import com.alf.foodmanagement.entity.Order;
import com.alf.foodmanagement.entity.OrderStatus;
import com.alf.foodmanagement.service.OrderService;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping("/place")
    public ResponseEntity<ResponseStructure<Order>> placeOrder(@RequestBody Order order) {
        return orderService.placeOrder(order);
    }
    @GetMapping
    public ResponseEntity<ResponseStructure<List<Order>>> getAllOrders() {
        return orderService.getAllOrders();
    }
    @GetMapping("/{orderId}")
    public ResponseEntity<ResponseStructure<Order>> getOrderById(@PathVariable Integer orderId) {
        return orderService.getOrderById(orderId);
    }
    // GET /orders/customer/{customerId}
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<ResponseStructure<List<Order>>> getOrdersByCustomerId(
            @PathVariable Integer customerId) {
        return orderService.getOrdersByCustomerId(customerId);
    }
    // PUT /orders/{orderId}/status?status=CONFIRMED
    @PutMapping("/{orderId}/status")
    public ResponseEntity<ResponseStructure<Order>> updateOrderStatus(
            @PathVariable Integer orderId,
            @RequestParam OrderStatus status) {
        return orderService.updateOrderStatus(orderId, status);
    }
    // PUT /orders/{orderId}/cancel
    @PutMapping("/{orderId}/cancel")
    public ResponseEntity<ResponseStructure<Order>> cancelOrder(@PathVariable Integer orderId) {
        return orderService.cancelOrder(orderId);
    }
   // GET /orders/status?status=PENDING
    @GetMapping("/status")
    public ResponseEntity<ResponseStructure<List<Order>>> getOrdersByStatus(
            @RequestParam OrderStatus status) {
        return orderService.getOrdersByStatus(status);
    }
    @GetMapping("/price/{minPrice}/{maxPrice}")
    public ResponseEntity<ResponseStructure<List<Order>>> getOrdersBetweenTotalAmount
    (@PathVariable Double minPrice,@PathVariable Double maxPrice)
    {
    	return orderService.getOrderBetweenRange(minPrice, maxPrice);
    }
    
    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<ResponseStructure<List<Order>>> getOrdersByRestaurantId(
            @PathVariable Integer restaurantId) {
        return orderService.getOrdersByRestaurantId(restaurantId);
    }
}