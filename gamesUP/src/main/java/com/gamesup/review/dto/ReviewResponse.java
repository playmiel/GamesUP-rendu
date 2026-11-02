package com.gamesup.review.dto;

import com.gamesup.review.Review;
import com.gamesup.user.User;
import java.time.LocalDateTime;

public record ReviewResponse(Long id, Long gameId, Long userId, String authorName, int rating, String comment,
		LocalDateTime createdAt) {

	public static ReviewResponse from(Review review) {
		User user = review.getUser();
		return new ReviewResponse(review.getId(), review.getGame().getId(), user.getId(),
				displayName(user), review.getRating(), review.getComment(), review.getCreatedAt());
	}

	/** « Prénom N. » : on n'expose pas le nom complet des clients. */
	private static String displayName(User user) {
		String lastName = user.getLastName();
		return lastName == null || lastName.isBlank()
				? user.getFirstName()
				: user.getFirstName() + " " + lastName.charAt(0) + ".";
	}
}
