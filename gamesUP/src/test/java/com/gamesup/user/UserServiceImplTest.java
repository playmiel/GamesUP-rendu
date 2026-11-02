package com.gamesup.user;

import static com.gamesup.support.TestData.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gamesup.common.exception.BusinessRuleException;
import com.gamesup.common.exception.ResourceNotFoundException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

	@Mock
	private UserRepository userRepository;
	@InjectMocks
	private UserServiceImpl userService;

	@Test
	void adminCannotChangeOwnRoleOrDeleteOwnAccount() {
		assertThatThrownBy(() -> userService.changeRole(1L, Role.CLIENT, 1L)).isInstanceOf(BusinessRuleException.class);
		assertThatThrownBy(() -> userService.delete(1L, 1L)).isInstanceOf(BusinessRuleException.class);
		verify(userRepository, never()).delete(any());
	}

	@Test
	void changeRolePromotesUser() {
		when(userRepository.findById(2L)).thenReturn(Optional.of(user(2, Role.CLIENT)));
		assertThat(userService.changeRole(2L, Role.ADMIN, 1L).role()).isEqualTo(Role.ADMIN);
	}

	@Test
	void deleteUnknownUserFails() {
		when(userRepository.findById(5L)).thenReturn(Optional.empty());
		assertThatThrownBy(() -> userService.delete(5L, 1L)).isInstanceOf(ResourceNotFoundException.class);
	}
}
