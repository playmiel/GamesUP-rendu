package com.gamesup.publisher;

import com.gamesup.common.exception.ConflictException;
import com.gamesup.common.exception.ResourceNotFoundException;
import com.gamesup.game.GameRepository;
import com.gamesup.publisher.dto.PublisherRequest;
import com.gamesup.publisher.dto.PublisherResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class PublisherServiceImpl implements PublisherService {

	private static final String RESOURCE = "Éditeur";

	private final PublisherRepository publisherRepository;
	private final GameRepository gameRepository;

	@Override
	@Transactional(readOnly = true)
	public List<PublisherResponse> findAll() {
		return publisherRepository.findAll(Sort.by("name")).stream().map(PublisherResponse::from).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public PublisherResponse findById(Long id) {
		return PublisherResponse.from(getEntity(id));
	}

	@Override
	public PublisherResponse create(PublisherRequest request) {
		String name = request.name().trim();
		if (publisherRepository.existsByNameIgnoreCase(name)) {
			throw new ConflictException("Le nom « " + name + " » est déjà utilisé");
		}
		return PublisherResponse.from(publisherRepository.save(new Publisher(name)));
	}

	@Override
	public PublisherResponse update(Long id, PublisherRequest request) {
		Publisher entity = getEntity(id);
		String name = request.name().trim();
		if (publisherRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
			throw new ConflictException("Le nom « " + name + " » est déjà utilisé");
		}
		entity.setName(name);
		return PublisherResponse.from(entity);
	}

	@Override
	public void delete(Long id) {
		Publisher entity = getEntity(id);
		if (gameRepository.existsByPublisherId(id)) {
			throw new ConflictException("Suppression impossible : au moins un jeu y est rattaché");
		}
		publisherRepository.delete(entity);
	}

	private Publisher getEntity(Long id) {
		return publisherRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(RESOURCE, id));
	}
}
