package messaging;


import cats.Colour;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.jackson.Jacksonized;
import org.springframework.format.annotation.DateTimeFormat;

import java.sql.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Jacksonized
@Builder
public class CatDtoMessage {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("name")
    private String name;

    @JsonProperty("dateOfBirth")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date dateOfBirth;

    @JsonProperty("colour")
    private Colour colour;

    @JsonProperty("breed")
    private String breed;

    @JsonProperty("ownerId")
    private Long ownerId;

    public CatDtoMessage(Long catId) {
        this.id = catId;
    }
}
