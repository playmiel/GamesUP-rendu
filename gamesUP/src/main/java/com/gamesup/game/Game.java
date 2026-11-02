package com.gamesup.game;

import com.gamesup.author.Author;
import com.gamesup.category.Category;
import com.gamesup.common.persistence.BaseEntity;
import com.gamesup.inventory.Inventory;
import com.gamesup.publisher.Publisher;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "games")
@Getter
@Setter
@NoArgsConstructor
public class Game extends BaseEntity {

	@Column(nullable = false, length = 150)
	private String name;

	@Column(length = 2000)
	private String description;

	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal price;

	/** Numéro d'édition (ex « numEdition » dans le code d'origine). */
	private Integer editionNumber;

	private Integer minPlayers;

	private Integer maxPlayers;

	private Integer minAge;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "category_id", nullable = false)
	private Category category;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "publisher_id", nullable = false)
	private Publisher publisher;

	@ManyToMany
	@JoinTable(name = "game_authors",
			joinColumns = @JoinColumn(name = "game_id"),
			inverseJoinColumns = @JoinColumn(name = "author_id"))
	private Set<Author> authors = new HashSet<>();

	@OneToOne(mappedBy = "game", cascade = CascadeType.ALL, orphanRemoval = true)
	private Inventory inventory;

	/** Crée la ligne de stock associée au jeu (relation bidirectionnelle). */
	public void initInventory(int quantity) {
		this.inventory = new Inventory(this, quantity);
	}

	public int getStockQuantity() {
		return inventory == null ? 0 : inventory.getQuantity();
	}
}
