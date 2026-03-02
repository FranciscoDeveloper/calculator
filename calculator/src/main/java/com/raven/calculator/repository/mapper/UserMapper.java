package com.raven.calculator.repository.mapper;

import com.raven.calculator.entities.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    User toUser(com.raven.calculator.model.User user);
}
