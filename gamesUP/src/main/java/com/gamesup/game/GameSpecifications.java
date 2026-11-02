package com.gamesup.game;

import com.gamesup.game.dto.GameSearchCriteria;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;

/**
 * Construit dynamiquement la requête de recherche (Criteria API) :
 * chaque critère renseigné ajoute un prédicat, les autres sont ignorés.
 */
public final class GameSpecifications {

	private GameSpecifications() {
	}

	public static Specification<Game> fromCriteria(GameSearchCriteria criteria) {
		List<Specification<Game>> specs = new ArrayList<>();
		if (criteria != null) {
			if (criteria.name() != null && !criteria.name().isBlank()) {
				specs.add(nameContains(criteria.name()));
			}
			if (criteria.categoryId() != null) {
				specs.add(hasCategory(criteria.categoryId()));
			}
			if (criteria.publisherId() != null) {
				specs.add(hasPublisher(criteria.publisherId()));
			}
			if (criteria.authorId() != null) {
				specs.add(hasAuthor(criteria.authorId()));
			}
			if (criteria.minPrice() != null) {
				specs.add((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("price"), criteria.minPrice()));
			}
			if (criteria.maxPrice() != null) {
				specs.add((root, query, cb) -> cb.lessThanOrEqualTo(root.get("price"), criteria.maxPrice()));
			}
			if (criteria.players() != null) {
				specs.add(playableBy(criteria.players()));
			}
			if (criteria.age() != null) {
				specs.add(suitableForAge(criteria.age()));
			}
			if (Boolean.TRUE.equals(criteria.inStock())) {
				specs.add((root, query, cb) -> cb.greaterThan(root.get("inventory").get("quantity"), 0));
			}
		}
		return Specification.allOf(specs);
	}

	static Specification<Game> nameContains(String fragment) {
		String pattern = "%" + escapeLike(fragment.trim().toLowerCase(Locale.ROOT)) + "%";
		return (root, query, cb) -> cb.like(cb.lower(root.get("name")), pattern, '\\');
	}

	static Specification<Game> hasCategory(Long categoryId) {
		return (root, query, cb) -> cb.equal(root.get("category").get("id"), categoryId);
	}

	static Specification<Game> hasPublisher(Long publisherId) {
		return (root, query, cb) -> cb.equal(root.get("publisher").get("id"), publisherId);
	}

	/** Sous-requête EXISTS : évite les doublons qu'une jointure sur une collection provoquerait. */
	static Specification<Game> hasAuthor(Long authorId) {
		return (root, query, cb) -> {
			Subquery<Long> subquery = query.subquery(Long.class);
			Root<Game> game = subquery.from(Game.class);
			Join<Object, Object> author = game.join("authors");
			subquery.select(game.get("id"))
					.where(cb.equal(game.get("id"), root.get("id")), cb.equal(author.get("id"), authorId));
			return cb.exists(subquery);
		};
	}

	static Specification<Game> playableBy(int players) {
		return (root, query, cb) -> cb.and(
				cb.lessThanOrEqualTo(root.get("minPlayers"), players),
				cb.greaterThanOrEqualTo(root.get("maxPlayers"), players));
	}

	static Specification<Game> suitableForAge(int age) {
		return (root, query, cb) -> cb.or(
				cb.isNull(root.get("minAge")),
				cb.lessThanOrEqualTo(root.get("minAge"), age));
	}

	private static String escapeLike(String value) {
		return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
	}
}
