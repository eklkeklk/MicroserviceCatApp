package dataAccess.dto;

import cats.Colour;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CatDto {

    private Long id;

    private String name;

    private Date dateOfBirth;

    private Colour colour;

    private String breed;

    private Long ownerId;

    private List<CatDto> catFriends = new ArrayList<>();

    public CatDto(Long id, String name, Date dateOfBirth, Colour colour, String breed, Long ownerDto) {
        this.id = id;
        this.name = name;
        this.dateOfBirth = dateOfBirth;
        this.colour = colour;
        this.breed = breed;
        this.ownerId = ownerDto;
    }

    public CatDto(String name, Date dateOfBirth, Colour colour, String breed, Long ownerDto) {
        this.name = name;
        this.dateOfBirth = dateOfBirth;
        this.colour = colour;
        this.breed = breed;
        this.ownerId = ownerDto;
    }

}
