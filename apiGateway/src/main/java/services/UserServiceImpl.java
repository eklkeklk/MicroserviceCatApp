package services;

import dataAccess.dto.OwnerDtoGateway;
import dataAccess.dto.UserDto;
import dataAccess.models.User;
import dataAccess.repositories.UserRepository;
import exceptions.UserNotFoundException;
import mapping.Mapper;
import messaging.OwnerDtoMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService{

    private final UserRepository userRepository;

    private final GatewayOwnerService gatewayOwnerService;

    private final PasswordEncoder passwordEncoder;

    private final GatewayOwnerService ownerService;

    private final Mapper mapper = new Mapper();

    @Autowired
    public UserServiceImpl(UserRepository userRepository, GatewayOwnerService gatewayOwnerService, PasswordEncoder passwordEncoder, GatewayOwnerService ownerService) {
        this.userRepository = userRepository;
        this.gatewayOwnerService = gatewayOwnerService;
        this.passwordEncoder = passwordEncoder;
        this.ownerService = ownerService;
    }

    @Transactional
    @Override
    public UserDto createUser(UserDto userDto) {
        User user = mapper.UserAsDao(userDto);
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        if (Objects.equals(user.getRole().getAuthority(), "USER")) {
            OwnerDtoMessage ownerDtoMessage = new OwnerDtoMessage();
            ownerDtoMessage.setName(user.getUsername());
            ownerDtoMessage.setDateOfBirth(user.getDateOfBirth());
            OwnerDtoGateway ownerDtoGateway = ownerService.createOwner(ownerDtoMessage);
            user.setOwnerId(ownerDtoGateway.getId());
        }

        userRepository.save(user);

        return mapper.UserAsDto(user);
    }

    @Override
    public UserDto getUserById(Long id) throws UserNotFoundException {
        Optional<User> user = userRepository.findById(id);
        if (user.isEmpty()) {
            throw new UserNotFoundException("User not found");
        }

        return mapper.UserAsDto(user.get());
    }

    @Override
    public void removeUser(Long id) {
        userRepository.deleteById(id);
    }

    @Override
    public void removeAllUsers() {
        userRepository.deleteAll();
    }

    @Override
    public List<UserDto> findAllUsers() {
        List<User> users = userRepository.findAll();
        List<UserDto> usersDto = new ArrayList<>();
        for (User user : users) {
            usersDto.add(mapper.UserAsDto(user));
        }

        return usersDto;
    }

    @Transactional
    @Override
    public void updateUser(UserDto userDto) throws UserNotFoundException {
        Optional<User> user = userRepository.findById(userDto.getId());
        if (user.isEmpty()) {
            throw new UserNotFoundException("User not found");
        }
        user.get().setId(userDto.getId());
        user.get().setUsername(userDto.getUsername());
        user.get().setPassword(userDto.getPassword());
        user.get().setDateOfBirth(userDto.getDateOfBirth());

        userRepository.save(user.get());
    }

    @Override
    public UserDto getUserByUsername(String username) {
        Optional<User> user = userRepository.findByUsername(username);

        return user.map(mapper::UserAsDto).orElse(null);
    }

}
