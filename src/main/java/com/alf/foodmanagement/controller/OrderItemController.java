package com.alf.foodmanagement.controller;

import com.alf.foodmanagement.dto.ResponseStructure;
import com.alf.foodmanagement.entity.Order;
import com.alf.foodmanagement.entity.OrderItem;
import com.alf.foodmanagement.service.OrderItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/order-items")
public class OrderItemController {

    @Autowired
    private OrderItemService orderItemService;

    // POST /order-items/add/{orderId}
    @PostMapping("/add/{orderId}")
    public ResponseEntity<ResponseStructure<Order>> addItemsToOrder(
            @PathVariable Integer orderId,
            @RequestBody List<OrderItem> newItems) {
        return orderItemService.addItemsToOrder(orderId, newItems);
    }

    // PUT /order-items/update-quantity/{orderItemId}?newQuantity=3
    @PutMapping("/update-quantity/{orderItemId}")
    public ResponseEntity<ResponseStructure<Order>> updateItemQuantity(
            @PathVariable Integer orderItemId,
            @RequestParam Integer newQuantity) {
        return orderItemService.updateItemQuantity(orderItemId, newQuantity);
    }

    // DELETE /order-items/remove/{orderItemId}
    @DeleteMapping("/remove/{orderItemId}")
    public ResponseEntity<ResponseStructure<Order>> removeItemFromOrder(
            @PathVariable Integer orderItemId) {
        return orderItemService.removeItemFromOrder(orderItemId);
    }

    // GET /order-items/order/{orderId}
    @GetMapping("/order/{orderId}")
    public ResponseEntity<ResponseStructure<List<OrderItem>>> getOrderItemsOfAnOrder(
            @PathVariable Integer orderId) {
        return orderItemService.getOrderItemsOfAnOrder(orderId);
    }
}