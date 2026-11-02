package com.gamesup.game;

import static com.gamesup.support.TestData.author;
import static com.gamesup.support.TestData.category;
import static com.gamesup.support.TestData.game;
import static com.gamesup.support.TestData.publisher;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gamesup.author.AuthorRepository;
import com.gamesup.category.CategoryRepository;
import com.gamesup.common.exception.ResourceNotFoundException;
import com.gamesup.game.dto.GameRequest;
import com.gamesup.game.dto.GameResponse;
import com.gamesup.publisher.PublisherRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GameServiceImplTest {

	@Mock
	private GameRepository gameRepository;
	@Mock
	private CategoryRepository categoryRepository;
	@Mock
	private PublisherRepository publisherRepository;
	@Mock
	private AuthorRepository authorRepository;
	@InjectMocks
	private GameServiceImpl gameService;

	private static GameRequest request(Set<Long> authorIds) {
		return new GameRequest(" Azul ", "Tuiles", new BigDecimal("39.90"), 1, 2, 4, 8, 1L, 2L, authorIds, 7);
	}

	@Test
	void createBuildsGameWithRelationsAndInitialStock() {
		when(categoryRepository.findById(1L)).thenReturn(Optional.of(category(1, "Famille")));
		when(publisherRepository.findById(2L)).thenReturn(Optional.of(publisher(2, "Plan B")));
		when(authorRepository.findAllById(Set.of(3L))).thenReturn(List.of(author(3, "Kiesling")));
		when(gameRepository.save(any(Game.class))).thenAnswer(invocation -> {
			Game saved = invocation.getArgument(0);
			saved.setId(10L);
			return saved;
		});

		GameResponse response = gameService.create(request(Set.of(3L)));

		assertThat(response.id()).isEqualTo(10L);
		assertThat(response.name()).isEqualTo("Azul");
		assertThat(response.category().name()).isEqualTo("Famille");
		assertThat(response.authors()).extracting("name").containsExactly("Kiesling");
		assertThat(response.stock()).isEqualTo(7);
		assertThat(response.available()).isTrue();
	}

	@Test
	void createFailsWhenCategoryIsUnknown() {
		when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> gameService.create(request(null)))
				.isInstanceOf(ResourceNotFoundException.class)
				.hasMessageContaining("Catégorie");
	}

	@Test
	void createFailsWhenAnAuthorIsUnknown() {
		when(categoryRepository.findById(1L)).thenReturn(Optional.of(category(1, "Famille")));
		when(publisherRepository.findById(2L)).thenReturn(Optional.of(publisher(2, "Plan B")));
		when(authorRepository.findAllById(Set.of(3L, 4L))).thenReturn(List.of(author(3, "Kiesling")));

		assertThatThrownBy(() -> gameService.create(request(Set.of(3L, 4L))))
				.isInstanceOf(ResourceNotFoundException.class)
				.hasMessageContaining("Auteur");
	}

	@Test
	void findAllByIdsInOrderKeepsRequestedOrderAndSkipsUnknownIds() {
		when(gameRepository.findAllById(List.of(2L, 99L, 1L, 2L)))
				.thenReturn(List.of(game(1, "Catan", "30", 1), game(2, "Dixit", "20", 0)));

		List<GameResponse> games = gameService.findAllByIdsInOrder(List.of(2L, 99L, 1L, 2L));

		assertThat(games).extracting(GameResponse::name).containsExactly("Dixit", "Catan");
		assertThat(games.get(0).available()).isFalse();
		assertThat(gameService.findAllByIdsInOrder(List.of())).isEmpty();
	}

	@Test
	void deleteFlushesToDetectForeignKeyViolations() {
		Game game = game(5, "Hanabi", "9.90", 1);
		when(gameRepository.findById(5L)).thenReturn(Optional.of(game));

		gameService.delete(5L);

		verify(gameRepository).delete(game);
		verify(gameRepository).flush();
	}

	@Test
	void findByIdFailsWhenGameIsUnknown() {
		when(gameRepository.findById(42L)).thenReturn(Optional.empty());
		assertThatThrownBy(() -> gameService.findById(42L)).isInstanceOf(ResourceNotFoundException.class);
	}
}
