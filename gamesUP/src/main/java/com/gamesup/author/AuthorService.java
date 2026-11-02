package com.gamesup.author;

import com.gamesup.author.dto.AuthorRequest;
import com.gamesup.author.dto.AuthorResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AuthorService {

	Page<AuthorResponse> findAll(Pageable pageable);

	AuthorResponse findById(Long id);

	AuthorResponse create(AuthorRequest request);

	AuthorResponse update(Long id, AuthorRequest request);

	void delete(Long id);
}
