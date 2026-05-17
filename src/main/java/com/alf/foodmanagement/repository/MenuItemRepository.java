package com.alf.foodmanagement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.alf.foodmanagement.entity.MenuItem;

public interface MenuItemRepository extends JpaRepository<MenuItem,Integer>
{
	List<MenuItem> findByPriceGreaterThan(Double price);
	List<MenuItem> findByItemNameContainingIgnoreCase(String itemName);
}
