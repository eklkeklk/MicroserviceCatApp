package mapping;

import dataAccess.dto.OwnerDto;
import dataAccess.models.Owner;

import java.util.Objects;

public class Mapper {

    public OwnerDto OwnerAsDto(Owner owner) {
        if (owner == null) {
            return null;
        }

        OwnerDto ownerDto = new OwnerDto();

        ownerDto.setId(owner.getId());
        ownerDto.setName(owner.getName());
        ownerDto.setDateOfBirth(owner.getDateOfBirth());

        return ownerDto;
    }

    public Owner OwnerAsDao(OwnerDto ownerDto) {
        if (ownerDto == null) {
            return null;
        }

        Owner owner = new Owner();
        owner.setId(ownerDto.getId());
        owner.setName(Objects.requireNonNull(ownerDto.getName(), "Owner name cannot be null"));
        owner.setDateOfBirth(ownerDto.getDateOfBirth());


        return owner;
    }

}
