package com.gamesup.author;

import com.gamesup.author.dto.AuthorRequest;
import com.gamesup.author.dto.AuthorResponse;
import com.gamesup.common.exception.ConflictException;
import com.gamesup.common.exception.ResourceNotFoundException;
import com.gamesup.game.GameRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthorServiceImpl implements AuthorService {

	private final AuthorRepository authorRepository;
	private final GameRepository gameRepository;

	@Override
	@Transactional(readOnly = true)
	public Page<AuthorResponse> findAll(Pageable pageable) {
		return authorRepository.findAll(pageable).map(AuthorResponse::from);
	}

	@Override
	@Transactional(readOnly = true)
	public AuthorResponse findById(Long id) {
		return AuthorResponse.from(getEntity(id));
	}

	@Override
	public AuthorResponse create(AuthorRequest request) {
		return AuthorResponse.from(authorRepository.save(new Author(request.name().trim())));
	}

	@Override
	public AuthorResponse update(Long id, AuthorRequest request) {
		Author author = getEntity(id);
		author.setName(request.name().trim());
		return AuthorResponse.from(author);
	}

	@Override
	public void delete(Long id) {
		Author author = getEntity(id);
		if (gameRepository.existsByAuthorsId(id)) {
			throw new ConflictException("Suppression impossible : au moins un jeu y est rattaché");
		}
		authorRepository.delete(author);
	}

	private Author getEntity(Long id) {
		return authorRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Auteur", id));
	}
}
