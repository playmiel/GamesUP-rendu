package com.gamesup.publisher;

import com.gamesup.publisher.dto.PublisherRequest;
import com.gamesup.publisher.dto.PublisherResponse;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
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
@RequestMapping("/api/publishers")
@RequiredArgsConstructor
public class PublisherController {

	private final PublisherService publisherService;

	@GetMapping
	public List<PublisherResponse> findAll() {
		return publisherService.findAll();
	}

	@GetMapping("/{id}")
	public PublisherResponse findById(@PathVariable Long id) {
		return publisherService.findById(id);
	}

	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<PublisherResponse> create(@Valid @RequestBody PublisherRequest request) {
		PublisherResponse created = publisherService.create(request);
		return ResponseEntity.created(URI.create("/api/publishers/" + created.id())).body(created);
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public PublisherResponse update(@PathVariable Long id, @Valid @RequestBody PublisherRequest request) {
		return publisherService.update(id, request);
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		publisherService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
