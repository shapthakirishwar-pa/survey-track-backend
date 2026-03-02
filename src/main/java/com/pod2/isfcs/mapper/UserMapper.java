package com.pod2.isfcs.mapper;


import com.pod2.isfcs.dto.response.UserDTO;
import com.pod2.isfcs.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface UserMapper {
    UserMapper mapper = Mappers.getMapper(UserMapper.class);

    UserDTO toUserDto(User user);
    List<UserDTO> toUserDtoList(List<User> users);
}
