package com.alf.foodmanagement.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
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
import com.alf.foodmanagement.service.MenuItemService;

@RestController
@RequestMapping("/menu")
public class MenuItemController {
	
	@Autowired
	MenuItemService menuItemService;
	
	@PostMapping
	public ResponseEntity<ResponseStructure<MenuItem>> addMenuItem(@RequestBody MenuItem menuItem){
		return menuItemService.addMenuItem(menuItem);
	}
	 @GetMapping
	    public ResponseEntity<ResponseStructure<List<MenuItem>>> getAllMenuItems() {
	        return menuItemService.getAllMenuItems();
	    }
	 
	 @GetMapping("/{id}")
	 public ResponseEntity<ResponseStructure<MenuItem>> getMenuItemById(@PathVariable Integer id) {
	     return menuItemService.getMenuItemById(id);
	 }
	 @PutMapping("/{id}/{price}")
	 public ResponseEntity<ResponseStructure<MenuItem>> updateMenuItemPrice(
	         @PathVariable Integer id,
	         @PathVariable Double price) {
	     return menuItemService.updateMenuItemPrice(id, price);
	 }
	 @DeleteMapping("/{id}")
	 public ResponseEntity<ResponseStructure<String>> deleteMenuItem(@PathVariable Integer id) {
	     return menuItemService.deleteMenuItem(id);
	 }
	 @GetMapping("/price/{price}")
	 public ResponseEntity<ResponseStructure<List<MenuItem>>> getMenuItemsGreaterThan(
	         @PathVariable Double price) {
	     return menuItemService.getMenuItemsGreaterThan(price);
	 }
	 @GetMapping("/name/{itemName}")
	 public ResponseEntity<ResponseStructure<List<MenuItem>>> getMenuItemsByName(
	         @PathVariable String itemName) {
	     return menuItemService.getMenuItemsByName(itemName);
	 }
}
