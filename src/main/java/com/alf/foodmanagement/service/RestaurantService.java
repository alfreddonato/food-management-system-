package com.alf.foodmanagement.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.alf.foodmanagement.dto.ResponseStructure;
import com.alf.foodmanagement.entity.MenuItem;
import com.alf.foodmanagement.entity.Restaurant;
import com.alf.foodmanagement.exception.NoRecordFoundException;
import com.alf.foodmanagement.exception.ResourceNotFoundException;
import com.alf.foodmanagement.repository.RestaurantRepository;

@Service
public class RestaurantService {
	
	@Autowired
	RestaurantRepository restaurantRepository;
	
	//add restaurant
	 public ResponseEntity<ResponseStructure<Restaurant>> addRestaurant(Restaurant restaurant) {

	        // Check restaurant name uniqueness 
	        if (restaurantRepository.findByRestaurantName(restaurant.getRestaurantName()).isPresent()) {
	            throw new DataIntegrityViolationException("Restaurant name already exists");
	        }

	        ResponseStructure<Restaurant> structure = new ResponseStructure<>();
	        structure.setStatusCode(HttpStatus.CREATED.value());
	        structure.setMessage("Restaurant added successfully");
	        structure.setData( restaurantRepository.save(restaurant));

	        return new ResponseEntity<>(structure, HttpStatus.CREATED);
	    }
	 //get all restaurant
	 
