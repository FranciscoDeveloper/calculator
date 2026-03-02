package com.raven.calculator.configuration;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationFilterTest {

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private AuthenticationFilter authenticationFilter;

    @Test
    void doFilterInternal_withNoAuthorizationHeader_shouldPassThroughWithoutValidating() throws Exception {
        when(request.getHeader("Authorization")).thenReturn(null);

        authenticationFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain, times(1)).doFilter(request, response);
        verify(jwtUtil, never()).validateToken(anyString());
    }

    @Test
    void doFilterInternal_withHeaderNotStartingWithBearer_shouldPassThroughWithoutValidating() throws Exception {
        when(request.getHeader("Authorization")).thenReturn("Basic dXNlcjpwYXNz");

        authenticationFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain, times(1)).doFilter(request, response);
        verify(jwtUtil, never()).validateToken(anyString());
    }

    @Test
    void doFilterInternal_withValidBearerToken_shouldCallValidateAndPassThrough() throws Exception {
        String token = "valid.jwt.token";
        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtUtil.validateToken(token)).thenReturn(true);

        authenticationFilter.doFilterInternal(request, response, filterChain);

        verify(jwtUtil, times(1)).validateToken(token);
        verify(filterChain, times(1)).doFilter(request, response);
    }

    @Test
    void doFilterInternal_withInvalidBearerToken_shouldCallValidateAndStillPassThrough() throws Exception {
        String token = "invalid.jwt.token";
        when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
        when(jwtUtil.validateToken(token)).thenReturn(false);

        authenticationFilter.doFilterInternal(request, response, filterChain);

        verify(jwtUtil, times(1)).validateToken(token);
        verify(filterChain, times(1)).doFilter(request, response);
    }

    @Test
    void doFilterInternal_withEmptyAuthorizationHeader_shouldPassThroughWithoutValidating() throws Exception {
        when(request.getHeader("Authorization")).thenReturn("");

        authenticationFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain, times(1)).doFilter(request, response);
        verify(jwtUtil, never()).validateToken(anyString());
    }

    @Test
    void doFilterInternal_withBearerPrefixOnly_shouldExtractEmptyTokenAndValidate() throws Exception {
        when(request.getHeader("Authorization")).thenReturn("Bearer ");
        when(jwtUtil.validateToken("")).thenReturn(false);

        authenticationFilter.doFilterInternal(request, response, filterChain);

        verify(jwtUtil, times(1)).validateToken("");
        verify(filterChain, times(1)).doFilter(request, response);
    }
}
