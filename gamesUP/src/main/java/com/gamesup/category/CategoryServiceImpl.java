package com.gamesup.category;

import com.gamesup.common.exception.ConflictException;
import com.gamesup.common.exception.ResourceNotFoundException;
import com.gamesup.game.GameRepository;
import com.gamesup.category.dto.CategoryRequest;
import com.gamesup.category.dto.CategoryResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryServiceImpl implements CategoryService {

	private static final String RESOURCE = "Catégorie";

	private final CategoryRepository categoryRepository;
	private final GameRepository gameRepository;

	@Override
	@Transactional(readOnly = true)
	public List<CategoryResponse> findAll() {
		return categoryRepository.findAll(Sort.by("name")).stream().map(CategoryResponse::from).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public CategoryResponse findById(Long id) {
		return CategoryResponse.from(getEntity(id));
	}

	@Override
	public CategoryResponse create(CategoryRequest request) {
		String name = request.name().trim();
		if (categoryRepository.existsByNameIgnoreCase(name)) {
			throw new ConflictException("Le nom « " + name + " » est déjà utilisé");
		}
		return CategoryResponse.from(categoryRepository.save(new Category(name)));
	}

	@Override
	public CategoryResponse update(Long id, CategoryRequest request) {
		Category entity = getEntity(id);
		String name = request.name().trim();
		if (categoryRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
			throw new ConflictException("Le nom « " + name + " » est déjà utilisé");
		}
		entity.setName(name);
		return CategoryResponse.from(entity);
	}

	@Override
	public void delete(Long id) {
		Category entity = getEntity(id);
		if (gameRepository.existsByCategoryId(id)) {
			throw new ConflictException("Suppression impossible : au moins un jeu y est rattaché");
		}
		categoryRepository.delete(entity);
	}

	private Category getEntity(Long id) {
		return categoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(RESOURCE, id));
	}
}
