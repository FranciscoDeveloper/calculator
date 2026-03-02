package com.raven.calculator.service;

import com.raven.calculator.configuration.JwtUtil;
import com.raven.calculator.model.User;
import com.raven.calculator.repository.UserRepository;
import com.raven.calculator.repository.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Optional;

@Service
public class UserService {
    private UserRepository userRepository;
    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    public UserService(UserRepository userRepository, UserMapper userMapper, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.jwtUtil = jwtUtil;
    }

    public void register( User userDto){
        com.raven.calculator.entities.User user =
                this.userMapper.toUser(userDto);
        userRepository.save(user);
    }

    public String login(User userDto){
        System.out.println("este es el username "+userDto.getUsername());

        java.util.Optional<com.raven.calculator.entities.User> user =
                userRepository.findByUsername(
                userDto.getUsername());
        System.out.println("luego este es el username "+userDto.getUsername());

        if (user.isPresent()) {
            if (user.get().getPassword().equals(userDto.getPassword())) {
                return jwtUtil.generateToken(userDto.getEmail());
            }
        }
        return null;

    }
}
