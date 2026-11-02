package com.gamesup.author;

import com.gamesup.author.dto.AuthorRequest;
import com.gamesup.author.dto.AuthorResponse;
import jakarta.validation.Valid;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/authors")
@RequiredArgsConstructor
public class AuthorController {

	private final AuthorService authorService;

	@GetMapping
	public Page<AuthorResponse> findAll(@ParameterObject @PageableDefault(size = 20, sort = "name") Pageable pageable) {
		return authorService.findAll(pageable);
	}

	@GetMapping("/{id}")
	public AuthorResponse findById(@PathVariable Long id) {
		return authorService.findById(id);
	}

	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<AuthorResponse> create(@Valid @RequestBody AuthorRequest request) {
		AuthorResponse created = authorService.create(request);
		return ResponseEntity.created(URI.create("/api/authors/" + created.id())).body(created);
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public AuthorResponse update(@PathVariable Long id, @Valid @RequestBody AuthorRequest request) {
		return authorService.update(id, request);
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		authorService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
