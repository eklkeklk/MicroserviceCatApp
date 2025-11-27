package dataAccess.dto;

import cats.Colour;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CatDtoGateway {

    private Long id;

    private String name;

    private Date dateOfBirth;

    private Colour colour;

    private String breed;

    private Long ownerId;

}
