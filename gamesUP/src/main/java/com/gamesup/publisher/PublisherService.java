package com.gamesup.publisher;

import com.gamesup.publisher.dto.PublisherRequest;
import com.gamesup.publisher.dto.PublisherResponse;
import java.util.List;

public interface PublisherService {

	List<PublisherResponse> findAll();

	PublisherResponse findById(Long id);

	PublisherResponse create(PublisherRequest request);

	PublisherResponse update(Long id, PublisherRequest request);

	void delete(Long id);
}
