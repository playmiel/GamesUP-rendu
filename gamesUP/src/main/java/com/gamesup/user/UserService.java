package com.gamesup.user;

import com.gamesup.user.dto.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {

	Page<UserResponse> findAll(Pageable pageable);

	UserResponse findById(Long id);

	UserResponse changeRole(Long id, Role role, Long requesterId);

	void delete(Long id, Long requesterId);
}
