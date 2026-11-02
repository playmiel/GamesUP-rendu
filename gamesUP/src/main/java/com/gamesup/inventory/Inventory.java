package com.gamesup.inventory;

import com.gamesup.common.persistence.BaseEntity;
import com.gamesup.game.Game;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Stock d'un jeu (remplace la HashMap&lt;Game, Integer&gt; d'origine).
 * Le verrou optimiste {@link Version} évite la survente en cas de commandes simultanées.
 */
@Entity
@Table(name = "inventories")
@Getter
@Setter
@NoArgsConstructor
public class Inventory extends BaseEntity {

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "game_id", nullable = false, unique = true)
	private Game game;

	@Column(nullable = false)
	private int quantity;

	@Version
	private Long version;

	public Inventory(Game game, int quantity) {
		this.game = game;
		this.quantity = quantity;
	}

	public boolean canSupply(int requested) {
		return quantity >= requested;
	}

	public void decrease(int amount) {
		if (!canSupply(amount)) {
			throw new IllegalStateException("Stock insuffisant");
		}
		quantity -= amount;
	}

	public void increase(int amount) {
		quantity += amount;
	}
}
