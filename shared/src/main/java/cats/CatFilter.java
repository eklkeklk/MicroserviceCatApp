package cats;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CatFilter {

    private String name;

    private Colour colour;

    private String breed;

    private Date dateOfBirth;

}
