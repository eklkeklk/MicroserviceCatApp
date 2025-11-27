package dataAccess.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OwnerDtoGateway {

    private Long id;

    private String name;

    private Date dateOfBirth;

}
