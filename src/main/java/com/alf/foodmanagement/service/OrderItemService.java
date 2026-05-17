package com.alf.foodmanagement.service;

import com.alf.foodmanagement.dto.ResponseStructure;
import com.alf.foodmanagement.entity.*;
import com.alf.foodmanagement.exception.BadRequestException;
import com.alf.foodmanagement.exception.ResourceNotFoundException;
import com.alf.foodmanagement.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderItemService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private MenuItemRepository menuItemRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    // -----------------------------------------------------------------------
    // HELPER - Recalculate totalAmount and sync payment amount
    // -----------------------------------------------------------------------
    private void recalculateAndSync(Order order) {
        double updatedTotal = order.getOrderItems().stream()
                .mapToDouble(OrderItem::getSubTotal)
                .sum();
        order.setTotalAmount(updatedTotal);
        orderRepository.save(order);

        // Sync payment amount with updated totalAmount
        Payment payment = order.getPayment();
        if (payment != null) {
            payment.setAmount(updatedTotal);
            paymentRepository.save(payment);
        }
    }

    // -----------------------------------------------------------------------
    // ADD ITEMS TO EXISTING ORDER
    // -----------------------------------------------------------------------
    @Transactional
    public ResponseEntity<ResponseStructure<Order>> addItemsToOrder(
            Integer orderId, List<OrderItem> newItems) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found with ID: " + orderId));

        if (order.getStatus() == OrderStatus.DELIVERED)
            throw new BadRequestException(
                    "Cannot add items to an order that has already been delivered.");

        if (order.getStatus() == OrderStatus.CANCELLED)
            throw new BadRequestException(
                    "Cannot add items to a cancelled order.");

        if (newItems == null || newItems.isEmpty())
            throw new BadRequestException("At least one item must be provided.");

        for (OrderItem item : newItems) {

            if (item.getQuantity() == null || item.getQuantity() <= 0)
                throw new BadRequestException("Quantity must be greater than zero.");

            MenuItem menuItem = menuItemRepository.findById(item.getMenuItem().getItemId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "MenuItem not found with ID: " + item.getMenuItem().getItemId()));

            if (menuItem.getAvailability() == null || !menuItem.getAvailability())
                throw new BadRequestException(
                        "MenuItem '" + menuItem.getItemName() + "' is currently not available.");

            double subTotal = menuItem.getPrice() * item.getQuantity();
            item.setMenuItem(menuItem);
            item.setSubTotal(subTotal);
            item.setOrder(order);
            order.getOrderItems().add(item);
        }

        recalculateAndSync(order);

        ResponseStructure<Order> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Items added successfully and total amount updated.");
        response.setData(order);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // -----------------------------------------------------------------------
    // UPDATE ITEM QUANTITY
    // -----------------------------------------------------------------------
    @Transactional
    public ResponseEntity<ResponseStructure<Order>> updateItemQuantity(
            Integer orderItemId, Integer newQuantity) {

        OrderItem orderItem = orderItemRepository.findById(orderItemId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "OrderItem not found with ID: " + orderItemId));

        Order order = orderItem.getOrder();

        if (order.getStatus() != OrderStatus.PENDING && order.getStatus() != OrderStatus.CONFIRMED)
            throw new BadRequestException(
                    "Quantity can only be updated when order is PENDING or CONFIRMED. " +
                    "Current status: " + order.getStatus());

        if (newQuantity == null || newQuantity <= 0)
            throw new BadRequestException("Quantity must be greater than zero.");

        double newSubTotal = orderItem.getMenuItem().getPrice() * newQuantity;
        orderItem.setQuantity(newQuantity);
        orderItem.setSubTotal(newSubTotal);
        orderItemRepository.save(orderItem);

        recalculateAndSync(order);

        ResponseStructure<Order> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Item quantity updated successfully and total amount recalculated.");
        response.setData(order);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // -----------------------------------------------------------------------
    // REMOVE ITEM FROM ORDER
    // -----------------------------------------------------------------------
    @Transactional
    public ResponseEntity<ResponseStructure<Order>> removeItemFromOrder(Integer orderItemId) {

        OrderItem orderItem = orderItemRepository.findById(orderItemId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "OrderItem not found with ID: " + orderItemId));

        Order order = orderItem.getOrder();

        if (order.getStatus() != OrderStatus.PENDING)
            throw new BadRequestException(
                    "Items can only be removed when order is PENDING. " +
                    "Current status: " + order.getStatus());

        if (order.getOrderItems().size() == 1)
            throw new BadRequestException(
                    "Cannot remove the last item from an order. " +
                    "Cancel the order instead.");

        order.getOrderItems().remove(orderItem);
        orderItemRepository.delete(orderItem);

        recalculateAndSync(order);

        ResponseStructure<Order> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Item removed successfully and total amount recalculated.");
        response.setData(order);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // -----------------------------------------------------------------------
    // GET ORDER ITEMS OF AN ORDER
    // -----------------------------------------------------------------------
    public ResponseEntity<ResponseStructure<List<OrderItem>>> getOrderItemsOfAnOrder(Integer orderId) {

        orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found with ID: " + orderId));

        List<OrderItem> orderItems = orderItemRepository.findByOrder_OrderId(orderId);

        if (orderItems.isEmpty())
            throw new ResourceNotFoundException(
                    "No items found for order with ID: " + orderId);

        ResponseStructure<List<OrderItem>> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Order items fetched successfully for order ID: " + orderId);
        response.setData(orderItems);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}