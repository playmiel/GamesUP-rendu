package com.gamesup.game;

import com.gamesup.author.Author;
import com.gamesup.author.AuthorRepository;
import com.gamesup.category.Category;
import com.gamesup.category.CategoryRepository;
import com.gamesup.common.exception.ResourceNotFoundException;
import com.gamesup.game.dto.GameRequest;
import com.gamesup.game.dto.GameResponse;
import com.gamesup.game.dto.GameSearchCriteria;
import com.gamesup.publisher.Publisher;
import com.gamesup.publisher.PublisherRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class GameServiceImpl implements GameService {

	private final GameRepository gameRepository;
	private final CategoryRepository categoryRepository;
	private final PublisherRepository publisherRepository;
	private final AuthorRepository authorRepository;

	@Override
	@Transactional(readOnly = true)
	public Page<GameResponse> search(GameSearchCriteria criteria, Pageable pageable) {
		return gameRepository.findAll(GameSpecifications.fromCriteria(criteria), pageable).map(GameResponse::from);
	}

	@Override
	@Transactional(readOnly = true)
	public GameResponse findById(Long id) {
		return GameResponse.from(getEntity(id));
	}

	@Override
	@Transactional(readOnly = true)
	public List<GameResponse> findAllByIdsInOrder(List<Long> ids) {
		if (ids == null || ids.isEmpty()) {
			return List.of();
		}
		Map<Long, Game> byId = gameRepository.findAllById(ids).stream()
				.collect(Collectors.toMap(Game::getId, Function.identity()));
		return ids.stream()
				.distinct()
				.map(byId::get)
				.filter(Objects::nonNull)
				.map(GameResponse::from)
				.toList();
	}

	@Override
	public GameResponse create(GameRequest request) {
		Game game = new Game();
		apply(game, request);
		game.initInventory(request.initialStock() == null ? 0 : request.initialStock());
		return GameResponse.from(gameRepository.save(game));
	}

	@Override
	public GameResponse update(Long id, GameRequest request) {
		Game game = getEntity(id);
		apply(game, request);
		return GameResponse.from(game);
	}

	@Override
	public void delete(Long id) {
		gameRepository.delete(getEntity(id));
		// flush immédiat : une violation de clé étrangère (jeu déjà commandé) est levée ici → HTTP 409
		gameRepository.flush();
	}

	private Game getEntity(Long id) {
		return gameRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Jeu", id));
	}

	private void apply(Game game, GameRequest request) {
		game.setName(request.name().trim());
		game.setDescription(request.description());
		game.setPrice(request.price());
		game.setEditionNumber(request.editionNumber());
		game.setMinPlayers(request.minPlayers());
		game.setMaxPlayers(request.maxPlayers());
		game.setMinAge(request.minAge());
		game.setCategory(findCategory(request.categoryId()));
		game.setPublisher(findPublisher(request.publisherId()));
		game.setAuthors(findAuthors(request.authorIds()));
	}

	private Category findCategory(Long id) {
		return categoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Catégorie", id));
	}

	private Publisher findPublisher(Long id) {
		return publisherRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Éditeur", id));
	}

	private Set<Author> findAuthors(Set<Long> ids) {
		if (ids == null || ids.isEmpty()) {
			return new HashSet<>();
		}
		List<Author> authors = authorRepository.findAllById(ids);
		if (authors.size() != ids.size()) {
			Set<Long> found = authors.stream().map(Author::getId).collect(Collectors.toSet());
			Long missing = ids.stream().filter(id -> !found.contains(id)).findFirst().orElse(null);
			throw new ResourceNotFoundException("Auteur", missing);
		}
		return new HashSet<>(authors);
	}
}
