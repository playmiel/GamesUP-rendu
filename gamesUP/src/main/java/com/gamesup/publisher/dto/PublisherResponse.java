package com.gamesup.publisher.dto;

import com.gamesup.publisher.Publisher;

public record PublisherResponse(Long id, String name) {

	public static PublisherResponse from(Publisher entity) {
		return new PublisherResponse(entity.getId(), entity.getName());
	}
}
