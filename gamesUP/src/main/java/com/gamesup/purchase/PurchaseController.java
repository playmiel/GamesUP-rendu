package com.gamesup.purchase;

import com.gamesup.purchase.dto.PurchaseRequest;
import com.gamesup.purchase.dto.PurchaseResponse;
import com.gamesup.purchase.dto.StatusUpdateRequest;
import com.gamesup.security.CurrentUser;
import jakarta.validation.Valid;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/purchases")
@RequiredArgsConstructor
public class PurchaseController {

	private final PurchaseService purchaseService;

	@PostMapping
	public ResponseEntity<PurchaseResponse> create(@Valid @RequestBody PurchaseRequest request, CurrentUser currentUser) {
		PurchaseResponse created = purchaseService.create(currentUser.id(), request);
		return ResponseEntity.created(URI.create("/api/purchases/" + created.id())).body(created);
	}

	@GetMapping("/me")
	public Page<PurchaseResponse> findMine(CurrentUser currentUser,
			@ParameterObject @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
		return purchaseService.findByUser(currentUser.id(), pageable);
	}

	@GetMapping
	@PreAuthorize("hasRole('ADMIN')")
	public Page<PurchaseResponse> findAll(
			@ParameterObject @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
		return purchaseService.findAll(pageable);
	}

	@GetMapping("/{id}")
	public PurchaseResponse findById(@PathVariable Long id, CurrentUser currentUser) {
		return purchaseService.findById(id, currentUser.id(), currentUser.admin());
	}

	@PostMapping("/{id}/cancel")
	public PurchaseResponse cancel(@PathVariable Long id, CurrentUser currentUser) {
		return purchaseService.cancel(id, currentUser.id(), currentUser.admin());
	}

	@PatchMapping("/{id}/status")
	@PreAuthorize("hasRole('ADMIN')")
	public PurchaseResponse updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) {
		return purchaseService.updateStatus(id, request.status());
	}

	@PatchMapping("/{id}/archive")
	@PreAuthorize("hasRole('ADMIN')")
	public PurchaseResponse archive(@PathVariable Long id) {
		return purchaseService.archive(id);
	}
}
