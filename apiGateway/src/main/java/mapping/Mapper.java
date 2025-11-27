package mapping;

import dataAccess.dto.UserDto;
import dataAccess.models.User;

public class Mapper {

    public UserDto UserAsDto(User user) {
        if (user == null) {
            return null;
        }

        UserDto userDto = new UserDto(user.getId(), user.getUsername(),
                user.getPassword(), user.getDateOfBirth(),
                user.getRole());
        if (user.getOwnerId() != null) {
            userDto.setOwnerId(user.getOwnerId());
        }

        return userDto;
    }

    public User UserAsDao(UserDto userDto) {
        if (userDto == null) {
            return null;
        }

        return new User(userDto.getId(), userDto.getUsername(),
                userDto.getPassword(), userDto.getDateOfBirth(),
                userDto.getRole());
    }

}
