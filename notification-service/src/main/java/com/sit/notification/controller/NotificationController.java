package com.sit.notification.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sit.common.models.ApiResponse;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

	@GetMapping("/test")
	public ResponseEntity<ApiResponse<String>> testEndpoint() {
		return ResponseEntity.ok(new ApiResponse<>("SUCCESS", "Needs to implement business logic", null));
	}
	
}
