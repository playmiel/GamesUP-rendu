package com.gamesup.author;

import com.gamesup.common.persistence.BaseEntity;
import com.gamesup.game.Game;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "authors")
@Getter
@Setter
@NoArgsConstructor
public class Author extends BaseEntity {

	@Column(nullable = false, length = 120)
	private String name;

	/** Côté inverse de la relation, la table de jointure est portée par {@link Game}. */
	@ManyToMany(mappedBy = "authors")
	private Set<Game> games = new HashSet<>();

	public Author(String name) {
		this.name = name;
	}
}
