package com.gamesup.wishlist;

import com.gamesup.common.exception.ResourceNotFoundException;
import com.gamesup.game.Game;
import com.gamesup.game.GameRepository;
import com.gamesup.user.User;
import com.gamesup.user.UserRepository;
import com.gamesup.wishlist.dto.WishlistResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class WishlistServiceImpl implements WishlistService {

	private final WishlistRepository wishlistRepository;
	private final GameRepository gameRepository;
	private final UserRepository userRepository;

	@Override
	@Transactional(readOnly = true)
	public WishlistResponse get(Long userId) {
		return wishlistRepository.findByUserId(userId).map(WishlistResponse::from).orElseGet(WishlistResponse::empty);
	}

	@Override
	public WishlistResponse addGame(Long userId, Long gameId) {
		Game game = gameRepository.findById(gameId).orElseThrow(() -> new ResourceNotFoundException("Jeu", gameId));
		Wishlist wishlist = wishlistRepository.findByUserId(userId).orElseGet(() -> createFor(userId));
		wishlist.getGames().add(game); // Set : ajout idempotent
		return WishlistResponse.from(wishlist);
	}

	@Override
	public WishlistResponse removeGame(Long userId, Long gameId) {
		return wishlistRepository.findByUserId(userId)
				.map(wishlist -> {
					wishlist.getGames().removeIf(game -> game.getId().equals(gameId));
					return WishlistResponse.from(wishlist);
				})
				.orElseGet(WishlistResponse::empty);
	}

	private Wishlist createFor(Long userId) {
		User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("Utilisateur", userId));
		return wishlistRepository.save(new Wishlist(user));
	}
}
