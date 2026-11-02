package com.gamesup.recommendation;

import com.gamesup.recommendation.dto.RecommendationResponse;
import com.gamesup.recommendation.dto.TrainingReport;
import com.gamesup.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
public class RecommendationController {

	private final RecommendationService recommendationService;

	@GetMapping
	public RecommendationResponse forCurrentUser(CurrentUser currentUser,
			@RequestParam(required = false) Integer limit) {
		return recommendationService.recommendFor(currentUser.id(), limit);
	}

	@PostMapping("/model/train")
	@PreAuthorize("hasRole('ADMIN')")
	public TrainingReport train() {
		return recommendationService.trainModel();
	}
}
