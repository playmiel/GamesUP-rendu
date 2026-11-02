package com.gamesup.user;

import com.gamesup.security.CurrentUser;
import com.gamesup.user.dto.RoleUpdateRequest;
import com.gamesup.user.dto.UserResponse;
import jakarta.validation.Valid;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

	private final UserService userService;

	@GetMapping("/me")
	public UserResponse me(CurrentUser currentUser) {
		return userService.findById(currentUser.id());
	}

	@GetMapping
	@PreAuthorize("hasRole('ADMIN')")
	public Page<UserResponse> findAll(@ParameterObject @PageableDefault(size = 20, sort = "lastName") Pageable pageable) {
		return userService.findAll(pageable);
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public UserResponse findById(@PathVariable Long id) {
		return userService.findById(id);
	}

	@PutMapping("/{id}/role")
	@PreAuthorize("hasRole('ADMIN')")
	public UserResponse changeRole(@PathVariable Long id, @Valid @RequestBody RoleUpdateRequest request,
			CurrentUser currentUser) {
		return userService.changeRole(id, request.role(), currentUser.id());
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Void> delete(@PathVariable Long id, CurrentUser currentUser) {
		userService.delete(id, currentUser.id());
		return ResponseEntity.noContent().build();
	}
}
