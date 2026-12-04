package com.openclassrooms.mddapi.security;

import com.openclassrooms.mddapi.entity.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class JwtAuthenticationFilterTest {

	private final JwtService jwtService = mock(JwtService.class);
	private final MddUserDetailsService userDetailsService = mock(MddUserDetailsService.class);
	private final JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService, userDetailsService);

	@AfterEach
	void clearContext() {
		SecurityContextHolder.clearContext();
	}

	@Test
	void validToken_authenticatesUser() throws Exception {
		User user = User.builder().id(1L).username("alice").passwordHash("hash").build();
		when(jwtService.extractUserId("good")).thenReturn(1L);
		when(userDetailsService.loadUserById(1L)).thenReturn(new MddUserDetails(user));

		MockFilterChain chain = new MockFilterChain();
		filter.doFilter(requestWithBearer("good"), new MockHttpServletResponse(), chain);

		assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
		assertThat(chain.getRequest()).isNotNull();
	}

	@Test
	void validTokenForDeletedUser_staysAnonymousAndContinuesChain() throws Exception {
		when(jwtService.extractUserId("orphan")).thenReturn(99L);
		when(userDetailsService.loadUserById(99L)).thenThrow(new UsernameNotFoundException("gone"));

		MockFilterChain chain = new MockFilterChain();
		filter.doFilter(requestWithBearer("orphan"), new MockHttpServletResponse(), chain);

		assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
		assertThat(chain.getRequest()).isNotNull();
	}

	@Test
	void invalidToken_staysAnonymous() throws Exception {
		when(jwtService.extractUserId("bad")).thenReturn(null);

		MockFilterChain chain = new MockFilterChain();
		filter.doFilter(requestWithBearer("bad"), new MockHttpServletResponse(), chain);

		assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
		assertThat(chain.getRequest()).isNotNull();
	}

	@Test
	void requestWithoutBearerHeader_staysAnonymousWithoutReadingToken() throws Exception {
		MockFilterChain chain = new MockFilterChain();
		filter.doFilter(new MockHttpServletRequest("GET", "/api/topics"), new MockHttpServletResponse(), chain);

		assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
		assertThat(chain.getRequest()).isNotNull();
		verifyNoInteractions(jwtService);
	}

	private static MockHttpServletRequest requestWithBearer(String token) {
		MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/posts");
		request.addHeader("Authorization", "Bearer " + token);
		return request;
	}
}
