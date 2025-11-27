package services;

import dataAccess.dto.UserDto;
import exceptions.UserNotFoundException;

import java.util.List;

public interface UserService {

    UserDto createUser(UserDto userDto);

    UserDto getUserById(Long id) throws UserNotFoundException;

    void removeUser(Long id);

    void removeAllUsers();

    List<UserDto> findAllUsers();

    void updateUser(UserDto userDto) throws UserNotFoundException;

    UserDto getUserByUsername(String username);

}
