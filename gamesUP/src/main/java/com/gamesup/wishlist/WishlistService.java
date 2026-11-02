package com.gamesup.wishlist;

import com.gamesup.wishlist.dto.WishlistResponse;

public interface WishlistService {

	WishlistResponse get(Long userId);

	WishlistResponse addGame(Long userId, Long gameId);

	WishlistResponse removeGame(Long userId, Long gameId);
}
