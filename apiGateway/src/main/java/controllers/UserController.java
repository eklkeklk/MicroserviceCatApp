package controllers;

import dataAccess.dto.UserDto;
import exceptions.UserNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import services.UserService;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Validated @RequestBody UserDto userDto) {

        if (userService.getUserByUsername(userDto.getUsername()) != null) {
            return ResponseEntity.badRequest().body("Username already exists");
        }

        userDto = userService.createUser(userDto);

        return ResponseEntity.status(HttpStatus.CREATED).body(userDto);
    }

    @GetMapping("/{id}")
    public UserDto findUserById(@PathVariable(name = "id") Long id) throws UserNotFoundException {
        return userService.getUserById(id);
    }

    @GetMapping("/username/{username}")
    public UserDto getUserByUsername(@PathVariable(name = "username") String username) {
        return userService.getUserByUsername(username);
    }

    @GetMapping
    public List<UserDto> getAllUsers() {
        return userService.findAllUsers();
    }

    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable Long id) {
        if (id != null) {
            userService.removeUser(id);
        }
    }

    @DeleteMapping("/all")
    public void deleteAllUsers() {
        userService.removeAllUsers();
    }

    @PutMapping("/{id}")
    public void updateUser(@Validated @RequestBody UserDto userDto) throws UserNotFoundException {
        if (userDto != null) {
            userService.updateUser(userDto);
        }
    }

}