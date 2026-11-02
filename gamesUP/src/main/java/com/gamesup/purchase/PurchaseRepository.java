package com.gamesup.purchase;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PurchaseRepository extends JpaRepository<Purchase, Long> {

	@EntityGraph(attributePaths = "user")
	Page<Purchase> findByUserId(Long userId, Pageable pageable);

	@Override
	@EntityGraph(attributePaths = "user")
	Page<Purchase> findAll(Pageable pageable);

	@EntityGraph(attributePaths = {"user", "lines", "lines.game"})
	Optional<Purchase> findWithLinesById(Long id);

	@Query("""
			select count(l) > 0 from PurchaseLine l
			where l.purchase.user.id = :userId and l.game.id = :gameId
			and l.purchase.status <> com.gamesup.purchase.PurchaseStatus.CANCELLED
			""")
	boolean hasPurchased(@Param("userId") Long userId, @Param("gameId") Long gameId);

	/** Jeux achetés par un utilisateur (hors commandes annulées) : entrée du modèle de recommandation. */
	@Query("""
			select distinct l.game.id from PurchaseLine l
			where l.purchase.user.id = :userId
			and l.purchase.status <> com.gamesup.purchase.PurchaseStatus.CANCELLED
			""")
	List<Long> findPurchasedGameIds(@Param("userId") Long userId);

	/** Jeux les plus vendus : solution de repli quand le moteur de recommandation est indisponible. */
	@Query("""
			select l.game.id from PurchaseLine l
			where l.purchase.status <> com.gamesup.purchase.PurchaseStatus.CANCELLED
			group by l.game.id
			order by sum(l.quantity) desc
			""")
	List<Long> findBestSellingGameIds(Pageable pageable);

	/** Toutes les interactions client / jeu, avec la note de l'avis s'il existe : jeu d'entraînement du modèle. */
	@Query("""
			select p.user.id as userId, l.game.id as gameId, max(r.rating) as rating
			from PurchaseLine l
			join l.purchase p
			left join Review r on r.user.id = p.user.id and r.game.id = l.game.id
			where p.status <> com.gamesup.purchase.PurchaseStatus.CANCELLED
			group by p.user.id, l.game.id
			""")
	List<UserGameInteraction> findAllInteractions();
}
