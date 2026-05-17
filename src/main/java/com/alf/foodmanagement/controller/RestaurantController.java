package com.alf.foodmanagement.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.alf.foodmanagement.dto.ResponseStructure;
import com.alf.foodmanagement.entity.MenuItem;
import com.alf.foodmanagement.entity.Restaurant;
import com.alf.foodmanagement.service.RestaurantService;

@RestController
@RequestMapping("/restaurant")
public class RestaurantController {

	@Autowired
	RestaurantService restaurantService;
	
	@PostMapping
	public ResponseEntity<ResponseStructure<Restaurant>> addRestaurant(@RequestBody Restaurant restaurant){
	    return restaurantService.addRestaurant(restaurant);
	}
	
	@GetMapping
	public ResponseEntity<ResponseStructure<List<Restaurant>>> fetchAllRestaurant(){
		return restaurantService.getAllRestaurant();
	}
	@GetMapping("/{restaurantId}")
	public ResponseEntity<ResponseStructure<Restaurant>> fetchRestaurantById(@PathVariable Integer restaurantId){
		return restaurantService.fetchRestaurantById(restaurantId);
	}
	@PutMapping
	public ResponseEntity<ResponseStructure<Restaurant>> updateRestaurant(@RequestBody Restaurant restaurant){
		return restaurantService.updateRestaurant(restaurant);
	}
	@DeleteMapping("/{restaurantId}")
	public ResponseEntity<ResponseStructure<String>> deleteRestaurant(@PathVariable Integer restaurantId){
		return restaurantService.deleteRestaurant(restaurantId);
	}
	@GetMapping("/location/{location}")
	public ResponseEntity<ResponseStructure<List<Restaurant>>> getRestaurantByLocation(@PathVariable String location) {

	    return restaurantService.getRestaurantByLocation(location);
	}
	@GetMapping("/name/{restaurantName}")
	public ResponseEntity<ResponseStructure<Restaurant>> getRestaurantByName(@PathVariable String restaurantName){
		return restaurantService.getRestaurantByName(restaurantName);
	}
	@GetMapping("/menu/{restaurantId}")
	public ResponseEntity<ResponseStructure<List<MenuItem>>> fetchMenuItemsByRestaurant(@PathVariable Integer restaurantId){
		return restaurantService.getMenuItemsByResturant(restaurantId);
	}
	@GetMapping("/page/{pageNumber}/{pageSize}/{fieldName}")
	public ResponseEntity<ResponseStructure<Page<Restaurant>>> 
			getRestaurantByPagination(@PathVariable Integer pageNumber,@PathVariable Integer pageSize,@PathVariable String fieldName){
		return restaurantService.getRestaurantByPaginationAndSorting(pageNumber, pageSize, fieldName);
	}
	
}
