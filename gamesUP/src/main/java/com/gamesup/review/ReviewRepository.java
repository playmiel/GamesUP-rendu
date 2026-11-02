package com.gamesup.review;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review, Long> {

	@EntityGraph(attributePaths = "user")
	Page<Review> findByGameId(Long gameId, Pageable pageable);

	List<Review> findByUserId(Long userId);

	boolean existsByUserIdAndGameId(Long userId, Long gameId);
}
