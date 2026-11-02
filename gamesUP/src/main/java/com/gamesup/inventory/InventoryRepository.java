package com.gamesup.inventory;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

	Optional<Inventory> findByGameId(Long gameId);

	@Override
	@EntityGraph(attributePaths = "game")
	Page<Inventory> findAll(Pageable pageable);
}
