package com.gamesup.category.dto;

import com.gamesup.category.Category;

public record CategoryResponse(Long id, String name) {

	public static CategoryResponse from(Category entity) {
		return new CategoryResponse(entity.getId(), entity.getName());
	}
}
