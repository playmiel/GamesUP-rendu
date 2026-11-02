package com.gamesup.wishlist.dto;

import com.gamesup.game.dto.GameResponse;
import com.gamesup.wishlist.Wishlist;
import java.util.List;

public record WishlistResponse(List<GameResponse> games) {

	public static WishlistResponse from(Wishlist wishlist) {
		return new WishlistResponse(wishlist.getGames().stream().map(GameResponse::from).toList());
	}

	public static WishlistResponse empty() {
		return new WishlistResponse(List.of());
	}
}
