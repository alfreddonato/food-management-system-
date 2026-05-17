package com.alf.foodmanagement.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.alf.foodmanagement.entity.Order;
import com.alf.foodmanagement.entity.OrderStatus;

public interface OrderRepository extends JpaRepository<Order, Integer> {
	 List<Order> findByCustomer_CustomerId(Integer customerId);
	 List<Order> findByStatus(OrderStatus status);
	 List<Order> findByOrderDateTimeBetween(LocalDateTime start, LocalDateTime end);
	 List<Order> findByTotalAmountBetween(Double minPrice,Double maxPrice);
	 @Query("SELECT DISTINCT o FROM Order o JOIN o.orderItems oi JOIN oi.menuItem mi WHERE mi.restaurant.restaurantId = :restaurantId")
	    List<Order> findByRestaurantId(@Param("restaurantId") Integer restaurantId);
	
}
