package com.gamesup.purchase;

import com.gamesup.common.persistence.BaseEntity;
import com.gamesup.game.Game;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "purchase_lines")
@Getter
@Setter
@NoArgsConstructor
public class PurchaseLine extends BaseEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "purchase_id", nullable = false)
	private Purchase purchase;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "game_id", nullable = false)
	private Game game;

	@Column(nullable = false)
	private int quantity;

	/** Prix figé au moment de l'achat : une hausse de prix ne modifie pas les commandes passées. */
	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal unitPrice;

	public PurchaseLine(Game game, int quantity, BigDecimal unitPrice) {
		this.game = game;
		this.quantity = quantity;
		this.unitPrice = unitPrice;
	}

	public BigDecimal getSubtotal() {
		return unitPrice.multiply(BigDecimal.valueOf(quantity));
	}
}
