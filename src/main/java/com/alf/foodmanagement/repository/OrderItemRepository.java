package com.alf.foodmanagement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.alf.foodmanagement.entity.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Integer> {
	  List<OrderItem> findByOrder_OrderId(Integer orderId);
	  
}