	 public ResponseEntity<ResponseStructure<List<Restaurant>>> getAllRestaurant() {

	        List<Restaurant> restaurants = restaurantRepository.findAll();

	        if (restaurants.isEmpty()) {
	            throw new NoRecordFoundException("No restaurants found");
	        }

	        ResponseStructure<List<Restaurant>> structure = new ResponseStructure<>();
	        structure.setStatusCode(HttpStatus.OK.value());
	        structure.setMessage("Restaurants fetched successfully");
	        structure.setData(restaurants);

	        return new ResponseEntity<>(structure, HttpStatus.OK);
	    }
	 //get Restaurant by id
	 public ResponseEntity<ResponseStructure<Restaurant>> fetchRestaurantById(Integer restaurantId) {

	        Restaurant restaurant = restaurantRepository.findById(restaurantId)
	                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + restaurantId));

	        ResponseStructure<Restaurant> structure = new ResponseStructure<>();
	        structure.setStatusCode(HttpStatus.OK.value());
	        structure.setMessage("Restaurant fetched successfully");
	        structure.setData(restaurant);

	        return new ResponseEntity<>(structure, HttpStatus.OK);
	    }
	 //update restaurant
	 public ResponseEntity<ResponseStructure<Restaurant>> updateRestaurant(Restaurant restaurant) {

		    // Check ID
		    if (restaurant.getRestaurantId() == null) {
		        throw new IllegalArgumentException("Restaurant ID is required for update");
		    }

		    // Check if restaurant exists
		    Restaurant existingRestaurant = restaurantRepository.findById(restaurant.getRestaurantId())
		            .orElseThrow(() -> new ResourceNotFoundException(
		                    "Restaurant not found with id: " + restaurant.getRestaurantId()));

		    // 🔥 Unique Name Check using orElseThrow
		    Restaurant nameCheckRestaurant = restaurantRepository
		            .findByRestaurantName(restaurant.getRestaurantName())
		            .orElse(null);

		    if (nameCheckRestaurant != null &&
		        !nameCheckRestaurant.getRestaurantId().equals(restaurant.getRestaurantId())) {

		        throw new DataIntegrityViolationException("Restaurant name already exists");
		    }

		    // Update fields
		    existingRestaurant.setRestaurantName(restaurant.getRestaurantName());
		    existingRestaurant.setLocation(restaurant.getLocation());
		    existingRestaurant.setMenuItems(restaurant.getMenuItems());

		    // Save
		    Restaurant updatedRestaurant = restaurantRepository.save(existingRestaurant);

		    ResponseStructure<Restaurant> structure = new ResponseStructure<>();
		    structure.setStatusCode(HttpStatus.OK.value());
		    structure.setMessage("Restaurant updated successfully");
		    structure.setData(updatedRestaurant);

		    return new ResponseEntity<>(structure, HttpStatus.OK);
		}
	 //delete the restaurant
	 public ResponseEntity<ResponseStructure<String>> deleteRestaurant(Integer restaurantId) {

	        // Check if restaurant exists
	        Restaurant existingRestaurant = restaurantRepository.findById(restaurantId)
	                .orElseThrow(() -> new ResourceNotFoundException(
	                        "Restaurant not found with id: " + restaurantId));

	        // Delete restaurant
	        restaurantRepository.delete(existingRestaurant);

	        // Response
	        ResponseStructure<String> structure = new ResponseStructure<>();
	        structure.setStatusCode(HttpStatus.OK.value());
	        structure.setMessage("Restaurant deleted successfully");
	        structure.setData("Deleted ID: " + restaurantId);

	        return new ResponseEntity<>(structure, HttpStatus.OK);
	 
	
	 }
	 public ResponseEntity<ResponseStructure<List<Restaurant>>> getRestaurantByLocation(String location) {

	        List<Restaurant> restaurants = restaurantRepository.findByLocation(location);

	        if (restaurants.isEmpty()) {
	            throw new NoRecordFoundException("No restaurants found in location: " + location);
	        }

	        ResponseStructure<List<Restaurant>> structure = new ResponseStructure<>();
	        structure.setStatusCode(HttpStatus.OK.value());
	        structure.setMessage("Restaurants fetched successfully by location");
	        structure.setData(restaurants);

	        return new ResponseEntity<>(structure, HttpStatus.OK);
	    }
	 
	 public ResponseEntity<ResponseStructure<Restaurant>> getRestaurantByName(String restaurantName) {

	        Restaurant restaurant = restaurantRepository.findByRestaurantName(restaurantName)
	                .orElseThrow(() -> 
	                        new NoRecordFoundException("Restaurant not found with name: " + restaurantName));

	        ResponseStructure<Restaurant> structure = new ResponseStructure<>();
	        structure.setStatusCode(HttpStatus.OK.value());
	        structure.setMessage("Restaurant fetched successfully by name");
	        structure.setData(restaurant);

	        return new ResponseEntity<>(structure, HttpStatus.OK);
	    }
	 public ResponseEntity<ResponseStructure<List<MenuItem>>> getMenuItemsByResturant(Integer restaurantId) {

	        Restaurant restaurant = restaurantRepository.findById(restaurantId)
	                .orElseThrow(() -> 
	                        new NoRecordFoundException("Restaurant not found with id: " +restaurantId ));
	                
	         List<MenuItem> menuItems =   restaurant.getMenuItems();
	         if(menuItems.isEmpty()) {
	        	 throw new ResourceNotFoundException("The menu items for the restaurant:"+restaurantId+" is empty");
	         }
	        ResponseStructure<List<MenuItem>> structure = new ResponseStructure<>();
	        structure.setStatusCode(HttpStatus.OK.value());
	        structure.setMessage("Restaurant fetched successfully by name");
	        structure.setData(menuItems);

	        return new ResponseEntity<>(structure, HttpStatus.OK);
	    }
	 public ResponseEntity<ResponseStructure<Page<Restaurant>>> 
	 			getRestaurantByPaginationAndSorting(Integer pageNumber,Integer pageSize,String fieldName){
		 List<String> list=new ArrayList<String>();
		 list.add("restaurantId");
		 list.add("restaurantName");
		 list.add("location");
		 list.add("menuItems");
		 
		 if(!list.contains(fieldName)) {
			 throw new ResourceNotFoundException("The fieldName"+fieldName+" does not exist in as field in the Restaurant");
		 }
		Page<Restaurant> page= restaurantRepository
				.findAll(PageRequest.of(pageNumber,pageSize,Sort.by(fieldName).ascending()));
		if(page.isEmpty()) {
			throw new ResourceNotFoundException("The Restaurant is empty to perform pagination");
		}
		ResponseStructure<Page<Restaurant>> responseStructure=new ResponseStructure<Page<Restaurant>>();
		responseStructure.setStatusCode(HttpStatus.OK.value());
		responseStructure.setMessage("Pagination has been done successfully");
		responseStructure.setData(page);
		return new ResponseEntity<ResponseStructure<Page<Restaurant>>>(responseStructure,HttpStatus.OK);
		
	 }
	 
}
