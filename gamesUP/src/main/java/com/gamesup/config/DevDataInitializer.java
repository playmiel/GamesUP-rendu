package com.gamesup.config;

import com.gamesup.author.Author;
import com.gamesup.author.AuthorRepository;
import com.gamesup.category.Category;
import com.gamesup.category.CategoryRepository;
import com.gamesup.game.Game;
import com.gamesup.game.GameRepository;
import com.gamesup.publisher.Publisher;
import com.gamesup.publisher.PublisherRepository;
import com.gamesup.purchase.Purchase;
import com.gamesup.purchase.PurchaseLine;
import com.gamesup.purchase.PurchaseRepository;
import com.gamesup.purchase.PurchaseStatus;
import com.gamesup.review.Review;
import com.gamesup.review.ReviewRepository;
import com.gamesup.user.Role;
import com.gamesup.user.User;
import com.gamesup.user.UserRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Jeu de données de démonstration (profil « dev » uniquement) : catalogue de 15 jeux,
 * un client de démonstration et quelques clients fictifs avec achats et avis.
 * Les identifiants des jeux (1 à 15) correspondent au jeu de données synthétique de l'API Python.
 */
@Component
@Profile("dev")
@Order(2)
@RequiredArgsConstructor
public class DevDataInitializer implements ApplicationRunner {

	private static final Logger LOG = LoggerFactory.getLogger(DevDataInitializer.class);
	private static final String DEMO_PASSWORD = "Client123!";

	private final CategoryRepository categoryRepository;
	private final PublisherRepository publisherRepository;
	private final AuthorRepository authorRepository;
	private final GameRepository gameRepository;
	private final UserRepository userRepository;
	private final PurchaseRepository purchaseRepository;
	private final ReviewRepository reviewRepository;
	private final PasswordEncoder passwordEncoder;

	private final Map<String, Category> categories = new HashMap<>();
	private final Map<String, Publisher> publishers = new HashMap<>();
	private final Map<String, Author> authors = new HashMap<>();

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		if (gameRepository.count() > 0) {
			return;
		}
		List<Game> games = new ArrayList<>();
		games.add(game("Catan", "Colonisez une île, commercez et construisez.", "39.90", 2, 4, 10, "Stratégie", "Kosmos", "Klaus Teuber"));
		games.add(game("Les Aventuriers du Rail", "Reliez les villes d'Europe en posant vos wagons.", "44.90", 2, 5, 8, "Famille", "Days of Wonder", "Alan R. Moon"));
		games.add(game("Pandemic", "Ensemble, enrayez quatre épidémies mondiales.", "39.90", 2, 4, 8, "Coopératif", "Z-Man Games", "Matt Leacock"));
		games.add(game("7 Wonders", "Développez votre civilisation en trois âges.", "49.90", 3, 7, 10, "Stratégie", "Repos Production", "Antoine Bauza"));
		games.add(game("Dixit", "Faites deviner vos cartes illustrées… mais pas trop.", "34.90", 3, 8, 8, "Ambiance", "Libellud", "Jean-Louis Roubira"));
		games.add(game("Carcassonne", "Posez des tuiles et construisez le paysage médiéval.", "34.90", 2, 5, 7, "Famille", "Hans im Glück", "Klaus-Jürgen Wrede"));
		games.add(game("Splendor", "Marchand de pierres précieuses à la Renaissance.", "34.90", 2, 4, 10, "Famille", "Space Cowboys", "Marc André"));
		games.add(game("Codenames", "Retrouvez vos agents grâce aux indices de votre espion.", "24.90", 2, 8, 10, "Ambiance", "Czech Games Edition", "Vlaada Chvátil"));
		games.add(game("Terraforming Mars", "Rendez Mars habitable en gérant votre corporation.", "59.90", 1, 5, 12, "Experts", "Intrafin", "Jacob Fryxelius"));
		games.add(game("Azul", "Décorez le palais royal avec les plus beaux azulejos.", "39.90", 2, 4, 8, "Famille", "Plan B Games", "Michael Kiesling"));
		games.add(game("L'Île interdite", "Récupérez les trésors avant que l'île ne sombre.", "19.90", 2, 4, 10, "Coopératif", "Cocktail Games", "Matt Leacock"));
		games.add(game("Time's Up! Party", "Faites deviner des personnages en trois manches.", "24.90", 4, 12, 12, "Ambiance", "Repos Production", "Peter Sarrett"));
		games.add(game("Agricola", "Développez votre ferme au XVIIe siècle.", "54.90", 1, 4, 12, "Experts", "Funforge", "Uwe Rosenberg"));
		games.add(game("Hanabi", "Tirez un feu d'artifice sans voir vos propres cartes.", "9.90", 2, 5, 8, "Coopératif", "Cocktail Games", "Antoine Bauza"));
		games.add(game("Small World", "Des peuples fantastiques se disputent un monde trop petit.", "49.90", 2, 5, 8, "Stratégie", "Days of Wonder", "Philippe Keyaerts"));
		gameRepository.saveAll(games);

