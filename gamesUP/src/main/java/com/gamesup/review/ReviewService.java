package com.gamesup.review;

import com.gamesup.review.dto.ReviewRequest;
import com.gamesup.review.dto.ReviewResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ReviewService {

	Page<ReviewResponse> findByGame(Long gameId, Pageable pageable);

	/** Avis « vérifié » : seul un client ayant acheté le jeu peut le noter, une seule fois. */
	ReviewResponse create(Long userId, Long gameId, ReviewRequest request);

	ReviewResponse update(Long reviewId, Long requesterId, ReviewRequest request);

	void delete(Long reviewId, Long requesterId, boolean requesterIsAdmin);
}
