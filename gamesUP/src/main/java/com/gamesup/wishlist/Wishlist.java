package com.gamesup.wishlist;

import com.gamesup.common.persistence.BaseEntity;
import com.gamesup.game.Game;
import com.gamesup.user.User;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "wishlists")
@Getter
@Setter
@NoArgsConstructor
public class Wishlist extends BaseEntity {

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false, unique = true)
	private User user;

	@ManyToMany
	@JoinTable(name = "wishlist_games",
			joinColumns = @JoinColumn(name = "wishlist_id"),
			inverseJoinColumns = @JoinColumn(name = "game_id"))
	private Set<Game> games = new LinkedHashSet<>();

	public Wishlist(User user) {
		this.user = user;
	}
}