		// Profils de goûts : stratégie/experts, famille, coopératif, ambiance (indices dans la liste ci-dessus)
		User demo = client("client@gamesup.fr", "Camille", "Martin");
		history(demo, games, Map.of(2, 5, 1, 4)); // Pandemic, Les Aventuriers du Rail

		history(client("alice@demo.gamesup.fr", "Alice", "Bernard"), games, Map.of(0, 5, 3, 5, 8, 4, 14, 4));
		history(client("bruno@demo.gamesup.fr", "Bruno", "Petit"), games, Map.of(0, 4, 3, 4, 12, 5, 8, 5));
		history(client("chloe@demo.gamesup.fr", "Chloé", "Robert"), games, Map.of(1, 5, 5, 4, 6, 5, 9, 4));
		history(client("david@demo.gamesup.fr", "David", "Richard"), games, Map.of(1, 4, 9, 5, 6, 4));
		history(client("emma@demo.gamesup.fr", "Emma", "Durand"), games, Map.of(2, 5, 10, 5, 13, 4, 1, 3));
		history(client("farid@demo.gamesup.fr", "Farid", "Moreau"), games, Map.of(4, 5, 7, 5, 11, 4, 2, 3));
		LOG.info("Données de démonstration chargées : {} jeux, client de démo client@gamesup.fr / {}",
				games.size(), DEMO_PASSWORD);
	}

	private Game game(String name, String description, String price, int minPlayers, int maxPlayers, int minAge,
			String category, String publisher, String author) {
		Game game = new Game();
		game.setName(name);
		game.setDescription(description);
		game.setPrice(new BigDecimal(price));
		game.setEditionNumber(1);
		game.setMinPlayers(minPlayers);
		game.setMaxPlayers(maxPlayers);
		game.setMinAge(minAge);
		game.setCategory(categories.computeIfAbsent(category, n -> categoryRepository.save(new Category(n))));
		game.setPublisher(publishers.computeIfAbsent(publisher, n -> publisherRepository.save(new Publisher(n))));
		game.setAuthors(new HashSet<>(Set.of(authors.computeIfAbsent(author, n -> authorRepository.save(new Author(n))))));
		game.initInventory(25);
		return game;
	}

	private User client(String email, String firstName, String lastName) {
		return userRepository.save(new User(email, passwordEncoder.encode(DEMO_PASSWORD), firstName, lastName, Role.CLIENT));
	}

	/** Une commande livrée par jeu, suivie d'un avis (note de 1 à 5). */
	private void history(User user, List<Game> games, Map<Integer, Integer> ratingsByGameIndex) {
		ratingsByGameIndex.forEach((index, rating) -> {
			Game game = games.get(index);
			Purchase purchase = new Purchase(user);
			purchase.setStatus(PurchaseStatus.DELIVERED);
			purchase.addLine(new PurchaseLine(game, 1, game.getPrice()));
			purchaseRepository.save(purchase);
			game.getInventory().decrease(1);
			reviewRepository.save(new Review(user, game, rating, null));
		});
	}
}
