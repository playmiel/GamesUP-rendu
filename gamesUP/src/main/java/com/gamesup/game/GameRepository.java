package com.gamesup.game;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface GameRepository extends JpaRepository<Game, Long>, JpaSpecificationExecutor<Game> {

	/** Les associations « to-one » sont chargées en une seule requête (pas de N+1). */
	@Override
	@EntityGraph(attributePaths = {"category", "publisher", "inventory"})
	Page<Game> findAll(Specification<Game> specification, Pageable pageable);

	@Override
	@EntityGraph(attributePaths = {"category", "publisher", "inventory", "authors"})
	Optional<Game> findById(Long id);

	boolean existsByCategoryId(Long categoryId);

	boolean existsByPublisherId(Long publisherId);

	boolean existsByAuthorsId(Long authorId);
}
