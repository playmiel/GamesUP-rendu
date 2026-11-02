package com.gamesup.category;

import static com.gamesup.support.TestData.category;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gamesup.category.dto.CategoryRequest;
import com.gamesup.common.exception.ConflictException;
import com.gamesup.game.GameRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

	@Mock
	private CategoryRepository categoryRepository;
	@Mock
	private GameRepository gameRepository;
	@InjectMocks
	private CategoryServiceImpl categoryService;

	@Test
	void createTrimsNameAndSaves() {
		when(categoryRepository.existsByNameIgnoreCase("Ambiance")).thenReturn(false);
		when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> {
			Category saved = invocation.getArgument(0);
			saved.setId(3L);
			return saved;
		});

		assertThat(categoryService.create(new CategoryRequest("  Ambiance "))).extracting("id", "name")
				.containsExactly(3L, "Ambiance");
	}

	@Test
	void createRejectsDuplicateName() {
		when(categoryRepository.existsByNameIgnoreCase("Famille")).thenReturn(true);
		assertThatThrownBy(() -> categoryService.create(new CategoryRequest("Famille")))
				.isInstanceOf(ConflictException.class);
		verify(categoryRepository, never()).save(any());
	}

	@Test
	void updateRejectsNameUsedByAnotherCategory() {
		when(categoryRepository.findById(1L)).thenReturn(Optional.of(category(1, "Famille")));
		when(categoryRepository.existsByNameIgnoreCaseAndIdNot("Experts", 1L)).thenReturn(true);
		assertThatThrownBy(() -> categoryService.update(1L, new CategoryRequest("Experts")))
				.isInstanceOf(ConflictException.class);
	}

	@Test
	void deleteRejectsCategoryStillUsedByGames() {
		when(categoryRepository.findById(1L)).thenReturn(Optional.of(category(1, "Famille")));
		when(gameRepository.existsByCategoryId(1L)).thenReturn(true);
		assertThatThrownBy(() -> categoryService.delete(1L)).isInstanceOf(ConflictException.class);
		verify(categoryRepository, never()).delete(any());
	}
}
