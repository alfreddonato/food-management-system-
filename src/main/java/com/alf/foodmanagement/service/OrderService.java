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

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private MenuItemRepository menuItemRepository;

    @Autowired
    private PaymentRepository paymentRepository;
    
    @Autowired
    private RestaurantRepository restaurantRepository;

    
    // -----------------------------------------------------------------------
    @Transactional
    public ResponseEntity<ResponseStructure<Order>> placeOrder(Order order) {

        // BadRequestException - DB cannot catch missing customer ID
        if (order.getCustomer() == null || order.getCustomer().getCustomerId() == null)
            throw new BadRequestException("Customer ID must be provided.");

        // ResourceNotFoundException - DB cannot catch non-existent customer
        Customer customer = customerRepository.findById(order.getCustomer().getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with ID: " + order.getCustomer().getCustomerId()));

        // BadRequestException - DB cannot catch empty order items
        if (order.getOrderItems() == null || order.getOrderItems().isEmpty())
            throw new BadRequestException("Order must contain at least one item.");

        double totalAmount = 0.0;

        for (OrderItem item : order.getOrderItems()) {

            // BadRequestException - DB cannot catch invalid quantity
            if (item.getQuantity() == null || item.getQuantity() <= 0)
                throw new BadRequestException("Quantity must be greater than zero.");

            // ResourceNotFoundException - DB cannot catch non-existent menuItem
            MenuItem menuItem = menuItemRepository.findById(item.getMenuItem().getItemId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "MenuItem not found with ID: " + item.getMenuItem().getItemId()));

            // BadRequestException - pure business logic, DB cannot catch this
            if (menuItem.getAvailability() == null || !menuItem.getAvailability())
                throw new BadRequestException(
                        "MenuItem '" + menuItem.getItemName() + "' is currently not available.");

            double subTotal = menuItem.getPrice() * item.getQuantity();
            item.setMenuItem(menuItem);
            item.setSubTotal(subTotal);
            item.setOrder(order);
            totalAmount += subTotal;
        }

        order.setCustomer(customer);
        order.setOrderDateTime(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);
        order.setTotalAmount(totalAmount);

        Order savedOrder = orderRepository.save(order);

        Payment payment = savedOrder.getPayment();
        payment.setOrder(savedOrder);
        payment.setAmount(totalAmount);
        payment.setPaymentStatus(PaymentStatus.PENDING);
        paymentRepository.save(payment);

        ResponseStructure<Order> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.CREATED.value());
        response.setMessage("Order placed successfully");
        response.setData(savedOrder);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    public ResponseEntity<ResponseStructure<List<Order>>> getAllOrders() {

        List<Order> orders = orderRepository.findAll();
        if(orders.isEmpty()) {
        	throw new ResourceNotFoundException("There are no orders in the DataBase to display");
        }

        ResponseStructure<List<Order>> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("All orders fetched successfully");
        response.setData(orders);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    public ResponseEntity<ResponseStructure<Order>> getOrderById(Integer orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found with ID: " + orderId));

        ResponseStructure<Order> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Order fetched successfully");
        response.setData(order);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    public ResponseEntity<ResponseStructure<List<Order>>> getOrdersByCustomerId(Integer customerId) {
    	 
        // Validate customer exists
        customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with ID: " + customerId));
 
        List<Order> orders = orderRepository.findByCustomer_CustomerId(customerId);
 
        if (orders.isEmpty())
            throw new ResourceNotFoundException(
                    "No orders found for customer with ID: " + customerId);
 
        ResponseStructure<List<Order>> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Orders fetched successfully for customer ID: " + customerId);
        response.setData(orders);
 
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    public ResponseEntity<ResponseStructure<List<Order>>> getOrdersByStatus(OrderStatus status) {
    	 
        List<Order> orders = orderRepository.findByStatus(status);
 
        if (orders.isEmpty())
            throw new ResourceNotFoundException(
                    "No orders found with status: " + status);
 
        ResponseStructure<List<Order>> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Orders fetched successfully with status: " + status);
        response.setData(orders);
 
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    public ResponseEntity<ResponseStructure<Order>> updateOrderStatus(
            Integer orderId, OrderStatus newStatus) {
 
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found with ID: " + orderId));
 
        OrderStatus currentStatus = order.getStatus();
 
        // Cannot update a cancelled order
        if (currentStatus == OrderStatus.CANCELLED)
            throw new BadRequestException("Cannot update status of a cancelled order.");
 
        // Cannot update a delivered order
        if (currentStatus == OrderStatus.DELIVERED)
            throw new BadRequestException("Cannot update status of a delivered order.");
 
        // Enforce strict flow
        if (!isValidTransition(currentStatus, newStatus))
            throw new BadRequestException(
                    "Invalid status transition from " + currentStatus + " to " + newStatus
                    + ". Allowed flow: PENDING → CONFIRMED → PREPARING → OUT_FOR_DELIVERY → DELIVERED");
 
        order.setStatus(newStatus);
        Order updatedOrder = orderRepository.save(order);
 
        ResponseStructure<Order> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Order status updated to " + newStatus);
        response.setData(updatedOrder);
 
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    public ResponseEntity<ResponseStructure<Order>> cancelOrder(Integer orderId) {
    	 
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found with ID: " + orderId));
 
        OrderStatus currentStatus = order.getStatus();
 
        // Already cancelled
        if (currentStatus == OrderStatus.CANCELLED)
            throw new BadRequestException("Order is already cancelled.");
 
        // Can only cancel before PREPARING
        if (currentStatus != OrderStatus.PENDING && currentStatus != OrderStatus.CONFIRMED)
            throw new BadRequestException(
                    "Order cannot be cancelled. Cancellation is only allowed before preparation. "
                    + "Current status: " + currentStatus);
 
        order.setStatus(OrderStatus.CANCELLED);
        Order cancelledOrder = orderRepository.save(order);
 
        ResponseStructure<Order> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Order cancelled successfully");
        response.setData(cancelledOrder);
 
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
    //get orders between the range
    public ResponseEntity<ResponseStructure<List<Order>>> getOrderBetweenRange(Double minPrice,Double maxPrice){
    	List<Order> orders=orderRepository.findByTotalAmountBetween(minPrice, maxPrice);

        if (minPrice < 0 || maxPrice < 0)
            throw new BadRequestException("Price values must be greater than zero.");
 
        if (minPrice > maxPrice)
            throw new BadRequestException("Min price cannot be greater than max price.");
    	if(orders.isEmpty()) {
    		throw new ResourceNotFoundException("The orders between "+minPrice+" and "+maxPrice+ " does not exist in the database");
    	}
    	ResponseStructure<List<Order>> response=new ResponseStructure<List<Order>>();
    	response.setStatusCode(HttpStatus.FOUND.value());
    	response.setMessage("The orders have been fetched sucessfully");
    	response.setData(orders);
    	
    	return new ResponseEntity<ResponseStructure<List<Order>>>(response,HttpStatus.FOUND);
    }
    public ResponseEntity<ResponseStructure<List<Order>>> getOrdersByRestaurantId(Integer restaurantId) {
    	 
        // Validate restaurant exists
        restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Restaurant not found with ID: " + restaurantId));
 
        List<Order> orders = orderRepository.findByRestaurantId(restaurantId);
 
        if (orders.isEmpty())
            throw new ResourceNotFoundException(
                    "No orders found for restaurant with ID: " + restaurantId);
 
        ResponseStructure<List<Order>> response = new ResponseStructure<>();
        response.setStatusCode(HttpStatus.OK.value());
        response.setMessage("Orders fetched successfully for restaurant ID: " + restaurantId);
        response.setData(orders);
 
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
 
    // -----------------------------------------------------------------------
    // HELPER - Validate strict status transition
    // -----------------------------------------------------------------------
    private boolean isValidTransition(OrderStatus current, OrderStatus next) {
        switch (current) {
            case PENDING:           return next == OrderStatus.CONFIRMED;
            case CONFIRMED:         return next == OrderStatus.PREPARING;
            case PREPARING:         return next == OrderStatus.OUT_FOR_DELIVERY;
            case OUT_FOR_DELIVERY:  return next == OrderStatus.DELIVERED;
            default:                return false;
        }
    }
}