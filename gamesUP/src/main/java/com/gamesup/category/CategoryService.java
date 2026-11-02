package com.gamesup.category;

import com.gamesup.category.dto.CategoryRequest;
import com.gamesup.category.dto.CategoryResponse;
import java.util.List;

public interface CategoryService {

	List<CategoryResponse> findAll();

	CategoryResponse findById(Long id);

	CategoryResponse create(CategoryRequest request);

	CategoryResponse update(Long id, CategoryRequest request);

	void delete(Long id);
}
