package com.alf.foodmanagement.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.alf.foodmanagement.entity.Restaurant;

public interface RestaurantRepository extends JpaRepository<Restaurant,Integer>
{

	Optional<Restaurant> findByRestaurantName(String restaurantName);
	
	List<Restaurant> findByLocation(String location);
	
}
