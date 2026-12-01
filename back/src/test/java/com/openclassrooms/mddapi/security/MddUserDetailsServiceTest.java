package com.openclassrooms.mddapi.security;

import com.openclassrooms.mddapi.entity.User;
import com.openclassrooms.mddapi.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MddUserDetailsServiceTest {

	@Mock
	private UserRepository userRepository;

	@InjectMocks
	private MddUserDetailsService service;

	private final User alice = User.builder().id(1L).username("alice").passwordHash("hash").build();

	@Test
	void loadsByUsernameWithUserRoleAndActiveAccount() {
		when(userRepository.findByUsername("alice")).thenReturn(Optional.of(alice));

		UserDetails details = service.loadUserByUsername("alice");

		assertThat(details.getUsername()).isEqualTo("alice");
		assertThat(details.getPassword()).isEqualTo("hash");
		assertThat(details.getAuthorities()).extracting("authority").containsExactly("ROLE_USER");
		assertThat(details.isEnabled()).isTrue();
		assertThat(details.isAccountNonLocked()).isTrue();
		assertThat(details.isAccountNonExpired()).isTrue();
		assertThat(details.isCredentialsNonExpired()).isTrue();
	}

	@Test
	void loadsById() {
		when(userRepository.findById(1L)).thenReturn(Optional.of(alice));

		MddUserDetails details = (MddUserDetails) service.loadUserById(1L);

		assertThat(details.getId()).isEqualTo(1L);
		assertThat(details.getUser()).isSameAs(alice);
	}

	@Test
	void unknownUserIsReported() {
		when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());
		when(userRepository.findById(9L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.loadUserByUsername("ghost")).isInstanceOf(UsernameNotFoundException.class);
		assertThatThrownBy(() -> service.loadUserById(9L)).isInstanceOf(UsernameNotFoundException.class);
	}
}
