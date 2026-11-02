package com.gamesup.purchase;

/** Projection : un client a acheté un jeu (note éventuelle issue de son avis). */
public interface UserGameInteraction {

	Long getUserId();

	Long getGameId();

	Integer getRating();
}
