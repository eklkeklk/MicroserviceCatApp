package owners;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OwnerFilter {

    private String name;

    private Date dateOfBirth;

    public OwnerFilter(String name) {
        this.name = name;
    }

    public OwnerFilter(Date date) {
        this.dateOfBirth = date;
    }

}
