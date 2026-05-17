package com.alf.foodmanagement.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.alf.foodmanagement.dto.ResponseStructure;
import com.alf.foodmanagement.entity.MenuItem;
import com.alf.foodmanagement.entity.Restaurant;
import com.alf.foodmanagement.exception.ResourceNotFoundException;
import com.alf.foodmanagement.repository.MenuItemRepository;
import com.alf.foodmanagement.repository.RestaurantRepository;

@Service
public class MenuItemService {
	@Autowired
	MenuItemRepository menuItemRepository;
	
	@Autowired
	RestaurantRepository restaurantRepository;
	
	public ResponseEntity<ResponseStructure<MenuItem>> addMenuItem(MenuItem menuItem) {

	    if (menuItem.getPrice() == null || menuItem.getPrice() < 0) {
	        throw new DataIntegrityViolationException("Price cannot be negative");
	    }

	    if (menuItem.getRestaurant() == null) {
	        throw new ResourceNotFoundException("Restaurant details are required");
	    }

	    if (menuItem.getRestaurant().getRestaurantId() == null) {
	        throw new ResourceNotFoundException("Restaurant ID is required");
	    }
	    Restaurant restaurant = restaurantRepository.findById(
	            menuItem.getRestaurant().getRestaurantId())
	            .orElseThrow(() -> new ResourceNotFoundException(
	                    "Restaurant not found with id: " +
	                    menuItem.getRestaurant().getRestaurantId()));

	    menuItem.setRestaurant(restaurant);

	    if (menuItem.getAvailability() == null) {
	        menuItem.setAvailability(true);
	    }
	    MenuItem savedMenu = menuItemRepository.save(menuItem);

	    ResponseStructure<MenuItem> structure = new ResponseStructure<>();
	    structure.setStatusCode(HttpStatus.CREATED.value());
	    structure.setMessage("Menu item added successfully");
	    structure.setData(savedMenu);

	    return new ResponseEntity<>(structure, HttpStatus.CREATED);
	}
	//get all menu items
	public ResponseEntity<ResponseStructure<List<MenuItem>>> getAllMenuItems() {
	    List<MenuItem> menuItems = menuItemRepository.findAll();
	    
	    if (menuItems.isEmpty()) {
	        throw new ResourceNotFoundException("No menu items found");
	    }
	    
	    ResponseStructure<List<MenuItem>> structure = new ResponseStructure<>();
	    structure.setStatusCode(HttpStatus.OK.value());
	    structure.setMessage("Menu items fetched successfully");
	    structure.setData(menuItems);
	    return new ResponseEntity<>(structure, HttpStatus.OK);
	}
	//get menu by id
	public ResponseEntity<ResponseStructure<MenuItem>> getMenuItemById(Integer id) {
	    MenuItem menuItem = menuItemRepository.findById(id)
	            .orElseThrow(() -> new ResourceNotFoundException(
	                    "Menu item not found with id: " + id));

	    ResponseStructure<MenuItem> structure = new ResponseStructure<>();
	    structure.setStatusCode(HttpStatus.OK.value());
	    structure.setMessage("Menu item fetched successfully");
	    structure.setData(menuItem);
	    return new ResponseEntity<>(structure, HttpStatus.OK);
	}
	//update price
	public ResponseEntity<ResponseStructure<MenuItem>> updateMenuItemPrice(Integer id, Double price) {
	    MenuItem menuItem = menuItemRepository.findById(id)
	            .orElseThrow(() -> new ResourceNotFoundException(
	                    "Menu item not found with id: " + id));

	    if (price == null || price < 0) {
	        throw new DataIntegrityViolationException("Price cannot be negative");
	    }

	    menuItem.setPrice(price);
	    MenuItem updatedMenu = menuItemRepository.save(menuItem);

	    ResponseStructure<MenuItem> structure = new ResponseStructure<>();
	    structure.setStatusCode(HttpStatus.OK.value());
	    structure.setMessage("Menu item price updated successfully");
	    structure.setData(updatedMenu);
	    return new ResponseEntity<>(structure, HttpStatus.OK);
	}
	//delete menu items
	public ResponseEntity<ResponseStructure<String>> deleteMenuItem(Integer id) {
	    MenuItem menuItem = menuItemRepository.findById(id)
	            .orElseThrow(() -> new ResourceNotFoundException(
	                    "Menu item not found with id: " + id));

	    menuItemRepository.delete(menuItem);

	    ResponseStructure<String> structure = new ResponseStructure<>();
	    structure.setStatusCode(HttpStatus.OK.value());
	    structure.setMessage("Menu item deleted successfully");
	    structure.setData("Menu item with id: " + id + " deleted successfully");
	    return new ResponseEntity<>(structure, HttpStatus.OK);
	}
	//greater than price 
	public ResponseEntity<ResponseStructure<List<MenuItem>>> getMenuItemsGreaterThan(Double price) {
	    List<MenuItem> menuItems = menuItemRepository.findByPriceGreaterThan(price);

	    if (menuItems.isEmpty()) {
	        throw new ResourceNotFoundException(
	                "No menu items found with price greater than: " + price);
	    }

	    ResponseStructure<List<MenuItem>> structure = new ResponseStructure<>();
	    structure.setStatusCode(HttpStatus.OK.value());
	    structure.setMessage("Menu items fetched successfully");
	    structure.setData(menuItems);
	    return new ResponseEntity<>(structure, HttpStatus.OK);
	}
	//get items by name
	public ResponseEntity<ResponseStructure<List<MenuItem>>> getMenuItemsByName(String itemName) {
	    List<MenuItem> menuItems = menuItemRepository.findByItemNameContainingIgnoreCase(itemName);

	    if (menuItems.isEmpty()) {
	        throw new ResourceNotFoundException(
	                "No menu items found with name: " + itemName);
	    }

	    ResponseStructure<List<MenuItem>> structure = new ResponseStructure<>();
	    structure.setStatusCode(HttpStatus.OK.value());
	    structure.setMessage("Menu items fetched successfully");
	    structure.setData(menuItems);
	    return new ResponseEntity<>(structure, HttpStatus.OK);
	}
	 
}
