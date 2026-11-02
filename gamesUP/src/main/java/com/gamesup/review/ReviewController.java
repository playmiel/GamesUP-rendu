package com.gamesup.review;

import com.gamesup.review.dto.ReviewRequest;
import com.gamesup.review.dto.ReviewResponse;
import com.gamesup.security.CurrentUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ReviewController {

	private final ReviewService reviewService;

	@GetMapping("/api/games/{gameId}/reviews")
	public Page<ReviewResponse> findByGame(@PathVariable Long gameId,
			@ParameterObject @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
		return reviewService.findByGame(gameId, pageable);
	}

	@PostMapping("/api/games/{gameId}/reviews")
	public ResponseEntity<ReviewResponse> create(@PathVariable Long gameId, @Valid @RequestBody ReviewRequest request,
			CurrentUser currentUser) {
		return ResponseEntity.status(HttpStatus.CREATED).body(reviewService.create(currentUser.id(), gameId, request));
	}

	@PutMapping("/api/reviews/{id}")
	public ReviewResponse update(@PathVariable Long id, @Valid @RequestBody ReviewRequest request,
			CurrentUser currentUser) {
		return reviewService.update(id, currentUser.id(), request);
	}

	@DeleteMapping("/api/reviews/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id, CurrentUser currentUser) {
		reviewService.delete(id, currentUser.id(), currentUser.admin());
		return ResponseEntity.noContent().build();
	}
}
