package com.gamesup.user;

import com.gamesup.common.exception.BusinessRuleException;
import com.gamesup.common.exception.ResourceNotFoundException;
import com.gamesup.user.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

	private final UserRepository userRepository;

	@Override
	@Transactional(readOnly = true)
	public Page<UserResponse> findAll(Pageable pageable) {
		return userRepository.findAll(pageable).map(UserResponse::from);
	}

	@Override
	@Transactional(readOnly = true)
	public UserResponse findById(Long id) {
		return UserResponse.from(getEntity(id));
	}

	@Override
	public UserResponse changeRole(Long id, Role role, Long requesterId) {
		if (id.equals(requesterId)) {
			throw new BusinessRuleException("Un administrateur ne peut pas modifier son propre rôle");
		}
		User user = getEntity(id);
		user.setRole(role);
		return UserResponse.from(user);
	}

	@Override
	public void delete(Long id, Long requesterId) {
		if (id.equals(requesterId)) {
			throw new BusinessRuleException("Un administrateur ne peut pas supprimer son propre compte");
		}
		userRepository.delete(getEntity(id));
		// une violation de clé étrangère (client ayant des commandes) est levée ici → HTTP 409
		userRepository.flush();
	}

	private User getEntity(Long id) {
		return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Utilisateur", id));
	}
}
