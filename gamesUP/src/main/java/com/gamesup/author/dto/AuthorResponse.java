package com.gamesup.author.dto;

import com.gamesup.author.Author;

public record AuthorResponse(Long id, String name) {

	public static AuthorResponse from(Author author) {
		return new AuthorResponse(author.getId(), author.getName());
	}
}
