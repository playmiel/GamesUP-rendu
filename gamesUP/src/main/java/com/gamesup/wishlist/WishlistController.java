package com.gamesup.wishlist;

import com.gamesup.security.CurrentUser;
import com.gamesup.wishlist.dto.WishlistResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
public class WishlistController {

	private final WishlistService wishlistService;

	@GetMapping
	public WishlistResponse get(CurrentUser currentUser) {
		return wishlistService.get(currentUser.id());
	}

	@PutMapping("/games/{gameId}")
	public WishlistResponse addGame(@PathVariable Long gameId, CurrentUser currentUser) {
		return wishlistService.addGame(currentUser.id(), gameId);
	}

	@DeleteMapping("/games/{gameId}")
	public WishlistResponse removeGame(@PathVariable Long gameId, CurrentUser currentUser) {
		return wishlistService.removeGame(currentUser.id(), gameId);
	}
}
