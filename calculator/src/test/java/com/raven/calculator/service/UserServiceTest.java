package com.raven.calculator.service;

import com.raven.calculator.configuration.JwtUtil;
import com.raven.calculator.model.User;
import com.raven.calculator.repository.UserRepository;
import com.raven.calculator.repository.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private UserService userService;

    @Test
    void register_shouldMapDtoToEntityAndSave() {
        User userDto = new User();
        userDto.setUsername("alice");
        userDto.setEmail("alice@example.com");
        userDto.setPassword("secret");

        com.raven.calculator.entities.User userEntity = new com.raven.calculator.entities.User();
        when(userMapper.toUser(userDto)).thenReturn(userEntity);

        userService.register(userDto);

        verify(userMapper, times(1)).toUser(userDto);
        verify(userRepository, times(1)).save(userEntity);
    }

    @Test
    void register_shouldDelegateToRepositorySaveExactlyOnce() {
        User userDto = new User();
        com.raven.calculator.entities.User entity = new com.raven.calculator.entities.User();
        when(userMapper.toUser(userDto)).thenReturn(entity);

        userService.register(userDto);

        verify(userRepository, only()).save(entity);
    }

    @Test
    void login_withCorrectCredentials_shouldReturnToken() {
        User userDto = new User();
        userDto.setUsername("alice");
        userDto.setEmail("alice@example.com");
        userDto.setPassword("secret");

        com.raven.calculator.entities.User storedUser = new com.raven.calculator.entities.User();
        storedUser.setUsername("alice");
        storedUser.setEmail("alice@example.com");
        storedUser.setPassword("secret");

        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(storedUser));
        when(jwtUtil.generateToken("alice@example.com")).thenReturn("jwt.token.here");

        String token = userService.login(userDto);

        assertNotNull(token);
        assertEquals("jwt.token.here", token);
        verify(jwtUtil, times(1)).generateToken("alice@example.com");
    }

    @Test
    void login_withWrongPassword_shouldReturnNull() {
        User userDto = new User();
        userDto.setUsername("alice");
        userDto.setPassword("wrongpassword");

        com.raven.calculator.entities.User storedUser = new com.raven.calculator.entities.User();
        storedUser.setUsername("alice");
        storedUser.setPassword("secret");

        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(storedUser));

        String token = userService.login(userDto);

        assertNull(token);
        verify(jwtUtil, never()).generateToken(anyString());
    }

    @Test
    void login_withNonExistentUser_shouldReturnNull() {
        User userDto = new User();
        userDto.setUsername("nobody");
        userDto.setPassword("anything");

        when(userRepository.findByUsername("nobody")).thenReturn(Optional.empty());

        String token = userService.login(userDto);

        assertNull(token);
        verify(jwtUtil, never()).generateToken(anyString());
    }

    @Test
    void login_withCorrectCredentials_tokenShouldBeGeneratedWithUserEmail() {
        User userDto = new User();
        userDto.setUsername("bob");
        userDto.setEmail("bob@domain.com");
        userDto.setPassword("pass123");

        com.raven.calculator.entities.User storedUser = new com.raven.calculator.entities.User();
        storedUser.setPassword("pass123");

        when(userRepository.findByUsername("bob")).thenReturn(Optional.of(storedUser));
        when(jwtUtil.generateToken("bob@domain.com")).thenReturn("some.token");

        userService.login(userDto);

        verify(jwtUtil).generateToken("bob@domain.com");
    }
}
