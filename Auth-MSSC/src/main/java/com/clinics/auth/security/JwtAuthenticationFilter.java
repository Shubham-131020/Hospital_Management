package com.clinics.auth.security;

import com.clinics.auth.data.model.User;
import com.clinics.common.DTO.request.outer.user.LoginUserDTO;
import com.clinics.common.DTO.response.outer.UserResponseDTO;
import com.clinics.common.security.JwtProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import javax.servlet.FilterChain;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;

@Slf4j
public class JwtAuthenticationFilter extends UsernamePasswordAuthenticationFilter implements JwtProperties, JwtMaker {

	private AuthenticationManager authenticationManager;
	private ObjectMapper objectMapper;
	private ModelMapper modelMapper;


	public JwtAuthenticationFilter(AuthenticationManager authenticationManager) {
		this.authenticationManager = authenticationManager;
		this.setRequiresAuthenticationRequestMatcher(new AntPathRequestMatcher(TOKEN_LOGIN_URI, "POST"));
		this.objectMapper = new ObjectMapper();
		this.modelMapper = new ModelMapper();
		this.modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
	}

	@Override
	public Authentication attemptAuthentication(
			HttpServletRequest request,
			HttpServletResponse response) throws AuthenticationException {
        log.info("Trying for authentication...");
		try {
			LoginUserDTO loginUserDTO = objectMapper.readValue(request.getInputStream(), LoginUserDTO.class);
			UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
					loginUserDTO.getEmail(),
					loginUserDTO.getPassword(),
					Collections.emptyList()
			);
			return authenticationManager.authenticate(authenticationToken);
		} catch (IOException e) {
            log.error("Error reading login request: {}", e.getMessage(), e);
			throw new RuntimeException(e);
		}
	}

	@Override
	protected void successfulAuthentication(
			HttpServletRequest request,
			HttpServletResponse response,
			FilterChain filterChain,
			Authentication authResult) throws IOException {
		User user = (User) authResult.getPrincipal();
        log.info("Authentication successful for user: {}", user.getEmail());
		String token = makeJwtToken(user);
        log.debug("Generated JWT token for user: {}", user.getEmail());
		response.addHeader(AUTHORIZATION_HEADER, TOKEN_PREFIX + token);
        log.debug("Added token to Authorization header");
		addUserDataIntoBody(response, user, token);
	}

	private void addUserDataIntoBody(HttpServletResponse response, User user, String token) throws IOException {
		UserResponseDTO userResponseDTO = modelMapper.map(user, UserResponseDTO.class);
		userResponseDTO.setToken(TOKEN_PREFIX + token);
		objectMapper.writeValueAsString(userResponseDTO);
		response.getWriter().write(objectMapper.writeValueAsString(userResponseDTO));
	}
}
