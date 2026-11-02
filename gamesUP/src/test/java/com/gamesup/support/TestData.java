package com.gamesup.support;

import com.gamesup.author.Author;
import com.gamesup.category.Category;
import com.gamesup.game.Game;
import com.gamesup.publisher.Publisher;
import com.gamesup.user.Role;
import com.gamesup.user.User;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

/** Fabrique d'entités pour les tests unitaires (identifiants positionnés à la main). */
public final class TestData {

	private TestData() {
	}

	public static User user(long id, Role role) {
		User user = new User("user" + id + "@test.fr", "{noop}secret", "Prénom" + id, "Nom" + id, role);
		user.setId(id);
		return user;
	}

	public static Category category(long id, String name) {
		Category category = new Category(name);
		category.setId(id);
		return category;
	}

	public static Publisher publisher(long id, String name) {
		Publisher publisher = new Publisher(name);
		publisher.setId(id);
		return publisher;
	}

	public static Author author(long id, String name) {
		Author author = new Author(name);
		author.setId(id);
		return author;
	}

	public static Game game(long id, String name, String price, int stock) {
		Game game = new Game();
		game.setId(id);
		game.setName(name);
		game.setPrice(new BigDecimal(price));
		game.setCategory(category(1, "Stratégie"));
		game.setPublisher(publisher(1, "Éditeur"));
		game.setAuthors(new HashSet<>(Set.of(author(1, "Auteur"))));
		game.initInventory(stock);
		return game;
	}
}
